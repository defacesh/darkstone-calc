package com.darkstone.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleMode { DEGREE, RADIAN }

sealed interface EvaluationResult {
    data class Success(val value: BigDecimal) : EvaluationResult
    data class Error(val message: String) : EvaluationResult
}

private const val MAX_EXPRESSION_LENGTH = 512
private const val MAX_MAGNITUDE = 1000
private const val DISPLAY_PRECISION = 16

private val MATH = MathContext.DECIMAL128
private val HUNDRED = BigDecimal(100)
private val PI_VALUE = BigDecimal("3.14159265358979323846264338327950288")
private val E_VALUE = BigDecimal("2.71828182845904523536028747135266250")
private val FUNCTION_NAMES = setOf("sin", "cos", "tan", "sqrt", "ln", "log")
private val TRIG_FUNCTIONS = setOf("sin", "cos", "tan")

private class ExpressionException(message: String) : Exception(message)

private sealed interface Token {
    data class Number(val value: BigDecimal) : Token
    data class Operator(val symbol: Char) : Token
    data class Function(val name: String) : Token
    data class Constant(val value: BigDecimal) : Token
    data object LeftParen : Token
    data object RightParen : Token
}

/**
 * Safe, pure expression evaluator with operator precedence, parentheses,
 * unary minus, postfix percent and a small scientific function set.
 * Uses BigDecimal (DECIMAL128) and guards against overflow.
 */
object ExpressionEngine {

    fun evaluate(expression: String, angleMode: AngleMode = AngleMode.DEGREE): EvaluationResult {
        return try {
            if (expression.isBlank()) throw ExpressionException("Bir ifade girin")
            if (expression.length > MAX_EXPRESSION_LENGTH) throw ExpressionException("İfade çok uzun")
            val tokens = tokenize(expression)
            EvaluationResult.Success(Parser(tokens, angleMode).parse())
        } catch (e: ExpressionException) {
            EvaluationResult.Error(e.message ?: "Geçersiz ifade")
        } catch (e: ArithmeticException) {
            EvaluationResult.Error("Hesaplama yapılamadı")
        } catch (e: Exception) {
            EvaluationResult.Error("Geçersiz ifade")
        }
    }

    /** Human friendly formatting: trims noise, caps to 16 significant digits, uses E notation when needed. */
    fun format(value: BigDecimal): String {
        if (value.signum() == 0) return "0"
        var result = value.stripTrailingZeros()
        if (result.precision() > DISPLAY_PRECISION) {
            result = result.round(MathContext(DISPLAY_PRECISION, RoundingMode.HALF_UP)).stripTrailingZeros()
        }
        val exponent = result.precision() - result.scale() - 1
        return if (exponent >= 12 || exponent <= -7) result.toString() else result.toPlainString()
    }
}

private fun tokenize(rawInput: String): List<Token> {
    val input = rawInput
        .replace('−', '-')
        .replace('×', '*')
        .replace('÷', '/')
    if (".." in input) throw ExpressionException("Sayı geçersiz")
    val tokens = mutableListOf<Token>()
    var index = 0
    while (index < input.length) {
        val c = input[index]
        when {
            c.isWhitespace() -> index++
            c.isDigit() || c == '.' -> {
                val start = index
                var seenDot = false
                while (index < input.length && (input[index].isDigit() || (input[index] == '.' && !seenDot))) {
                    if (input[index] == '.') seenDot = true
                    index++
                }
                // Bilimsel gösterim: 1E-7, 2e3 ... ("e" sabiti yalnızca üs rakamı yoksa kullanılır)
                if (index < input.length && (input[index] == 'e' || input[index] == 'E')) {
                    var lookahead = index + 1
                    if (lookahead < input.length && (input[lookahead] == '+' || input[lookahead] == '-')) lookahead++
                    if (lookahead < input.length && input[lookahead].isDigit()) {
                        index = lookahead
                        while (index < input.length && input[index].isDigit()) index++
                    }
                }
                val text = input.substring(start, index)
                val value = text.toBigDecimalOrNull() ?: throw ExpressionException("Sayı geçersiz")
                tokens += Token.Number(value)
            }
            c == 'π' -> {
                tokens += Token.Constant(PI_VALUE)
                index++
            }
            c == '√' -> {
                tokens += Token.Function("sqrt")
                index++
            }
            c == '²' -> {
                tokens += Token.Operator('^')
                tokens += Token.Number(BigDecimal(2))
                index++
            }
            c == '(' -> {
                tokens += Token.LeftParen
                index++
            }
            c == ')' -> {
                tokens += Token.RightParen
                index++
            }
            c in "+-*/^%" -> {
                tokens += Token.Operator(c)
                index++
            }
            c.isLetter() -> {
                val start = index
                while (index < input.length && input[index].isLetter()) index++
                val name = input.substring(start, index).lowercase(Locale.ROOT)
                when {
                    name in FUNCTION_NAMES -> tokens += Token.Function(name)
                    name == "pi" -> tokens += Token.Constant(PI_VALUE)
                    name == "e" -> tokens += Token.Constant(E_VALUE)
                    name == "x" -> tokens += Token.Operator('*')
                    else -> throw ExpressionException("«$name» desteklenmiyor")
                }
            }
            else -> throw ExpressionException("«$c» burada kullanılamaz")
        }
    }
    if (tokens.isEmpty()) throw ExpressionException("Bir ifade girin")
    return withImplicitMultiplication(tokens)
}

/** 2(3), 3π, (2)(3), sin(30)cos(30) gibi girdileri çarpıma dönüştürür. */
private fun withImplicitMultiplication(tokens: List<Token>): List<Token> {
    val result = mutableListOf<Token>()
    for (token in tokens) {
        val previous = result.lastOrNull()
        val previousEndsValue = previous is Token.Number ||
            previous is Token.Constant ||
            previous is Token.RightParen
        val nextStartsValue = token is Token.Number ||
            token is Token.Constant ||
            token is Token.LeftParen ||
            token is Token.Function
        if (previousEndsValue && nextStartsValue) {
            result += Token.Operator('*')
        }
        result += token
    }
    return result
}

private class Parser(
    private val tokens: List<Token>,
    private val angleMode: AngleMode,
) {
    private var position = 0

    fun parse(): BigDecimal {
        val value = parseExpression()
        if (position != tokens.size) throw ExpressionException("İfade geçersiz")
        return checked(value)
    }

    private fun peek(): Token? = tokens.getOrNull(position)

    private fun next(): Token = tokens.getOrNull(position++) ?: throw ExpressionException("İfade eksik görünüyor")

    private fun parseExpression(): BigDecimal {
        var value = parseTerm()
        while (true) {
            val token = peek()
            if (token is Token.Operator && (token.symbol == '+' || token.symbol == '-')) {
                position++
                val right = parseTerm()
                value = checked(
                    if (token.symbol == '+') value.add(right, MATH) else value.subtract(right, MATH),
                )
            } else {
                break
            }
        }
        return value
    }

    private fun parseTerm(): BigDecimal {
        var value = parseUnary()
        while (true) {
            val token = peek()
            if (token is Token.Operator && (token.symbol == '*' || token.symbol == '/')) {
                position++
                val right = parseUnary()
                value = if (token.symbol == '*') {
                    checked(value.multiply(right, MATH))
                } else {
                    // 0/0 belirsizdir (indeterminate); a/0 (a≠0) ise tanımsızdır.
                    if (right.signum() == 0) {
                        throw ExpressionException(
                            if (value.signum() == 0) "Sonuç belirsiz" else "Sıfıra bölme yapılamaz",
                        )
                    }
                    checked(value.divide(right, MATH))
                }
            } else {
                break
            }
        }
        return value
    }

    private fun parseUnary(): BigDecimal {
        val token = peek()
        if (token is Token.Operator) {
            if (token.symbol == '-') {
                position++
                return checked(parseUnary().negate())
            }
            if (token.symbol == '+') {
                position++
                return parseUnary()
            }
        }
        return parsePower()
    }

    private fun parsePower(): BigDecimal {
        val base = parsePostfix()
        val token = peek()
        if (token is Token.Operator && token.symbol == '^') {
            position++
            val exponent = parseUnary()
            return power(base, exponent)
        }
        return base
    }

    private fun parsePostfix(): BigDecimal {
        var value = parsePrimary()
        while (true) {
            val token = peek()
            if (token is Token.Operator && token.symbol == '%') {
                position++
                value = checked(value.divide(HUNDRED, MATH))
            } else {
                break
            }
        }
        return value
    }

    private fun parsePrimary(): BigDecimal {
        return when (val token = next()) {
            is Token.Number -> token.value
            is Token.Constant -> token.value
            Token.LeftParen -> {
                val value = parseExpression()
                expectRightParen()
                value
            }
            is Token.Function -> {
                expectLeftParen()
                val argument = parseExpression()
                expectRightParen()
                applyFunction(token.name, argument)
            }
            else -> throw ExpressionException("İfade geçersiz")
        }
    }

    private fun expectLeftParen() {
        val token = peek()
        if (token !is Token.LeftParen) throw ExpressionException("Bir parantez eksik")
        position++
    }

    private fun expectRightParen() {
        val token = peek()
        if (token !is Token.RightParen) throw ExpressionException("Bir parantez kapanmamış")
        position++
    }

    private fun checked(value: BigDecimal): BigDecimal {
        if (value.precision() > MAX_MAGNITUDE ||
            value.scale() > MAX_MAGNITUDE ||
            value.scale() < -MAX_MAGNITUDE
        ) {
            throw ExpressionException("Sayı çok büyük")
        }
        return value
    }

    private fun power(base: BigDecimal, exponent: BigDecimal): BigDecimal {
        val exp = exponent.stripTrailingZeros()
        if (exp.scale() <= 0) {
            val intExp = try {
                exp.intValueExact()
            } catch (e: ArithmeticException) {
                throw ExpressionException("Sayı çok büyük")
            }
            if (intExp > 9999 || intExp < -9999) throw ExpressionException("Sayı çok büyük")
            if (intExp == 0) return BigDecimal.ONE
            if (base.signum() == 0) {
                if (intExp < 0) throw ExpressionException("Sıfıra bölme yapılamaz")
                return BigDecimal.ZERO
            }
            val magnitude = ln(base.abs().toDouble()) / ln(10.0) * intExp
            if (!magnitude.isFinite() || magnitude > MAX_MAGNITUDE || magnitude < -MAX_MAGNITUDE) {
                throw ExpressionException("Sayı çok büyük")
            }
            return if (intExp > 0) {
                checked(base.pow(intExp, MATH))
            } else {
                checked(BigDecimal.ONE.divide(base.pow(-intExp, MATH), MATH))
            }
        }
        // Kesirli üs: çift duyarlıkla hesaplanır.
        val doubleBase = base.toDouble()
        if (doubleBase < 0) throw ExpressionException("Bu işlem tanımsız")
        val result = doubleBase.pow(exp.toDouble())
        if (!result.isFinite()) throw ExpressionException("Sayı çok büyük")
        return BigDecimal.valueOf(result)
    }

    private fun applyFunction(name: String, argument: BigDecimal): BigDecimal {
        val x = argument.toDouble()
        val toRadians = if (angleMode == AngleMode.DEGREE) PI / 180.0 else 1.0
        val result = when (name) {
            "sqrt" -> {
                if (argument.signum() < 0) throw ExpressionException("Bu işlem tanımsız")
                sqrt(x)
            }
            "sin" -> sin(x * toRadians)
            "cos" -> cos(x * toRadians)
            "tan" -> {
                val angle = x * toRadians
                if (abs(cos(angle)) < 1e-12) throw ExpressionException("Bu işlem tanımsız")
                tan(angle)
            }
            "ln" -> {
                if (argument.signum() <= 0) throw ExpressionException("Bu işlem tanımsız")
                ln(x)
            }
            "log" -> {
                if (argument.signum() <= 0) throw ExpressionException("Bu işlem tanımsız")
                log10(x)
            }
            else -> throw ExpressionException("Bu işlem desteklenmiyor")
        }
        if (!result.isFinite()) throw ExpressionException("Sayı çok büyük")
        val decimal = BigDecimal.valueOf(result)
        return if (name in TRIG_FUNCTIONS) {
            decimal.setScale(12, RoundingMode.HALF_UP).stripTrailingZeros()
        } else {
            decimal.round(MathContext(15, RoundingMode.HALF_UP)).stripTrailingZeros()
        }
    }
}
