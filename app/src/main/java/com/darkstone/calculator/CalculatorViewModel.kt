package com.darkstone.calculator

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
)

data class CalculatorUiState(
    val expression: String = "",
    val preview: String? = null,
    val completedLine: String? = null,
    val isError: Boolean = false,
    val errorMessage: String = "",
    val angleMode: AngleMode = AngleMode.DEGREE,
    val scientificExpanded: Boolean = false,
    val history: List<HistoryEntry> = emptyList(),
)

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private var lastEvaluated = false
    private var previousExpression = ""
    private var lastClearedExpression = ""
    private var nextHistoryId = 1L
    private var defaultsApplied = false

    /** Appends a raw token ("7", "+", "sin(", "π", ...) to the expression. */
    fun onInput(token: String) {
        if (token.isEmpty()) return
        val state = _uiState.value

        if (state.isError) {
            _uiState.value = state.copy(
                expression = "",
                preview = null,
                completedLine = null,
                isError = false,
                errorMessage = "",
            )
        }

        if (lastEvaluated) {
            lastEvaluated = false
            val continues = token.length == 1 && token[0] in "+-*/^%"
            val base = if (continues) _uiState.value.expression else ""
            updateExpression(base + token)
            return
        }

        updateExpression(_uiState.value.expression + token)
    }

    fun onClear() {
        val expression = _uiState.value.expression
        if (expression.isNotBlank()) lastClearedExpression = expression
        lastEvaluated = false
        previousExpression = ""
        _uiState.update {
            it.copy(
                expression = "",
                preview = null,
                completedLine = null,
                isError = false,
                errorMessage = "",
            )
        }
    }

    /**
     * AC ile silinen ifadeyi geri getirir (bildirimdeki "Geri al").
     * Kullanıcı bu arada yeni bir şey yazdıysa geri alma uygulanmaz.
     */
    fun undoClear() {
        val expression = lastClearedExpression
        if (expression.isBlank() || _uiState.value.expression.isNotEmpty()) return
        lastClearedExpression = ""
        updateExpression(expression)
    }

    fun onDeleteHistory(entry: HistoryEntry) {
        _uiState.update { state ->
            state.copy(history = state.history.filterNot { it.id == entry.id })
        }
    }

    fun onBackspace() {
        if (lastEvaluated) {
            lastEvaluated = false
            updateExpression(previousExpression)
            return
        }
        val state = _uiState.value
        if (state.isError) {
            _uiState.update { it.copy(isError = false, errorMessage = "") }
            return
        }
        if (state.expression.isEmpty()) return

        var newExpression = state.expression.dropLast(1)
        if (state.expression.endsWith("(")) {
            val function = FUNCTION_TOKENS.firstOrNull { newExpression.endsWith(it) }
            if (function != null) newExpression = newExpression.dropLast(function.length)
        }
        updateExpression(newExpression)
    }

    fun onEquals() {
        if (lastEvaluated) return
        val state = _uiState.value
        if (state.expression.isBlank()) return

        when (val result = ExpressionEngine.evaluate(state.expression, state.angleMode)) {
            is EvaluationResult.Success -> {
                val formatted = ExpressionEngine.format(result.value)
                val entry = HistoryEntry(nextHistoryId++, state.expression, formatted)
                previousExpression = state.expression
                lastEvaluated = true
                _uiState.update {
                    it.copy(
                        expression = formatted,
                        preview = null,
                        completedLine = "${state.expression} =",
                        isError = false,
                        errorMessage = "",
                        history = (listOf(entry) + it.history).take(MAX_HISTORY),
                    )
                }
            }
            is EvaluationResult.Error -> {
                _uiState.update {
                    it.copy(isError = true, errorMessage = result.message, preview = null)
                }
            }
        }
    }

    /** ± : son sayının işaretini değiştirir. */
    fun onToggleSign() {
        val state = _uiState.value
        if (state.isError || state.expression.isBlank()) return
        lastEvaluated = false

        val match = TRAILING_NUMBER.find(state.expression)
        if (match == null) {
            updateExpression(state.expression + "-")
            return
        }
        val number = match.value
        val before = state.expression.substring(0, match.range.first)
        val prefix = before.dropLast(1)
        val hasUnaryMinus = before.endsWith("-") &&
            (prefix.isEmpty() || prefix.last() in "+-*/^(")
        val newExpression = if (hasUnaryMinus) {
            before.dropLast(1) + number
        } else {
            before + "-" + number
        }
        updateExpression(newExpression)
    }

    fun onAngleModeChange(mode: AngleMode) {
        if (_uiState.value.angleMode == mode) return
        _uiState.update { it.copy(angleMode = mode) }
        updateExpression(_uiState.value.expression)
    }

    fun onToggleScientific() {
        _uiState.update { it.copy(scientificExpanded = !it.scientificExpanded) }
    }

    /** Uygulama açılışında kayıtlı varsayılanları uygular (yalnızca bir kez). */
    fun applyDefaults(angleMode: AngleMode, scientificExpanded: Boolean) {
        if (defaultsApplied) return
        defaultsApplied = true
        _uiState.update {
            it.copy(angleMode = angleMode, scientificExpanded = scientificExpanded)
        }
        updateExpression(_uiState.value.expression)
    }

    fun onRestoreHistory(entry: HistoryEntry) {
        lastEvaluated = false
        updateExpression(entry.expression)
    }

    fun onClearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    /** Kaydedilmiş geçmişi geri yükler; yeni kayıtların kimlikleri çakışmaz. */
    fun restoreHistory(entries: List<HistoryEntry>) {
        if (entries.isEmpty()) return
        _uiState.update { it.copy(history = entries.take(MAX_HISTORY)) }
        nextHistoryId = (entries.maxOfOrNull { it.id } ?: 0L) + 1
    }

    fun onPaste(text: String) {
        val normalized = text
            .replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')
            .replace(',', '.')
            .filter { it.isDigit() || it in "+-*/^%()." || it == 'π' || it == '√' || it.isLetter() }
        if (normalized.isBlank()) return
        onInput(normalized)
    }

    private fun updateExpression(expression: String, keepCompletedLine: Boolean = false) {
        val limited = expression.take(MAX_EXPRESSION_LENGTH)
        val preview = if (limited.isBlank()) {
            null
        } else {
            when (val result = ExpressionEngine.evaluate(limited, _uiState.value.angleMode)) {
                is EvaluationResult.Success -> ExpressionEngine.format(result.value)
                is EvaluationResult.Error -> null
            }
        }
        _uiState.update {
            it.copy(
                expression = limited,
                preview = preview,
                completedLine = if (keepCompletedLine) it.completedLine else null,
                isError = false,
                errorMessage = "",
            )
        }
    }

    companion object {
        private const val MAX_EXPRESSION_LENGTH = 200
        private const val MAX_HISTORY = 50
        private val TRAILING_NUMBER = Regex("""(\d+\.?\d*|\.\d+)$""")
        private val FUNCTION_TOKENS = listOf("sin", "cos", "tan", "sqrt", "ln", "log", "√")
    }
}
