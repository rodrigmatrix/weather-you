package com.rodrigmatrix.weatheryou.wearos.presentation.home.viewmodel

import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherList
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationsUseCase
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
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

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
    fun `fetchLocations failure does not wipe cached weather locations`() = runTest {
        val getLocationsUseCase = mockk<GetLocationsUseCase>()
        val updateLocationsUseCase = mockk<UpdateLocationsUseCase>()
        every { getLocationsUseCase() } returns flowOf(PreviewWeatherList.take(2))
        every { updateLocationsUseCase(any()) } returns flow { throw IOException("offline") }

        val viewModel = HomeViewModel(
            updateLocationsUseCase = updateLocationsUseCase,
            getLocationsUseCase = getLocationsUseCase,
            coroutineDispatcher = testDispatcher,
        )
        advanceUntilIdle()

        assertEquals(2, viewModel.viewState.value.weatherLocations.size)
        assertNull(viewModel.viewState.value.error)
    }
}
