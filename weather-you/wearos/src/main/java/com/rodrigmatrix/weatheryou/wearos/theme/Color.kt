package com.rodrigmatrix.weatheryou.wearos.theme

import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material3.ColorScheme
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouColors

val MaxTemperatureColor = Color(0xFFF53C70)
val LowestTemperatureColor = Color(0xFFA8C7FA)

val level_1_uv_index_color = Color(0xff41d925)
val level_2_uv_index_color = Color(0xffafcc23)
val level_3_uv_index_color = Color(0xffd6c422)
val level_4_uv_index_color = Color(0xffd39420)
val level_5_uv_index_color = Color(0xffd26c20)
val level_6_uv_index_color = Color(0xffcd4722)
val level_7_uv_index_color = Color(0xffc90d1f)
val level_8_uv_index_color = Color(0xffbd0c1e)
val level_9_uv_index_color = Color(0xffcd1365)
val level_10_uv_index_color = Color(0xffcd188d)

val UnIndexGradientColorList = listOf(
    level_1_uv_index_color,
    level_2_uv_index_color,
    level_3_uv_index_color,
    level_4_uv_index_color,
    level_5_uv_index_color,
    level_6_uv_index_color,
    level_7_uv_index_color,
    level_8_uv_index_color,
    level_9_uv_index_color,
    level_10_uv_index_color,
)

val WearFrostedCardColor = Color(0x78101A2C)
val WearFrostedCardBorder = Color(0x2EFFFFFF)
val WearAlertCardColor = Color(0x995B1419)
val WearAlertCardBorder = Color(0x66F2B8B5)

val WearM3ColorScheme: ColorScheme = ColorScheme(
    primary = Color(0xFFA8C7FA),
    primaryDim = Color(0xFF8BB2F2),
    primaryContainer = Color(0xFF223C73),
    onPrimary = Color(0xFF0A2454),
    onPrimaryContainer = Color(0xFFDCE7FF),
    secondary = Color(0xFFC2CEEA),
    secondaryDim = Color(0xFF9EB0D6),
    secondaryContainer = Color(0xFF28344D),
    onSecondary = Color(0xFF1B2840),
    onSecondaryContainer = Color(0xFFE0E8FB),
    tertiary = Color(0xFFF4B852),
    tertiaryDim = Color(0xFFD99E38),
    tertiaryContainer = Color(0xFF5A3B00),
    onTertiary = Color(0xFF3E2600),
    onTertiaryContainer = Color(0xFFFFDFAA),
    surfaceContainerLow = Color(0xFF131926),
    surfaceContainer = Color(0xFF1B2335),
    surfaceContainerHigh = Color(0xFF253048),
    onSurface = Color(0xFFF3F5FA),
    onSurfaceVariant = Color(0xFFC2CEEA),
    outline = Color(0xFF8C94A8),
    outlineVariant = Color(0xFF394257),
    background = Color.Black,
    onBackground = Color(0xFFF3F5FA),
    error = Color(0xFFF2B8B5),
    errorDim = Color(0xFFD99894),
    errorContainer = Color(0xFF7D2429),
    onError = Color(0xFF601410),
    onErrorContainer = Color(0xFFFFDAD8),
)

internal fun ColorScheme.toWeatherYouColors(): WeatherYouColors = WeatherYouColors(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    inversePrimary = primaryDim,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = onTertiary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    background = background,
    onBackground = onBackground,
    surface = surfaceContainerLow,
    onSurface = onSurface,
    surfaceVariant = surfaceContainer,
    onSurfaceVariant = onSurfaceVariant,
    surfaceTint = primary,
    inverseSurface = onSurface,
    inverseOnSurface = background,
    error = error,
    onError = onError,
    errorContainer = errorContainer,
    onErrorContainer = onErrorContainer,
    outline = outline,
    outlineVariant = outlineVariant,
    scrim = Color.Black,
    surfaceBright = surfaceContainerHigh,
    surfaceDim = background,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceContainerHigh,
    surfaceContainerHighest = surfaceContainerHigh,
    surfaceContainerLow = surfaceContainerLow,
    surfaceContainerLowest = background,
)
