package com.rodrigmatrix.weatheryou.presentation.widget

import com.rodrigmatrix.weatheryou.core.viewmodel.ViewState
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetLook
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetShape

data class CurrentWeatherWidgetConfigurationUiState(
    val locationsList: List<WeatherLocation> = emptyList(),
    val isLoading: Boolean = false,
    val selectedLocation: WeatherLocation? = null,
    val look: WidgetLook = WidgetLook.Sky,
    /** Null when the widget has no shape to choose. */
    val shape: WidgetShape? = null,
) : ViewState