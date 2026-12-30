package com.rodrigmatrix.weatheryou.widgets.weather.animated

import androidx.compose.runtime.Composable
import androidx.glance.action.Action
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.weather.WeatherGlanceWidget
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetLook
import com.rodrigmatrix.weatheryou.widgets.weather.ui.ForecastContent

/** The forecast widget. The class name must not change, or widgets already on a home screen stop working. */
class CurrentAnimatedWeatherWidget : WeatherGlanceWidget() {
    override val kind = "forecast"

    @Composable
    override fun Content(weather: WeatherLocation, look: WidgetLook, onClick: Action) = ForecastContent(weather, look)
}
