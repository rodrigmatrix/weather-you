package com.rodrigmatrix.weatheryou.components.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * WeatherYou Material 3 Expressive Brand & Surface Tokens.
 * Shared across Mobile, Tablet/Foldable, TV, and Wear OS.
 */
object WeatherYouExpressiveTokens {
    // Default Brand Seed: Atmospheric Cerulean + Sunlit Amber
    val SkyPrimaryLight = Color(0xFF24589C)
    val SkyOnPrimaryLight = Color(0xFFFFFFFF)
    val SkyPrimaryContainerLight = Color(0xFFD6E4FF)
    val SkyOnPrimaryContainerLight = Color(0xFF001C3F)
    val SolarTertiaryLight = Color(0xFFC87D14)
    val SolarTertiaryContainerLight = Color(0xFFFFE0B2)
    val CloudPaperLight = Color(0xFFF5F7FA)
    val AlabasterSurfaceLight = Color(0xFFFFFFFF)
    val MistContainerLight = Color(0xFFE5ECF6)
    val DeepInkLight = Color(0xFF141923)
    val SlateMutedLight = Color(0xFF525D70)

    val SkyPrimaryDark = Color(0xFF9FC3F8)
    val SkyOnPrimaryDark = Color(0xFF062C5B)
    val SkyPrimaryContainerDark = Color(0xFF1A4378)
    val SkyOnPrimaryContainerDark = Color(0xFFD6E4FF)
    val SolarTertiaryDark = Color(0xFFF4B852)
    val SolarTertiaryContainerDark = Color(0xFF5C3B00)
    val ObservatorySlateDark = Color(0xFF11151E)
    val NightSurfaceDark = Color(0xFF1A202D)
    val ElevatedDuskDark = Color(0xFF25324B)
    val CrispMistDark = Color(0xFFEDF1F7)
    val CoolMutedDark = Color(0xFF95A2BA)

    // Translucent frosted card fills when Weather Animations are active
    val SkyGlassContainer = Color(0x470C1A32) // rgba(12, 26, 50, 0.28)
    val SkyGlassHighlight = Color(0x38FFFFFF) // rgba(255, 255, 255, 0.22)
    val SkyGlassBorder = Color(0x26FFFFFF)    // rgba(255, 255, 255, 0.15)
    val SkyMutedText = Color(0xC7EBF4FF)
    val SkyTrack = Color(0x2EFFFFFF)
    val SolarAmber = Color(0xFFF4B852)
    val RainBlue = Color(0xFF67C3F3)

    // Expressive Shape Scale
    val CardShape = RoundedCornerShape(28.dp)
    val CardPressedShape = RoundedCornerShape(18.dp)
    val PillShape = CircleShape
    val ChipShape = RoundedCornerShape(16.dp)
    val ChipSelectedShape = RoundedCornerShape(24.dp)
    val SheetTopShape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)

    // Emphasized Native Android Tabular Typography (SansSerif + tnum — no thin monospace!)
    val HeroTemperatureStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 78.sp,
        lineHeight = 76.sp,
        letterSpacing = (-2.5).sp,
        fontFeatureSettings = "tnum",
    )

    val CompactHeroTemperatureStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 54.sp,
        lineHeight = 52.sp,
        letterSpacing = (-1.8).sp,
        fontFeatureSettings = "tnum",
    )

    val MetricValueStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.6).sp,
        fontFeatureSettings = "tnum",
    )

    val SectionTitleStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    )

    val TelemetryMonoStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum",
    )

    val ExpressiveLightColorScheme = lightColorScheme(
        primary = SkyPrimaryLight,
        onPrimary = SkyOnPrimaryLight,
        primaryContainer = SkyPrimaryContainerLight,
        onPrimaryContainer = SkyOnPrimaryContainerLight,
        secondary = Color(0xFF476082),
        onSecondary = Color.White,
        secondaryContainer = MistContainerLight,
        onSecondaryContainer = DeepInkLight,
        tertiary = SolarTertiaryLight,
        onTertiary = Color.White,
        tertiaryContainer = SolarTertiaryContainerLight,
        onTertiaryContainer = Color(0xFF2B1700),
        background = CloudPaperLight,
        onBackground = DeepInkLight,
        surface = AlabasterSurfaceLight,
        onSurface = DeepInkLight,
        surfaceVariant = MistContainerLight,
        onSurfaceVariant = SlateMutedLight,
        outline = Color(0xFFCBD5E1),
    )

    val ExpressiveDarkColorScheme = darkColorScheme(
        primary = SkyPrimaryDark,
        onPrimary = SkyOnPrimaryDark,
        primaryContainer = SkyPrimaryContainerDark,
        onPrimaryContainer = SkyOnPrimaryContainerDark,
        secondary = Color(0xFFB3C7E6),
        onSecondary = Color(0xFF172C47),
        secondaryContainer = ElevatedDuskDark,
        onSecondaryContainer = CrispMistDark,
        tertiary = SolarTertiaryDark,
        onTertiary = Color(0xFF2E1B00),
        tertiaryContainer = SolarTertiaryContainerDark,
        onTertiaryContainer = Color(0xFFFFE2B3),
        background = ObservatorySlateDark,
        onBackground = CrispMistDark,
        surface = NightSurfaceDark,
        onSurface = CrispMistDark,
        surfaceVariant = ElevatedDuskDark,
        onSurfaceVariant = CoolMutedDark,
        outline = Color(0xFF334155),
    )

    @Composable
    fun isSkyBackdropActive(): Boolean =
        WeatherYouTheme.themeSettings.showWeatherAnimations ||
            WeatherYouTheme.themeSettings.enableExpressiveUi

    @Composable
    fun cardContainerColor(): Color = if (isSkyBackdropActive()) {
        SkyGlassContainer
    } else if (WeatherYouTheme.isDarkTheme) {
        NightSurfaceDark
    } else {
        AlabasterSurfaceLight
    }

    @Composable
    fun cardHighlightColor(): Color = if (isSkyBackdropActive()) {
        SkyGlassHighlight
    } else {
        WeatherYouTheme.colorScheme.secondaryContainer
    }

    @Composable
    fun cardBorderColor(): Color = if (isSkyBackdropActive()) {
        SkyGlassBorder
    } else {
        WeatherYouTheme.colorScheme.onSurface.copy(alpha = 0.07f)
    }

    @Composable
    fun primaryContentColor(): Color = if (isSkyBackdropActive()) {
        Color.White
    } else {
        WeatherYouTheme.colorScheme.onSurface
    }

    @Composable
    fun mutedContentColor(): Color = if (isSkyBackdropActive()) {
        SkyMutedText
    } else {
        WeatherYouTheme.colorScheme.onSurfaceVariant
    }

    @Composable
    fun trackColor(): Color = if (isSkyBackdropActive()) {
        SkyTrack
    } else {
        WeatherYouTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    }

    @Composable
    fun accentColor(): Color = if (isSkyBackdropActive()) {
        SolarAmber
    } else {
        WeatherYouTheme.colorScheme.primary
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun <T> fastSpatialSpec() = MaterialTheme.motionScheme.fastSpatialSpec<T>()

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun <T> defaultSpatialSpec() = MaterialTheme.motionScheme.defaultSpatialSpec<T>()

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun <T> defaultEffectsSpec() = MaterialTheme.motionScheme.defaultEffectsSpec<T>()
}
