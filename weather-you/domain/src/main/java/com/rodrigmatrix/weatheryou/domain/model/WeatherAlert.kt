package com.rodrigmatrix.weatheryou.domain.model

import org.joda.time.DateTime

data class WeatherAlert(
    val id: String,
    val areaId: String = "",
    val areaName: String = "",
    val certainty: String = "",
    val countryCode: String = "",
    val description: String,
    val detailsUrl: String = "",
    val effectiveTime: DateTime? = null,
    val eventEndTime: DateTime? = null,
    val eventOnsetTime: DateTime? = null,
    val expireTime: DateTime? = null,
    val issuedTime: DateTime? = null,
    val responses: List<String> = emptyList(),
    val severity: String = "",
    val source: String = "",
    val urgency: String = "",
)
