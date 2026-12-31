package com.example.rowex.ui.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class WeightConversionTest {

    @Test
    fun `display weight converts between kilograms and pounds`() {
        assertEquals(220.462, kgToDisplayWeight(100.0, "lbs"), 0.001)
        assertEquals(100.0, displayWeightToKg(220.462, "lbs"), 0.001)
        assertEquals(100.0, kgToDisplayWeight(100.0, "kg"), 0.0)
    }
}
