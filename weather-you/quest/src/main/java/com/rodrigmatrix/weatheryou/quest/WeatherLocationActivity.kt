package com.rodrigmatrix.weatheryou.quest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationsUseCase
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.details.WeatherDetailsScreen
import com.rodrigmatrix.weatheryou.quest.ui.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.settings.utils.AppThemeManager
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onEach
import org.koin.android.ext.android.get
import org.koin.compose.koinInject

class WeatherLocationActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val getAppSettingsUseCase = koinInject<GetAppSettingsUseCase>()
            val appThemeManager = koinInject<AppThemeManager>()
            var weatherLocation: WeatherLocation? by remember {
                mutableStateOf(null)
            }
            val defaultSettings = LocalWeatherYouAppSettings.current
            var colorMode by remember { mutableStateOf(ColorMode.Default) }
            var themeMode by remember { mutableStateOf(ThemeMode.Dark) }
            var appSettings by remember { mutableStateOf(defaultSettings) }
            val conditionsScaffoldState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            )
            LaunchedEffect(key1 = Unit) {
                get<GetLocationsUseCase>().invoke().onEach {
                    weatherLocation = it.find { it.id == intent.extras?.getInt("locationId") }
                }.collect()
            }
            LaunchedEffect(Unit) {
                getAppSettingsUseCase().collect {
                    colorMode = when (it.appColorPreference) {
                        AppColorPreference.DYNAMIC -> ColorMode.Dynamic
                        AppColorPreference.DEFAULT -> ColorMode.Default
                        AppColorPreference.MOSQUE -> ColorMode.Mosque
                        AppColorPreference.DARK_FERN -> ColorMode.DarkFern
                        AppColorPreference.FRESH_EGGPLANT -> ColorMode.FreshEggplant
                        AppColorPreference.CARMINE -> ColorMode.Carmine
                        AppColorPreference.CINNAMON -> ColorMode.Cinnamon
                        AppColorPreference.PERU_TAN -> ColorMode.PeruTan
                        AppColorPreference.GIGAS -> ColorMode.Gigas
                    }
                    themeMode = when (it.appThemePreference) {
                        AppThemePreference.SYSTEM_DEFAULT -> ThemeMode.Dark
                        AppThemePreference.LIGHT -> ThemeMode.Light
                        AppThemePreference.DARK -> ThemeMode.Dark
                    }

                    appThemeManager.setAppTheme(enableFollowSystem = false)
                    appSettings = it
                }
            }
            WeatherYouAppState(
                appSettings = appSettings,
                currentDestination = "",
                conditionsScaffoldState = conditionsScaffoldState,
            ) {
                com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme(
                    themeMode = themeMode,
                    colorMode = colorMode,
                    themeSettings = ThemeSettings(
                        showWeatherAnimations = appSettings.enableWeatherAnimations,
                        enableThemeColorForWeatherAnimations = appSettings.enableThemeColorWithWeatherAnimations,
                    )
                ) {
                    WeatherDetailsScreen(
                        weatherLocation = weatherLocation,
                        isUpdating = false,
                        onCloseClick = { finish() },
                        onDeleteLocationClicked = { finish() },
                        onFullScreenModeChange = {},
                        toolbar = { viewState, _, _, _ ->

                        }
                    )
                }
            }
        }
    }
}