package com.rodrigmatrix.weatheryou.presentation.map

import android.content.Context
import android.content.res.AssetManager
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.lang.ref.SoftReference
import kotlin.math.floor

/** First hour of the bundled NOAA sample: 27 December 2026, 00:00 UTC. */
internal const val SAMPLE_START_EPOCH_SECONDS = 1_798_329_600L
internal const val SAMPLE_HOURS = 12

/** A worldwide grid of values from 0 to 255, starting at 180 degrees west and 90 degrees north. */
internal class WeatherGrid(val columns: Int, val rows: Int, private val values: ByteArray) {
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
    /** How far rain travels until the next frame, used to push it along instead of only fading. */
    val travel: VectorFrames? = null,
    /** Wind direction and strength, used for the moving streaks. */
    val wind: VectorFrames? = null,
) {
    fun frame(position: Float) = (position / layer.hoursPerFrame).toInt().coerceIn(0, frames.size - 2)

    fun progress(position: Float) = (position / layer.hoursPerFrame - frame(position)).coerceIn(0f, 1f)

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
        private const val WIND_SCALE = 3f
    }
}

/** Loads the bundled sample. A live version would download the same pictures instead. */
internal object WeatherMapData {
    private val mutex = Mutex()
    private val cache = mutableMapOf<MapLayer, SoftReference<WeatherField>>()

    suspend fun field(context: Context, layer: MapLayer): WeatherField = mutex.withLock {
        cache[layer]?.get() ?: withContext(Dispatchers.IO) {
            load(context.applicationContext.assets, layer)
        }.also { cache[layer] = SoftReference(it) }
    }

    private fun load(assets: AssetManager, layer: MapLayer): WeatherField {
        val pictures = List(SAMPLE_HOURS / layer.hoursPerFrame + 1) { assets.picture(layer.assetName, it) }
        return when (layer) {
            MapLayer.Wind -> WeatherField(
                layer = layer,
                frames = pictures.map { it.channel(0) },
                wind = VectorFrames(pictures.map { it.channel(16) }, pictures.map { it.channel(8) }),
            )
            MapLayer.Precipitation -> {
                val travel = List(SAMPLE_HOURS) { assets.picture("flow", it) }
                WeatherField(
                    layer = layer,
                    frames = pictures.map { it.channel(0) },
                    travel = VectorFrames(travel.map { it.channel(16) }, travel.map { it.channel(8) }),
                )
            }
            else -> WeatherField(layer, pictures.map { it.channel(0) })
        }
    }

    private class Picture(val width: Int, val height: Int, val pixels: IntArray) {
        fun channel(shift: Int) =
            WeatherGrid(width, height, ByteArray(pixels.size) { (pixels[it] shr shift).toByte() })
    }

    private fun AssetManager.picture(name: String, index: Int): Picture {
        val path = "weather_map/${name}_${index.toString().padStart(2, '0')}.png"
        val bitmap = open(path).use(BitmapFactory::decodeStream)
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        return Picture(bitmap.width, bitmap.height, pixels).also { bitmap.recycle() }
    }
}