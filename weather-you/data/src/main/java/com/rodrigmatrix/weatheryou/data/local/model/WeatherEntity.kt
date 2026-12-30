package com.rodrigmatrix.weatheryou.data.local.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import kotlinx.serialization.Serializable
import org.joda.time.DateTime

/** The part of a [WeatherEntity] that WeatherAPI fills in. */
data class WeatherEnrichmentUpdate(
    val latitude: Double,
    val longitude: Double,
    val alerts: List<WeatherAlertEntity>,
    val airQuality: AirQualityEntity?,
    val enrichmentUpdatedAt: Long,
)

@Entity(tableName = "weather", primaryKeys = ["latitude", "longitude"])
data class WeatherEntity(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val isCurrentLocation: Boolean,
    val currentWeather: Double,
    val currentCondition: String,
    val maxTemperature: Double,
    val lowestTemperature: Double,
    val feelsLike: Double,
    val currentTime: String,
    val isDaylight: Boolean,
    val expirationDate: String,
    val timeZone: String,
    val precipitationProbability: Double,
    val precipitationType: String,
    val humidity: Double,
    val dewPoint: Double,
    val windSpeed: Double,
    val windDirection: Double,
    val uvIndex: Double,
    val sunrise: String,
    val sunset: String,
    val visibility: Double,
    val pressure: Double,
    val countryCode: String,
    val minWeekTemperature: Double,
    val maxWeekTemperature: Double,
    val cloudCover: Double,
    val pressureTrend: String,
    val windGust: Double,
    @ColumnInfo("days") val days: List<WeatherDayEntity>,
    @ColumnInfo("hours") val hours: List<WeatherHourEntity>,
    @ColumnInfo(name = "alerts", defaultValue = "'[]'") val alerts: List<WeatherAlertEntity> = emptyList(),
    @ColumnInfo(name = "precipitationIntensity", defaultValue = "0.0") val precipitationIntensity: Double = 0.0,
    @ColumnInfo(name = "cloudCoverLow", defaultValue = "0.0") val cloudCoverLow: Double = 0.0,
    @ColumnInfo(name = "cloudCoverMid", defaultValue = "0.0") val cloudCoverMid: Double = 0.0,
    @ColumnInfo(name = "cloudCoverHigh", defaultValue = "0.0") val cloudCoverHigh: Double = 0.0,
    @ColumnInfo(name = "nextHourForecast", defaultValue = "NULL") val nextHourForecast: NextHourForecastEntity? = null,
    @ColumnInfo(name = "airQuality", defaultValue = "NULL") val airQuality: AirQualityEntity? = null,
    @ColumnInfo(name = "enrichmentUpdatedAt", defaultValue = "0") val enrichmentUpdatedAt: Long = 0L,
)

@Serializable
data class AirQualityEntity(
    val usEpaIndex: Int = 1,
    val gbDefraIndex: Int = 0,
    val pm2_5: Double = 0.0,
    val pm10: Double = 0.0,
    val o3: Double = 0.0,
    val no2: Double = 0.0,
    val so2: Double = 0.0,
    val co: Double = 0.0,
)

@Serializable
data class NextHourForecastEntity(
    val forecastStart: String? = null,
    val forecastEnd: String? = null,
    val minutes: List<NextHourMinuteEntity> = emptyList(),
    val summary: List<NextHourSummaryEntity> = emptyList(),
)

@Serializable
data class NextHourMinuteEntity(
    val startTime: String,
    val precipitationChance: Double = 0.0,
    val precipitationIntensity: Double = 0.0,
)

@Serializable
data class NextHourSummaryEntity(
    val startTime: String,
    val condition: String = "",
    val precipitationChance: Double = 0.0,
    val precipitationIntensity: Double = 0.0,
)

@Serializable
data class DayPartForecastEntity(
    val weatherCondition: String = "Clear",
    val temperatureMax: Double = 0.0,
    val temperatureMin: Double = 0.0,
    val humidity: Double = 0.0,
    val cloudCover: Double = 0.0,
    val precipitationChance: Double = 0.0,
    val precipitationAmount: Double = 0.0,
    val windSpeed: Double = 0.0,
    val windSpeedMax: Double = 0.0,
    val windGustSpeedMax: Double = 0.0,
)

@Serializable
data class WeatherAlertEntity(
    val id: String,
    val areaId: String = "",
    val areaName: String = "",
    val certainty: String = "",
    val countryCode: String = "",
    val description: String,
    val detailsUrl: String = "",
    val effectiveTime: String? = null,
    val eventEndTime: String? = null,
    val eventOnsetTime: String? = null,
    val expireTime: String? = null,
    val issuedTime: String? = null,
    val responses: List<String> = emptyList(),
    val severity: String = "",
    val source: String = "",
    val urgency: String = "",
) {

    /** Only WeatherAPI sends neither a country nor a page with details. */
    val isFromWeatherApi: Boolean
        get() = countryCode.isBlank() && detailsUrl.isBlank()
}

@Serializable
data class WeatherDayEntity(
    val dateTime: String,
    val weatherCondition: String,
    val temperature: Double,
    val maxTemperature: Double,
    val minTemperature: Double,
    val hours: List<WeatherHourEntity>,
    val precipitationProbability: Double,
    val precipitationType: String,
    val windSpeed: Double,
    val humidity: Double,
    val sunrise: String,
    val sunset: String,
    val precipitationAmount: Double,
    val snowfallAmount: Double,
    val solarNoon: String,
    val solarMidnight: String,
    val moonPhase: String,
    val sunriseAstronomical: String,
    val sunsetAstronomical: String,
    val sunriseNautical: String,
    val sunsetNautical: String,
    val sunriseCivil: String,
    val sunsetCivil: String,
    val moonrise: String? = null,
    val moonset: String? = null,
    val maxUvIndex: Double = 0.0,
    val windSpeedMax: Double = 0.0,
    val windGustSpeedMax: Double = 0.0,
    val daytimeForecast: DayPartForecastEntity? = null,
    val overnightForecast: DayPartForecastEntity? = null,
)

@Serializable
data class WeatherHourEntity(
    val temperature: Double,
    val dateTime: String,
    val isDaylight: Boolean = true,
    val weatherCondition: String,
    val precipitationProbability: Double,
    val precipitationType: String,
    val feelsLike: Double,
    val cloudCover: Double,
    val humidity: Double,
    val visibility: Double,
    val precipitationAmount: Double,
    val windSpeed: Double,
    val windDirection: Int,
    val uvIndex: Double,
    val snowfallIntensity: Double,
    val pressureTrend: String,
    val pressure: Double,
    val windGust: Double,
    val dewPoint: Double = 0.0,
    val precipitationIntensity: Double = 0.0,
)