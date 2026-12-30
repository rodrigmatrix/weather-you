package com.rodrigmatrix.weatheryou.presentation.map

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.analytics.logScreen
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationsUseCase
import org.koin.android.ext.android.get
import org.maplibre.android.MapLibre

/** Animated weather maps that play the newest NOAA forecast. */
class WeatherMapActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val colorMode = intent.getStringExtra(EXTRA_COLOR_MODE)
            .let { name -> ColorMode.entries.firstOrNull { it.name == name } } ?: ColorMode.Default
        val layer = intent.getStringExtra(EXTRA_LAYER)
            .let { name -> MapLayer.entries.firstOrNull { it.name == name } } ?: MapLayer.Precipitation
        val locationId = if (intent.hasExtra(EXTRA_LOCATION)) intent.getIntExtra(EXTRA_LOCATION, 0) else null
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        if (savedInstanceState == null) {
            get<Analytics>().run {
                logScreen("weather_map")
                log(AnalyticsEvent.WEATHER_MAP_OPENED, AnalyticsParam.LAYER to layer)
            }
        }
        val settingsFlow = get<GetAppSettingsUseCase>()()
        val locationsFlow = get<GetLocationsUseCase>()()
        setContent {
            val savedSettings by settingsFlow.collectAsState(null as AppSettings?)
            val settings = savedSettings ?: return@setContent
            val dark = when (settings.appThemePreference) {
                AppThemePreference.SYSTEM_DEFAULT -> isSystemInDarkTheme()
                AppThemePreference.LIGHT -> false
                AppThemePreference.DARK -> true
            }
            LaunchedEffect(dark) {
                val barStyle = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }
            val locations by locationsFlow.collectAsState(null as List<WeatherLocation>?)
            val places = remember(locations) {
                val mainId = locations?.let { all ->
                    (all.firstOrNull { it.id == locationId } ?: all.firstOrNull { it.isCurrentLocation } ?: all.firstOrNull())?.id
                }
                locations?.map { it.toMapPlace(isMain = it.id == mainId) }
            }
            CompositionLocalProvider(LocalWeatherYouAppSettings provides settings) {
                WeatherYouTheme(
                    themeMode = if (dark) ThemeMode.Dark else ThemeMode.Light,
                    colorMode = colorMode,
                    themeSettings = ThemeSettings(),
                ) {
                    if (places != null) {
                        WeatherMapScreen(
                            places = places,
                            units = MapUnits(settings.temperaturePreference, settings.windUnitPreference),
                            dark = dark,
                            initialLayer = layer,
                            onClose = ::finish,
                        )
                    }
                }
            }
        }
    }

    companion object {
        private const val EXTRA_LAYER = "layer"
        private const val EXTRA_LOCATION = "location"
        private const val EXTRA_COLOR_MODE = "colorMode"

        internal fun intent(
            context: Context,
            layer: MapLayer,
            locationId: Int,
            colorMode: ColorMode,
        ): Intent = Intent(context, WeatherMapActivity::class.java)
            .putExtra(EXTRA_LAYER, layer.name)
            .putExtra(EXTRA_LOCATION, locationId)
            .putExtra(EXTRA_COLOR_MODE, colorMode.name)
    }
}
