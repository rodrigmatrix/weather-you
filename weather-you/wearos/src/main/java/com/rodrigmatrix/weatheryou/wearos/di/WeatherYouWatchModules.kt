package com.rodrigmatrix.weatheryou.wearos.di

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.rodrigmatrix.weatheryou.wearos.presentation.editlocations.EditLocationsViewModel
import com.rodrigmatrix.weatheryou.wearos.presentation.home.viewmodel.HomeViewModel
import com.rodrigmatrix.weatheryou.wearos.presentation.location.AddLocationViewModel
import com.rodrigmatrix.weatheryou.wearos.presentation.settings.SettingsViewModel
import com.rodrigmatrix.weatheryou.wearos.surfaces.WatchWeatherSource
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module

object WeatherYouWatchModules {

    fun loadModules() {
        loadKoinModules(presentationModule)
    }

    private val presentationModule = module {
        factory {
            WatchWeatherSource(
                getLocations = get(),
                getAppSettings = get(),
                settingsRepository = get(),
            )
        }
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
                analytics = get(),
            )
        }
        viewModel {
            EditLocationsViewModel(
                getLocationsUseCase = get(),
                updateLocationsUseCase = get(),
                deleteLocationUseCase = get(),
                analytics = get(),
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
