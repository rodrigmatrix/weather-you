package com.rodrigmatrix.weatheryou.data.model.weatherapi

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherApiForecastResponse(
    @SerialName("current")
    val current: WeatherApiCurrent? = null,
    @SerialName("alerts")
    val alerts: WeatherApiAlertsContainer? = null,
)

@Serializable
data class WeatherApiCurrent(
    @SerialName("air_quality")
    val airQuality: WeatherApiAirQuality? = null,
)

@Serializable
data class WeatherApiAirQuality(
    @SerialName("co")
    val co: Double? = null,
    @SerialName("no2")
    val no2: Double? = null,
    @SerialName("o3")
    val o3: Double? = null,
    @SerialName("so2")
    val so2: Double? = null,
    @SerialName("pm2_5")
    val pm25: Double? = null,
    @SerialName("pm10")
    val pm10: Double? = null,
    @SerialName("us-epa-index")
    val usEpaIndex: Int? = null,
    @SerialName("gb-defra-index")
    val gbDefraIndex: Int? = null,
)

@Serializable
data class WeatherApiAlertsContainer(
    @SerialName("alert")
    val alert: List<WeatherApiAlertItem>? = null,
)

@Serializable
data class WeatherApiAlertItem(
    @SerialName("headline")
    val headline: String? = null,
    @SerialName("msgtype")
    val msgType: String? = null,
    @SerialName("severity")
    val severity: String? = null,
    @SerialName("urgency")
    val urgency: String? = null,
    @SerialName("areas")
    val areas: String? = null,
    @SerialName("category")
    val category: String? = null,
    @SerialName("certainty")
    val certainty: String? = null,
    @SerialName("event")
    val event: String? = null,
    @SerialName("note")
    val note: String? = null,
    @SerialName("effective")
    val effective: String? = null,
    @SerialName("expires")
    val expires: String? = null,
    @SerialName("desc")
    val desc: String? = null,
    @SerialName("instruction")
    val instruction: String? = null,
)
