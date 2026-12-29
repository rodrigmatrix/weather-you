package com.rodrigmatrix.weatheryou.presentation.map

import kotlin.math.floor

/** How far ahead the maps look. */
internal const val FORECAST_HOURS = 12

/** A worldwide grid of values from 0 to 255, starting at 180 degrees west and 90 degrees north. */
internal class WeatherGrid(val columns: Int, val rows: Int, val values: ByteArray) {
    val cellsPerDegree = columns / 360.0

    fun raw(column: Int, row: Int): Int =
        values[row.coerceIn(0, rows - 1) * columns + column.mod(columns)].toInt() and 0xFF

    /** Value between grid points. [x] is the Web Mercator position, [row] a grid row. */
    fun at(x: Double, row: Double): Float {
        val gridX = x * columns
        val left = floor(gridX).toInt()
        val top = floor(row).toInt()
        val fx = (gridX - left).toFloat()
        val fy = (row - top).toFloat()
        val upper = raw(left, top) * (1 - fx) + raw(left + 1, top) * fx
        val lower = raw(left, top + 1) * (1 - fx) + raw(left + 1, top + 1) * fx
        return upper * (1 - fy) + lower * fy
    }

    fun row(mercatorY: Double) = (90.0 - MapArea.latitude(mercatorY)) * cellsPerDegree
}

/** East and south movement, one grid per frame. */
internal class VectorFrames(val x: List<WeatherGrid>, val y: List<WeatherGrid>)

/** Everything one map layer needs: values over time and, when known, how they move. */
internal class WeatherField(
    val layer: MapLayer,
    val frames: List<WeatherGrid>,
    /** Current hour, where position 0 is. In hours since 1970. */
    val startEpochHour: Long,
    /** How many hours before [startEpochHour] the first frame is. */
    private val leadHours: Int,
    val run: ForecastRun,
    /** How far rain travels until the next frame, used to push it along instead of only fading. */
    val travel: VectorFrames? = null,
    /** Wind direction and strength, used for the moving streaks. */
    val wind: VectorFrames? = null,
) {
    fun frame(position: Float) =
        ((position + leadHours) / layer.hoursPerFrame).toInt().coerceIn(0, frames.size - 2)

    fun progress(position: Float) =
        ((position + leadHours) / layer.hoursPerFrame - frame(position)).coerceIn(0f, 1f)

    fun valueAt(latitude: Double, longitude: Double, position: Float): Float =
        frames.valueAt(MapArea.x(longitude), MapArea.y(latitude), position)

    /** Wind blowing towards the east and south, in metres per second. */
    fun windAt(x: Double, y: Double, position: Float, result: FloatArray) {
        val vectors = wind ?: return
        result[0] = (vectors.x.valueAt(x, y, position) - VECTOR_ZERO) / WIND_SCALE
        result[1] = -(vectors.y.valueAt(x, y, position) - VECTOR_ZERO) / WIND_SCALE
    }

    private fun List<WeatherGrid>.valueAt(x: Double, y: Double, position: Float): Float {
        val index = frame(position)
        val row = this[index].row(y)
        val before = this[index].at(x, row)
        return before + (this[index + 1].at(x, row) - before) * progress(position)
    }

    companion object {
        const val VECTOR_ZERO = 128f
        const val TRAVEL_SCALE = 10f
        const val WIND_SCALE = 3f
    }
}
