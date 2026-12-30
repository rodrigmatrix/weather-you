package com.rodrigmatrix.weatheryou.data.remote.weatherkit

import android.location.Geocoder
import android.os.Build
import android.util.Log
import com.rodrigmatrix.weatheryou.data.mapper.WeatherKitRemoteMapper
import com.rodrigmatrix.weatheryou.data.remote.WeatherYouRemoteDataSource
import com.rodrigmatrix.weatheryou.data.service.WeatherKitService
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.util.Locale

class WeatherKitRemoteDataSourceImpl(
    private val weatherKitService: WeatherKitService,
    private val weatherKitRemoteMapper: WeatherKitRemoteMapper,
    private val geoCoder: Geocoder? = null,
) : WeatherYouRemoteDataSource {

    override fun getWeather(
        latitude: Double,
        longitude: Double,
        countryCode: String,
        timezone: String,
    ): Flow<WeatherLocation> {
        val locale = Locale.getDefault()
        val languageTag = locale.toLanguageTag().ifBlank { "en-US" }
        return flow {
            val resolvedCountryCode = resolveIsoCountryCode(
                rawCountryCode = countryCode,
                timezone = timezone,
                latitude = latitude,
                longitude = longitude,
            )
            val response = weatherKitService.getWeather(
                locale = languageTag,
                latitude = latitude,
                longitude = longitude,
                countryCode = resolvedCountryCode,
                timezone = timezone,
            )
            Log.d(
                "WeatherKitAlerts",
                "lat=$latitude lon=$longitude rawCC='$countryCode' resolvedCC='$resolvedCountryCode' locale='$languageTag' alerts=${response.weatherAlerts?.alerts?.size ?: 0}",
            )
            emit(response to resolvedCountryCode)
        }.map { (response, resolvedCountryCode) ->
            weatherKitRemoteMapper.map(response, latitude, longitude, timezone, resolvedCountryCode)
        }
    }

    override suspend fun getAlerts(
        latitude: Double,
        longitude: Double,
        countryCode: String,
        timezone: String,
    ): List<WeatherAlert> {
        val response = weatherKitService.getWeather(
            locale = Locale.getDefault().toLanguageTag().ifBlank { "en-US" },
            latitude = latitude,
            longitude = longitude,
            // Apple answers 400 when only weatherAlerts is asked for.
            dataSets = "currentWeather,weatherAlerts",
            countryCode = resolveIsoCountryCode(
                rawCountryCode = countryCode,
                timezone = timezone,
                latitude = latitude,
                longitude = longitude,
            ),
            timezone = timezone,
        )
        return weatherKitRemoteMapper.mapAlerts(response, timezone)
    }

    override fun getWeather(name: String): Flow<WeatherLocation> {
        throw Exception("No name fecthing for weatherkit")
    }

    @Suppress("DEPRECATION")
    private fun resolveIsoCountryCode(
        rawCountryCode: String,
        timezone: String,
        latitude: Double,
        longitude: Double,
    ): String {
        val trimmed = rawCountryCode.trim()
        // 1. Already a valid 2-letter ISO-3166-1 alpha-2 country code (e.g., "BR", "US")
        if (trimmed.length == 2 && trimmed.all { it.isLetter() }) {
            return trimmed.uppercase(Locale.US)
        }

        // 2. Resolve from IANA timezone via Android ICU (e.g., "America/Sao_Paulo" -> "BR")
        if (timezone.isNotBlank() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            runCatching {
                val region = android.icu.util.TimeZone.getRegion(timezone)
                if (!region.isNullOrBlank() && region.length == 2 && region != "001" && region.all { it.isLetter() }) {
                    return region.uppercase(Locale.US)
                }
            }
        }

        // 3. Match full country name (e.g., "Brazil" / "Brasil") against ISO country table
        if (trimmed.isNotBlank()) {
            val matched = Locale.getISOCountries().firstOrNull { iso ->
                val enName = Locale("", iso).getDisplayCountry(Locale.ENGLISH)
                val localName = Locale("", iso).getDisplayCountry(Locale.getDefault())
                enName.equals(trimmed, ignoreCase = true) || localName.equals(trimmed, ignoreCase = true)
            }
            if (!matched.isNullOrBlank()) {
                return matched.uppercase(Locale.US)
            }
        }

        // 4. Reverse-geocode coordinates if countryCode & timezone were missing in saved Room rows
        if (geoCoder != null && Geocoder.isPresent()) {
            runCatching {
                val cc = geoCoder?.getFromLocation(latitude, longitude, 1)
                    ?.firstOrNull()
                    ?.countryCode
                    ?.trim()
                if (!cc.isNullOrBlank() && cc.length == 2 && cc.all { it.isLetter() }) {
                    return cc.uppercase(Locale.US)
                }
            }
        }

        return Locale.getDefault().country.uppercase(Locale.US).ifEmpty { "US" }
    }
}