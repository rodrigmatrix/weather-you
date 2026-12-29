package com.rodrigmatrix.weatheryou.widgets.weather.utils

import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetForecastTest {

    private val zone = DateTimeZone.forID("America/New_York")
    private val evening = DateTime(2026, 12, 27, 19, 10, zone)

    private fun weather(
        hours: List<WeatherHour> = emptyList(),
        highs: List<Double> = emptyList(),
        condition: WeatherCondition = WeatherCondition.Clear,
    ): WeatherLocation = PreviewWeatherLocation.copy(
        timeZone = zone.id,
        currentCondition = condition,
        hours = hours,
        days = highs.mapIndexed { index, high -> day(DateTime(2026, 12, 27, 0, 0, zone).plusDays(index), high) },
    )

    private fun hoursFrom(vararg chances: Double, type: PrecipitationType = PrecipitationType.Rain) =
        chances.mapIndexed { index, chance -> hour(evening.withMinuteOfHour(0).plusHours(index), chance, type = type) }

    @Test
    fun `rain later says when it starts`() {
        val headline = weather(hoursFrom(5.0, 10.0, 60.0, 80.0)).headline(evening)
        assertEquals(Headline.WetFrom(evening.withMinuteOfHour(0).plusHours(2), snow = false), headline)
        assertTrue(headline.isWetSoon(evening))
    }

    @Test
    fun `now tile matches the measured weather`() {
        val weather = weather(hoursFrom(0.0, 0.0), condition = WeatherCondition.Cloudy).copy(currentWeather = 30.0)
        val (now, next) = weather.nextHours(evening)
        assertEquals(30.0, now.temperature, 0.0)
        assertEquals(WeatherCondition.Cloudy, now.weatherCondition)
        assertEquals(weather.hours[1], next)
    }

    @Test
    fun `rain far away does not hide tomorrow's message`() {
        val headline = weather(hoursFrom(0.0, 0.0, 0.0, 0.0, 0.0, 90.0)).headline(evening)
        assertFalse(headline.isWetSoon(evening))
    }

    @Test
    fun `snow now says when it stops`() {
        val headline = weather(hoursFrom(90.0, 70.0, 10.0, type = PrecipitationType.Snow)).headline(evening)
        assertEquals(Headline.WetUntil(evening.withMinuteOfHour(0).plusHours(2), snow = true), headline)
    }

    @Test
    fun `dry weather says when the sky changes`() {
        val start = evening.withMinuteOfHour(0)
        val hours = listOf(hour(start), hour(start.plusHours(1)), hour(start.plusHours(2), condition = WeatherCondition.Cloudy))
        assertEquals(Headline.Condition(start.plusHours(2)), weather(hours).headline(evening))
        assertEquals(Headline.Condition(null), weather(hours.take(2)).headline(evening))
    }

    @Test
    fun `a new picture with the same name is not a change`() {
        val start = evening.withMinuteOfHour(0)
        val hours = listOf(
            hour(start, condition = WeatherCondition.Rain),
            hour(start.plusHours(1), condition = WeatherCondition.Drizzle),
            hour(start.plusHours(2), condition = WeatherCondition.Cloudy),
        )
        val weather = weather(hours, condition = WeatherCondition.Rain)
        assertEquals(Headline.Condition(start.plusHours(2)), weather.headline(evening))
    }

    @Test
    fun `three degrees is a clear change and two is not`() {
        assertEquals(Trend.Warmer, weather(highs = listOf(15.0, 18.0)).eveningTrend(evening)?.trend)
        assertEquals(Trend.Cooler, weather(highs = listOf(15.0, 12.0)).eveningTrend(evening)?.trend)
        assertNull(weather(highs = listOf(15.0, 17.0)).eveningTrend(evening))
        assertEquals(Trend.Similar, weather(highs = listOf(15.0, 17.0)).tomorrowTrend(evening)?.trend)
    }

    @Test
    fun `the message only shows from seven in the evening`() {
        val weather = weather(highs = listOf(15.0, 25.0))
        assertNull(weather.eveningTrend(evening.withTime(18, 59, 0, 0)))
        assertEquals(25.0, weather.eveningTrend(evening.withTime(19, 0, 0, 0))!!.tomorrow, 0.0)
    }

    @Test
    fun `stored data from yesterday compares the right days`() {
        val trend = weather(highs = listOf(15.0, 25.0, 20.0)).tomorrowTrend(evening.plusDays(1))
        assertEquals(TomorrowTrend(Trend.Cooler, today = 25.0, tomorrow = 20.0), trend)
        assertNull(weather(highs = listOf(15.0)).tomorrowTrend(evening))
    }

    private fun hour(
        dateTime: DateTime,
        chance: Double = 0.0,
        condition: WeatherCondition = WeatherCondition.Clear,
        type: PrecipitationType = PrecipitationType.Rain,
    ) = WeatherHour(
        temperature = 0.0,
        dateTime = dateTime,
        weatherCondition = condition,
        precipitationProbability = chance,
        feelsLike = 0.0,
        cloudCover = 0.0,
        precipitationType = type,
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

    private fun sunnyDays() = weather(highs = listOf(10.0, 12.0)).let { weather ->
        weather.copy(
            days = weather.days.mapIndexed { index, day ->
                day.copy(
                    sunrise = day.dateTime.withTime(7, index, 0, 0),
                    sunset = day.dateTime.withTime(17, index, 0, 0),
                )
            },
        )
    }

    @Test
    fun `before sunrise shows today's sunrise`() {
        val event = sunnyDays().nextSunEvent(evening.withTime(5, 0, 0, 0))
        assertEquals(SunEvent(true, evening.withTime(7, 0, 0, 0), evening.withTime(17, 0, 0, 0), null), event)
    }

    @Test
    fun `during the day shows sunset and how far the sun is`() {
        val event = sunnyDays().nextSunEvent(evening.withTime(12, 0, 0, 0))
        assertFalse(event.isSunrise)
        assertEquals(evening.withTime(17, 0, 0, 0), event.time)
        assertEquals(0.5f, event.progress!!, 0.001f)
    }

    @Test
    fun `after sunset shows tomorrow's sunrise`() {
        val event = sunnyDays().nextSunEvent(evening)
        assertTrue(event.isSunrise)
        assertEquals(evening.plusDays(1).withTime(7, 1, 0, 0), event.time)
        assertNull(event.progress)
    }

    private fun day(dateTime: DateTime, high: Double) = WeatherDay(
        dateTime = dateTime,
        weatherCondition = WeatherCondition.Clear,
        temperature = 0.0,
        maxTemperature = high,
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
