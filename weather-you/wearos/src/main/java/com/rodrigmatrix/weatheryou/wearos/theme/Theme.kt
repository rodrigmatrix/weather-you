package com.rodrigmatrix.weatheryou.wearos.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.MotionScheme
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.LocalWeatherYouColorMode
import com.rodrigmatrix.weatheryou.components.theme.LocalWeatherYouColorScheme
import com.rodrigmatrix.weatheryou.components.theme.LocalWeatherYouThemeMode
import com.rodrigmatrix.weatheryou.components.theme.LocalWeatherYouThemeSettingsEnabled
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings

@Composable
fun WeatherYouTheme(
    themeSettings: ThemeSettings = ThemeSettings(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalWeatherYouColorScheme provides WearM3ColorScheme.toWeatherYouColors(),
        LocalWeatherYouThemeMode provides ThemeMode.Dark,
        LocalWeatherYouColorMode provides ColorMode.Default,
        LocalWeatherYouThemeSettingsEnabled provides themeSettings,
    ) {
        MaterialTheme(
            colorScheme = WearM3ColorScheme,
            motionScheme = MotionScheme.expressive(),
            typography = WearM3Typography,
            content = content,
        )
    }
}
