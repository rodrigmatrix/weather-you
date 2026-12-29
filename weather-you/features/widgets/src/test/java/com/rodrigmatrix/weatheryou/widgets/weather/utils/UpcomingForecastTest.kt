package com.rodrigmatrix.weatheryou.widgets.weather.utils

import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class UpcomingForecastTest {

    private val zone = DateTimeZone.forID("America/New_York")
    private val hours = (19..23).map { hour(DateTime(2026, 12, 27, it, 0, zone)) }
    private val days = (27..31).map { day(DateTime(2026, 12, it, 0, 0, zone)) }

    @Test
    fun `first hour is the current hour, not the next one`() {
        val now = DateTime(2026, 12, 27, 21, 10, zone)

        assertEquals("09 PM", hours.upcomingHours(now).first().dateTime.toString("hh aa", java.util.Locale.US))
    }

    @Test
    fun `days start tomorrow in the city's own zone`() {
        // Already Monday in Tokyo, still Sunday the 27th in New York.
        val now = DateTime(2026, 12, 27, 22, 0, zone).withZone(DateTimeZone.forID("Asia/Tokyo"))

        assertEquals(28, days.upcomingDays(now).first().dateTime.dayOfMonth)
    }

    @Test
    fun `cached data from yesterday does not list today as upcoming`() {
        val now = DateTime(2026, 12, 28, 8, 0, zone)

        assertEquals(29, days.upcomingDays(now).first().dateTime.dayOfMonth)
    }

    @Test
    fun `expired data is still shown rather than left blank`() {
        val now = DateTime(2027, 1, 10, 8, 0, zone)

        assertEquals(hours, hours.upcomingHours(now))
        assertEquals(days.drop(1), days.upcomingDays(now))
    }

    private fun hour(dateTime: DateTime) = WeatherHour(
        temperature = 0.0,
        dateTime = dateTime,
        weatherCondition = WeatherCondition.Clear,
        precipitationProbability = 0.0,
        feelsLike = 0.0,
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

    private fun day(dateTime: DateTime) = WeatherDay(
        dateTime = dateTime,
        weatherCondition = WeatherCondition.Clear,
        temperature = 0.0,
        maxTemperature = 0.0,
        minTemperature = 0.0,
        hours = emptyList(),
        precipitationProbability = 0.0,
        precipitationAmount = 0.0,
        snowfallAmount = 0.0,
        solarMidnight = dateTime,
        solarNoon = dateTime,
        moonPhase = MoonPhase.entries.first(),
        sunriseAstronomical = dateTime,
        sunsetAstronomical = dateTime,
        sunriseNautical = dateTime,
        sunsetNautical = dateTime,
        sunriseCivil = dateTime,
        sunsetCivil = dateTime,
        precipitationType = PrecipitationType.Clear,
        windSpeed = 0.0,
        humidity = 0.0,
        sunrise = dateTime,
        sunset = dateTime,
    )
}
