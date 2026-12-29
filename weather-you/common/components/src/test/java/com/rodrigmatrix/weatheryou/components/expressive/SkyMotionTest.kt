package com.rodrigmatrix.weatheryou.components.expressive

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SkyMotionTest {

    @Test
    fun `clouds only jump while they are off screen`() {
        val frame = 1 / 60.0 / 18.0
        listOf(Triple(0.04f, 1.18f, 0.14f), Triple(0.22f, 0.44f, 0.36f), Triple(0.78f, 1.04f, 0.23f))
            .forEach { (start, width, speed) ->
                var last = cloudLeft(0.0, start, width, speed)
                // Fifteen minutes, many times the cloud's own loop.
                repeat(15 * 60 * 60) { i ->
                    val left = cloudLeft((i + 1) * frame, start, width, speed)
                    if (abs(left - last) > 0.01f) {
                        assertTrue("left the screen at $last", last > 0.99f)
                        assertTrue("came back at $left", left + width < 0.01f)
                    }
                    last = left
                }
            }
    }

    @Test
    fun `wind ribbons start and end off screen, also on a watch`() {
        listOf(384f, 1080f, 1920f).forEach { width ->
            assertTrue(ribbonShift(0.0, width) + RIBBON_AFTER < 0f)
            assertTrue(ribbonShift(0.999999, width) - RIBBON_BEFORE > width)
        }
    }

    @Test
    fun `wrap keeps drops moving left inside the screen`() {
        assertEquals(0.75f, wrap(-0.25, 1f), 0.0001f)
        assertEquals(0.5f, wrap(12.5, 1f), 0.0001f)
    }

    @Test
    fun `the pulse turns around without a jump`() {
        assertEquals(1f, pingPong(1.0), 0.0001f)
        assertEquals(0.9f, pingPong(1.1), 0.0001f)
        assertEquals(0f, pingPong(2.0), 0.0001f)
    }
}
