package com.rodrigmatrix.weatheryou.settings.presentation.settings

import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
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
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `survives getAppSettingsUseCase error without crashing`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val viewModel = SettingsViewModel(
            getAppSettingsUseCase = mockk { every { this@mockk.invoke() } returns flow { throw IOException("DataStore failed") } },
            setAppSettingsUseCase = mockk(relaxed = true),
            coroutineDispatcher = testDispatcher,
        )
        advanceUntilIdle()

        assertEquals(AppSettings.DEFAULT, viewModel.viewState.value.appSettings)
    }

    @Test
    fun `onSettingsUpdate closes dialog and survives setAppSettingsUseCase error`() = runTest(testDispatcher) {
        Dispatchers.setMain(testDispatcher)
        val updated = AppSettings.DEFAULT.copy(appThemePreference = AppThemePreference.DARK)
        val viewModel = SettingsViewModel(
            getAppSettingsUseCase = mockk { every { this@mockk.invoke() } returns flowOf(AppSettings.DEFAULT) },
            setAppSettingsUseCase = mockk { every { this@mockk.invoke(updated) } returns flow { throw IOException("disk full") } },
            coroutineDispatcher = testDispatcher,
        )
        advanceUntilIdle()

        viewModel.onEditTheme()
        assertEquals(SettingsDialogState.THEME, viewModel.viewState.value.dialogState)

        viewModel.onSettingsUpdate(updated)
        advanceUntilIdle()

        assertEquals(SettingsDialogState.HIDDEN, viewModel.viewState.value.dialogState)
    }
}
