package com.rodrigmatrix.weatheryou.components.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition

/**
 * Dynamic color palette driven by the active [WeatherCondition] & [isDaylight].
 * Used across charts, fullscreen conditions sheets, active day pills, and floating toolbars.
 */
data class ExpressiveConditionPalette(
    val skyStops: List<Color>,
    val sheetGlass: Color,
    val sheetBorder: Color,
    val tileGlass: Color,
    val accent: Color,
    val onAccent: Color,
    val chartLine: Color,
    val chartFillTop: Color,
    val toolbarGlass: Color,
)

fun expressiveSkyPalette(condition: WeatherCondition, isDaylight: Boolean): List<Color> = when {
    condition in listOf(
        WeatherCondition.Thunderstorm,
        WeatherCondition.Thunderstorms,
        WeatherCondition.SevereThunderstorm,
        WeatherCondition.ScatteredThunderstorms,
        WeatherCondition.IsolatedThunderstorms,
    ) -> listOf(Color(0xFF1A2233), Color(0xFF28334A), Color(0xFF39465E))

    condition in listOf(
        WeatherCondition.Snow,
        WeatherCondition.HeavySnow,
        WeatherCondition.Flurries,
        WeatherCondition.Blizzard,
        WeatherCondition.SnowShowers,
        WeatherCondition.ScatteredSnowShowers,
        WeatherCondition.MixedRainAndSnow,
        WeatherCondition.MixedSnowAndSleet,
        WeatherCondition.BlowingSnow,
        WeatherCondition.Frigid,
    ) -> if (isDaylight) {
        listOf(Color(0xFF475C75), Color(0xFF6A819B), Color(0xFF98AEC2))
    } else {
        listOf(Color(0xFF162030), Color(0xFF263449), Color(0xFF3A4C66))
    }

    condition in listOf(
        WeatherCondition.Rain,
        WeatherCondition.HeavyRain,
        WeatherCondition.Drizzle,
        WeatherCondition.Showers,
        WeatherCondition.ScatteredShowers,
        WeatherCondition.MixedRainfall,
        WeatherCondition.FreezingRain,
        WeatherCondition.FreezingDrizzle,
        WeatherCondition.Hail,
        WeatherCondition.Sleet,
        WeatherCondition.MixedRainAndSleet,
        WeatherCondition.Cloudy,
        WeatherCondition.MostlyCloudy,
    ) -> if (isDaylight) {
        listOf(Color(0xFF475769), Color(0xFF607185), Color(0xFF8393A6))
    } else {
        listOf(Color(0xFF18202C), Color(0xFF232E3F), Color(0xFF313F54))
    }

    condition in listOf(
        WeatherCondition.Fog,
        WeatherCondition.Haze,
        WeatherCondition.Smoke,
        WeatherCondition.Dust,
    ) -> listOf(Color(0xFF5A6770), Color(0xFF7B8890), Color(0xFFA2ADB3))

    isDaylight -> listOf(Color(0xFF24589C), Color(0xFF3A79BC), Color(0xFF629FD8))

    else -> listOf(Color(0xFF0A1024), Color(0xFF1B2444), Color(0xFF31446B))
}

fun expressiveConditionPalette(
    condition: WeatherCondition,
    isDaylight: Boolean,
): ExpressiveConditionPalette {
    val sky = expressiveSkyPalette(condition, isDaylight)
    return when {
        condition in listOf(
            WeatherCondition.Thunderstorm,
            WeatherCondition.Thunderstorms,
            WeatherCondition.SevereThunderstorm,
            WeatherCondition.ScatteredThunderstorms,
            WeatherCondition.IsolatedThunderstorms,
        ) -> ExpressiveConditionPalette(
            skyStops = sky,
            sheetGlass = Color(0xEE151B2E),
            sheetBorder = Color(0x33A5B4FC),
            tileGlass = Color(0x22818CF8),
            accent = Color(0xFFA5B4FC),
            onAccent = Color(0xFF11142B),
            chartLine = Color(0xFFA5B4FC),
            chartFillTop = Color(0xFF818CF8),
            toolbarGlass = Color(0xF0151B2E),
        )

        condition in listOf(
            WeatherCondition.Snow,
            WeatherCondition.HeavySnow,
            WeatherCondition.Flurries,
            WeatherCondition.Blizzard,
            WeatherCondition.SnowShowers,
            WeatherCondition.ScatteredSnowShowers,
            WeatherCondition.MixedRainAndSnow,
            WeatherCondition.MixedSnowAndSleet,
            WeatherCondition.BlowingSnow,
            WeatherCondition.Frigid,
        ) -> ExpressiveConditionPalette(
            skyStops = sky,
            sheetGlass = Color(0xEE1B2838),
            sheetBorder = Color(0x36BAE6FD),
            tileGlass = Color(0x24E0F2FE),
            accent = Color(0xFFBAE6FD),
            onAccent = Color(0xFF0B253A),
            chartLine = Color(0xFFBAE6FD),
            chartFillTop = Color(0xFF7DD3FC),
            toolbarGlass = Color(0xF01B2838),
        )

        condition in listOf(
            WeatherCondition.Rain,
            WeatherCondition.HeavyRain,
            WeatherCondition.Drizzle,
            WeatherCondition.Showers,
            WeatherCondition.ScatteredShowers,
            WeatherCondition.MixedRainfall,
            WeatherCondition.FreezingRain,
            WeatherCondition.FreezingDrizzle,
            WeatherCondition.Hail,
            WeatherCondition.Sleet,
            WeatherCondition.MixedRainAndSleet,
        ) -> ExpressiveConditionPalette(
            skyStops = sky,
            sheetGlass = Color(0xEE142230),
            sheetBorder = Color(0x335ACAF5),
            tileGlass = Color(0x225ACAF5),
            accent = Color(0xFF5ACAF5),
            onAccent = Color(0xFF062333),
            chartLine = Color(0xFF5ACAF5),
            chartFillTop = Color(0xFF38BDF8),
            toolbarGlass = Color(0xF0142230),
        )

        condition in listOf(
            WeatherCondition.Cloudy,
            WeatherCondition.MostlyCloudy,
            WeatherCondition.Fog,
            WeatherCondition.Haze,
            WeatherCondition.Smoke,
            WeatherCondition.Dust,
        ) -> ExpressiveConditionPalette(
            skyStops = sky,
            sheetGlass = Color(0xEE1E2936),
            sheetBorder = Color(0x2ECBD5E1),
            tileGlass = Color(0x20FFFFFF),
            accent = Color(0xFF93C5FD),
            onAccent = Color(0xFF0E2138),
            chartLine = Color(0xFF93C5FD),
            chartFillTop = Color(0xFF60A5FA),
            toolbarGlass = Color(0xF01E2936),
        )

        isDaylight -> ExpressiveConditionPalette(
            skyStops = sky,
            sheetGlass = Color(0xEB123057),
            sheetBorder = Color(0x33FFFFFF),
            tileGlass = Color(0x22FFFFFF),
            accent = Color(0xFFF4B852),
            onAccent = Color(0xFF261600),
            chartLine = Color(0xFFF4B852),
            chartFillTop = Color(0xFFF4B852),
            toolbarGlass = Color(0xF0102A4C),
        )

        else -> ExpressiveConditionPalette(
            skyStops = sky,
            sheetGlass = Color(0xF00D1529),
            sheetBorder = Color(0x2EA6C5FF),
            tileGlass = Color(0x1E9FC3F8),
            accent = Color(0xFF9FC3F8),
            onAccent = Color(0xFF062145),
            chartLine = Color(0xFF9FC3F8),
            chartFillTop = Color(0xFF6EA8F5),
            toolbarGlass = Color(0xF20D1529),
        )
    }
}

/**
 * WeatherYou Material 3 Expressive Brand & Surface Tokens.
 * Shared across Mobile, Tablet/Foldable, TV, and Wear OS.
 */
object WeatherYouExpressiveTokens {
    // Default Brand Seed: Atmospheric Cerulean + Sunlit Amber
    val SkyPrimaryLight = Color(0xFF005DB5)
    val SkyOnPrimaryLight = Color(0xFFFFFFFF)
    val SkyPrimaryContainerLight = Color(0xFFD6E4FF)
    val SkyOnPrimaryContainerLight = Color(0xFF001C3F)
    val SolarTertiaryLight = Color(0xFFC87D14)
    val SolarTertiaryContainerLight = Color(0xFFFFE0B2)
    val CloudPaperLight = Color(0xFFF4F7FF)
    val AlabasterSurfaceLight = Color(0xFFFFFFFF)
    val MistContainerLight = Color(0xFFE5ECF6)
    val DeepInkLight = Color(0xFF0F1B2E)
    val SlateMutedLight = Color(0xFF3D4D66)

    val SkyPrimaryDark = Color(0xFF8FBBFF)
    val SkyOnPrimaryDark = Color(0xFF00285A)
    val SkyPrimaryContainerDark = Color(0xFF00468B)
    val SkyOnPrimaryContainerDark = Color(0xFFD6E4FF)
    val SolarTertiaryDark = Color(0xFFF4B852)
    val SolarTertiaryContainerDark = Color(0xFF5C3B00)
    val ObservatorySlateDark = Color(0xFF0B1220)
    val NightSurfaceDark = Color(0xFF1A202D)
    val ElevatedDuskDark = Color(0xFF25324B)
    val CrispMistDark = Color(0xFFEDF1F7)
    val CoolMutedDark = Color(0xFFA9BBD9)

    // Translucent frosted card fills when Weather Animations are active
    val SkyGlassContainer = Color(0x6B0D1829) // rgba(13, 24, 41, 0.42)
    val SkyGlassHighlight = Color(0x38FFFFFF) // rgba(255, 255, 255, 0.22)
    val SkyGlassBorder = Color(0x26FFFFFF)    // rgba(255, 255, 255, 0.15)
    val SheetGlassDark = Color(0xF00D1529)    // High-opacity frosted dark overlay glass
    val SheetGlassLight = Color(0xEBF5F7FA)   // High-opacity frosted light overlay glass
    val SkyMutedText = Color(0xC7EBF4FF)
    val SkyTrack = Color(0x2EFFFFFF)
    val SolarAmber = Color(0xFFF4B852)
    val RainBlue = Color(0xFF67C3F3)
    val RainBlueOnLight = Color(0xFF0062A1)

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
        fontWeight = FontWeight.ExtraBold,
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
        outline = Color(0xFF5F7393),
        outlineVariant = Color(0xFFB7C8E6),
        surfaceBright = CloudPaperLight,
        surfaceDim = Color(0xFFCBD9F0),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFE9F0FF),
        surfaceContainer = Color(0xFFDCE8FF),
        surfaceContainerHigh = Color(0xFFD0E0FF),
        surfaceContainerHighest = Color(0xFFC5D8FC),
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
        outline = Color(0xFF7F93B5),
        outlineVariant = Color(0xFF2E4568),
        surfaceBright = Color(0xFF2A4068),
        surfaceDim = ObservatorySlateDark,
        surfaceContainerLowest = Color(0xFF070C17),
        surfaceContainerLow = Color(0xFF0F1B31),
        surfaceContainer = Color(0xFF142542),
        surfaceContainerHigh = Color(0xFF1B2F52),
        surfaceContainerHighest = Color(0xFF233A62),
    )

    @Composable
    fun isSkyBackdropActive(): Boolean =
        WeatherYouTheme.themeSettings.showWeatherAnimations

    @Composable
    private fun shouldApplyCustomThemeOverSky(): Boolean {
        val colorMode = WeatherYouTheme.colorMode
        val isExplicitCustomSeed = colorMode != ColorMode.Default && colorMode != ColorMode.Dynamic
        return isExplicitCustomSeed || WeatherYouTheme.themeSettings.enableThemeColorForWeatherAnimations
    }

    @Composable
    fun cardContainerColor(): Color {
        val applyCustomTheme = shouldApplyCustomThemeOverSky()
        return if (isSkyBackdropActive()) {
            if (applyCustomTheme) {
                val themeTint = WeatherYouTheme.colorScheme.primaryContainer
                Color(
                    red = SkyGlassContainer.red * 0.65f + themeTint.red * 0.35f,
                    green = SkyGlassContainer.green * 0.65f + themeTint.green * 0.35f,
                    blue = SkyGlassContainer.blue * 0.65f + themeTint.blue * 0.35f,
                    alpha = 0.48f,
                )
            } else {
                SkyGlassContainer
            }
        } else {
            WeatherYouTheme.colorScheme.surfaceContainer
        }
    }

    @Composable
    fun cardHighlightColor(): Color {
        val applyCustomTheme = shouldApplyCustomThemeOverSky()
        return if (isSkyBackdropActive()) {
            if (applyCustomTheme) {
                WeatherYouTheme.colorScheme.primary.copy(alpha = 0.28f)
            } else {
                SkyGlassHighlight
            }
        } else {
            WeatherYouTheme.colorScheme.secondaryContainer
        }
    }

    @Composable
    fun cardBorderColor(): Color {
        val applyCustomTheme = shouldApplyCustomThemeOverSky()
        return if (isSkyBackdropActive()) {
            if (applyCustomTheme) {
                WeatherYouTheme.colorScheme.primary.copy(alpha = 0.36f)
            } else {
                SkyGlassBorder
            }
        } else {
            WeatherYouTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        }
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
    fun accentColor(): Color {
        return if (isSkyBackdropActive() && !shouldApplyCustomThemeOverSky()) {
            SolarAmber
        } else {
            WeatherYouTheme.colorScheme.primary
        }
    }

    /** Icons in the header of the forecast cards. */
    @Composable
    fun headerIconColor(): Color = if (isSkyBackdropActive()) {
        mutedContentColor()
    } else {
        WeatherYouTheme.colorScheme.primary
    }

    /** Rain amounts and chances written or drawn on a card. */
    @Composable
    fun rainColor(): Color = if (isLightSurface()) RainBlueOnLight else RainBlue

    /** Solid fill behind the selected hour. Deep in both modes, so white clouds stay visible on it. */
    @Composable
    fun selectedContainerColor(): Color = when {
        isSkyBackdropActive() -> cardHighlightColor()
        isDarkSurface() && hasDeepPrimaryContainer() -> WeatherYouTheme.colorScheme.primaryContainer
        isDarkSurface() -> WeatherYouTheme.colorScheme.secondaryContainer
        else -> WeatherYouTheme.colorScheme.primary
    }

    @Composable
    fun selectedContentColor(): Color = when {
        isSkyBackdropActive() -> primaryContentColor()
        isDarkSurface() && hasDeepPrimaryContainer() -> WeatherYouTheme.colorScheme.onPrimaryContainer
        isDarkSurface() -> WeatherYouTheme.colorScheme.onSecondaryContainer
        else -> WeatherYouTheme.colorScheme.onPrimary
    }

    /** Some themes, like Mosque, have a bright primary container in dark mode. White clouds vanish on those. */
    @Composable
    private fun hasDeepPrimaryContainer(): Boolean =
        WeatherYouTheme.colorScheme.primaryContainer.luminance() < 0.3f

    /** Plain light cards, where the pale rain, wind and sun colours need darker versions. */
    @Composable
    internal fun isLightSurface(): Boolean = !isSkyBackdropActive() && !isDarkSurface()

    /** Read from the colours themselves, because TV treats the system theme as dark. */
    @Composable
    internal fun isDarkSurface(): Boolean = WeatherYouTheme.colorScheme.background.luminance() < 0.5f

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

/**
 * Formats a comma-separated location name into a clean primary city title and optional secondary
 * region subtitle, stripping empty and case-insensitive duplicate tokens.
 * Examples: `"São Paulo,São Paulo,Brazil"` -> `"São Paulo" to "Brazil"`, `"Tokyo"` -> `"Tokyo" to null`.
 */
fun formatExpressiveLocationName(rawName: String): Pair<String, String?> {
    val seen = HashSet<String>()
    val tokens = rawName
        .split(",")
        .map { it.trim() }
        .filter { token -> token.isNotEmpty() && seen.add(token.lowercase()) }
    if (tokens.isEmpty()) {
        return rawName.trim() to null
    }
    val primary = tokens.first()
    val secondary = tokens.drop(1).joinToString(", ").takeIf { it.isNotBlank() }
    return primary to secondary
}
