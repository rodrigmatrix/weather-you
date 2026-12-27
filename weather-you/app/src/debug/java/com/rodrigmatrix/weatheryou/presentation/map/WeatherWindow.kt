package com.rodrigmatrix.weatheryou.presentation.map

import android.graphics.Bitmap
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.nio.IntBuffer
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

/** A rectangle of the map in Web Mercator units, where the whole world is 1 by 1. */
internal data class MapArea(val left: Double, val top: Double, val width: Double, val height: Double) {

    fun contains(other: MapArea) = other.left >= left && other.top >= top &&
        other.left + other.width <= left + width && other.top + other.height <= top + height

    fun expanded(fraction: Double): MapArea {
        val newTop = (top - height * fraction).coerceAtLeast(0.0)
        val newBottom = (top + height * (1 + fraction)).coerceAtMost(1.0)
        return MapArea(left - width * fraction, newTop, width * (1 + 2 * fraction), newBottom - newTop)
    }

    companion object {
        private const val WORLD_DP = 512.0

        /** What a map of [widthDp] by [heightDp] shows when centred on a place. */
        fun around(latitude: Double, longitude: Double, zoom: Double, widthDp: Double, heightDp: Double): MapArea {
            val world = WORLD_DP * 2.0.pow(zoom)
            val width = widthDp / world
            val height = heightDp / world
            return MapArea(x(longitude) - width / 2, y(latitude) - height / 2, width, height)
        }

        fun longitude(x: Double) = x * 360.0 - 180.0

        fun latitude(y: Double) = Math.toDegrees(atan(sinh(PI * (1 - 2 * y))))

        fun x(longitude: Double) = (longitude + 180.0) / 360.0

        fun y(latitude: Double): Double {
            val radians = Math.toRadians(latitude.coerceIn(-85.0, 85.0))
            return (1 - ln(tan(PI / 4 + radians / 2)) / PI) / 2
        }
    }
}

/** A [field] resampled for one [area], ready to be drawn at any moment of the forecast. */
internal class WeatherWindow private constructor(
    val field: WeatherField,
    val area: MapArea,
    val width: Int,
    val height: Int,
    private val frames: List<ShortArray>,
    private val shiftX: List<FloatArray>?,
    private val shiftY: List<FloatArray>?,
) {
    private val pixels = IntArray(width * height)
    private val shiftColumns = shiftColumns(width)
    private val colors = field.layer.palette.pixels

    suspend fun draw(position: Float, target: Bitmap) = coroutineScope {
        val frame = field.frame(position)
        val progress = field.progress(position)
        val rowsPerBand = ceil(height / DRAW_BANDS.toFloat()).toInt()
        List(DRAW_BANDS) { band ->
            async {
                val end = minOf((band + 1) * rowsPerBand, height)
                for (y in band * rowsPerBand until end) {
                    if (shiftX == null || shiftY == null) {
                        fadeRow(y, frame, progress)
                    } else {
                        travelRow(y, frame, progress, shiftX[frame], shiftY[frame])
                    }
                }
            }
        }.awaitAll()
        target.copyPixelsFromBuffer(IntBuffer.wrap(pixels))
    }

    private fun fadeRow(y: Int, frame: Int, progress: Float) {
        val from = frames[frame]
        val to = frames[frame + 1]
        for (index in y * width until (y + 1) * width) {
            pixels[index] = colors[(from[index] + (to[index] - from[index]) * progress).toInt()]
        }
    }

    private fun travelRow(y: Int, frame: Int, progress: Float, travelX: FloatArray, travelY: FloatArray) {
        val from = frames[frame]
        val to = frames[frame + 1]
        val row = y / SHIFT_STEP
        val rowFraction = (y % SHIFT_STEP) / SHIFT_STEP.toFloat()
        for (x in 0 until width) {
            val column = x / SHIFT_STEP
            val columnFraction = (x % SHIFT_STEP) / SHIFT_STEP.toFloat()
            val index = row * shiftColumns + column
            val dx = travelX.blend(index, shiftColumns, columnFraction, rowFraction)
            val dy = travelY.blend(index, shiftColumns, columnFraction, rowFraction)
            val before = from.sample(x - dx * progress, y - dy * progress)
            val after = to.sample(x + dx * (1 - progress), y + dy * (1 - progress))
            pixels[y * width + x] = colors[(before + (after - before) * progress).toInt()]
        }
    }

    private fun FloatArray.blend(index: Int, stride: Int, fx: Float, fy: Float): Float {
        val top = this[index] + (this[index + 1] - this[index]) * fx
        val bottom = this[index + stride] + (this[index + stride + 1] - this[index + stride]) * fx
        return top + (bottom - top) * fy
    }

    private fun ShortArray.sample(x: Float, y: Float): Float {
        val safeX = x.coerceIn(0f, width - 1.01f)
        val safeY = y.coerceIn(0f, height - 1.01f)
        val left = safeX.toInt()
        val top = safeY.toInt()
        val fx = safeX - left
        val index = top * width + left
        val upper = this[index] + (this[index + 1] - this[index]) * fx
        val lower = this[index + width] + (this[index + width + 1] - this[index + width]) * fx
        return upper + (lower - upper) * (safeY - top)
    }

    companion object {
        const val LONG_SIDE = 720
        private const val DRAW_BANDS = 4
        private const val SHIFT_STEP = 8

        private fun shiftColumns(width: Int) = width / SHIFT_STEP + 2

        suspend fun create(
            field: WeatherField,
            area: MapArea,
            longSide: Int = LONG_SIDE,
        ): WeatherWindow = coroutineScope {
            val scale = longSide / maxOf(area.width, area.height)
            val width = (area.width * scale).roundToInt().coerceAtLeast(2)
            val height = (area.height * scale).roundToInt().coerceAtLeast(2)
            val grid = field.frames.first()
            val columns = CubicAxis(width) { x -> (area.left + (x + 0.5) / width * area.width) * grid.columns }
            val rows = CubicAxis(height) { y -> grid.row(area.top + (y + 0.5) / height * area.height) }
            val frames = field.frames.map { async { resample(it, columns, rows) } }
            val shifts = field.travel?.let { travel ->
                travel.x.indices.map { index ->
                    async { shifts(travel.x[index], travel.y[index], grid, area, width, height) }
                }.awaitAll()
            }
            WeatherWindow(
                field, area, width, height, frames.awaitAll(), shifts?.map { it.first }, shifts?.map { it.second },
            )
        }

        private fun resample(source: WeatherGrid, columns: CubicAxis, rows: CubicAxis): ShortArray {
            val result = ShortArray(columns.size * rows.size)
            val first = columns.start.first()
            val line = FloatArray(columns.start.last() - first + 4)
            for (y in 0 until rows.size) {
                line.fill(0f)
                for (tap in 0 until 4) {
                    val weight = rows.weights[y * 4 + tap]
                    val row = rows.start[y] + tap
                    for (i in line.indices) line[i] += weight * source.raw(first + i, row)
                }
                for (x in 0 until columns.size) {
                    val start = columns.start[x] - first
                    var value = 0f
                    for (tap in 0 until 4) value += line[start + tap] * columns.weights[x * 4 + tap]
                    result[y * columns.size + x] = (value * MapPalette.LEVELS_PER_STEP).toInt().toShort()
                }
            }
            return result
        }

        /** Converts movement from cells of the value [grid] to pixels of this window. */
        private fun shifts(
            travelX: WeatherGrid,
            travelY: WeatherGrid,
            grid: WeatherGrid,
            area: MapArea,
            width: Int,
            height: Int,
        ): Pair<FloatArray, FloatArray> {
            val columns = shiftColumns(width)
            val rows = height / SHIFT_STEP + 2
            val shiftX = FloatArray(columns * rows)
            val shiftY = FloatArray(columns * rows)
            val pixelsPerColumn = (width / (area.width * grid.columns)).toFloat()
            val halfCell = 0.5 / grid.cellsPerDegree
            fun cells(source: WeatherGrid, x: Double, row: Double) =
                (source.at(x, row) - WeatherField.VECTOR_ZERO) / WeatherField.TRAVEL_SCALE
            for (row in 0 until rows) {
                val mercatorY = area.top + row * SHIFT_STEP / height.toDouble() * area.height
                val travelRow = travelX.row(mercatorY)
                val latitude = MapArea.latitude(mercatorY)
                val pixelsPerRow = (height / area.height *
                    (MapArea.y(latitude - halfCell) - MapArea.y(latitude + halfCell))).toFloat()
                for (column in 0 until columns) {
                    val x = area.left + column * SHIFT_STEP / width.toDouble() * area.width
                    val target = row * columns + column
                    shiftX[target] = cells(travelX, x, travelRow) * pixelsPerColumn
                    shiftY[target] = cells(travelY, x, travelRow) * pixelsPerRow
                }
            }
            return shiftX to shiftY
        }
    }
}

/** Smooth (cubic B-spline) weights that hide the squares of the source grid. */
private class CubicAxis(val size: Int, position: (Int) -> Double) {
    val start = IntArray(size)
    val weights = FloatArray(size * 4)

    init {
        for (i in 0 until size) {
            val exact = position(i)
            val base = floor(exact).toInt()
            val t = (exact - base).toFloat()
            start[i] = base - 1
            weights[i * 4] = (1 - t) * (1 - t) * (1 - t) / 6
            weights[i * 4 + 1] = (3 * t * t * t - 6 * t * t + 4) / 6
            weights[i * 4 + 2] = (-3 * t * t * t + 3 * t * t + 3 * t + 1) / 6
            weights[i * 4 + 3] = t * t * t / 6
        }
    }
}