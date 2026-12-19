package com.darkstone.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorViewModelTest {

    private fun CalculatorViewModel.type(vararg tokens: String) {
        tokens.forEach { onInput(it) }
    }

    @Test
    fun `yazarken canli onizleme guncellenir`() {
        val vm = CalculatorViewModel()
        vm.type("1", "2", "+", "3")
        assertEquals("15", vm.uiState.value.preview)
        assertEquals("12+3", vm.uiState.value.expression)
    }

    @Test
    fun `esittir sonucu ve gecmisi kaydeder`() {
        val vm = CalculatorViewModel()
        vm.type("7", "+", "8")
        vm.onEquals()
        val state = vm.uiState.value
        assertEquals("15", state.expression)
        assertEquals("7+8 =", state.completedLine)
        assertEquals(1, state.history.size)
        assertEquals("7+8", state.history.first().expression)
        assertEquals("15", state.history.first().result)
    }

    @Test
    fun `esittirden sonra operatore devam edilir rakamla yeni islem baslar`() {
        val vm = CalculatorViewModel()
        vm.type("5", "+", "5")
        vm.onEquals()
        vm.type("*", "2")
        vm.onEquals()
        assertEquals("20", vm.uiState.value.expression)

        vm.type("7")
        assertEquals("7", vm.uiState.value.expression)
    }

    @Test
    fun `geri silme fonksiyon tokenini butun olarak kaldirir`() {
        val vm = CalculatorViewModel()
        vm.type("2", "sin(")
        vm.onBackspace()
        assertEquals("2", vm.uiState.value.expression)

        vm.onBackspace()
        assertEquals("", vm.uiState.value.expression)
    }

    @Test
    fun `esittirden sonra geri silme ifadeyi geri getirir`() {
        val vm = CalculatorViewModel()
        vm.type("6", "*", "7")
        vm.onEquals()
        assertEquals("42", vm.uiState.value.expression)
        vm.onBackspace()
        assertEquals("6*7", vm.uiState.value.expression)
    }

    @Test
    fun `hata durumunda temizleme duzeltir`() {
        val vm = CalculatorViewModel()
        vm.type("5", "/", "0")
        vm.onEquals()
        assertTrue(vm.uiState.value.isError)
        assertEquals("Sıfıra bölme yapılamaz", vm.uiState.value.errorMessage)

        vm.onClear()
        assertFalse(vm.uiState.value.isError)
        assertEquals("", vm.uiState.value.expression)
        assertNull(vm.uiState.value.preview)
    }

    @Test
    fun `isaret degistirme son sayiyi cevirir`() {
        val vm = CalculatorViewModel()
        vm.type("1", "2", "+", "5")
        vm.onToggleSign()
        assertEquals("12+-5", vm.uiState.value.expression)
        vm.onToggleSign()
        assertEquals("12+5", vm.uiState.value.expression)
    }

    @Test
    fun `gecmisten geri yukleme ve gecmisi temizleme`() {
        val vm = CalculatorViewModel()
        vm.type("3", "*", "3")
        vm.onEquals()
        val entry = vm.uiState.value.history.first()

        vm.onClear()
        vm.onRestoreHistory(entry)
        assertEquals("3*3", vm.uiState.value.expression)

        vm.onClearHistory()
        assertTrue(vm.uiState.value.history.isEmpty())
    }

    @Test
    fun `yapistirma temizlenir ve eklenir`() {
        val vm = CalculatorViewModel()
        vm.onPaste("12×3 ÷ 4,5")
        assertEquals("12*3/4.5", vm.uiState.value.expression)
        assertEquals("8", vm.uiState.value.preview)
    }

    @Test
    fun `aci modu degisince onizleme yenilenir`() {
        val vm = CalculatorViewModel()
        vm.type("sin(", "9", "0", ")")
        assertEquals("1", vm.uiState.value.preview)
        vm.onAngleModeChange(AngleMode.RADIAN)
        assertEquals(AngleMode.RADIAN, vm.uiState.value.angleMode)
        assertEquals("0.893996663601", vm.uiState.value.preview)
    }

    @Test
    fun `varsayilanlar yalnizca bir kez uygulanir`() {
        val vm = CalculatorViewModel()
        vm.applyDefaults(AngleMode.RADIAN, scientificExpanded = true)
        assertEquals(AngleMode.RADIAN, vm.uiState.value.angleMode)
        assertTrue(vm.uiState.value.scientificExpanded)

        vm.onAngleModeChange(AngleMode.DEGREE)
        vm.applyDefaults(AngleMode.RADIAN, scientificExpanded = true)
        assertEquals(AngleMode.DEGREE, vm.uiState.value.angleMode)
    }

    @Test
    fun `geri yuklenen gecmiste yeni kayit kimlikleri cakismaz`() {
        val vm = CalculatorViewModel()
        vm.restoreHistory(
            listOf(
                HistoryEntry(id = 7, expression = "1+1", result = "2"),
                HistoryEntry(id = 3, expression = "2+2", result = "4"),
            ),
        )
        assertEquals(2, vm.uiState.value.history.size)

        vm.type("5", "5")
        vm.onEquals()
        val ids = vm.uiState.value.history.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertEquals(8L, vm.uiState.value.history.first().id)
    }

    @Test
    fun `temizleme geri alinabilir`() {
        val vm = CalculatorViewModel()
        vm.type("1", "2", "+", "3")
        vm.onClear()
        assertEquals("", vm.uiState.value.expression)

        vm.undoClear()
        assertEquals("12+3", vm.uiState.value.expression)
        assertEquals("15", vm.uiState.value.preview)
    }

    @Test
    fun `yeni giris yapildiysa geri alma uygulanmaz`() {
        val vm = CalculatorViewModel()
        vm.type("1", "2")
        vm.onClear()
        vm.type("5")
        vm.undoClear()
        assertEquals("5", vm.uiState.value.expression)
    }

    @Test
    fun `gecmisten tek kayit silinebilir`() {
        val vm = CalculatorViewModel()
        vm.type("2", "+", "2")
        vm.onEquals()
        vm.type("3", "+", "3")
        vm.onEquals()
        val oldest = vm.uiState.value.history.last()

        vm.onDeleteHistory(oldest)
        assertEquals(1, vm.uiState.value.history.size)
        assertTrue(vm.uiState.value.history.none { it.id == oldest.id })
    }

    @Test
    fun `ifade uzunlugu sinirlidir`() {
        val vm = CalculatorViewModel()
        repeat(300) { vm.onInput("1") }
        assertEquals(200, vm.uiState.value.expression.length)
    }
}
