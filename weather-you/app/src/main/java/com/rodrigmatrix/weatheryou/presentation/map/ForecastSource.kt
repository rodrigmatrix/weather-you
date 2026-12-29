package com.rodrigmatrix.weatheryou.presentation.map

import java.io.FileNotFoundException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Start of a NOAA forecast calculation, in hours since 1970. A new one starts every six hours. */
@JvmInline
internal value class ForecastRun(val epochHour: Long) {
    val date: String get() = format("yyyyMMdd")
    val hour: String get() = format("HH")

    private fun format(pattern: String) = SimpleDateFormat(pattern, Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(epochHour * MILLIS_PER_HOUR))

    companion object {
        const val MILLIS_PER_HOUR = 3_600_000L
        private const val HOURS_BETWEEN = 6

        /** Newest first. A run is published a few hours after it starts, so older ones are the fallback. */
        fun candidates(nowEpochHour: Long): List<ForecastRun> {
            val newest = nowEpochHour - nowEpochHour % HOURS_BETWEEN
            return List(5) { ForecastRun(newest - it * HOURS_BETWEEN) }
        }
    }
}

/**
 * Public forecast files from NOAA. They are free to use, need no account and hold the whole world, so
 * requests never say which place the user is looking at.
 */
internal object ForecastSource {
    private const val GFS = "https://noaa-gfs-bdp-pds.s3.amazonaws.com"
    private const val GEFS = "https://noaa-gefs-pds.s3.amazonaws.com"
    private const val TIMEOUT_MILLIS = 20_000
    private const val LARGEST_PART = 4_000_000L

    /** The values each map needs from a forecast file, as named in its index. */
    private fun parts(layer: MapLayer): List<Regex> = when (layer) {
        MapLayer.Precipitation -> listOf(Regex(":PRATE:surface:\\d+ hour fcst:"))
        MapLayer.Temperature -> listOf(Regex(":TMP:2 m above ground:"))
        MapLayer.Wind -> listOf(Regex(":UGRD:10 m above ground:"), Regex(":VGRD:10 m above ground:"))
        MapLayer.AirQuality -> listOf(Regex(":PMTF:surface:.*aerosol=Total aerosol:"))
    }

    private fun url(layer: MapLayer, run: ForecastRun, step: Int): String {
        val hour = run.hour
        val number = step.toString().padStart(3, '0')
        return when (layer) {
            MapLayer.AirQuality ->
                "$GEFS/gefs.${run.date}/$hour/chem/pgrb2ap25/gefs.chem.t${hour}z.a2d_0p25.f$number.grib2"
            // Wind is smooth enough for the half degree files, which are three times smaller.
            MapLayer.Wind -> "$GFS/gfs.${run.date}/$hour/atmos/gfs.t${hour}z.pgrb2.0p50.f$number"
            else -> "$GFS/gfs.${run.date}/$hour/atmos/gfs.t${hour}z.pgrb2.0p25.f$number"
        }
    }

    fun isPublished(layer: MapLayer, run: ForecastRun, step: Int): Boolean {
        val connection = open(url(layer, run, step) + ".idx")
        return try {
            connection.requestMethod = "HEAD"
            when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> true
                HttpURLConnection.HTTP_NOT_FOUND, HttpURLConnection.HTTP_FORBIDDEN -> false
                else -> throw IOException("Forecast server answered $code")
            }
        } finally {
            connection.disconnect()
        }
    }

    /** Downloads only the needed parts of a forecast file that is several hundred megabytes long. */
    fun download(layer: MapLayer, run: ForecastRun, step: Int): List<GribGrid> {
        val url = url(layer, run, step)
        val index = read(open("$url.idx")).decodeToString().trim().lines()
        return parts(layer).map { part ->
            val line = index.indexOfFirst(part::containsMatchIn)
            if (line < 0 || line == index.lastIndex && layer != MapLayer.AirQuality) {
                throw FileNotFoundException("Forecast file has no $part")
            }
            val start = index.offset(line)
            val end = if (line == index.lastIndex) null else index.offset(line + 1) - 1
            if (end != null && end - start !in 0..LARGEST_PART) throw IOException("Unexpected part size")
            val connection = open(url)
            connection.setRequestProperty("Range", "bytes=$start-${end ?: ""}")
            GribDecoder.decode(read(connection, HttpURLConnection.HTTP_PARTIAL))
        }
    }

    private fun List<String>.offset(line: Int): Long =
        this[line].split(':').getOrNull(1)?.toLongOrNull() ?: throw IOException("Broken forecast index")

    private fun open(url: String) = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = TIMEOUT_MILLIS
        readTimeout = TIMEOUT_MILLIS
    }

    private fun read(connection: HttpURLConnection, expected: Int = HttpURLConnection.HTTP_OK): ByteArray = try {
        val code = connection.responseCode
        if (code != expected) throw IOException("Forecast server answered $code")
        connection.inputStream.use { it.readBytes() }
    } finally {
        connection.disconnect()
    }
}