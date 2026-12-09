package com.rodrigmatrix.weatheryou.wearos.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.core.state.produceParticleTick
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import com.rodrigmatrix.weatheryou.wearos.presentation.navigation.WeatherYouWearNavHost
import com.rodrigmatrix.weatheryou.wearos.theme.WeatherYouTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import org.koin.android.ext.android.get

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        val settingsRepository = get<SettingsRepository>()
        setContent {
            val appSettingsFlow = remember(settingsRepository) {
                settingsRepository.getAppSettings()
                    .flowOn(Dispatchers.IO)
                    .distinctUntilChanged()
                    .catch { emit(AppSettings.DEFAULT) }
            }
            val appSettings by appSettingsFlow.collectAsState(initial = AppSettings.DEFAULT)
            val particleTick by produceParticleTick(appSettings.enableWeatherAnimations)

            CompositionLocalProvider(LocalWeatherYouAppSettings provides appSettings) {
                WeatherYouTheme {
                    WeatherYouWearNavHost(particleTick = particleTick)
                }
            }
        }
    }
}
