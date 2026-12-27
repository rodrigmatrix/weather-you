package com.rodrigmatrix.weatheryou.presentation.map

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

internal object RainColors {

    /** Extra precision kept between the 256 stored steps, so gradients stay smooth. */
    const val LEVELS_PER_STEP = 16

    private val stops = listOf(
        0.10f to Color(0x003C8CB4),
        0.15f to Color(0x8C2F86B8),
        0.23f to Color(0xE02448E0),
        0.37f to Color(0xE65A35D6),
        0.50f to Color(0xEBA541C0),
        0.64f to Color(0xF0F08A3C),
        0.79f to Color(0xF5FAE632),
        1.00f to Color(0xFAFFFFFF),
    )

    /** Light to extreme, for the legend. */
    val legend: List<Color> = stops.drop(2).map { it.second.copy(alpha = 1f) }

    /** Premultiplied colours in the byte order of an ARGB_8888 bitmap. */
    val pixels: IntArray = IntArray(256 * LEVELS_PER_STEP) { level ->
        val color = colorAt(level / (256f * LEVELS_PER_STEP - 1))
        val alpha = color.alpha
        fun channel(value: Float) = (value * alpha * 255 + 0.5f).toInt()
        channel(color.red) or (channel(color.green) shl 8) or (channel(color.blue) shl 16) or
            ((alpha * 255 + 0.5f).toInt() shl 24)
    }

    private fun colorAt(value: Float): Color {
        if (value <= stops.first().first) return Color.Transparent
        val next = stops.indexOfFirst { it.first >= value }
        val (startValue, startColor) = stops[next - 1]
        val (endValue, endColor) = stops[next]
        return lerp(startColor, endColor, (value - startValue) / (endValue - startValue))
    }
}