package com.rodrigmatrix.weatheryou.widgets.weather

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepeatedTapTest {

    private val picked = 1_000_000L
    private val until = picked + PREVIEW_MILLIS

    @Test
    fun `an impatient second tap keeps the hour`() {
        assertTrue(isRepeatedTap(until, picked + 1_500))
    }

    @Test
    fun `a later tap goes back to now`() {
        assertFalse(isRepeatedTap(until, picked + 2_000))
        assertFalse(isRepeatedTap(null, picked))
    }
}
