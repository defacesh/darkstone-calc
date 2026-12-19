package com.darkstone.calculator

import androidx.compose.material3.darkColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ThemeTest {

    @Test
    fun `vurgu rengi primary rolune uygulanir`() {
        val scheme = darkColorScheme().withAccent(AccentColor.Orange.color)
        assertEquals(AccentColor.Orange.color, scheme.primary)
    }

    @Test
    fun `vurgu rengi konteyner rollerini degistirir`() {
        val base = darkColorScheme()
        val orange = base.withAccent(AccentColor.Orange.color)
        val green = base.withAccent(AccentColor.Green.color)

        assertNotEquals(orange.primaryContainer, green.primaryContainer)
        assertNotEquals(base.primaryContainer, orange.primaryContainer)
        assertNotEquals(orange.onPrimary, orange.primary)
    }
}
