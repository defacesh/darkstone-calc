package com.darkstone.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolsTest {

    private fun category(name: String) = ToolMath.categories.first { it.name == name }

    private fun unit(categoryName: String, symbol: String) =
        category(categoryName).units.first { it.symbol == symbol }

    @Test
    fun `uzunluk donusumu`() {
        val meter = unit("Uzunluk", "m")
        val kilometer = unit("Uzunluk", "km")
        assertEquals(1500.0, ToolMath.convert(1.5, kilometer, meter), 1e-9)
        assertEquals(2.54, ToolMath.convert(1.0, unit("Uzunluk", "in"), unit("Uzunluk", "cm")), 1e-9)
    }

    @Test
    fun `sicaklik donusumu`() {
        val celsius = unit("Sıcaklık", "°C")
        val fahrenheit = unit("Sıcaklık", "°F")
        val kelvin = unit("Sıcaklık", "K")
        assertEquals(212.0, ToolMath.convert(100.0, celsius, fahrenheit), 1e-9)
        assertEquals(32.0, ToolMath.convert(0.0, celsius, fahrenheit), 1e-9)
        assertEquals(273.15, ToolMath.convert(0.0, celsius, kelvin), 1e-9)
        assertEquals(0.0, ToolMath.convert(273.15, kelvin, celsius), 1e-9)
    }

    @Test
    fun `alan hacim hiz zaman ve enerji donusumleri`() {
        assertEquals(
            10_000.0,
            ToolMath.convert(1.0, unit("Alan", "ha"), unit("Alan", "m²")),
            1e-6,
        )
        assertEquals(
            0.001,
            ToolMath.convert(1.0, unit("Hacim", "L"), unit("Hacim", "m³")),
            1e-9,
        )
        assertEquals(
            10.0,
            ToolMath.convert(36.0, unit("Hız", "km/h"), unit("Hız", "m/s")),
            1e-9,
        )
        assertEquals(
            3600.0,
            ToolMath.convert(1.0, unit("Zaman", "sa"), unit("Zaman", "sn")),
            1e-9,
        )
        assertEquals(
            4184.0,
            ToolMath.convert(1.0, unit("Enerji", "kcal"), unit("Enerji", "J")),
            1e-9,
        )
    }

    @Test
    fun `kdv hesaplari`() {
        val fromNet = ToolMath.vat(100.0, 20.0, amountIsGross = false)
        assertEquals(100.0, fromNet.net, 1e-9)
        assertEquals(20.0, fromNet.vat, 1e-9)
        assertEquals(120.0, fromNet.gross, 1e-9)

        val fromGross = ToolMath.vat(120.0, 20.0, amountIsGross = true)
        assertEquals(100.0, fromGross.net, 1e-9)
        assertEquals(20.0, fromGross.vat, 1e-9)
        assertEquals(120.0, fromGross.gross, 1e-9)
    }

    @Test
    fun `indirim ve bahsis`() {
        val breakdown = ToolMath.discount(price = 200.0, discountPercent = 10.0, tipPercent = 15.0)
        assertEquals(180.0, breakdown.discounted, 1e-9)
        assertEquals(27.0, breakdown.tip, 1e-9)
        assertEquals(207.0, breakdown.total, 1e-9)
    }

    @Test
    fun `sayi listesi ayristirma ve ortalama`() {
        val values = ToolMath.parseNumbers("12,5 8;3")
        assertEquals(listOf(12.5, 8.0, 3.0), values)
        assertEquals(23.5, values.sum(), 1e-9)
        assertEquals(23.5 / 3, ToolMath.average(values)!!, 1e-9)
        assertNull(ToolMath.average(emptyList()))
    }

    @Test
    fun `turkce ondalik ayirici kabul edilir`() {
        assertEquals(12.5, ToolMath.parseNumber("12,5")!!, 1e-9)
        assertNull(ToolMath.parseNumber(""))
        assertNull(ToolMath.parseNumber("abc"))
    }

    @Test
    fun `yuzde hesaplari`() {
        assertEquals(25.0, ToolMath.percentOf(200.0, 12.5), 1e-9)
    }

    @Test
    fun `birim fiyat hesaplanir`() {
        assertEquals(0.06, ToolMath.unitPrice(30.0, 500.0)!!, 1e-9)
        assertNull(ToolMath.unitPrice(30.0, 0.0))
        assertNull(ToolMath.unitPrice(30.0, -2.0))
    }

    @Test
    fun `sayi tabani donusumu`() {
        val value = ToolMath.parseBase("FF", 16)!!
        assertEquals(255L, value)
        assertEquals("11111111", ToolMath.formatBase(value, 2))
        assertEquals("377", ToolMath.formatBase(value, 8))
        assertEquals("255", ToolMath.formatBase(value, 10))
        assertEquals("FF", ToolMath.formatBase(value, 16))
        assertNull(ToolMath.parseBase("2", 2))
        assertNull(ToolMath.parseBase("G", 16))
    }

    @Test
    fun `tarih farki ve yas hesabi`() {
        val start = SimpleDate(2000, 6, 15)
        val end = SimpleDate(2026, 12, 19)
        val age = ToolMath.ageBetween(start, end)
        assertEquals(26, age.years)
        assertEquals(6, age.months)
        assertEquals(4, age.days)

        assertEquals(366L, ToolMath.daysBetween(SimpleDate(2024, 1, 1), SimpleDate(2025, 1, 1)))
        assertEquals(365L, ToolMath.daysBetween(SimpleDate(2024, 1, 1), SimpleDate(2024, 12, 31)))
        assertEquals(-1L, ToolMath.daysBetween(SimpleDate(2024, 1, 2), SimpleDate(2024, 1, 1)))
    }

    @Test
    fun `gecersiz tarihler reddedilir`() {
        assertNull(SimpleDate.parse("2023-02-29"))
        assertNull(SimpleDate.parse("abc"))
        assertEquals(SimpleDate(2024, 2, 29), SimpleDate.parse("2024-02-29"))
    }

    @Test
    fun `kredi taksit hesabi`() {
        val breakdown = ToolMath.loan(12000.0, 2.0, 12)!!
        assertEquals(1134.72, breakdown.installment, 0.05)
        assertEquals(breakdown.installment * 12, breakdown.total, 1e-6)
        assertEquals(breakdown.total - 12000.0, breakdown.interest, 1e-6)

        assertEquals(1000.0, ToolMath.loan(12000.0, 0.0, 12)!!.installment, 1e-9)
        assertNull(ToolMath.loan(0.0, 2.0, 12))
        assertNull(ToolMath.loan(1000.0, -1.0, 12))
        assertNull(ToolMath.loan(1000.0, 2.0, 0))
    }

    @Test
    fun `haftanin gunu pazartesi sifirdan baslar`() {
        assertEquals(3, weekdayIndex(SimpleDate(1970, 1, 1))) // Perşembe
        assertEquals(0, weekdayIndex(SimpleDate(2024, 1, 1))) // Pazartesi
        assertEquals(5, weekdayIndex(SimpleDate(2026, 12, 19))) // Cumartesi
    }

    @Test
    fun `ay gun sayilari ve artik yil`() {
        assertEquals(29, daysInMonth(2024, 2))
        assertEquals(28, daysInMonth(2023, 2))
        assertEquals(31, daysInMonth(2026, 12))
        assertEquals(30, daysInMonth(2026, 4))
        assertTrue(isLeapYear(2000))
        assertTrue(!isLeapYear(1900))
    }

    @Test
    fun `kural i uc`() {
        assertEquals(15.0, ToolMath.ruleOfThree(3.0, 5.0, 9.0)!!, 1e-9)
        assertNull(ToolMath.ruleOfThree(0.0, 5.0, 9.0))
    }

    @Test
    fun `format gecersiz degerlerde tire dondurur`() {
        assertEquals("—", ToolMath.format(Double.NaN))
        assertEquals("1.5", ToolMath.format(1.5))
    }
}
