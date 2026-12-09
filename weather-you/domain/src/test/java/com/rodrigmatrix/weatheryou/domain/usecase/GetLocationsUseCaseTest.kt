package com.rodrigmatrix.weatheryou.domain.usecase

import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.repository.WeatherRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.joda.time.DateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class GetLocationsUseCaseTest {

    @Test
    fun `places current location first regardless of orderIndex and sorts saved locations by orderIndex`() = runTest {
        val repository = mockk<WeatherRepository>()
        every { repository.getLocationsList() } returns flowOf(
            listOf(
                testLocation(id = 2, name = "Tokyo", orderIndex = 2, isCurrentLocation = false),
                testLocation(id = 1, name = "New York", orderIndex = 0, isCurrentLocation = false),
                testLocation(id = -1, name = "Current", orderIndex = 5, isCurrentLocation = true),
                testLocation(id = 3, name = "London", orderIndex = 1, isCurrentLocation = false),
            )
        )

        val result = GetLocationsUseCase(repository)().first()

        assertEquals(listOf("Current", "New York", "London", "Tokyo"), result.map { it.name })
    }

    @Test
    fun `propagates repository errors`() = runTest {
        val repository = mockk<WeatherRepository>()
        every { repository.getLocationsList() } returns flow { throw IOException("db failure") }

        try {
            GetLocationsUseCase(repository)().first()
            fail("Expected IOException")
        } catch (expected: IOException) {
            assertEquals("db failure", expected.message)
        }
    }

    private fun testLocation(
        id: Int,
        name: String,
        orderIndex: Int,
        isCurrentLocation: Boolean,
    ) = WeatherLocation(
        id = id,
        orderIndex = orderIndex,
        name = name,
        latitude = 0.0,
        longitude = 0.0,
        isCurrentLocation = isCurrentLocation,
        currentWeather = 20.0,
        currentCondition = WeatherCondition.Clear,
        maxTemperature = 25.0,
        lowestTemperature = 15.0,
        feelsLike = 20.0,
        currentTime = DateTime.now(),
        expirationDate = DateTime.now().plusHours(1),
        cloudCover = 0.0,
        timeZone = "UTC",
        precipitationProbability = 0.0,
        precipitationType = PrecipitationType.Clear,
        humidity = 50.0,
        dewPoint = 10.0,
        windSpeed = 5.0,
        windDirection = 180.0,
        windGust = 7.0,
        uvIndex = 1.0,
        sunrise = DateTime.now(),
        sunset = DateTime.now(),
        visibility = 10.0,
        pressure = 1013.0,
        pressureTrend = PressureTrend.Steady,
        countryCode = "US",
        minWeekTemperature = 10.0,
        maxWeekTemperature = 30.0,
    )
}
