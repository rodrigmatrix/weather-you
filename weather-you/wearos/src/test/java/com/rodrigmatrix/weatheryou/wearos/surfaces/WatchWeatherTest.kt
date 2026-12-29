package com.rodrigmatrix.weatheryou.wearos.surfaces

import com.rodrigmatrix.weatheryou.components.preview.PreviewFutureDaysForecast
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchWeatherTest {

    private val midnight = DateTime(2026, 12, 28, 0, 0, DateTimeZone.UTC)
    private val hours = (0..23).map { hour(midnight.plusHours(it), temperature = it.toDouble()) }

    private fun weather(now: DateTime, measuredAt: DateTime, days: List<WeatherDay> = emptyList()) = WatchWeather(
        location = PreviewWeatherLocation.copy(
            currentWeather = 99.0,
            currentTime = measuredAt,
            hours = hours,
            days = days,
            sunrise = midnight.plusHours(7),
            sunset = midnight.plusHours(17),
        ),
        settings = AppSettings.DEFAULT,
        now = now,
    )

    @Test
    fun `recent measurement is shown as it is`() {
        val now = midnight.plusHours(9).plusMinutes(30)
        assertEquals(99.0, weather(now, measuredAt = now.minusMinutes(20)).current.temperature, 0.0)
    }

    @Test
    fun `old measurement gives way to the forecast for this hour`() {
        val now = midnight.plusHours(9).plusMinutes(30)
        assertEquals(9.0, weather(now, measuredAt = now.minusHours(3)).current.temperature, 0.0)
    }

    @Test
    fun `hours start with this one and later moments with the next`() {
        val weather = weather(midnight.plusHours(9).plusMinutes(30), measuredAt = midnight)
        assertEquals(midnight.plusHours(9), weather.hours.first().dateTime)
        assertEquals(midnight.plusHours(10), weather.laterMoments.first().time)
    }

    @Test
    fun `chance of precipitation is for the whole day at every hour`() {
        val now = midnight.plusHours(9).plusMinutes(30)
        val days = listOf(50.0, 20.0).mapIndexed { index, chance ->
            PreviewFutureDaysForecast.first().copy(dateTime = midnight.plusDays(index), precipitationProbability = chance)
        }
        val measured = weather(now, measuredAt = now, days = days)
        assertEquals(50.0, measured.current.precipitationProbability, 0.0)
        assertTrue(measured.laterMoments.all { it.precipitationProbability == 50.0 })
        assertEquals(50.0, weather(now, measuredAt = midnight, days = days).current.precipitationProbability, 0.0)
    }

    @Test
    fun `next sun event moves from sunrise to sunset`() {
        val weather = weather(midnight, measuredAt = midnight)
        assertTrue(weather.sunEventAfter(midnight.plusHours(1))!!.isSunrise)
        assertEquals(midnight.plusHours(17), weather.sunEventAfter(midnight.plusHours(8))!!.time)
        assertNull(weather.sunEventAfter(midnight.plusHours(18)))
    }

    private fun hour(time: DateTime, temperature: Double) = WeatherHour(
        temperature = temperature,
        dateTime = time,
        weatherCondition = WeatherCondition.Clear,
        precipitationProbability = 0.0,
        feelsLike = temperature,
        cloudCover = 0.0,
        precipitationType = PrecipitationType.Clear,
        humidity = 0.0,
        visibility = 0.0,
        precipitationAmount = 0.0,
        windSpeed = 0.0,
        windDirection = 0,
        windGust = 0.0,
        uvIndex = 0.0,
        snowfallIntensity = 0.0,
        pressure = 0.0,
        pressureTrend = PressureTrend.Steady,
    )
}
