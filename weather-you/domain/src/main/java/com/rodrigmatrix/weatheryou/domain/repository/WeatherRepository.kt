package com.rodrigmatrix.weatheryou.domain.repository

import com.rodrigmatrix.weatheryou.domain.model.LocationAlerts
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.model.WidgetCity
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {

    fun addLocation(
        name: String,
        latitude: Double,
        longitude: Double,
        countryCode: String,
    ): Flow<Unit>

    fun getLocationsList(): Flow<List<WeatherLocation>>

    fun fetchLocationsList(forceUpdate: Boolean): Flow<Unit>

    fun fetchWidgetLocationsList(forceUpdate: Boolean): Flow<Unit>

    fun updateLocationsListOrder(list: List<WeatherLocation>): Flow<Unit>

    fun fetchLocation(
        latitude: Double,
        longitude: Double,
        countryCode: String,
        timezone: String,
    ): Flow<WeatherLocation>

    fun deleteLocation(weatherLocation: WeatherLocation): Flow<Unit>

    fun getLocalWeather(): Flow<WeatherLocation>

    fun getLocationsSize(): Flow<Int>

    fun getLocation(id: Int, isCurrentLocation: Boolean): Flow<WeatherLocation>

    fun getLocation(latitude: Double, longitude: Double): Flow<WeatherLocation?>

    fun setSavedLocation(weatherLocation: WeatherLocation, widgetId: String): Flow<Unit>

    fun deleteWidgetWeather(widgetId: String): Flow<Unit>

    fun getWidgetWeather(widgetId: String): Flow<WeatherLocation?>

    /** The city chosen for a widget, without loading its weather. Null when nobody chose one yet. */
    fun getWidgetCity(widgetId: String): Flow<WidgetCity?>

    fun getWidgetLocationsSize(): Flow<Int>

    /**
     * The alerts in effect or coming up for the saved places, without loading their forecast.
     * Places that could not be checked come without alerts. Fails when none of them could.
     */
    fun fetchAlerts(onlyCurrentLocation: Boolean): Flow<List<LocationAlerts>>
}