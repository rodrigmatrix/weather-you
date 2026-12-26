package com.rodrigmatrix.weatheryou.data.local.database

import androidx.room.TypeConverter
import com.rodrigmatrix.weatheryou.data.local.model.AirQualityEntity
import com.rodrigmatrix.weatheryou.data.local.model.NextHourForecastEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherAlertEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherDayEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherHourEntity
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WeatherDatabaseConverters {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @TypeConverter
    fun fromWeatherDayList(value: List<WeatherDayEntity>) = json.encodeToString(value)

    @TypeConverter
    fun toWeatherDayList(value: String): List<WeatherDayEntity> = try {
        json.decodeFromString(value)
    } catch (_: Exception) {
        emptyList()
    }

    @TypeConverter
    fun fromWeatherHourList(value: List<WeatherHourEntity>) = json.encodeToString(value)

    @TypeConverter
    fun toWeatherHourList(value: String): List<WeatherHourEntity> = try {
        json.decodeFromString(value)
    } catch (_: Exception) {
        emptyList()
    }

    @TypeConverter
    fun fromWeatherAlertList(value: List<WeatherAlertEntity>) = json.encodeToString(value)

    @TypeConverter
    fun toWeatherAlertList(value: String): List<WeatherAlertEntity> = try {
        json.decodeFromString(value)
    } catch (_: Exception) {
        emptyList()
    }

    @TypeConverter
    fun fromNextHourForecast(value: NextHourForecastEntity?): String? =
        value?.let { json.encodeToString(it) }

    @TypeConverter
    fun toNextHourForecast(value: String?): NextHourForecastEntity? = try {
        value?.let { json.decodeFromString<NextHourForecastEntity>(it) }
    } catch (_: Exception) {
        null
    }

    @TypeConverter
    fun fromAirQuality(value: AirQualityEntity?): String? =
        value?.let { json.encodeToString(it) }

    @TypeConverter
    fun toAirQuality(value: String?): AirQualityEntity? = try {
        value?.let { json.decodeFromString<AirQualityEntity>(it) }
    } catch (_: Exception) {
        null
    }
}
