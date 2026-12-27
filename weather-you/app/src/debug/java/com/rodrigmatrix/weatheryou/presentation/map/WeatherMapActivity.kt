package com.rodrigmatrix.weatheryou.presentation.map

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.extensions.toTemperatureString
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationsUseCase
import org.koin.android.ext.android.get
import org.maplibre.android.MapLibre

/** Prototype: an animated rain map that plays one saved NOAA forecast. Debug builds only. */
class WeatherMapActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        val settingsFlow = get<GetAppSettingsUseCase>()()
        val locationsFlow = get<GetLocationsUseCase>()()
        setContent {
            val settings by settingsFlow.collectAsState(AppSettings.DEFAULT)
            val locations by locationsFlow.collectAsState(null as List<WeatherLocation>?)
            val places = remember(locations, settings) {
                locations?.mapIndexed { index, location ->
                    MapPlace(
                        id = location.id,
                        name = location.name,
                        latitude = location.latitude,
                        longitude = location.longitude,
                        temperature = location.currentWeather.toTemperatureString(settings.temperaturePreference),
                        icon = location.currentCondition.getStaticIcon(location.isDaylight),
                        isMain = location.isCurrentLocation || index == 0,
                    )
                }
            }
            CompositionLocalProvider(LocalWeatherYouAppSettings provides settings) {
                // The map is always dark, so its controls are too.
                WeatherYouTheme(themeMode = ThemeMode.Dark, colorMode = ColorMode.Default) {
                    if (places != null) WeatherMapScreen(places = places, onClose = ::finish)
                }
            }
        }
    }
}