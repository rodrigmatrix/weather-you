package com.rodrigmatrix.weatheryou.wearos.presentation.editlocations

import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherList
import com.rodrigmatrix.weatheryou.domain.usecase.DeleteLocationUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.UpdateLocationsListOrderUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

@OptIn(ExperimentalCoroutinesApi::class)
class EditLocationsViewModelTest {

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
    fun `moveLocationDown reorders saved locations after current location and persists order`() = runTest {
        val current = PreviewWeatherList[0].copy(id = 1, name = "Current", isCurrentLocation = true, orderIndex = -1)
        val first = PreviewWeatherList[1].copy(id = 2, name = "First", isCurrentLocation = false, orderIndex = 0)
        val second = PreviewWeatherList[2].copy(id = 3, name = "Second", isCurrentLocation = false, orderIndex = 1)

        val getLocationsUseCase = mockk<GetLocationsUseCase>()
        val updateOrderUseCase = mockk<UpdateLocationsListOrderUseCase>()
        val deleteLocationUseCase = mockk<DeleteLocationUseCase>()
        every { getLocationsUseCase() } returns flowOf(listOf(current, first, second))
        every { updateOrderUseCase(any()) } returns flowOf(Unit)

        val viewModel = EditLocationsViewModel(
            getLocationsUseCase = getLocationsUseCase,
            updateLocationsListOrderUseCase = updateOrderUseCase,
            deleteLocationUseCase = deleteLocationUseCase,
            coroutineDispatcher = testDispatcher,
        )
        advanceUntilIdle()

        viewModel.moveLocationDown(first)
        advanceUntilIdle()

        assertEquals(
            listOf("Current", "Second", "First"),
            viewModel.viewState.value.weatherLocations.map { it.name },
        )
        verify(exactly = 1) {
            updateOrderUseCase(match { it.map { loc -> loc.name } == listOf("Second", "First") })
        }
    }

    @Test
    fun `deleteLocation clears deletingLocation and ignores repeated calls when null`() = runTest {
        val target = PreviewWeatherList[1].copy(id = 2, name = "First", isCurrentLocation = false)
        val getLocationsUseCase = mockk<GetLocationsUseCase>()
        val updateOrderUseCase = mockk<UpdateLocationsListOrderUseCase>()
        val deleteLocationUseCase = mockk<DeleteLocationUseCase>()
        every { getLocationsUseCase() } returns flowOf(listOf(target))
        every { deleteLocationUseCase(target) } returns flowOf(Unit)

        val viewModel = EditLocationsViewModel(
            getLocationsUseCase = getLocationsUseCase,
            updateLocationsListOrderUseCase = updateOrderUseCase,
            deleteLocationUseCase = deleteLocationUseCase,
            coroutineDispatcher = testDispatcher,
        )
        advanceUntilIdle()

        viewModel.showDeleteLocation(target)
        viewModel.deleteLocation()
        viewModel.deleteLocation()
        advanceUntilIdle()

        assertNull(viewModel.viewState.value.deletingLocation)
        verify(exactly = 1) { deleteLocationUseCase(target) }
    }
}
