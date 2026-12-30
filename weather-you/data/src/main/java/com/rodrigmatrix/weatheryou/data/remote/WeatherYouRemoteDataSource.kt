package com.rodrigmatrix.weatheryou.data.remote

import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

interface WeatherYouRemoteDataSource {

    fun getWeather(
        latitude: Double,
        longitude: Double,
        countryCode: String,
        timezone: String,
    ): Flow<WeatherLocation>

    fun getWeather(name: String): Flow<WeatherLocation>

    /** Only the alerts, for checks in the background. */
    suspend fun getAlerts(
        latitude: Double,
        longitude: Double,
        countryCode: String,
        timezone: String,
    ): List<WeatherAlert> = getWeather(latitude, longitude, countryCode, timezone).first().alerts
}