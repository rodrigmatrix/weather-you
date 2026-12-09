package com.rodrigmatrix.weatheryou.wearos.presentation.settings

import androidx.lifecycle.viewModelScope
import com.rodrigmatrix.weatheryou.core.viewmodel.ViewModel
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.SetAppSettingsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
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
                .distinctUntilChanged()
                .catch { }
                .collect { appSettings ->
                    setState {
                        it.copy(appSettings = appSettings)
                    }
                }
        }
    }

    fun onDialogStateChanged(dialogState: SettingsDialogState) {
        setState { it.copy(dialogState = dialogState) }
    }

    fun hideDialogs() {
        setState { it.copy(dialogState = SettingsDialogState.Hidden) }
    }

    fun updateSettings(newSettings: AppSettings) {
        setState {
            it.copy(
                appSettings = newSettings,
                dialogState = SettingsDialogState.Hidden,
            )
        }
        viewModelScope.launch {
            setAppSettingsUseCase(newSettings)
                .flowOn(coroutineDispatcher)
                .catch { }
                .collect()
        }
    }
}
