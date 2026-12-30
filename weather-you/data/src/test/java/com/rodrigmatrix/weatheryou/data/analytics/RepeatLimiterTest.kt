package com.rodrigmatrix.weatheryou.data.analytics

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepeatLimiterTest {

    private var time = 1_000L
    private val limiter = RepeatLimiter(intervalMillis = 100) { time }

    @Test
    fun `a burst counts once for each reason`() {
        assertTrue(limiter.allows("offline"))
        assertFalse(limiter.allows("offline"))
        assertTrue(limiter.allows("timeout"))
    }

    @Test
    fun `failures that keep repeating are still counted once per interval`() {
        assertTrue(limiter.allows("offline"))
        time += 60
        assertFalse(limiter.allows("offline"))
        time += 60
        assertTrue(limiter.allows("offline"))
    }

    @Test
    fun `moving the clock back does not silence a reason`() {
        assertTrue(limiter.allows("offline"))
        time -= 500
        assertTrue(limiter.allows("offline"))
    }
}
