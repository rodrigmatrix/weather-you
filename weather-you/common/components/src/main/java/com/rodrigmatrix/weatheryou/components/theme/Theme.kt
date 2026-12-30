package com.rodrigmatrix.weatheryou.components.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WeatherYouTheme(
    themeMode: ThemeMode = ThemeMode.System,
    colorMode: ColorMode = ColorMode.Dynamic,
    themeSettings: ThemeSettings = ThemeSettings(),
    /** Off while something else animates the change, like [ThemeRevealState]. */
    animateColors: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val context = LocalContext.current
    val colorScheme = when (colorMode) {
        ColorMode.Dynamic -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            when {
                darkTheme -> dynamicDarkColorScheme(context)
                else -> dynamicLightColorScheme(context)
            }
        } else {
            when {
                darkTheme -> DarkColorScheme.switch(animateColors)
                else -> LightColorScheme.switch(animateColors)
            }
        }
        ColorMode.Default -> when {
            themeSettings.enableExpressiveUi && darkTheme -> WeatherYouExpressiveTokens.ExpressiveDarkColorScheme.switch(animateColors)
            themeSettings.enableExpressiveUi -> WeatherYouExpressiveTokens.ExpressiveLightColorScheme.switch(animateColors)
            darkTheme -> DarkColorScheme.switch(animateColors)
            else -> LightColorScheme.switch(animateColors)
        }
        ColorMode.Mosque -> when {
            darkTheme -> mosqueDarkScheme.switch(animateColors)
            else -> mosqueLightScheme.switch(animateColors)
        }
        ColorMode.DarkFern -> when {
            darkTheme -> darkFernDarkScheme.switch(animateColors)
            else -> darkFernLightScheme.switch(animateColors)
        }
        ColorMode.FreshEggplant -> when {
            darkTheme -> freshEggplantDarkScheme.switch(animateColors)
            else -> freshEggplantLightScheme.switch(animateColors)
        }
        ColorMode.Carmine -> when {
            darkTheme -> carmineDarkScheme.switch(animateColors)
            else -> carmineLightScheme.switch(animateColors)
        }
        ColorMode.Cinnamon -> when {
            darkTheme -> cinnamonDarkScheme.switch(animateColors)
            else -> cinnamonLightScheme.switch(animateColors)
        }
        ColorMode.PeruTan -> when {
            darkTheme -> peruTanDarkScheme.switch(animateColors)
            else -> peruTanLightScheme.switch(animateColors)
        }
        ColorMode.Gigas -> when {
            darkTheme -> gigasDarkScheme.switch(animateColors)
            else -> gigasLightScheme.switch(animateColors)
        }
    }
    val typography = WeatherYouTypography(
        displayLarge = MaterialTheme.typography.displayLarge,
        displayMedium = MaterialTheme.typography.displayMedium,
        displaySmall = MaterialTheme.typography.displaySmall,
        headlineLarge = MaterialTheme.typography.headlineLarge,
        headlineMedium = MaterialTheme.typography.headlineMedium,
        headlineSmall = MaterialTheme.typography.headlineSmall,
        titleLarge = MaterialTheme.typography.titleLarge,
        titleMedium = MaterialTheme.typography.titleMedium,
        titleSmall = MaterialTheme.typography.titleSmall,
        bodyLarge = MaterialTheme.typography.bodyLarge,
        bodyMedium = MaterialTheme.typography.bodyMedium,
        bodySmall = MaterialTheme.typography.bodySmall,
        labelLarge = MaterialTheme.typography.labelLarge,
        labelMedium = MaterialTheme.typography.labelMedium,
        labelSmall = MaterialTheme.typography.labelSmall,
    )
    CompositionLocalProvider(
        LocalWeatherYouColorScheme provides colorScheme.toWeatherYouColors(),
        LocalWeatherYouTypography provides typography,
        LocalWeatherYouThemeMode provides themeMode,
        LocalWeatherYouColorMode provides colorMode,
        LocalWeatherYouThemeSettingsEnabled provides themeSettings,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            shapes = Shapes(largeIncreased = RoundedCornerShape(36.dp)),
            motionScheme = MotionScheme.expressive(),
            content = content,
        )
    }
}

enum class ThemeMode {
    System,
    Light,
    Dark,
}

enum class ColorMode {
    Dynamic,
    Default,
    Mosque,
    DarkFern,
    FreshEggplant,
    Carmine,
    Cinnamon,
    PeruTan,
    Gigas,
}

val LocalWeatherYouThemeMode = compositionLocalOf {
    ThemeMode.Light
}

val LocalWeatherYouColorMode = compositionLocalOf {
    ColorMode.Default
}

val LocalWeatherYouThemeSettingsEnabled = compositionLocalOf {
    ThemeSettings()
}

object WeatherYouTheme {

    val isDarkTheme: Boolean
        @Composable
        get() = when (themeMode) {
            ThemeMode.System -> isSystemInDarkTheme()
            ThemeMode.Light -> false
            ThemeMode.Dark -> true
        }

    val colorScheme: WeatherYouColors
        @Composable
        get() = LocalWeatherYouColorScheme.current

    val typography: WeatherYouTypography
        @Composable
        get() = LocalWeatherYouTypography.current

    val themeMode: ThemeMode
        @Composable
        get() = LocalWeatherYouThemeMode.current

    val colorMode: ColorMode
        @Composable
        get() = LocalWeatherYouColorMode.current

    val shapes: Shapes
        @Composable
        get() = MaterialTheme.shapes

    val themeSettings: ThemeSettings
        @Composable
        get() = LocalWeatherYouThemeSettingsEnabled.current
}

data class ThemeSettings(
    val showWeatherAnimations: Boolean = false,
    val enableThemeColorForWeatherAnimations: Boolean = false,
    /** Always on. Only the TV city screen and its shared conditions sheet still read it. */
    val enableExpressiveUi: Boolean = true,
)


@Composable
internal fun animateColor(targetValue: Color, animate: Boolean = true) =
    animateColorAsState(
        targetValue = targetValue,
        animationSpec = if (animate) tween(durationMillis = 2000) else snap(),
    ).value

@Composable
fun ColorScheme.switch(animate: Boolean = true): ColorScheme = copy(
    primary = animateColor(primary, animate),
    onPrimary = animateColor(onPrimary, animate),
    primaryContainer = animateColor(primaryContainer, animate),
    onPrimaryContainer = animateColor(onPrimaryContainer, animate),
    secondary = animateColor(secondary, animate),
    onSecondary = animateColor(onSecondary, animate),
    secondaryContainer = animateColor(secondaryContainer, animate),
    onSecondaryContainer = animateColor(onSecondaryContainer, animate),
    tertiary = animateColor(tertiary, animate),
    onTertiary = animateColor(onTertiary, animate),
    tertiaryContainer = animateColor(tertiaryContainer, animate),
    onTertiaryContainer = animateColor(onTertiaryContainer, animate),
    background = animateColor(background, animate),
    onBackground = animateColor(onBackground, animate),
    surface = animateColor(surface, animate),
    onSurface = animateColor(onSurface, animate),
    surfaceVariant = animateColor(surfaceVariant, animate),
    onSurfaceVariant = animateColor(onSurfaceVariant, animate),
    surfaceTint = animateColor(surfaceTint, animate),
    inverseSurface = animateColor(inverseSurface, animate),
    inverseOnSurface = animateColor(inverseOnSurface, animate),
    error = animateColor(error, animate),
    onError = animateColor(onError, animate),
    errorContainer = animateColor(errorContainer, animate),
    onErrorContainer = animateColor(onErrorContainer, animate),
    outline = animateColor(outline, animate),
    outlineVariant = animateColor(outlineVariant, animate),
    scrim = animateColor(scrim, animate),
    inversePrimary = animateColor(inversePrimary, animate),
    surfaceBright = animateColor(surfaceBright, animate),
    surfaceDim = animateColor(surfaceDim, animate),
    surfaceContainer = animateColor(surfaceContainer, animate),
    surfaceContainerHigh = animateColor(surfaceContainerHigh, animate),
    surfaceContainerHighest = animateColor(surfaceContainerHighest, animate),
    surfaceContainerLow = animateColor(surfaceContainerLow, animate),
    surfaceContainerLowest = animateColor(surfaceContainerLowest, animate),
)
