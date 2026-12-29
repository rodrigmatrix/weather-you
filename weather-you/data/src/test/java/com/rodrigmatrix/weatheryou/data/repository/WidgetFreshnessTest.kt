package com.rodrigmatrix.weatheryou.data.repository

import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import io.mockk.every
import io.mockk.mockk
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetFreshnessTest {

    private val now = DateTime(2026, 12, 27, 22, 30, DateTimeZone.forID("America/Sao_Paulo"))

    private fun weatherFrom(time: DateTime) = mockk<WeatherLocation> { every { currentTime } returns time }

    @Test
    fun `a tap soon after an update uses the saved weather`() {
        assertTrue(weatherFrom(now.minusMinutes(14)).isFreshForWidget(now))
    }

    @Test
    fun `the half hourly update asks for new weather`() {
        assertFalse(weatherFrom(now.minusMinutes(15)).isFreshForWidget(now))
        assertFalse(weatherFrom(now.minusMinutes(30)).isFreshForWidget(now))
    }

    @Test
    fun `the time zone of the city does not matter`() {
        val inTokyo = now.minusMinutes(5).withZone(DateTimeZone.forID("Asia/Tokyo"))
        assertTrue(weatherFrom(inTokyo).isFreshForWidget(now))
    }

    @Test
    fun `weather from the future is not trusted`() {
        assertFalse(weatherFrom(now.plusHours(3)).isFreshForWidget(now))
    }
}
