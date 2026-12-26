package com.rodrigmatrix.weatheryou.data.remote.weatherapi

import android.util.Log
import com.rodrigmatrix.weatheryou.data.BuildConfig
import com.rodrigmatrix.weatheryou.data.model.weatherapi.WeatherApiAlertItem
import com.rodrigmatrix.weatheryou.data.model.weatherapi.WeatherApiForecastResponse
import com.rodrigmatrix.weatheryou.data.remote.RemoteConfigDataSource
import com.rodrigmatrix.weatheryou.data.service.WeatherApiService
import com.rodrigmatrix.weatheryou.domain.model.AirQuality
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import retrofit2.HttpException
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

data class WeatherEnrichmentResult(
    val alerts: List<WeatherAlert>,
    val airQuality: AirQuality?,
    val fetchedAtMillis: Long,
)

/**
 * Optional, quota-shielded WeatherAPI.com enrichment data source.
 * Only fetches data unavailable on WeatherKit (Air Quality + fallback Weather Alerts).
 *
 * Quota protection layers (designed for 100k/month shared budget):
 * 1. Completely optional: skips silently if API key is empty or Remote Config disables it.
 * 2. 0.1° coordinate grid quantization (~11 km) + in-memory cache to deduplicate GPS jitter & nearby cities.
 * 3. Long TTL (default 180 min / 3 hours, configurable via Remote Config `weather_api_cache_minutes`).
 * 4. Automatic 6-hour circuit breaker on HTTP 429 / 403 (quota/rate limit).
 * 5. Never throws — failures silently return null so WeatherKit continues working uninterrupted.
 */
class WeatherApiEnrichmentDataSource(
    private val weatherApiService: WeatherApiService,
    private val remoteConfigDataSource: RemoteConfigDataSource,
) {
    private val memoryCache = ConcurrentHashMap<String, WeatherEnrichmentResult>()
    private val circuitOpenUntilMillis = AtomicLong(0L)

    fun cacheTtlMillis(): Long {
        val minutes = runCatching {
            remoteConfigDataSource.getLong(REMOTE_CONFIG_CACHE_MINUTES)
        }.getOrDefault(0L)
        val effectiveMinutes = if (minutes in 30L..1440L) minutes else DEFAULT_CACHE_MINUTES
        return effectiveMinutes * 60_000L
    }

    fun isEnabled(): Boolean {
        val remoteFlag = runCatching {
            remoteConfigDataSource.getString(REMOTE_CONFIG_ENABLED)
        }.getOrDefault("").trim()
        val remoteEnabled = !remoteFlag.equals("false", ignoreCase = true)
        return remoteEnabled && resolveApiKey().isNotBlank()
    }

    suspend fun fetchEnrichment(
        latitude: Double,
        longitude: Double,
        timezone: String,
    ): WeatherEnrichmentResult? {
        val apiKey = resolveApiKey()
        if (apiKey.isBlank() || !isEnabled()) return null

        val now = System.currentTimeMillis()
        if (now < circuitOpenUntilMillis.get()) {
            Log.d(TAG, "Circuit breaker open — skipping WeatherAPI enrichment")
            return null
        }

        // Quantize coordinates to 0.1° grid (~11 km) to maximize cache hits & absorb GPS jitter
        val gridKey = String.format(Locale.US, "%.1f,%.1f", latitude, longitude)
        val ttl = cacheTtlMillis()
        memoryCache[gridKey]?.let { cached ->
            if (now - cached.fetchedAtMillis < ttl) {
                return cached
            }
        }

        return try {
            val response = weatherApiService.getEnrichment(
                apiKey = apiKey,
                query = gridKey,
            )
            val result = response.toEnrichmentResult(timezone = timezone, fetchedAtMillis = now)
            memoryCache[gridKey] = result
            runCatching { Log.d(TAG, "Enriched grid=$gridKey alerts=${result.alerts.size} aqi=${result.airQuality?.usEpaIndex}") }
            result
        } catch (e: HttpException) {
            if (e.code() == 403 || e.code() == 429) {
                circuitOpenUntilMillis.set(now + CIRCUIT_BREAKER_COOLDOWN_MS)
                runCatching { Log.w(TAG, "WeatherAPI quota/rate limit (HTTP ${e.code()}); pausing enrichment for 6h") }
            } else {
                runCatching { Log.w(TAG, "WeatherAPI HTTP ${e.code()}: ${e.message()}") }
            }
            null
        } catch (e: Exception) {
            runCatching { Log.w(TAG, "WeatherAPI enrichment skipped: ${e.message}") }
            null
        }
    }

    private fun resolveApiKey(): String {
        val remoteKey = runCatching {
            remoteConfigDataSource.getString(REMOTE_CONFIG_API_KEY)
        }.getOrDefault("").trim()
        if (remoteKey.isNotEmpty() && remoteKey != "null") return remoteKey
        val buildKey = BuildConfig.WEATHER_API_TOKEN.trim()
        return if (buildKey == "null") "" else buildKey
    }

    private fun WeatherApiForecastResponse.toEnrichmentResult(
        timezone: String,
        fetchedAtMillis: Long,
    ): WeatherEnrichmentResult {
        val aqi = current?.airQuality?.let { aq ->
            val epa = aq.usEpaIndex ?: return@let null
            AirQuality(
                usEpaIndex = epa.coerceIn(1, 6),
                gbDefraIndex = aq.gbDefraIndex ?: 0,
                pm2_5 = aq.pm25 ?: 0.0,
                pm10 = aq.pm10 ?: 0.0,
                o3 = aq.o3 ?: 0.0,
                no2 = aq.no2 ?: 0.0,
                so2 = aq.so2 ?: 0.0,
                co = aq.co ?: 0.0,
            )
        }
        val mappedAlerts = alerts?.alert.orEmpty()
            .mapNotNull { it.toWeatherAlert(timezone) }
            .distinctBy { "${it.description.lowercase(Locale.US)}|${it.effectiveTime?.millis ?: 0L}" }
        return WeatherEnrichmentResult(
            alerts = mappedAlerts,
            airQuality = aqi,
            fetchedAtMillis = fetchedAtMillis,
        )
    }

    private fun WeatherApiAlertItem.toWeatherAlert(timezone: String): WeatherAlert? {
        val title = event?.takeIf { it.isNotBlank() }
            ?: headline?.takeIf { it.isNotBlank() }
            ?: return null
        val fullDescription = buildString {
            append(title.trim())
            val detail = desc?.trim().orEmpty()
            if (detail.isNotEmpty() && !detail.equals(title.trim(), ignoreCase = true)) {
                append("\n\n")
                append(detail)
            }
        }
        return WeatherAlert(
            id = "${title}_${effective.orEmpty()}_${areas.orEmpty()}",
            areaId = "",
            areaName = areas.orEmpty(),
            certainty = certainty.orEmpty(),
            countryCode = "",
            description = title.trim(),
            detailsUrl = "",
            effectiveTime = effective?.parseDateTimeOrNull(timezone),
            eventEndTime = expires?.parseDateTimeOrNull(timezone),
            eventOnsetTime = effective?.parseDateTimeOrNull(timezone),
            expireTime = expires?.parseDateTimeOrNull(timezone),
            issuedTime = effective?.parseDateTimeOrNull(timezone),
            responses = listOfNotNull(instruction?.takeIf { it.isNotBlank() }),
            severity = severity.orEmpty(),
            source = note?.takeIf { it.isNotBlank() } ?: category.orEmpty().ifBlank { "WeatherAPI" },
            urgency = urgency.orEmpty(),
        ).let { alert ->
            // Keep title concise for card headline, attach full body in responses if desc exists
            if (fullDescription != title.trim() && alert.responses.isEmpty()) {
                alert.copy(responses = listOf(desc?.trim().orEmpty()).filter { it.isNotBlank() })
            } else {
                alert
            }
        }
    }

    private fun String.parseDateTimeOrNull(timezone: String): DateTime? = runCatching {
        val parsed = DateTime.parse(this)
        if (timezone.isNotBlank()) parsed.toDateTime(DateTimeZone.forID(timezone)) else parsed
    }.getOrNull()

    companion object {
        private const val TAG = "WeatherApiEnrichment"
        private const val DEFAULT_CACHE_MINUTES = 180L // 3 hours
        private const val CIRCUIT_BREAKER_COOLDOWN_MS = 6L * 60L * 60L * 1000L // 6 hours
        private const val REMOTE_CONFIG_API_KEY = "weather_api_key"
        private const val REMOTE_CONFIG_ENABLED = "weather_api_enrichment_enabled"
        private const val REMOTE_CONFIG_CACHE_MINUTES = "weather_api_cache_minutes"
    }
}
