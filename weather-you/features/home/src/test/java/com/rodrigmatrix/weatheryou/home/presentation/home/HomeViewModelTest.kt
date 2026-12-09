package com.rodrigmatrix.weatheryou.home.presentation.home

import app.cash.turbine.test
import com.google.firebase.analytics.FirebaseAnalytics
import com.rodrigmatrix.weatheryou.data.local.UserLocationDataSource
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import org.joda.time.DateTime
import com.rodrigmatrix.weatheryou.domain.usecase.DeleteLocationUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationByLatLongUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.UpdateLocationsListOrderUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.UpdateLocationsUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `recovers cleanly when getLocationsUseCase throws IOException`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val viewModel = createViewModel(
            getLocationsUseCase = mockk { every { this@mockk.invoke() } returns flow { throw IOException("db/network error") } },
            updateLocationsUseCase = mockk { every { this@mockk.invoke(any()) } returns flowOf(Unit) },
        )

        runCurrent()

        assertFalse(viewModel.viewState.value.isLoading)
        assertEquals(emptyList<WeatherLocation>(), viewModel.viewState.value.locationsList)
        viewModel.viewEffect.test {
            val effects = listOf(awaitItem(), awaitItem())
            assert(effects.contains(HomeViewEffect.Error(R.string.internet_error)))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `clears refreshing state and does not emit UpdateWidgets when updateLocationsUseCase fails`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val city = testLocation(id = 1, name = "Sao Paulo", lat = -23.55, lon = -46.63)
        val viewModel = createViewModel(
            getLocationsUseCase = mockk { every { this@mockk.invoke() } returns flowOf(listOf(city)) },
            updateLocationsUseCase = mockk { every { this@mockk.invoke(any()) } returns flow { throw IOException("401 Unauthorized") } },
        )

        runCurrent()

        assertEquals(listOf(city), viewModel.viewState.value.locationsList)
        assertFalse(viewModel.viewState.value.isLoading)
        assertFalse(viewModel.viewState.value.isRefreshingLocations)
        viewModel.viewEffect.test {
            expectNoEvents()
        }
    }

    @Test
    fun `survives getAppSettingsUseCase error without crashing and still displays locations`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val city = testLocation(id = 1, name = "London", lat = 51.50, lon = -0.12)
        val viewModel = createViewModel(
            getLocationsUseCase = mockk { every { this@mockk.invoke() } returns flowOf(listOf(city)) },
            updateLocationsUseCase = mockk { every { this@mockk.invoke(any()) } returns flowOf(Unit) },
            getAppSettingsUseCase = mockk { every { this@mockk.invoke() } returns flow { throw IllegalStateException("corrupt prefs") } },
        )

        runCurrent()

        assertEquals(listOf("London"), viewModel.viewState.value.locationsList.map { it.name })
        assertFalse(viewModel.viewState.value.isLoading)
    }

    @Test
    fun `deleteLocation emits Error effect and clears loading when delete fails`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val city = testLocation(id = 1, name = "Paris", lat = 48.85, lon = 2.35)
        val deleteUseCase = mockk<DeleteLocationUseCase>()
        every { deleteUseCase(city) } returns flow { throw RuntimeException("delete failed") }

        val viewModel = createViewModel(
            getLocationsUseCase = mockk { every { this@mockk.invoke() } returns flowOf(listOf(city)) },
            updateLocationsUseCase = mockk { every { this@mockk.invoke(any()) } returns flow { throw IOException("skip widget effect") } },
            deleteLocationUseCase = deleteUseCase,
        )

        runCurrent()
        viewModel.deleteLocation(city)
        runCurrent()

        assertFalse(viewModel.viewState.value.isLoading)
        viewModel.viewEffect.test {
            assertEquals(HomeViewEffect.Error(R.string.generic_error), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun createViewModel(
        updateLocationsUseCase: UpdateLocationsUseCase = mockk(relaxed = true),
        getLocationsUseCase: GetLocationsUseCase = mockk { every { this@mockk.invoke() } returns flowOf(emptyList()) },
        deleteLocationUseCase: DeleteLocationUseCase = mockk(relaxed = true),
        getAppSettingsUseCase: GetAppSettingsUseCase = mockk { every { this@mockk.invoke() } returns flowOf(AppSettings.DEFAULT) },
        getLocationByLatLongUseCase: GetLocationByLatLongUseCase = mockk(relaxed = true),
        updateLocationsListOrderUseCase: UpdateLocationsListOrderUseCase = mockk(relaxed = true),
    ) = HomeViewModel(
        updateLocationsUseCase = updateLocationsUseCase,
        getLocationsUseCase = getLocationsUseCase,
        deleteLocationUseCase = deleteLocationUseCase,
        getAppSettingsUseCase = getAppSettingsUseCase,
        getLocationByLatLongUseCase = getLocationByLatLongUseCase,
        updateLocationsListOrderUseCase = updateLocationsListOrderUseCase,
        firebaseAnalytics = mockk<FirebaseAnalytics>(relaxed = true),
        userLocationDataSource = mockk<UserLocationDataSource>(relaxed = true),
        coroutineDispatcher = testDispatcher,
    )

    private fun testLocation(id: Int, name: String, lat: Double, lon: Double) = WeatherLocation(
        id = id,
        name = name,
        latitude = lat,
        longitude = lon,
        isCurrentLocation = false,
        currentWeather = 22.0,
        currentCondition = WeatherCondition.Clear,
        maxTemperature = 26.0,
        lowestTemperature = 16.0,
        feelsLike = 22.0,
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
        uvIndex = 2.0,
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
