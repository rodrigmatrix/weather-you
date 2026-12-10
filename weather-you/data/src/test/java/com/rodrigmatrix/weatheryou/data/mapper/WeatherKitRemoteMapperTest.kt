package com.rodrigmatrix.weatheryou.data.mapper

import com.rodrigmatrix.weatheryou.data.model.weatherkit.CurrentWeather
import com.rodrigmatrix.weatheryou.data.model.weatherkit.Day
import com.rodrigmatrix.weatheryou.data.model.weatherkit.ForecastDaily
import com.rodrigmatrix.weatheryou.data.model.weatherkit.Metadata
import com.rodrigmatrix.weatheryou.data.model.weatherkit.WeatherKitLocationResponse
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.fail
import org.junit.Test
import java.util.Locale

class WeatherKitRemoteMapperTest {

    private val mapper = WeatherKitRemoteMapper(WeatherKitConditionMapper())

    @Test
    fun `maps daily sunset separately from sunrise`() {
        val response = validResponse(
            sunrise = "2026-12-09T08:15:00Z",
            sunset = "2026-12-09T21:45:00Z",
        )

        val mapped = mapper.map(response, -23.55, -46.63, "America/Sao_Paulo", "BR")

        val day = mapped.days.first()
        assertNotEquals(day.sunrise.millis, day.sunset.millis)
        assertEquals(5, day.sunrise.hourOfDay)
        assertEquals(18, day.sunset.hourOfDay)
    }

    @Test
    fun `rounds temperatures correctly on comma-decimal locales like pt-BR`() {
        val previous = Locale.getDefault()
        Locale.setDefault(Locale("pt", "BR"))
        try {
            val response = validResponse(temperature = 21.341)
            val mapped = mapper.map(response, -23.55, -46.63, "America/Sao_Paulo", "BR")
            assertEquals(21.35, mapped.currentWeather, 0.0001)
        } finally {
            Locale.setDefault(previous)
        }
    }

    @Test
    fun `throws when required currentWeather, days, or valid expireTime is missing`() {
        val missingCurrent = validResponse().copy(currentWeather = null)
        val emptyDays = validResponse().copy(forecastDaily = ForecastDaily(days = emptyList()))
        val invalidExpire = validResponse(expireTime = "not-a-date")

        for (bad in listOf(missingCurrent, emptyDays, invalidExpire)) {
            try {
                mapper.map(bad, 0.0, 0.0, "UTC", "US")
                fail("Expected IllegalStateException for invalid WeatherKit payload")
            } catch (_: IllegalStateException) {
                // Expected
            }
        }
    }

    @Test
    fun `falls back gracefully on unknown enums and invalid timezone`() {
        val response = validResponse(
            conditionCode = "UnknownNewAppleCondition",
            pressureTrend = "unknown_trend",
            moonPhase = "unknown_moon",
        )

        val mapped = mapper.map(response, 0.0, 0.0, "Not/A_Real_Zone", "US")

        assertEquals(WeatherCondition.Clear, mapped.currentCondition)
        assertEquals(PressureTrend.Steady, mapped.pressureTrend)
        assertEquals(MoonPhase.New, mapped.days.first().moonPhase)
    }

    private fun validResponse(
        temperature: Double = 22.0,
        sunrise: String = "2026-12-09T09:00:00Z",
        sunset: String = "2026-12-09T21:00:00Z",
        expireTime: String = "2026-12-09T12:00:00Z",
        conditionCode: String = "Clear",
        pressureTrend: String = "rising",
        moonPhase: String = "Full",
    ) = WeatherKitLocationResponse(
        currentWeather = CurrentWeather(
            temperature = temperature,
            temperatureApparent = temperature,
            conditionCode = conditionCode,
            pressureTrend = pressureTrend,
            metadata = Metadata(expireTime = expireTime),
        ),
        forecastDaily = ForecastDaily(
            days = listOf(
                Day(
                    forecastStart = "2026-12-09T00:00:00Z",
                    conditionCode = conditionCode,
                    temperatureMax = 25.0,
                    temperatureMin = 15.0,
                    sunrise = sunrise,
                    sunset = sunset,
                    moonPhase = moonPhase,
                )
            )
        ),
    )
}
