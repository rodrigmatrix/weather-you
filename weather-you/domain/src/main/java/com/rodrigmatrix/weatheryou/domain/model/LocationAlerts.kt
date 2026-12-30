package com.rodrigmatrix.weatheryou.domain.model

/** The alerts of one place in the list. [locationId] is the id it has in the locations list. */
data class LocationAlerts(
    val locationId: Int,
    val locationName: String,
    /** Null when they could not be checked. */
    val alerts: List<WeatherAlert>?,
)
