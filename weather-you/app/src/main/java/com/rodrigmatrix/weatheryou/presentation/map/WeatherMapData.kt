package com.rodrigmatrix.weatheryou.presentation.map

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import java.lang.ref.SoftReference
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/** The newest NOAA forecast for each map, downloaded once and kept on the device until it is outdated. */
internal object WeatherMapData {
    private const val TAG = "WeatherMap"
    private const val FOLDER = "weather_map"
    private val locks = MapLayer.entries.associateWith { Mutex() }
    private val memory = mutableMapOf<MapLayer, SoftReference<WeatherField>>()
    private val downloads = Semaphore(4)

    /** @throws IOException when there is no connection and nothing recent is stored. */
    suspend fun field(context: Context, layer: MapLayer): WeatherField = locks.getValue(layer).withLock {
        val now = System.currentTimeMillis() / ForecastRun.MILLIS_PER_HOUR
        val known = synchronized(memory) { memory[layer]?.get() }
        if (known != null && known.startEpochHour == now) return known
        val folder = File(context.applicationContext.cacheDir, FOLDER)
        withContext(Dispatchers.IO) { load(folder, layer, now) }
            .also { synchronized(memory) { memory[layer] = SoftReference(it) } }
    }

    private suspend fun load(folder: File, layer: MapLayer, now: Long): WeatherField {
        folder.mkdirs()
        var problem: IOException? = null
        for (run in ForecastRun.candidates(now)) {
            val steps = steps(layer, run, now)
            val isStored = steps.all { frameFile(folder, layer, run, it).exists() }
            try {
                if (isStored || problem == null && isComplete(layer, run, steps)) {
                    return build(folder, layer, run, steps, now).also { deleteOlder(folder, layer, run, steps) }
                }
            } catch (error: IOException) {
                // Without a connection an older forecast that is already stored still helps.
                problem = error
                Log.w(TAG, "$layer from ${run.date} ${run.hour} failed", error)
            }
        }
        throw problem ?: IOException("No recent forecast")
    }

    /** NOAA adds the hours of a new run one by one and not in order, so every needed hour is checked. */
    private suspend fun isComplete(layer: MapLayer, run: ForecastRun, steps: List<Int>): Boolean = coroutineScope {
        // The last hours usually arrive last, so most unfinished runs are found with one request.
        ForecastSource.isPublished(layer, run, steps.last()) && steps.dropLast(1)
            .map { step -> async { downloads.withPermit { ForecastSource.isPublished(layer, run, step) } } }
            .awaitAll()
            .all { it }
    }

    /** Hours after the start of [run] that surround the period the map shows. */
    private fun steps(layer: MapLayer, run: ForecastRun, now: Long): List<Int> {
        val each = layer.hoursPerFrame
        val current = (now - run.epochHour).toInt()
        val first = current - current % each
        val last = (current + FORECAST_HOURS + each - 1) / each * each
        // The very first hour has no rain rate, because rain is measured over time.
        return (first.coerceAtLeast(if (layer == MapLayer.Precipitation) 1 else 0)..last step each).toList()
    }

    private suspend fun build(
        folder: File,
        layer: MapLayer,
        run: ForecastRun,
        steps: List<Int>,
        now: Long,
    ): WeatherField = coroutineScope {
        val frames = steps.map { step ->
            async {
                stored(frameFile(folder, layer, run, step)) {
                    downloads.withPermit { GridEncoder.encode(layer, ForecastSource.download(layer, run, step)) }
                }
            }
        }.awaitAll()
        val travel = if (layer == MapLayer.Precipitation) {
            frames.indices.drop(1).map { index ->
                async(Dispatchers.Default) {
                    stored(File(folder, "${prefix(layer, run)}travel_${steps[index]}")) {
                        RainMotion.between(frames[index - 1].single(), frames[index].single()).toList()
                    }
                }
            }.awaitAll()
        } else {
            null
        }
        WeatherField(
            layer = layer,
            frames = frames.map { it.first() },
            startEpochHour = now,
            leadHours = (now - run.epochHour).toInt() - steps.first(),
            run = run,
            travel = travel?.let { all -> VectorFrames(all.map { it[0] }, all.map { it[1] }) },
            wind = if (layer == MapLayer.Wind) VectorFrames(frames.map { it[1] }, frames.map { it[2] }) else null,
        )
    }

    private fun prefix(layer: MapLayer, run: ForecastRun) = "${layer.name}_${run.epochHour}_"

    private fun frameFile(folder: File, layer: MapLayer, run: ForecastRun, step: Int) =
        File(folder, "${prefix(layer, run)}$step")

    private fun deleteOlder(folder: File, layer: MapLayer, run: ForecastRun, steps: List<Int>) {
        folder.listFiles { file -> file.name.startsWith("${layer.name}_") }.orEmpty().forEach { file ->
            val isCurrent = file.name.startsWith(prefix(layer, run)) &&
                (file.name.substringAfterLast('_').toIntOrNull() ?: -1) >= steps.first()
            if (!isCurrent) file.delete()
        }
    }

    private suspend fun stored(file: File, create: suspend () -> List<WeatherGrid>): List<WeatherGrid> {
        if (file.exists()) {
            try {
                return read(file)
            } catch (_: IOException) {
                file.delete()
            }
        }
        return create().also { write(file, it) }
    }

    private fun read(file: File): List<WeatherGrid> =
        DataInputStream(GZIPInputStream(file.inputStream()).buffered()).use { input ->
            List(input.readInt()) {
                val columns = input.readInt()
                val rows = input.readInt()
                WeatherGrid(columns, rows, ByteArray(columns * rows).also(input::readFully))
            }
        }

    /** Written under another name first, so a half written file is never read. */
    private fun write(file: File, grids: List<WeatherGrid>) {
        val unfinished = File(file.path + ".part")
        DataOutputStream(GZIPOutputStream(unfinished.outputStream()).buffered()).use { output ->
            output.writeInt(grids.size)
            grids.forEach {
                output.writeInt(it.columns)
                output.writeInt(it.rows)
                output.write(it.values)
            }
        }
        if (!unfinished.renameTo(file)) unfinished.delete()
    }
}