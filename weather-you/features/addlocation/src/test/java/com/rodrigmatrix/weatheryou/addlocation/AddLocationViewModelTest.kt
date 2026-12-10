package com.rodrigmatrix.weatheryou.addlocation

import android.app.Activity
import app.cash.turbine.test
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.rodrigmatrix.weatheryou.ads.manager.AdsManager
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.exception.LocationLimitException
import com.rodrigmatrix.weatheryou.domain.model.City
import com.rodrigmatrix.weatheryou.domain.model.SearchAutocompleteLocation
import com.rodrigmatrix.weatheryou.domain.usecase.AddLocationUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetFamousLocationsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationSizeUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.SearchLocationUseCase
import io.mockk.coEvery
import io.mockk.coVerify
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AddLocationViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `addLocation with null location does not deadlock isLoading`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.addLocation(location = null, activity = mockk(relaxed = true))
        advanceUntilIdle()

        assertFalse(viewModel.viewState.value.isLoading)
    }

    @Test
    fun `addLocation clears loading and emits LocationAdded on success`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val addLocationUseCase = mockk<AddLocationUseCase>()
        every { addLocationUseCase("Sao Paulo", -23.55, -46.63, "BR") } returns flowOf(Unit)

        val viewModel = createViewModel(addLocationUseCase = addLocationUseCase)
        advanceUntilIdle()

        viewModel.addLocation(
            location = SearchAutocompleteLocation("Sao Paulo", -23.55, -46.63, "BR", ""),
            activity = mockk(relaxed = true),
        )
        advanceUntilIdle()

        assertFalse(viewModel.viewState.value.isLoading)
        viewModel.viewEffect.test {
            assertEquals(AddLocationViewEffect.LocationAdded, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addLocation clears loading and emits ShowError when WeatherKit fails`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val addLocationUseCase = mockk<AddLocationUseCase>()
        every { addLocationUseCase(any(), any(), any(), any()) } returns flow {
            throw IOException("Unable to authorize WeatherKit request")
        }

        val viewModel = createViewModel(addLocationUseCase = addLocationUseCase)
        advanceUntilIdle()

        viewModel.addLocation(
            location = SearchAutocompleteLocation("Sao Paulo", -23.55, -46.63, "BR", ""),
            activity = mockk(relaxed = true),
        )
        advanceUntilIdle()

        assertFalse(viewModel.viewState.value.isLoading)
        viewModel.viewEffect.test {
            assertEquals(AddLocationViewEffect.ShowError(R.string.add_location_error), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addLocation emits limit error when LocationLimitException is thrown`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val addLocationUseCase = mockk<AddLocationUseCase>()
        every { addLocationUseCase(any(), any(), any(), any()) } returns flow {
            throw LocationLimitException(4)
        }

        val viewModel = createViewModel(addLocationUseCase = addLocationUseCase)
        advanceUntilIdle()

        viewModel.addLocation(
            location = SearchAutocompleteLocation("Paris", 48.85, 2.35, "FR", ""),
            activity = mockk(relaxed = true),
        )
        advanceUntilIdle()

        assertFalse(viewModel.viewState.value.isLoading)
        viewModel.viewEffect.test {
            assertEquals(AddLocationViewEffect.ShowError(R.string.add_location_limit_error), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addLocation recovers when adsManager throws before callback`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val adsManager = mockk<AdsManager>()
        coEvery { adsManager.showRewardedInterstitial(any(), any(), any(), any()) } throws IllegalStateException("Ad SDK error")

        val viewModel = createViewModel(adsManager = adsManager)
        advanceUntilIdle()

        viewModel.addLocation(
            location = SearchAutocompleteLocation("London", 51.50, -0.12, "GB", ""),
            activity = mockk(relaxed = true),
        )
        advanceUntilIdle()

        assertFalse(viewModel.viewState.value.isLoading)
        viewModel.viewEffect.test {
            assertEquals(AddLocationViewEffect.ShowError(R.string.add_location_error), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addFamousLocation passes showAds parameter through and clears loading`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val adsManager = mockk<AdsManager>()
        coEvery { adsManager.showRewardedInterstitial(any(), any(), any(), any()) } answers {
            arg<() -> Unit>(3).invoke()
        }
        val addLocationUseCase = mockk<AddLocationUseCase>()
        every { addLocationUseCase("New York", 40.71, -74.00, "US") } returns flowOf(Unit)
        val activity = mockk<Activity>()
        every { activity.getString(123) } returns "New York"

        val viewModel = createViewModel(
            addLocationUseCase = addLocationUseCase,
            adsManager = adsManager,
        )
        advanceUntilIdle()

        viewModel.addFamousLocation(
            city = City(name = 123, lat = 40.71, long = -74.00, image = "", countryCode = "US", timezone = "America/New_York"),
            activity = activity,
            showAds = false,
        )
        advanceUntilIdle()

        assertFalse(viewModel.viewState.value.isLoading)
        coVerify { adsManager.showRewardedInterstitial(activity, false, any(), any()) }
    }

    @Test
    fun `search emits ShowErrorString and clears loading on failure`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val searchUseCase = mockk<SearchLocationUseCase>()
        every { searchUseCase("Sao Paulo") } returns flow { throw IOException("LocationIQ 401") }

        val viewModel = createViewModel(searchLocationUseCase = searchUseCase)
        advanceUntilIdle()

        viewModel.onQueryChanged("Sao Paulo")
        viewModel.search()
        advanceUntilIdle()

        assertFalse(viewModel.viewState.value.isLoading)
        viewModel.viewEffect.test {
            val effect = awaitItem()
            assertTrue(effect is AddLocationViewEffect.ShowErrorString)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun createViewModel(
        addLocationUseCase: AddLocationUseCase = mockk { every { this@mockk.invoke(any(), any(), any(), any()) } returns flowOf(Unit) },
        getLocationSizeUseCase: GetLocationSizeUseCase = mockk { every { this@mockk.invoke() } returns flowOf(0) },
        getFamousLocationsUseCase: GetFamousLocationsUseCase = mockk { every { this@mockk.invoke() } returns flowOf(emptyList()) },
        searchLocationUseCase: SearchLocationUseCase = mockk { every { this@mockk.invoke(any()) } returns flowOf(emptyList()) },
        adsManager: AdsManager = mockk {
            coEvery { showRewardedInterstitial(any(), any(), any(), any()) } answers {
                arg<() -> Unit>(3).invoke()
            }
        },
    ) = AddLocationViewModel(
        addLocationUseCase = addLocationUseCase,
        getLocationSizeUseCase = getLocationSizeUseCase,
        getFamousLocationsUseCase = getFamousLocationsUseCase,
        searchLocationUseCase = searchLocationUseCase,
        firebaseCrashlytics = mockk<FirebaseCrashlytics>(relaxed = true),
        firebaseAnalytics = mockk<FirebaseAnalytics>(relaxed = true),
        adsManager = adsManager,
        coroutineDispatcher = testDispatcher,
    )
}
