package com.darkstone.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpressionEngineTest {

    private fun eval(expression: String, angleMode: AngleMode = AngleMode.DEGREE): String =
        when (val result = ExpressionEngine.evaluate(expression, angleMode)) {
            is EvaluationResult.Success -> ExpressionEngine.format(result.value)
            is EvaluationResult.Error -> error("Beklenmeyen hata: ${result.message} ($expression)")
        }

    private fun errorOf(expression: String): String? =
        (ExpressionEngine.evaluate(expression) as? EvaluationResult.Error)?.message

    @Test
    fun `islem onceligi dogru uygulanir`() {
        assertEquals("14", eval("2 + 3 * 4"))
        assertEquals("14", eval("2 + 3 * 4 - 2 * 3 + 6"))
    }

    @Test
    fun `parantezler onceligi degistirir`() {
        assertEquals("20", eval("(2 + 3) * 4"))
        assertEquals("1", eval("(2 + 3) / (2 + 3)"))
        assertEquals("6", eval("2 * (1 + 2)"))
    }

    @Test
    fun `bigdecimal hassasiyeti kayan nokta hatasi uretmez`() {
        assertEquals("0.3", eval("0.1 + 0.2"))
        assertEquals("0.3333333333333333", eval("1 / 3"))
        assertEquals("0.6666666666666667", eval("2 / 3"))
    }

    @Test
    fun `sifira bolme hata verir`() {
        assertEquals("Sıfıra bölme yapılamaz", errorOf("1 / 0"))
        assertEquals("Sıfıra bölme yapılamaz", errorOf("1 / (2 - 2)"))
    }

    @Test
    fun `sifir bolu sifir belirsizdir`() {
        assertEquals("Sonuç belirsiz", errorOf("0 / 0"))
        assertEquals("Sonuç belirsiz", errorOf("(2 - 2) / 0"))
        assertEquals("Sonuç belirsiz", errorOf("0 / (5 - 5)"))
    }

    @Test
    fun `tasmalar guvenle yakalanir`() {
        assertTrue(errorOf("9 ^ 99999") != null)
        assertTrue(errorOf("99999999999999999999999999999999999999999999 ^ 9999") != null)
    }

    @Test
    fun `yuzde postfix olarak calisir`() {
        assertEquals("0.5", eval("50%"))
        assertEquals("25", eval("100 * 50% / 2"))
    }

    @Test
    fun `isaret degistirme ve unary eksi`() {
        assertEquals("-4", eval("-2^2"))
        assertEquals("0.25", eval("2^-2"))
        assertEquals("5", eval("--5"))
    }

    @Test
    fun `kapali carpim desteklenir`() {
        assertEquals("12", eval("3(4)"))
        assertEquals("6", eval("(1 + 2)(2)"))
        assertEquals("6.283185307179586", eval("2π"))
    }

    @Test
    fun `bilimsel fonksiyonlar`() {
        assertEquals("1", eval("sin(90)"))
        assertEquals("0", eval("cos(90)"))
        assertEquals("1", eval("tan(45)"))
        assertEquals("1", eval("sin(π / 2)", AngleMode.RADIAN))
        assertEquals("3", eval("√(9)"))
        assertEquals("2", eval("log(100)"))
        assertEquals("1", eval("ln(e)"))
    }

    @Test
    fun `gecersiz ifadeler hata dondurur`() {
        assertTrue(errorOf("2 +") != null)
        assertTrue(errorOf("(2 + 3") != null)
        assertTrue(errorOf("abc") != null)
        assertTrue(errorOf("2..3") != null)
        assertTrue(errorOf("") != null)
    }

    @Test
    fun `bilimsel gosterim girdisi desteklenir`() {
        assertEquals("1E-7", eval("1E-7"))
        assertEquals("2000", eval("2e3"))
        assertEquals("2E-7", eval("2E-7"))
    }

    @Test
    fun `format buyuk ve kucuk degerlerde bilimsel gosterim kullanir`() {
        assertEquals("100000000000", eval("10 ^ 11"))
        assertEquals("1E+12", eval("10 ^ 12"))
        assertEquals("0.001", eval("10 ^ -3"))
        assertEquals("1E-7", eval("10 ^ -7"))
    }
}
