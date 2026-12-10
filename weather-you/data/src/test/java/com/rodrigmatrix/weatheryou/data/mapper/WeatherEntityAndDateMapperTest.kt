package com.rodrigmatrix.weatheryou.data.mapper

import com.rodrigmatrix.weatheryou.data.local.model.WeatherDayEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherHourEntity
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class WeatherEntityAndDateMapperTest {

    @Test
    fun `DateMapper handles null, blank, and invalid timezones without throwing`() {
        assertNotNull((null as String?).getCurrentTime())
        assertNotNull("".getCurrentTime())
        assertNotNull("Invalid/Zone_ID".getCurrentTime())
        assertNotNull("2026-12-09 10:00:00".toDateTime(""))
        assertNotNull("2026-12-09 10:00:00".toDateTime("Invalid/Zone_ID"))
        assertNotNull("corrupted-date".toDateTime("America/Sao_Paulo"))
    }

    @Test
    fun `WeatherEntity mapper falls back safely on unknown enum strings in cached rows`() {
        val entity = WeatherEntity(
            name = "Legacy City",
            latitude = 1.0,
            longitude = 2.0,
            isCurrentLocation = false,
            currentWeather = 20.0,
            currentCondition = "LegacyRemovedCondition",
            maxTemperature = 25.0,
            lowestTemperature = 15.0,
            feelsLike = 20.0,
            currentTime = "2026-12-09 10:00:00",
            isDaylight = true,
            expirationDate = "2026-12-09 11:00:00",
            timeZone = "Invalid/Zone",
            precipitationProbability = 0.0,
            precipitationType = "UnknownPrecip",
            humidity = 50.0,
            dewPoint = 10.0,
            windSpeed = 5.0,
            windDirection = 90.0,
            uvIndex = 3.0,
            sunrise = "2026-12-09 06:00:00",
            sunset = "2026-12-09 18:00:00",
            visibility = 10.0,
            pressure = 1013.0,
            countryCode = "US",
            minWeekTemperature = 10.0,
            maxWeekTemperature = 30.0,
            cloudCover = 20.0,
            pressureTrend = "LegacyPressureTrend",
            windGust = 8.0,
            days = listOf(
                WeatherDayEntity(
                    dateTime = "2026-12-09 00:00:00",
                    maxTemperature = 25.0,
                    minTemperature = 15.0,
                    weatherCondition = "RemovedDayCondition",
                    hours = emptyList(),
                    precipitationProbability = 0.0,
                    precipitationType = "Clear",
                    windSpeed = 5.0,
                    humidity = 50.0,
                    sunrise = "2026-12-09 06:00:00",
                    sunset = "2026-12-09 18:00:00",
                    temperature = 20.0,
                    precipitationAmount = 0.0,
                    snowfallAmount = 0.0,
                    solarNoon = "2026-12-09 12:00:00",
                    solarMidnight = "2026-12-09 00:00:00",
                    moonPhase = "UnknownMoon",
                    sunriseAstronomical = "2026-12-09 05:00:00",
                    sunsetAstronomical = "2026-12-09 19:00:00",
                    sunriseNautical = "2026-12-09 05:20:00",
                    sunsetNautical = "2026-12-09 18:40:00",
                    sunriseCivil = "2026-12-09 05:40:00",
                    sunsetCivil = "2026-12-09 18:20:00",
                )
            ),
            hours = listOf(
                WeatherHourEntity(
                    temperature = 20.0,
                    weatherCondition = "RemovedHourCondition",
                    isDaylight = true,
                    dateTime = "2026-12-09 10:00:00",
                    precipitationProbability = 0.0,
                    precipitationType = "Clear",
                    feelsLike = 20.0,
                    cloudCover = 10.0,
                    humidity = 50.0,
                    visibility = 10.0,
                    precipitationAmount = 0.0,
                    windSpeed = 5.0,
                    windDirection = 90,
                    uvIndex = 3.0,
                    snowfallIntensity = 0.0,
                    pressure = 1013.0,
                    pressureTrend = "RemovedHourTrend",
                    windGust = 7.0,
                )
            ),
        )

        val mapped = entity.toWeatherLocation(id = 1, orderIndex = 0)

        assertEquals(WeatherCondition.Clear, mapped.currentCondition)
        assertEquals(PressureTrend.Steady, mapped.pressureTrend)
        assertEquals(WeatherCondition.Clear, mapped.days.first().weatherCondition)
        assertEquals(WeatherCondition.Clear, mapped.hours.first().weatherCondition)
        assertEquals(PressureTrend.Steady, mapped.hours.first().pressureTrend)
    }
}
