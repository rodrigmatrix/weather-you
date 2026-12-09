package com.rodrigmatrix.weatheryou.wearos.presentation.location

import app.cash.turbine.test
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.rodrigmatrix.weatheryou.domain.model.SearchAutocompleteLocation
import com.rodrigmatrix.weatheryou.domain.usecase.AddLocationUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetFamousLocationsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.SearchLocationUseCase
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
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AddLocationViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `addLocation emits LocationAdded and resets isAddingLocation`() = runTest {
        val addLocationUseCase = mockk<AddLocationUseCase>()
        val getFamousLocationsUseCase = mockk<GetFamousLocationsUseCase>()
        val searchLocationUseCase = mockk<SearchLocationUseCase>()
        every { getFamousLocationsUseCase() } returns flowOf(emptyList())
        every { addLocationUseCase(any(), any(), any(), any()) } returns flowOf(Unit)

        val viewModel = AddLocationViewModel(
            addLocationUseCase = addLocationUseCase,
            getFamousLocationsUseCase = getFamousLocationsUseCase,
            searchLocationUseCase = searchLocationUseCase,
            firebaseCrashlytics = mockk(relaxed = true),
            firebaseAnalytics = mockk(relaxed = true),
            coroutineDispatcher = testDispatcher,
        )

        viewModel.viewEffect.test {
            viewModel.addLocation(
                SearchAutocompleteLocation(
                    name = "Tokyo",
                    lat = 35.68,
                    long = 139.69,
                    countryCode = "JP",
                    timezone = "Asia/Tokyo",
                )
            )
            advanceUntilIdle()
            assertEquals(AddLocationViewEffect.LocationAdded, awaitItem())
            assertFalse(viewModel.viewState.value.isAddingLocation)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addLocation failure resets isAddingLocation and emits ShowError`() = runTest {
        val addLocationUseCase = mockk<AddLocationUseCase>()
        val getFamousLocationsUseCase = mockk<GetFamousLocationsUseCase>()
        val searchLocationUseCase = mockk<SearchLocationUseCase>()
        every { getFamousLocationsUseCase() } returns flowOf(emptyList())
        every { addLocationUseCase(any(), any(), any(), any()) } returns flow { throw IOException("network") }

        val viewModel = AddLocationViewModel(
            addLocationUseCase = addLocationUseCase,
            getFamousLocationsUseCase = getFamousLocationsUseCase,
            searchLocationUseCase = searchLocationUseCase,
            firebaseCrashlytics = mockk(relaxed = true),
            firebaseAnalytics = mockk(relaxed = true),
            coroutineDispatcher = testDispatcher,
        )

        viewModel.viewEffect.test {
            viewModel.addLocation(null)
            assertFalse(viewModel.viewState.value.isAddingLocation)

            viewModel.addLocation(
                SearchAutocompleteLocation(
                    name = "Tokyo",
                    lat = 35.68,
                    long = 139.69,
                    countryCode = "JP",
                    timezone = "Asia/Tokyo",
                )
            )
            advanceUntilIdle()
            assertTrue(awaitItem() is AddLocationViewEffect.ShowError)
            assertFalse(viewModel.viewState.value.isAddingLocation)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
