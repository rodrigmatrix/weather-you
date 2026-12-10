package com.rodrigmatrix.weatheryou.wearos.di

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.rodrigmatrix.weatheryou.wearos.presentation.editlocations.EditLocationsViewModel
import com.rodrigmatrix.weatheryou.wearos.presentation.home.viewmodel.HomeViewModel
import com.rodrigmatrix.weatheryou.wearos.presentation.location.AddLocationViewModel
import com.rodrigmatrix.weatheryou.wearos.presentation.settings.SettingsViewModel
import org.koin.core.context.loadKoinModules
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

object WeatherYouWatchModules {

    fun loadModules() {
        loadKoinModules(presentationModule)
    }

    private val presentationModule = module {
        viewModel {
            HomeViewModel(
                updateLocationsUseCase = get(),
                getLocationsUseCase = get(),
            )
        }
        viewModel {
            AddLocationViewModel(
                addLocationUseCase = get(),
                getFamousLocationsUseCase = get(),
                searchLocationUseCase = get(),
                firebaseCrashlytics = FirebaseCrashlytics.getInstance(),
                firebaseAnalytics = get(),
            )
        }
        viewModel {
            EditLocationsViewModel(
                getLocationsUseCase = get(),
                updateLocationsListOrderUseCase = get(),
                deleteLocationUseCase = get(),
            )
        }
        viewModel {
            SettingsViewModel(
                getAppSettingsUseCase = get(),
                setAppSettingsUseCase = get(),
            )
        }
    }
}
