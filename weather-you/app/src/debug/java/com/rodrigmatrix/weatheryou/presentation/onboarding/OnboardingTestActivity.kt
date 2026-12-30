package com.rodrigmatrix.weatheryou.presentation.onboarding

import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingScenario
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.SetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.presentation.app.colorMode
import com.rodrigmatrix.weatheryou.presentation.app.themeMode
import com.rodrigmatrix.weatheryou.presentation.app.withoutOverride
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get

class OnboardingTestActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val scenario = OnboardingScenario.valueOf(
            intent.getStringExtra(EXTRA_SCENARIO) ?: OnboardingScenario.NewUser.name,
        )
        val settingsFlow = get<GetAppSettingsUseCase>()()
        val setAppSettings = get<SetAppSettingsUseCase>()
        setContent {
            val saved by settingsFlow.collectAsState(null as AppSettings?)
            val settings = saved ?: return@setContent
            CompositionLocalProvider(LocalWeatherYouAppSettings provides settings) {
                WeatherYouTheme(
                    themeMode = settings.themeMode().withoutOverride(),
                    colorMode = settings.colorMode(),
                    themeSettings = ThemeSettings(showWeatherAnimations = settings.enableWeatherAnimations),
                    animateColors = false,
                ) {
                    OnboardingScreen(
                        scenario = scenario,
                        settings = settings,
                        onSettingsChange = { lifecycleScope.launch { setAppSettings(it).collect() } },
                        onFinish = ::finish,
                        onExit = ::finish,
                    )
                }
            }
        }
    }

    companion object {
        private const val EXTRA_SCENARIO = "scenario"

        fun intent(context: Context, scenario: OnboardingScenario): Intent =
            Intent(context, OnboardingTestActivity::class.java).putExtra(EXTRA_SCENARIO, scenario.name)
    }
}
