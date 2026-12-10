package com.rodrigmatrix.weatheryou.wearos.presentation.settings

import com.rodrigmatrix.weatheryou.core.viewmodel.ViewState
import com.rodrigmatrix.weatheryou.domain.model.AppSettings

data class SettingsViewState(
    val appSettings: AppSettings = AppSettings.DEFAULT,
    val dialogState: SettingsDialogState = SettingsDialogState.Hidden,
) : ViewState

sealed interface SettingsDialogState {
    object Hidden : SettingsDialogState
    object TemperatureUnit : SettingsDialogState
    object WindSpeedUnit : SettingsDialogState
    object PrecipitationUnit : SettingsDialogState
    object DistanceUnit : SettingsDialogState
    object PressureUnit : SettingsDialogState
}
