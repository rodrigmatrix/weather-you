package com.rodrigmatrix.weatheryou.data.remote.inmet

import android.util.Log
import androidx.annotation.StringRes
import com.rodrigmatrix.weatheryou.data.model.inmet.InmetAlertItem
import com.rodrigmatrix.weatheryou.data.service.InmetAlertsService
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.joda.time.format.DateTimeFormat
import java.util.Locale

/**
 * Official Brazilian INMET (Instituto Nacional de Meteorologia) weather alerts fallback.
 *
 * - Free, public, no API key required, zero WeatherAPI quota impact.
 * - Fetches the single national active-alerts feed once every 30 minutes and caches in memory.
 * - Uses GeoJSON point-in-polygon ray casting to match exact (latitude, longitude) coordinates.
 * - Returns the last alerts it knows on network or parse errors, unless asked to fail.
 */
class InmetAlertsDataSource(
    private val inmetAlertsService: InmetAlertsService,
    private val json: Json = Json { ignoreUnknownKeys = true; isLenient = true },
    private val getString: (Int) -> String,
) {
    private val fetchMutex = Mutex()
    @Volatile
    private var cachedAlerts: List<ParsedInmetAlert> = emptyList()
    @Volatile
    private var cachedAtMillis: Long = 0L

    fun isBrazilLocation(countryCode: String, latitude: Double, longitude: Double): Boolean {
        if (countryCode.equals("BR", ignoreCase = true)) return true
        if (countryCode.isNotBlank()) return false
        return latitude in BRAZIL_MIN_LAT..BRAZIL_MAX_LAT &&
            longitude in BRAZIL_MIN_LON..BRAZIL_MAX_LON
    }

    suspend fun getAlertsForLocation(
        latitude: Double,
        longitude: Double,
        timezone: String,
        failOnError: Boolean = false,
    ): List<WeatherAlert> {
        val activeFeed = getOrFetchFeed(failOnError)
        if (activeFeed.isEmpty()) return emptyList()

        val now = DateTime.now(INMET_TIMEZONE)
        val targetZone = runCatching {
            if (timezone.isNotBlank()) DateTimeZone.forID(timezone) else INMET_TIMEZONE
        }.getOrDefault(INMET_TIMEZONE)

        return activeFeed
            .asSequence()
            .filter { parsed ->
                val end = parsed.expireTime
                (end == null || end.isAfter(now)) &&
                    parsed.polygons.any { ringGroup -> containsPoint(ringGroup, longitude, latitude) }
            }
            .sortedByDescending { it.severityRank }
            .map { it.toWeatherAlert(targetZone, getString) }
            .distinctBy { "${it.description.lowercase(Locale.US)}|${it.effectiveTime?.millis ?: 0L}" }
            .toList()
    }

    private suspend fun getOrFetchFeed(failOnError: Boolean): List<ParsedInmetAlert> {
        val now = System.currentTimeMillis()
        if (cachedAtMillis > 0L && now - cachedAtMillis < CACHE_TTL_MS) {
            return cachedAlerts
        }
        return fetchMutex.withLock {
            val recheckNow = System.currentTimeMillis()
            if (cachedAtMillis > 0L && recheckNow - cachedAtMillis < CACHE_TTL_MS) {
                return@withLock cachedAlerts
            }
            try {
                val response = inmetAlertsService.getActiveAlerts()
                val combined = (response.hoje + response.futuro)
                    .filter { it.encerrado != true }
                    .distinctBy { it.idAviso ?: it.id ?: "${it.descricao}_${it.inicio}_${it.fim}" }
                    .mapNotNull { parseItem(it) }
                cachedAlerts = combined
                cachedAtMillis = System.currentTimeMillis()
                runCatching { Log.d(TAG, "Fetched ${combined.size} active INMET alerts") }
                combined
            } catch (e: Exception) {
                if (failOnError || e is CancellationException) throw e
                runCatching { Log.w(TAG, "INMET alerts fetch skipped: ${e.message}") }
                cachedAlerts
            }
        }
    }

    private fun parseItem(item: InmetAlertItem): ParsedInmetAlert? {
        val rawDesc = item.descricao?.trim().orEmpty()
        if (rawDesc.isEmpty()) return null
        val polygons = parseGeoJsonPolygons(item.poligono)
        if (polygons.isEmpty()) return null
        val start = item.inicio?.parseInmetDateTime()
        val end = item.fim?.parseInmetDateTime()
        val rawSeverity = item.severidade?.trim().orEmpty()
        return ParsedInmetAlert(
            id = (item.idAviso ?: item.id)?.toString() ?: "${rawDesc}_${item.inicio.orEmpty()}",
            rawDescription = rawDesc,
            rawSeverity = rawSeverity,
            severityRank = severityRank(rawSeverity),
            effectiveTime = start,
            expireTime = end,
            states = item.estados?.trim().orEmpty(),
            risks = item.riscos.map { it.trim() }.filter { it.isNotEmpty() },
            instructions = item.instrucoes.map { it.trim() }.filter { it.isNotEmpty() },
            detailsUrl = item.urlAviso?.takeIf { it.isNotBlank() }
                ?: item.idAviso?.let { "https://alertas2.inmet.gov.br/$it" }.orEmpty(),
            polygons = polygons,
        )
    }

    private fun parseGeoJsonPolygons(raw: String?): List<List<List<Pair<Double, Double>>>> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val root = json.parseToJsonElement(raw).jsonObject
            extractPolygons(root)
        }.getOrDefault(emptyList())
    }

    private fun extractPolygons(obj: JsonObject): List<List<List<Pair<Double, Double>>>> {
        val type = obj["type"]?.jsonPrimitive?.content.orEmpty()
        val coords = obj["coordinates"]?.jsonArray ?: return emptyList()
        return when (type) {
            "Polygon" -> listOfNotNull(parsePolygonRings(coords).takeIf { it.isNotEmpty() })
            "MultiPolygon" -> coords.mapNotNull { polyEl ->
                parsePolygonRings(polyEl.jsonArray).takeIf { it.isNotEmpty() }
            }
            else -> emptyList()
        }
    }

    private fun parsePolygonRings(ringsArray: JsonArray): List<List<Pair<Double, Double>>> {
        return ringsArray.mapNotNull { ringEl ->
            val ring = ringEl.jsonArray.mapNotNull { ptEl ->
                val arr = ptEl.jsonArray
                if (arr.size >= 2) {
                    val lon = arr[0].jsonPrimitive.doubleOrNull
                    val lat = arr[1].jsonPrimitive.doubleOrNull
                    if (lon != null && lat != null) lon to lat else null
                } else null
            }
            ring.takeIf { it.size >= 3 }
        }
    }

    /**
     * GeoJSON Polygon containment: point must be inside the outer ring (index 0)
     * and outside all interior hole rings (indices 1..n).
     */
    internal fun containsPoint(
        polygonRings: List<List<Pair<Double, Double>>>,
        lon: Double,
        lat: Double,
    ): Boolean {
        val outer = polygonRings.firstOrNull() ?: return false
        if (!rayCastContains(outer, lon, lat)) return false
        for (i in 1 until polygonRings.size) {
            if (rayCastContains(polygonRings[i], lon, lat)) return false
        }
        return true
    }

    private fun rayCastContains(
        ring: List<Pair<Double, Double>>,
        x: Double,
        y: Double,
    ): Boolean {
        var inside = false
        var j = ring.lastIndex
        for (i in ring.indices) {
            val xi = ring[i].first
            val yi = ring[i].second
            val xj = ring[j].first
            val yj = ring[j].second
            val intersects = ((yi > y) != (yj > y)) &&
                (x < (xj - xi) * (y - yi) / (yj - yi) + xi)
            if (intersects) inside = !inside
            j = i
        }
        return inside
    }

    private fun String.parseInmetDateTime(): DateTime? = runCatching {
        INMET_DATE_FORMAT.withZone(INMET_TIMEZONE).parseDateTime(this.trim())
    }.getOrNull()

    private fun severityRank(rawSeverity: String): Int {
        val lower = rawSeverity.lowercase(Locale.ROOT)
        return when {
            lower.contains("grande perigo") -> 3
            lower.contains("perigo potencial") -> 1
            lower.contains("perigo") -> 2
            else -> 1
        }
    }

    private data class ParsedInmetAlert(
        val id: String,
        val rawDescription: String,
        val rawSeverity: String,
        val severityRank: Int,
        val effectiveTime: DateTime?,
        val expireTime: DateTime?,
        val states: String,
        val risks: List<String>,
        val instructions: List<String>,
        val detailsUrl: String,
        val polygons: List<List<List<Pair<Double, Double>>>>,
    ) {
        fun toWeatherAlert(targetZone: DateTimeZone, getString: (Int) -> String): WeatherAlert {
            val isPortuguese = Locale.getDefault().language.equals("pt", ignoreCase = true)
            val description = if (isPortuguese) rawDescription else eventName(rawDescription)?.let(getString) ?: rawDescription
            val severity = if (isPortuguese) rawSeverity else translateSeverity(rawSeverity)
            val responses = (risks + instructions).distinct()
            return WeatherAlert(
                id = "inmet_$id",
                areaId = "",
                areaName = states,
                certainty = "",
                countryCode = "BR",
                description = description,
                detailsUrl = detailsUrl,
                effectiveTime = effectiveTime?.withZone(targetZone),
                eventEndTime = expireTime?.withZone(targetZone),
                eventOnsetTime = effectiveTime?.withZone(targetZone),
                expireTime = expireTime?.withZone(targetZone),
                issuedTime = effectiveTime?.withZone(targetZone),
                responses = responses,
                severity = severity,
                source = INMET_SOURCE_NAME,
                urgency = "",
            )
        }
    }

    companion object {
        private const val TAG = "InmetAlertsDataSource"
        const val BASE_URL = "https://apiprevmet3.inmet.gov.br/"
        private const val INMET_SOURCE_NAME = "Instituto Nacional de Meteorologia"
        private const val CACHE_TTL_MS = 30L * 60L * 1000L // 30 minutes
        private const val BRAZIL_MIN_LAT = -34.0
        private const val BRAZIL_MAX_LAT = 5.5
        private const val BRAZIL_MIN_LON = -74.5
        private const val BRAZIL_MAX_LON = -34.5

        private val INMET_TIMEZONE: DateTimeZone = DateTimeZone.forID("America/Sao_Paulo")
        private val INMET_DATE_FORMAT = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm")

        @StringRes
        private fun eventName(raw: String): Int? = when (raw.lowercase(Locale.ROOT)) {
            "onda de calor" -> R.string.alert_heat_wave
            "onda de frio" -> R.string.alert_cold_wave
            "tempestade" -> R.string.alert_storm
            "chuvas intensas" -> R.string.condition_heavy_rain
            "acumulado de chuva" -> R.string.alert_heavy_rainfall
            "baixa umidade" -> R.string.alert_low_humidity
            "vendaval" -> R.string.alert_gale
            "ventos costeiros" -> R.string.alert_coastal_winds
            "declínio de temperatura" -> R.string.alert_temperature_drop
            "geada" -> R.string.alert_frost
            "granizo" -> R.string.condition_hail
            "ressaca" -> R.string.alert_coastal_surge
            "neve" -> R.string.condition_snow
            else -> null
        }

        private fun translateSeverity(raw: String): String {
            val lower = raw.lowercase(Locale.ROOT)
            return when {
                lower.contains("grande perigo") -> "Extreme"
                lower.contains("perigo potencial") -> "Moderate"
                lower.contains("perigo") -> "Severe"
                else -> raw
            }
        }
    }
}
