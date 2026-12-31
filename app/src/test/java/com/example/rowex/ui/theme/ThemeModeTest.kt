package com.example.rowex.ui.theme

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeTest {

    @Test
    fun `theme mode honors light dark and system preferences`() {
        assertFalse(shouldUseDarkTheme("Light", systemIsDark = true))
        assertTrue(shouldUseDarkTheme("Dark", systemIsDark = false))
        assertTrue(shouldUseDarkTheme("System", systemIsDark = true))
        assertFalse(shouldUseDarkTheme("System", systemIsDark = false))
    }
}
