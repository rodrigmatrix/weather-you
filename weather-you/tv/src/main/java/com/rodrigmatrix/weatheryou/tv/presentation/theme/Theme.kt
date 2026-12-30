package com.rodrigmatrix.weatheryou.tv.presentation.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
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
    /** Off while something else animates the change, like [com.rodrigmatrix.weatheryou.components.theme.ThemeRevealState]. */
    animateColors: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = themeMode in listOf(ThemeMode.Dark, ThemeMode.System)
    val colorScheme = when (colorMode) {
        ColorMode.Dynamic -> when {
            darkTheme -> TvDarkColorScheme.switch(animateColors)
            else -> TvLightColorScheme.switch(animateColors)
        }
        ColorMode.Default -> when {
            darkTheme -> TvDarkColorScheme.switch(animateColors)
            else -> TvLightColorScheme.switch(animateColors)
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
private fun animateColor(targetValue: Color, animate: Boolean) =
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
)