package com.rodrigmatrix.weatheryou.locationdetails.presentaion.details

import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import org.joda.time.DateTime
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.SetAppSettingsUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherDetailsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `retains initial weatherLocation when getLocationUseCase throws`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val initial = testLocation(id = 7, name = "Sao Paulo", currentWeather = 24.0)
        val getLocationUseCase = mockk<GetLocationUseCase>()
        every { getLocationUseCase(7, false) } returns flow { throw Exception("Weather not found") }

        val viewModel = WeatherDetailsViewModel(
            weatherLocation = initial,
            getLocationUseCase = getLocationUseCase,
            getAppSettingsUseCase = mockk { every { this@mockk.invoke() } returns flowOf(AppSettings.DEFAULT) },
            setAppSettingsUseCase = mockk(relaxed = true),
        )
        advanceUntilIdle()

        assertEquals("Sao Paulo", viewModel.viewState.value.weatherLocation?.name)
        assertEquals(24.0, viewModel.viewState.value.weatherLocation?.currentWeather)
    }

    @Test
    fun `survives getAppSettingsUseCase error and still updates weather location`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val initial = testLocation(id = 7, name = "Sao Paulo", currentWeather = 24.0)
        val refreshed = initial.copy(currentWeather = 28.0)
        val getLocationUseCase = mockk<GetLocationUseCase>()
        every { getLocationUseCase(7, false) } returns flowOf(refreshed)

        val viewModel = WeatherDetailsViewModel(
            weatherLocation = initial,
            getLocationUseCase = getLocationUseCase,
            getAppSettingsUseCase = mockk { every { this@mockk.invoke() } returns flow { throw IllegalStateException("prefs error") } },
            setAppSettingsUseCase = mockk(relaxed = true),
        )
        advanceUntilIdle()

        assertEquals(28.0, viewModel.viewState.value.weatherLocation?.currentWeather)
    }

    private fun testLocation(id: Int, name: String, currentWeather: Double) = WeatherLocation(
        id = id,
        name = name,
        latitude = -23.55,
        longitude = -46.63,
        isCurrentLocation = false,
        currentWeather = currentWeather,
        currentCondition = WeatherCondition.Clear,
        maxTemperature = 28.0,
        lowestTemperature = 18.0,
        feelsLike = currentWeather,
        currentTime = DateTime.now(),
        expirationDate = DateTime.now().plusHours(1),
        cloudCover = 0.0,
        timeZone = "America/Sao_Paulo",
        precipitationProbability = 0.0,
        precipitationType = PrecipitationType.Clear,
        humidity = 50.0,
        dewPoint = 10.0,
        windSpeed = 5.0,
        windDirection = 180.0,
        windGust = 7.0,
        uvIndex = 2.0,
        sunrise = DateTime.now(),
        sunset = DateTime.now(),
        visibility = 10.0,
        pressure = 1013.0,
        pressureTrend = PressureTrend.Steady,
        countryCode = "BR",
        minWeekTemperature = 15.0,
        maxWeekTemperature = 30.0,
    )
}
