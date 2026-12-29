package com.rodrigmatrix.weatheryou.presentation.widget

import androidx.lifecycle.viewModelScope
import com.rodrigmatrix.weatheryou.core.viewmodel.ViewModel
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.usecase.DeleteWidgetLocationUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetWidgetTemperatureUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.SetWidgetLocationUseCase
import com.rodrigmatrix.weatheryou.widgets.weather.ShapeStyle
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetLook
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class CurrentWeatherWidgetConfigurationViewModel(
    private val getLocationsUseCase: GetLocationsUseCase,
    private val getWidgetTemperatureUseCase: GetWidgetTemperatureUseCase,
    private val setWidgetLocationUseCase: SetWidgetLocationUseCase,
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel<CurrentWeatherWidgetConfigurationUiState, CurrentWeatherWidgetConfigurationUiAction>(
    CurrentWeatherWidgetConfigurationUiState()
) {

    /** Kept apart, so a refresh of the list does not undo what was tapped. */
    private var chosenLocation: WeatherLocation? = null

    fun getLocations(widgetId: String) {
        viewModelScope.launch {
            getLocationsUseCase()
                .flowOn(coroutineDispatcher)
                .onStart { setState { it.copy(isLoading = true) } }
                .catch { emit(emptyList()) }
                .combine(savedWeather(widgetId)) { weatherLocationsList, savedWeather ->
                    setState {
                        it.copy(
                            isLoading = false,
                            locationsList = weatherLocationsList,
                            selectedLocation = chosenLocation ?: weatherLocationsList.find { location ->
                                location.latitude == savedWeather?.latitude &&
                                        location.longitude == savedWeather.longitude
                            } ?: weatherLocationsList.firstOrNull()
                        )
                    }
                }
                .collect{ }
        }
    }

    /**
     * Every new widget opens this page, and without a saved city this can wait for the network or fail
     * there. The cities do not wait for it.
     */
    private fun savedWeather(widgetId: String): Flow<WeatherLocation?> = getWidgetTemperatureUseCase(widgetId)
        .onStart { emit(null) }
        .catch { emit(null) }

    fun selectLocation(weatherLocation: WeatherLocation) {
        chosenLocation = weatherLocation
        setState { it.copy(selectedLocation = weatherLocation) }
    }

    fun selectLook(look: WidgetLook) = setState { it.copy(look = look) }

    fun selectShapeStyle(style: ShapeStyle?) = setState { it.copy(shapeStyle = style) }

    fun save(widgetId: String) {
        val weatherLocation = viewState.value.selectedLocation
        if (weatherLocation == null) {
            setEffect { CurrentWeatherWidgetConfigurationUiAction.OnConfigurationCompleted }
            return
        }
        viewModelScope.launch {
            setWidgetLocationUseCase(weatherLocation, widgetId)
                .flowOn(coroutineDispatcher)
                .onStart { setState { it.copy(isLoading = true) } }
                .collect {
                    setEffect { CurrentWeatherWidgetConfigurationUiAction.OnConfigurationCompleted }
                }
        }
    }
}