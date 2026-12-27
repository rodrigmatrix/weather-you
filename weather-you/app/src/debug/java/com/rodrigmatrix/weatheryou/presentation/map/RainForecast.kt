package com.rodrigmatrix.weatheryou.presentation.map

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.nio.IntBuffer
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

/** First hour of the bundled NOAA GFS sample: 27 December 2026, 00:00 UTC. */
internal const val SAMPLE_START_EPOCH_SECONDS = 1_798_329_600L
internal const val SAMPLE_HOURS = 12

private const val GRID_WIDTH = 1440
private const val GRID_HEIGHT = 721
private const val CELLS_PER_DEGREE = 4
private const val FLOW_STEP = 4
private const val FLOW_WIDTH = GRID_WIDTH / FLOW_STEP
private const val FLOW_HEIGHT = 181
private const val FLOW_SCALE = 10f
private const val FLOW_ZERO = 128

/** Hourly worldwide rain intensity, plus how far the rain travels between one hour and the next. */
internal class RainForecast private constructor(
    val hours: List<ByteArray>,
    val flowX: List<ByteArray>,
    val flowY: List<ByteArray>,
) {
    companion object {
        fun load(assets: AssetManager): RainForecast {
            val hours = List(SAMPLE_HOURS + 1) { index ->
                val pixels = assets.pixels("rain", index)
                ByteArray(pixels.size) { pixels[it].toByte() }
            }
            val flows = List(SAMPLE_HOURS) { index ->
                val pixels = assets.pixels("flow", index)
                ByteArray(pixels.size) { (pixels[it] shr 16).toByte() } to
                    ByteArray(pixels.size) { (pixels[it] shr 8).toByte() }
            }
            return RainForecast(hours, flows.map { it.first }, flows.map { it.second })
        }

        private fun AssetManager.pixels(name: String, index: Int): IntArray {
            val path = "weather_map/${name}_${index.toString().padStart(2, '0')}.png"
            val bitmap = open(path).use(BitmapFactory::decodeStream)
            return IntArray(bitmap.width * bitmap.height).also {
                bitmap.getPixels(it, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                bitmap.recycle()
            }
        }
    }
}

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
        fun longitude(x: Double) = x * 360.0 - 180.0

        fun latitude(y: Double) = Math.toDegrees(atan(sinh(PI * (1 - 2 * y))))

        fun x(longitude: Double) = (longitude + 180.0) / 360.0

        fun y(latitude: Double): Double {
            val radians = Math.toRadians(latitude.coerceIn(-85.0, 85.0))
            return (1 - ln(tan(PI / 4 + radians / 2)) / PI) / 2
        }
    }
}

/**
 * The forecast resampled for one [area], ready to be drawn at any moment between two hours.
 * Rain is pushed along its direction of travel instead of only fading from one hour to the next.
 */
internal class RainWindow private constructor(
    val area: MapArea,
    val width: Int,
    val height: Int,
    private val hours: List<ShortArray>,
    private val shiftX: List<FloatArray>,
    private val shiftY: List<FloatArray>,
) {
    private val pixels = IntArray(width * height)
    private val shiftColumns = shiftColumns(width)

    suspend fun draw(position: Float, target: Bitmap) = coroutineScope {
        val hour = position.toInt().coerceIn(0, SAMPLE_HOURS - 1)
        val progress = (position - hour).coerceIn(0f, 1f)
        val rowsPerBand = ceil(height / DRAW_BANDS.toFloat()).toInt()
        List(DRAW_BANDS) { band ->
            async {
                val end = minOf((band + 1) * rowsPerBand, height)
                for (y in band * rowsPerBand until end) drawRow(y, hour, progress)
            }
        }.awaitAll()
        target.copyPixelsFromBuffer(IntBuffer.wrap(pixels))
    }

    private fun drawRow(y: Int, hour: Int, progress: Float) {
        val from = hours[hour]
        val to = hours[hour + 1]
        val flowX = shiftX[hour]
        val flowY = shiftY[hour]
        val row = y / SHIFT_STEP
        val rowFraction = (y % SHIFT_STEP) / SHIFT_STEP.toFloat()
        for (x in 0 until width) {
            val column = x / SHIFT_STEP
            val columnFraction = (x % SHIFT_STEP) / SHIFT_STEP.toFloat()
            val index = row * shiftColumns + column
            val dx = flowX.blend(index, shiftColumns, columnFraction, rowFraction)
            val dy = flowY.blend(index, shiftColumns, columnFraction, rowFraction)
            val before = from.sample(x - dx * progress, y - dy * progress)
            val after = to.sample(x + dx * (1 - progress), y + dy * (1 - progress))
            pixels[y * width + x] = RainColors.pixels[(before + (after - before) * progress).toInt()]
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
        private const val LONG_SIDE = 720
        private const val DRAW_BANDS = 4
        private const val SHIFT_STEP = 8

        private fun shiftColumns(width: Int) = width / SHIFT_STEP + 2

        suspend fun create(forecast: RainForecast, area: MapArea): RainWindow = coroutineScope {
            val scale = LONG_SIDE / maxOf(area.width, area.height)
            val width = (area.width * scale).roundToInt().coerceAtLeast(2)
            val height = (area.height * scale).roundToInt().coerceAtLeast(2)
            val columns = CubicAxis(width) { x ->
                area.left * GRID_WIDTH + (x + 0.5) / width * area.width * GRID_WIDTH
            }
            val rows = CubicAxis(height) { y -> gridRow(area.top + (y + 0.5) / height * area.height) }
            val hours = forecast.hours.map { async { resample(it, columns, rows) } }
            val shifts = List(SAMPLE_HOURS) { index ->
                async { shifts(forecast, index, area, width, height) }
            }.awaitAll()
            RainWindow(area, width, height, hours.awaitAll(), shifts.map { it.first }, shifts.map { it.second })
        }

        private fun gridRow(mercatorY: Double) = (90.0 - MapArea.latitude(mercatorY)) * CELLS_PER_DEGREE

        private fun resample(source: ByteArray, columns: CubicAxis, rows: CubicAxis): ShortArray {
            val result = ShortArray(columns.size * rows.size)
            val first = columns.start.first()
            val line = FloatArray(columns.start.last() - first + 4)
            for (y in 0 until rows.size) {
                line.fill(0f)
                for (tap in 0 until 4) {
                    val weight = rows.weights[y * 4 + tap]
                    val offset = (rows.start[y] + tap).coerceIn(0, GRID_HEIGHT - 1) * GRID_WIDTH
                    for (i in line.indices) {
                        line[i] += weight * (source[offset + (first + i).mod(GRID_WIDTH)].toInt() and 0xFF)
                    }
                }
                for (x in 0 until columns.size) {
                    val start = columns.start[x] - first
                    var value = 0f
                    for (tap in 0 until 4) value += line[start + tap] * columns.weights[x * 4 + tap]
                    result[y * columns.size + x] = (value * RainColors.LEVELS_PER_STEP).toInt().toShort()
                }
            }
            return result
        }

        private fun shifts(
            forecast: RainForecast,
            index: Int,
            area: MapArea,
            width: Int,
            height: Int,
        ): Pair<FloatArray, FloatArray> {
            val columns = shiftColumns(width)
            val rows = height / SHIFT_STEP + 2
            val shiftX = FloatArray(columns * rows)
            val shiftY = FloatArray(columns * rows)
            val pixelsPerColumn = width / (area.width * GRID_WIDTH)
            for (row in 0 until rows) {
                val mercatorY = area.top + row * SHIFT_STEP / height.toDouble() * area.height
                val gridY = gridRow(mercatorY)
                val pixelsPerRow = height / area.height * (MapArea.y(MapArea.latitude(mercatorY) - 0.125) -
                    MapArea.y(MapArea.latitude(mercatorY) + 0.125))
                for (column in 0 until columns) {
                    val gridX = (area.left + column * SHIFT_STEP / width.toDouble() * area.width) * GRID_WIDTH
                    val target = row * columns + column
                    shiftX[target] = forecast.flowX[index].flowAt(gridX, gridY) * pixelsPerColumn.toFloat()
                    shiftY[target] = forecast.flowY[index].flowAt(gridX, gridY) * pixelsPerRow.toFloat()
                }
            }
            return shiftX to shiftY
        }

        private fun ByteArray.flowAt(gridX: Double, gridY: Double): Float {
            val x = gridX / FLOW_STEP
            val y = (gridY / FLOW_STEP).coerceIn(0.0, FLOW_HEIGHT - 1.001)
            val left = floor(x).toInt()
            val top = y.toInt()
            val fx = (x - left).toFloat()
            val fy = (y - top).toFloat()
            fun at(column: Int, row: Int) =
                ((this[row * FLOW_WIDTH + column.mod(FLOW_WIDTH)].toInt() and 0xFF) - FLOW_ZERO) / FLOW_SCALE
            val upper = at(left, top) * (1 - fx) + at(left + 1, top) * fx
            val lower = at(left, top + 1) * (1 - fx) + at(left + 1, top + 1) * fx
            return upper * (1 - fy) + lower * fy
        }
    }
}

/** Smooth (cubic B-spline) weights that hide the 25 km squares of the source grid. */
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