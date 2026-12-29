package com.rodrigmatrix.weatheryou.domain.model

import org.joda.time.DateTime

data class NextHourForecast(
    val forecastStart: DateTime? = null,
    val forecastEnd: DateTime? = null,
    val minutes: List<NextHourMinute> = emptyList(),
    val summary: List<NextHourSummary> = emptyList(),
)

data class NextHourMinute(
    val startTime: DateTime,
    val precipitationChance: Double,
    val precipitationIntensity: Double,
)

data class NextHourSummary(
    val startTime: DateTime,
    val condition: String,
    val precipitationChance: Double,
    val precipitationIntensity: Double,
)
