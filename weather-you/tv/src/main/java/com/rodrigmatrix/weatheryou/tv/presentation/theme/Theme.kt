package com.rodrigmatrix.weatheryou.tv.presentation.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.tv.material3.ColorScheme
import androidx.tv.material3.MaterialTheme
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.LocalWeatherYouColorMode
import com.rodrigmatrix.weatheryou.components.theme.LocalWeatherYouColorScheme
import com.rodrigmatrix.weatheryou.components.theme.LocalWeatherYouThemeMode
import com.rodrigmatrix.weatheryou.components.theme.LocalWeatherYouThemeSettingsEnabled
import com.rodrigmatrix.weatheryou.components.theme.LocalWeatherYouTypography
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouColors
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTypography

fun ColorScheme.toWeatherYouColors(darkTheme: Boolean = true): WeatherYouColors {
    val surfaceContainerLowest = if (darkTheme) {
        lerp(surface, Color.Black, 0.35f)
    } else {
        Color.White
    }
    val surfaceContainerLow = if (darkTheme) {
        lerp(surface, Color.White, 0.04f)
    } else {
        lerp(surface, primary, 0.03f)
    }
    val surfaceContainer = if (darkTheme) {
        lerp(surface, primary, 0.07f)
    } else {
        lerp(surface, primary, 0.06f)
    }
    val surfaceContainerHigh = if (darkTheme) {
        lerp(surface, primary, 0.11f)
    } else {
        lerp(surface, primary, 0.09f)
    }
    val surfaceContainerHighest = if (darkTheme) {
        lerp(surface, primary, 0.16f)
    } else {
        lerp(surface, primary, 0.13f)
    }
    val surfaceDim = if (darkTheme) {
        lerp(surface, Color.Black, 0.15f)
    } else {
        lerp(surface, Color.Black, 0.08f)
    }
    val surfaceBright = if (darkTheme) {
        lerp(surface, Color.White, 0.14f)
    } else {
        Color.White
    }
    val outline = onSurfaceVariant.copy(alpha = 0.55f)
    val outlineVariant = onSurfaceVariant.copy(alpha = if (darkTheme) 0.28f else 0.26f)

    return WeatherYouColors(
        primary = this.primary,
        onPrimary = this.onPrimary,
        primaryContainer = this.primaryContainer,
        onPrimaryContainer = this.onPrimaryContainer,
        inversePrimary = this.inversePrimary,
        secondary = this.secondary,
        onSecondaryContainer = this.onSecondaryContainer,
        onSecondary = this.onSecondary,
        secondaryContainer = this.secondaryContainer,
        tertiary = this.tertiary,
        onTertiary = this.onTertiary,
        tertiaryContainer = this.tertiaryContainer,
        onTertiaryContainer = this.onTertiaryContainer,
        background = this.background,
        onBackground = this.onBackground,
        surface = this.surface,
        onSurface = this.onSurface,
        surfaceVariant = this.surfaceVariant,
        onSurfaceVariant = this.onSurfaceVariant,
        surfaceTint = this.surfaceTint,
        inverseSurface = this.inverseSurface,
        inverseOnSurface = this.inverseOnSurface,
        error = this.error,
        onError = this.onError,
        errorContainer = this.errorContainer,
        onErrorContainer = this.onErrorContainer,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = this.scrim,
        surfaceBright = surfaceBright,
        surfaceDim = surfaceDim,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainerLowest = surfaceContainerLowest,
    )
}

@Composable
fun WeatherYouTvTheme(
    themeMode: ThemeMode = ThemeMode.Dark,
    colorMode: ColorMode = ColorMode.Default,
    themeSettings: ThemeSettings = ThemeSettings(),
    content: @Composable () -> Unit
) {
    val darkTheme = themeMode in listOf(ThemeMode.Dark, ThemeMode.System)
    val colorScheme = when (colorMode) {
        ColorMode.Dynamic -> when {
            darkTheme -> TvDarkColorScheme.switch()
            else -> TvLightColorScheme.switch()
        }
        ColorMode.Default -> when {
            darkTheme -> TvDarkColorScheme.switch()
            else -> TvLightColorScheme.switch()
        }
        ColorMode.Mosque -> when {
            darkTheme -> mosqueDarkScheme.switch()
            else -> mosqueLightScheme.switch()
        }
        ColorMode.DarkFern -> when {
            darkTheme -> darkFernDarkScheme.switch()
            else -> darkFernLightScheme.switch()
        }
        ColorMode.FreshEggplant -> when {
            darkTheme -> freshEggplantDarkScheme.switch()
            else -> freshEggplantLightScheme.switch()
        }
        ColorMode.Carmine -> when {
            darkTheme -> carmineDarkScheme.switch()
            else -> carmineLightScheme.switch()
        }
        ColorMode.Cinnamon -> when {
            darkTheme -> cinnamonDarkScheme.switch()
            else -> cinnamonLightScheme.switch()
        }
        ColorMode.PeruTan -> when {
            darkTheme -> peruTanDarkScheme.switch()
            else -> peruTanLightScheme.switch()
        }
        ColorMode.Gigas -> when {
            darkTheme -> gigasDarkScheme.switch()
            else -> gigasLightScheme.switch()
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
        LocalWeatherYouColorScheme provides colorScheme.toWeatherYouColors(darkTheme),
        LocalWeatherYouTypography provides typography,
        LocalWeatherYouThemeMode provides themeMode,
        LocalWeatherYouColorMode provides colorMode,
        LocalWeatherYouThemeSettingsEnabled provides themeSettings,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}


@Composable
private fun animateColor(targetValue: Color) =
    animateColorAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = 2000),
    ).value

@Composable
fun ColorScheme.switch(): ColorScheme = copy(
    primary = animateColor(primary),
    onPrimary = animateColor(onPrimary),
    primaryContainer = animateColor(primaryContainer),
    onPrimaryContainer = animateColor(onPrimaryContainer),
    secondary = animateColor(secondary),
    onSecondary = animateColor(onSecondary),
    secondaryContainer = animateColor(secondaryContainer),
    onSecondaryContainer = animateColor(onSecondaryContainer),
    tertiary = animateColor(tertiary),
    onTertiary = animateColor(onTertiary),
    tertiaryContainer = animateColor(tertiaryContainer),
    onTertiaryContainer = animateColor(onTertiaryContainer),
    background = animateColor(background),
    onBackground = animateColor(onBackground),
    surface = animateColor(surface),
    onSurface = animateColor(onSurface),
    surfaceVariant = animateColor(surfaceVariant),
    onSurfaceVariant = animateColor(onSurfaceVariant),
    surfaceTint = animateColor(surfaceTint),
    inverseSurface = animateColor(inverseSurface),
    inverseOnSurface = animateColor(inverseOnSurface),
    error = animateColor(error),
    onError = animateColor(onError),
    errorContainer = animateColor(errorContainer),
    onErrorContainer = animateColor(onErrorContainer),
)