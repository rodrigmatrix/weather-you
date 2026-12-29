package com.rodrigmatrix.weatheryou.widgets.weather.utils

import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import org.joda.time.DateTime

/** Hours from the current one onwards, so a widget drawn from cached data skips past hours. */
internal fun List<WeatherHour>.upcomingHours(now: DateTime = DateTime.now()): List<WeatherHour> {
    return filter { it.dateTime.plusHours(1).isAfter(now) }.ifEmpty { this }
}

/** Days after today in the location's own time zone. */
internal fun List<WeatherDay>.upcomingDays(now: DateTime = DateTime.now()): List<WeatherDay> {
    return filter { it.dateTime.toLocalDate().isAfter(now.withZone(it.dateTime.zone).toLocalDate()) }
        .ifEmpty { drop(1) }
}
