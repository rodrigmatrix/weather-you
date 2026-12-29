package com.rodrigmatrix.weatheryou.presentation.map

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** Colour ramp over the stored map values (0 to 255). */
internal class MapPalette(private val stops: List<Pair<Float, Color>>) {

    /** Premultiplied colours in the byte order of an ARGB_8888 bitmap. */
    val pixels: IntArray by lazy {
        IntArray(256 * LEVELS_PER_STEP) { level ->
            val color = colorAt(level.toFloat() / LEVELS_PER_STEP)
            val alpha = color.alpha
            fun channel(value: Float) = (value * alpha * 255 + 0.5f).toInt()
            channel(color.red) or (channel(color.green) shl 8) or (channel(color.blue) shl 16) or
                ((alpha * 255 + 0.5f).toInt() shl 24)
        }
    }

    fun colorAt(value: Float): Color {
        if (value <= stops.first().first) return stops.first().second
        if (value >= stops.last().first) return stops.last().second
        val next = stops.indexOfFirst { it.first >= value }
        val (startValue, startColor) = stops[next - 1]
        val (endValue, endColor) = stops[next]
        return lerp(startColor, endColor, (value - startValue) / (endValue - startValue))
    }

    /** Solid colours from [from] to [to], for legends. */
    fun gradient(from: Float, to: Float, steps: Int = 12): List<Color> =
        List(steps) { colorAt(from + (to - from) * it / (steps - 1)).copy(alpha = 1f) }

    companion object {
        /** Extra precision kept between the 256 stored steps, so gradients stay smooth. */
        const val LEVELS_PER_STEP = 16
    }
}

internal object MapPalettes {

    val precipitation = MapPalette(
        listOf(
            25f to Color(0x003C8CB4),
            38f to Color(0x8C2F86B8),
            59f to Color(0xE02448E0),
            94f to Color(0xE65A35D6),
            128f to Color(0xEBA541C0),
            163f to Color(0xF0F08A3C),
            201f to Color(0xF5FAE632),
            255f to Color(0xFAFFFFFF),
        ),
    )

    val temperature = MapPalette(
        listOf(
            -50.0 to Color(0xD93B1A6B),
            -30.0 to Color(0xD95B2FB0),
            -15.0 to Color(0xD92F3FCB),
            -4.0 to Color(0xD92C74E0),
            4.0 to Color(0xD92FA6DC),
            11.0 to Color(0xD93FC1AE),
            17.0 to Color(0xD9A3CF5B),
            22.0 to Color(0xD9F2CB45),
            27.0 to Color(0xD9F29A2E),
            32.0 to Color(0xD9E65A22),
            39.0 to Color(0xD9C42420),
            50.0 to Color(0xD9761324),
        ).map { MapValues.fromCelsius(it.first) to it.second },
    )

    val wind = MapPalette(
        listOf(
            0.0 to Color(0xD90F3F73),
            15.0 to Color(0xD9155E9E),
            35.0 to Color(0xD91C86C4),
            60.0 to Color(0xD93DB6D9),
            85.0 to Color(0xD98A8CE8),
            120.0 to Color(0xD9D783E0),
        ).map { MapValues.fromKmh(it.first) to it.second },
    )

    val airQuality = MapPalette(
        listOf(
            0.0 to Color(0xA64DB6AC),
            35.0 to Color(0xB34CB050),
            75.0 to Color(0xC7F0D23C),
            125.0 to Color(0xCCF08C32),
            175.0 to Color(0xD1DE3C3C),
            250.0 to Color(0xD98E3FA8),
            400.0 to Color(0xE06B1530),
        ).map { MapValues.fromAqi(it.first) to it.second },
    )
}