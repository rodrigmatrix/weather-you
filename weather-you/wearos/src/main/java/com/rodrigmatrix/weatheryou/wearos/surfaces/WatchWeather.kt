package com.rodrigmatrix.weatheryou.wearos.surfaces

import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationsUseCase
import com.rodrigmatrix.weatheryou.wearos.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import org.joda.time.DateTime

/** The conditions at one point in time, measured now or forecast for a later hour. */
data class WeatherMoment(
    val time: DateTime,
    val temperature: Double,
    val condition: WeatherCondition,
    val isDaylight: Boolean,
    val precipitationProbability: Double,
    val humidity: Double,
    val windSpeed: Double,
    val uvIndex: Double,
)

data class SunEvent(val time: DateTime, val isSunrise: Boolean)

/** The saved weather of the city shown on tiles and complications. */
data class WatchWeather(
    val location: WeatherLocation,
    val settings: AppSettings,
    val now: DateTime = DateTime.now(),
) {
    /** Saved as "City,Region,Country". */
    val cityName: String = location.name.substringBefore(',').trim()

    /** This hour and the ones after it. A saved forecast can start in the past. */
    val hours: List<WeatherHour> = location.hours
        .filter { it.dateTime.plusHours(1).isAfter(now) }
        .sortedBy { it.dateTime.millis }

    /** Today, in the time of the city, and the days after it. */
    val days: List<WeatherDay> = location.days.filter { day ->
        !day.dateTime.toLocalDate().isBefore(now.withZone(day.dateTime.zone).toLocalDate())
    }

    /** The last measurement while it is recent, otherwise the forecast for this hour. */
    val current: WeatherMoment = hours.firstOrNull()
        ?.takeIf { location.currentTime.plusMinutes(MEASUREMENT_MINUTES).isBefore(now) }
        ?.toMoment()
        ?: WeatherMoment(
            time = now,
            temperature = location.currentWeather,
            condition = location.currentCondition,
            isDaylight = location.isDaylight,
            precipitationProbability = precipitationChanceAt(now),
            humidity = location.humidity,
            windSpeed = location.windSpeed,
            uvIndex = location.uvIndex,
        )

    val laterMoments: List<WeatherMoment> = hours.filter { it.dateTime.isAfter(now) }.map { it.toMoment() }

    fun dayAt(time: DateTime): WeatherDay? = days.firstOrNull { day ->
        day.dateTime.toLocalDate() == time.withZone(day.dateTime.zone).toLocalDate()
    } ?: days.firstOrNull()

    /** For the whole day, like in the app, so a watch face doesn't jump between a day and an hour. */
    private fun precipitationChanceAt(time: DateTime): Double =
        dayAt(time)?.precipitationProbability ?: location.precipitationProbability

    fun sunEventAfter(time: DateTime): SunEvent? {
        val days = days.flatMap { listOf(SunEvent(it.sunrise, true), SunEvent(it.sunset, false)) }
        return (days.ifEmpty { listOf(SunEvent(location.sunrise, true), SunEvent(location.sunset, false)) })
            .filter { it.time.isAfter(time) }
            .minByOrNull { it.time.millis }
    }

    private fun WeatherHour.toMoment() = WeatherMoment(
        time = dateTime,
        temperature = temperature,
        condition = weatherCondition,
        isDaylight = isDaylight,
        precipitationProbability = precipitationChanceAt(dateTime),
        humidity = humidity,
        windSpeed = windSpeed,
        uvIndex = uvIndex,
    )

    private companion object {
        const val MEASUREMENT_MINUTES = 60
    }
}

class WatchWeatherSource(
    private val getLocations: GetLocationsUseCase,
    private val getAppSettings: GetAppSettingsUseCase,
    private val settingsRepository: SettingsRepository,
) {
    /** Where the wearer is, or their first city. Null without a city or without access to the watch app. */
    suspend fun load(): WatchWeather? = withContext(Dispatchers.IO) {
        if (!hasAccess()) return@withContext null
        val locations = getLocations().firstOrNull().orEmpty()
        val location = locations.firstOrNull { it.isCurrentLocation } ?: locations.firstOrNull()
        location?.let { WatchWeather(it, getAppSettings().first()) }
    }

    suspend fun hasAccess(): Boolean = BuildConfig.DEBUG || settingsRepository.getIsPremiumUser().first()
}
