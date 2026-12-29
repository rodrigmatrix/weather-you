package com.rodrigmatrix.weatheryou.components.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** Colours of one metric card. */
data class ExpressiveMetricColors(
    val container: Color,
    val border: Color,
    val content: Color,
    val muted: Color,
    /** Icon, gauge and highlighted value. */
    val accent: Color,
    val track: Color,
)

internal data class MetricTones(val container: Color, val content: Color, val accent: Color)

/** Colour family of each metric card, so a metric can be found by its colour. */
enum class ExpressiveMetric(internal val light: MetricTones, internal val dark: MetricTones) {
    UvIndex(
        light = MetricTones(Color(0xFFFFDF8A), Color(0xFF3D2A00), Color(0xFF8A5000)),
        dark = MetricTones(Color(0xFF463200), Color(0xFFFFE7AE), Color(0xFFFFC02E)),
    ),
    Wind(
        light = MetricTones(Color(0xFFA6F0DC), Color(0xFF00382D), Color(0xFF00705C)),
        dark = MetricTones(Color(0xFF00423A), Color(0xFFB4F5E5), Color(0xFF3FE0C0)),
    ),
    SunriseSunset(
        light = MetricTones(Color(0xFFFFD1E1), Color(0xFF4A0A28), Color(0xFFA82A62)),
        dark = MetricTones(Color(0xFF571A38), Color(0xFFFFD9E6), Color(0xFFFF9CC2)),
    ),
    Humidity(
        light = MetricTones(Color(0xFFB5DEFF), Color(0xFF00304F), Color(0xFF0062A1)),
        dark = MetricTones(Color(0xFF063E66), Color(0xFFD0E8FF), Color(0xFF67C3F3)),
    ),
    Pressure(
        light = MetricTones(Color(0xFFE2D4FF), Color(0xFF2B1260), Color(0xFF6B3FD1)),
        dark = MetricTones(Color(0xFF3A2470), Color(0xFFE9DEFF), Color(0xFFBFA0FF)),
    ),
    Visibility(
        light = MetricTones(Color(0xFFCDEFB0), Color(0xFF16350A), Color(0xFF3D6B1B)),
        dark = MetricTones(Color(0xFF27450F), Color(0xFFD9F5BF), Color(0xFFA2D977)),
    ),
    FeelsLike(
        light = MetricTones(Color(0xFFFFD0C2), Color(0xFF4A1405), Color(0xFFB03210)),
        dark = MetricTones(Color(0xFF5A2113), Color(0xFFFFDCD1), Color(0xFFFF9A7A)),
    ),
    Precipitation(
        light = MetricTones(Color(0xFFB4E9F5), Color(0xFF00343F), Color(0xFF006780)),
        dark = MetricTones(Color(0xFF0A4452), Color(0xFFC5EEFA), Color(0xFF5FD3EE)),
    ),
    CloudCover(
        light = MetricTones(Color(0xFFC6D9FF), Color(0xFF10234F), Color(0xFF3557B7)),
        dark = MetricTones(Color(0xFF1F3A70), Color(0xFFDCE5FF), Color(0xFF9DB8FF)),
    ),
    Moon(
        light = MetricTones(Color(0xFFD3D6FF), Color(0xFF15174F), Color(0xFF4348B8)),
        dark = MetricTones(Color(0xFF2A2D70), Color(0xFFE0E1FF), Color(0xFFB5B9FF)),
    ),
}

/**
 * Over the sky the cards stay glass and only the accent is coloured. On plain surfaces the whole card
 * takes the colour of its metric.
 */
@Composable
fun expressiveMetricColors(metric: ExpressiveMetric): ExpressiveMetricColors {
    val tokens = WeatherYouExpressiveTokens
    if (tokens.isSkyBackdropActive()) {
        return ExpressiveMetricColors(
            container = tokens.cardContainerColor(),
            border = tokens.cardBorderColor(),
            content = tokens.primaryContentColor(),
            muted = tokens.mutedContentColor(),
            accent = metric.dark.accent,
            track = tokens.trackColor(),
        )
    }
    val tones = if (tokens.isDarkSurface()) metric.dark else metric.light
    // The Default theme was designed together with these colours. Other themes pull them toward their own cards.
    val themeShift = if (WeatherYouTheme.colorMode == ColorMode.Default) 0f else THEME_SHIFT
    val content = animateColor(tones.content)
    return ExpressiveMetricColors(
        container = animateColor(lerp(tones.container, WeatherYouTheme.colorScheme.surfaceContainer, themeShift)),
        border = Color.Transparent,
        content = content,
        muted = content.copy(alpha = 0.86f),
        accent = animateColor(tones.accent),
        track = content.copy(alpha = 0.16f),
    )
}

private const val THEME_SHIFT = 0.12f
