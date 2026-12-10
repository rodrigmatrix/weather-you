package com.rodrigmatrix.weatheryou.wearos.presentation.settings

import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WindUnitPreference
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.SetAppSettingsUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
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
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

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
    fun `updateSettings updates state, dismisses dialog, and persists settings`() = runTest {
        val getAppSettingsUseCase = mockk<GetAppSettingsUseCase>()
        val setAppSettingsUseCase = mockk<SetAppSettingsUseCase>()
        every { getAppSettingsUseCase() } returns flowOf(AppSettings.DEFAULT)
        val updated = AppSettings.DEFAULT.copy(
            temperaturePreference = TemperaturePreference.IMPERIAL,
            windUnitPreference = WindUnitPreference.MPH,
            enableWeatherAnimations = false,
        )
        every { setAppSettingsUseCase(updated) } returns flowOf(Unit)

        val viewModel = SettingsViewModel(
            getAppSettingsUseCase = getAppSettingsUseCase,
            setAppSettingsUseCase = setAppSettingsUseCase,
            coroutineDispatcher = testDispatcher,
        )
        advanceUntilIdle()

        viewModel.onDialogStateChanged(SettingsDialogState.TemperatureUnit)
        assertEquals(SettingsDialogState.TemperatureUnit, viewModel.viewState.value.dialogState)

        viewModel.updateSettings(updated)
        advanceUntilIdle()

        assertEquals(updated, viewModel.viewState.value.appSettings)
        assertEquals(SettingsDialogState.Hidden, viewModel.viewState.value.dialogState)
        verify(exactly = 1) { setAppSettingsUseCase(updated) }
    }

    @Test
    fun `loadPreferences and updateSettings handle errors without crashing`() = runTest {
        val getAppSettingsUseCase = mockk<GetAppSettingsUseCase>()
        val setAppSettingsUseCase = mockk<SetAppSettingsUseCase>()
        every { getAppSettingsUseCase() } returns flow { throw IOException("prefs unavailable") }
        every { setAppSettingsUseCase(any()) } returns flow { throw IOException("write failed") }

        val viewModel = SettingsViewModel(
            getAppSettingsUseCase = getAppSettingsUseCase,
            setAppSettingsUseCase = setAppSettingsUseCase,
            coroutineDispatcher = testDispatcher,
        )
        advanceUntilIdle()

        viewModel.updateSettings(AppSettings.DEFAULT.copy(enableWeatherAnimations = false))
        advanceUntilIdle()

        assertEquals(false, viewModel.viewState.value.appSettings.enableWeatherAnimations)
    }
}
