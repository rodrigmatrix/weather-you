package com.rodrigmatrix.weatheryou.data.model.weatherkit

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherAlertCollection(
    @SerialName("alerts")
    val alerts: List<WeatherAlertSummary>? = null,
    @SerialName("metadata")
    val metadata: Metadata? = null,
)

@Serializable
data class WeatherAlertSummary(
    @SerialName("areaId")
    val areaId: String? = null,
    @SerialName("areaName")
    val areaName: String? = null,
    @SerialName("certainty")
    val certainty: String? = null,
    @SerialName("countryCode")
    val countryCode: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("detailsUrl")
    val detailsUrl: String? = null,
    @SerialName("effectiveTime")
    val effectiveTime: String? = null,
    @SerialName("eventEndTime")
    val eventEndTime: String? = null,
    @SerialName("eventOnsetTime")
    val eventOnsetTime: String? = null,
    @SerialName("expireTime")
    val expireTime: String? = null,
    @SerialName("id")
    val id: String? = null,
    @SerialName("issuedTime")
    val issuedTime: String? = null,
    @SerialName("responses")
    val responses: List<String>? = null,
    @SerialName("severity")
    val severity: String? = null,
    @SerialName("source")
    val source: String? = null,
    @SerialName("urgency")
    val urgency: String? = null,
)
