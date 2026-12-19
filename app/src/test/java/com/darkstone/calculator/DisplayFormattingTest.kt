package com.darkstone.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class DisplayFormattingTest {

    @Test
    fun `tam sayilar binlik ayrilir`() {
        assertEquals("999", groupThousands("999"))
        assertEquals("1.000", groupThousands("1000"))
        assertEquals("10.150", groupThousands("10150"))
        assertEquals("1.234.567", groupThousands("1234567"))
    }

    @Test
    fun `negatif sayilar da ayrilir`() {
        assertEquals("-12.345", groupThousands("-12345"))
    }

    @Test
    fun `ondalik ve bilimsel gosterim degismez`() {
        assertEquals("1234.56", groupThousands("1234.56"))
        assertEquals("1E+12", groupThousands("1E+12"))
        assertEquals("0.00062137119", groupThousands("0.00062137119"))
        assertEquals("", groupThousands(""))
        assertEquals("Hata", groupThousands("Hata"))
    }
}
