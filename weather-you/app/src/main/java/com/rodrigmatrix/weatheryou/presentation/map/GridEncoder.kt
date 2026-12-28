package com.rodrigmatrix.weatheryou.presentation.map

import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.roundToInt

/** Turns raw forecast values into the compact 0 to 255 grids the map draws. */
internal object GridEncoder {
    private val particleSteps = floatArrayOf(0f, 9f, 35.4f, 55.4f, 125.4f, 225.4f, 325.4f)
    private val aqiSteps = floatArrayOf(0f, 50f, 100f, 150f, 200f, 300f, 500f)
    private const val HEAVIEST_RAIN = 50.0

    /** Wind gives speed, eastward and northward movement. The other layers give one grid. */
    fun encode(layer: MapLayer, parts: List<GribGrid>): List<WeatherGrid> {
        val source = parts.first()
        return when (layer) {
            MapLayer.Precipitation -> {
                val scale = 255 / ln(1 + HEAVIEST_RAIN / 0.1)
                val rain = softened(source)
                listOf(source.grid { (ln(1 + rain[it].coerceAtLeast(0f) * 3600 / 0.1) * scale).toFloat() })
            }
            MapLayer.Temperature -> listOf(source.grid { MapValues.fromCelsius(source.values[it] - 273.15) })
            MapLayer.Wind -> {
                val east = source.values
                val north = parts[1].values
                listOf(
                    source.grid { hypot(east[it], north[it]) * 5 },
                    source.grid { east[it] * WeatherField.WIND_SCALE + WeatherField.VECTOR_ZERO },
                    source.grid { north[it] * WeatherField.WIND_SCALE + WeatherField.VECTOR_ZERO },
                )
            }
            MapLayer.AirQuality -> listOf(source.grid { MapValues.fromAqi(aqi(source.values[it]).toDouble()) })
        }
    }

    /** Moves the first column from the prime meridian to 180 degrees west. */
    private inline fun GribGrid.grid(value: (Int) -> Float): WeatherGrid {
        val bytes = ByteArray(values.size)
        val half = columns / 2
        for (row in 0 until rows) for (column in 0 until columns) {
            val from = row * columns + (column + half) % columns
            bytes[row * columns + column] = value(from).roundToInt().coerceIn(0, 255).toByte()
        }
        return WeatherGrid(columns, rows, bytes)
    }

    /** Rounds off single wet cells, which would look like confetti on the map. */
    private fun softened(source: GribGrid): FloatArray {
        val columns = source.columns
        val across = FloatArray(source.values.size)
        for (row in 0 until source.rows) for (column in 0 until columns) {
            val start = row * columns
            across[start + column] = source.values[start + column] * MIDDLE +
                (source.values[start + (column + 1) % columns] +
                    source.values[start + (column + columns - 1) % columns]) * SIDE
        }
        return FloatArray(across.size) { index ->
            val above = if (index >= columns) index - columns else index
            val below = if (index + columns < across.size) index + columns else index
            across[index] * MIDDLE + (across[above] + across[below]) * SIDE
        }
    }

    private fun aqi(particles: Float): Float {
        if (particles <= 0) return 0f
        val step = particleSteps.indexOfFirst { it >= particles }
        if (step < 0) return aqiSteps.last()
        val fraction = (particles - particleSteps[step - 1]) / (particleSteps[step] - particleSteps[step - 1])
        return aqiSteps[step - 1] + (aqiSteps[step] - aqiSteps[step - 1]) * fraction
    }

    private const val MIDDLE = 0.58f
    private const val SIDE = 0.21f
}