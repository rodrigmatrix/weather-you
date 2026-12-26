package com.rodrigmatrix.weatheryou.wearos.presentation.settings

import androidx.lifecycle.viewModelScope
import com.rodrigmatrix.weatheryou.core.extensions.catch
import com.rodrigmatrix.weatheryou.core.viewmodel.ViewModel
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WindUnitPreference
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.SetAppSettingsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val getAppSettingsUseCase: GetAppSettingsUseCase,
    private val setAppSettingsUseCase: SetAppSettingsUseCase,
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel<SettingsViewState, SettingsViewEffect>(SettingsViewState()) {

    init {
        loadPreferences()
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            getAppSettingsUseCase()
                .flowOn(coroutineDispatcher)
                .catch()
                .collect { appSettings ->
                    setState {
                        it.copy(appSettings = appSettings)
                    }
                }
        }
    }

    fun cycleTemperatureUnit() {
        val next = when (viewState.value.appSettings.temperaturePreference) {
            TemperaturePreference.METRIC -> TemperaturePreference.IMPERIAL
            TemperaturePreference.IMPERIAL -> TemperaturePreference.KELVIN
            TemperaturePreference.KELVIN -> TemperaturePreference.METRIC
        }
        updateSettings { it.copy(temperaturePreference = next) }
    }

    fun cycleWindUnit() {
        val next = when (viewState.value.appSettings.windUnitPreference) {
            WindUnitPreference.KPH -> WindUnitPreference.MPH
            WindUnitPreference.MPH -> WindUnitPreference.MS
            WindUnitPreference.MS -> WindUnitPreference.KN
            WindUnitPreference.KN -> WindUnitPreference.KPH
        }
        updateSettings { it.copy(windUnitPreference = next) }
    }

    fun onWeatherAnimationsChange(enabled: Boolean) {
        updateSettings { it.copy(enableWeatherAnimations = enabled) }
    }

    private fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val updated = transform(viewState.value.appSettings)
        setState { it.copy(appSettings = updated) }
        viewModelScope.launch {
            setAppSettingsUseCase(updated)
                .flowOn(coroutineDispatcher)
                .catch()
                .collect()
        }
    }
}
