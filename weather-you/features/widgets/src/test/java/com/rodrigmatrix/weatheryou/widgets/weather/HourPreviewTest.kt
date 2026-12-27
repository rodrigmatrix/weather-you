package com.rodrigmatrix.weatheryou.widgets.weather

import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.preferencesOf
import com.rodrigmatrix.weatheryou.components.preview.PreviewHourlyForecast
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class HourPreviewTest {

    private val now = System.currentTimeMillis()
    private val start = DateTime(now, DateTimeZone.UTC).withMinuteOfHour(0).withSecondOfMinute(0).withMillisOfSecond(0)
    private val weather = PreviewWeatherLocation.copy(
        timeZone = "UTC",
        currentWeather = 20.0,
        hours = List(6) { index ->
            PreviewHourlyForecast.first().copy(
                dateTime = start.plusHours(index),
                temperature = index.toDouble(),
                weatherCondition = WeatherCondition.Thunderstorm,
                isDaylight = false,
            )
        },
    )

    private fun picked(index: Int, until: Long) = preferencesOf(
        longPreferencesKey("preview_hour") to start.plusHours(index).millis,
        longPreferencesKey("preview_until") to until,
    )

    @Test
    fun `a picked hour replaces the weather shown`() {
        val hour = weather.previewHour(picked(2, now + 1_000), now)
        val shown = weather.at(hour)
        assertEquals(2.0, shown.currentWeather, 0.0)
        assertEquals(WeatherCondition.Thunderstorm, shown.currentCondition)
        assertEquals(false, shown.isDaylight)
    }

    @Test
    fun `it goes back to now after a minute`() {
        assertNull(weather.previewHour(picked(2, now), now))
        assertNull(weather.previewHour(picked(2, now + PREVIEW_MILLIS * 2), now))
        assertNull(weather.previewHour(preferencesOf(), now))
        assertSame(weather, weather.at(null))
    }

    @Test
    fun `now and hours that are gone are not previews`() {
        assertNull(weather.previewHour(picked(0, now + 1_000), now))
        assertNull(weather.previewHour(picked(-3, now + 1_000), now))
        assertNull(weather.previewHour(picked(48, now + 1_000), now))
    }
}
