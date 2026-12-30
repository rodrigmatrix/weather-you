package com.rodrigmatrix.weatheryou.widgets.weather

import androidx.compose.runtime.Composable
import androidx.glance.action.Action
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.weather.ui.ForecastContent

/**
 * The former colour widget. It draws the same forecast as [CurrentAnimatedWeatherWidget][com.rodrigmatrix.weatheryou.widgets.weather.animated.CurrentAnimatedWeatherWidget]
 * and only stays so that widgets already on a home screen keep working. The class name must not change.
 */
class CurrentWeatherWidget : WeatherGlanceWidget(defaultLook = WidgetLook.Wallpaper) {
    override val kind = "forecast"

    @Composable
    override fun Content(weather: WeatherLocation, look: WidgetLook, onClick: Action) = ForecastContent(weather, look)
}
