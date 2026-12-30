package com.rodrigmatrix.weatheryou.presentation.widget

import androidx.lifecycle.viewModelScope
import com.rodrigmatrix.weatheryou.core.viewmodel.ViewModel
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.usecase.DeleteWidgetLocationUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetWidgetCityUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.SetWidgetLocationUseCase
import com.rodrigmatrix.weatheryou.widgets.weather.ShapeStyle
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetLook
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class CurrentWeatherWidgetConfigurationViewModel(
    private val getLocationsUseCase: GetLocationsUseCase,
    private val getWidgetCityUseCase: GetWidgetCityUseCase,
    private val setWidgetLocationUseCase: SetWidgetLocationUseCase,
    private val analytics: Analytics,
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel<CurrentWeatherWidgetConfigurationUiState, CurrentWeatherWidgetConfigurationUiAction>(
    CurrentWeatherWidgetConfigurationUiState()
) {

    /** Kept apart, so a refresh of the list does not undo what was tapped. */
    private var chosenLocation: WeatherLocation? = null

    private var isStarted = false

    /** The saved city does not tell, because a new widget saves a default one while this page is open. */
    private var isNew = true

    /** True only the first time, so turning or folding the phone keeps what was tapped but not saved. */
    fun start(widgetId: String): Boolean {
        if (isStarted) return false
        isStarted = true
        getLocations(widgetId)
        return true
    }

    private fun getLocations(widgetId: String) {
        viewModelScope.launch {
            getLocationsUseCase()
                .flowOn(coroutineDispatcher)
                .onStart { setState { it.copy(isLoading = true) } }
                .catch { emit(emptyList()) }
                .combine(getWidgetCityUseCase(widgetId)) { weatherLocationsList, savedCity ->
                    setState {
                        it.copy(
                            isLoading = false,
                            locationsList = weatherLocationsList,
                            selectedLocation = chosenLocation ?: weatherLocationsList.find { location ->
                                savedCity?.isSamePlace(location) == true
                            } ?: weatherLocationsList.firstOrNull()
                        )
                    }
                }
                .collect{ }
        }
    }

    fun selectLocation(weatherLocation: WeatherLocation) {
        chosenLocation = weatherLocation
        setState { it.copy(selectedLocation = weatherLocation) }
    }

    fun onEditing() {
        isNew = false
    }

    fun selectLook(look: WidgetLook) = setState { it.copy(look = look) }

    fun selectShapeStyle(style: ShapeStyle?) = setState { it.copy(shapeStyle = style) }

    fun save(widgetId: String, widgetKind: String) {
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
                    analytics.log(
                        if (isNew) AnalyticsEvent.WIDGET_ADDED else AnalyticsEvent.WIDGET_EDITED,
                        AnalyticsParam.WIDGET_KIND to widgetKind,
                        AnalyticsParam.LOOK to viewState.value.look,
                    )
                    setEffect { CurrentWeatherWidgetConfigurationUiAction.OnConfigurationCompleted }
                }
        }
    }
}