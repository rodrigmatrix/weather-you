package com.rodrigmatrix.weatheryou.domain.model

data class WidgetCity(
    val latitude: Double,
    val longitude: Double,
    val isCurrentLocation: Boolean,
) {
    fun isSamePlace(location: WeatherLocation): Boolean =
        if (isCurrentLocation || location.isCurrentLocation) {
            isCurrentLocation == location.isCurrentLocation
        } else {
            latitude == location.latitude && longitude == location.longitude
        }
}
