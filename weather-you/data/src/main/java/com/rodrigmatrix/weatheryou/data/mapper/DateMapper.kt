package com.rodrigmatrix.weatheryou.data.mapper

import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.joda.time.format.DateTimeFormat

private const val DATE_PATTERN = "yyyy-MM-dd HH:mm:ss"

fun DateTime.toEntityString(): String {
    return this.toString(DATE_PATTERN)
}

/**
 * Reads a stored wall clock value as local time in [timezone].
 *
 * Entity strings carry no zone and are written in the location's own zone, so they must be
 * interpreted there. Parsing them in the device zone shifts days and hours for other cities.
 */
fun String.toDateTime(timezone: String): DateTime {
    val zone = timezone.toDateTimeZoneOrNull() ?: DateTimeZone.getDefault()
    return try {
        val local = DateTimeFormat.forPattern(DATE_PATTERN).parseLocalDateTime(this)
        // Some zones start daylight saving at midnight, so that local time does not exist.
        val existing = if (zone.isLocalDateTimeGap(local)) local.plusHours(1) else local
        existing.toDateTime(zone)
    } catch (_: Exception) {
        DateTime.now(zone)
    }
}

/** The zone for this IANA id, or null when it is blank or unknown. */
fun String?.toDateTimeZoneOrNull(): DateTimeZone? {
    if (isNullOrBlank()) return null
    return try {
        DateTimeZone.forID(this)
    } catch (_: IllegalArgumentException) {
        null
    }
}

fun String.toDateTime(): DateTime {
    return try {
        DateTime.parse(this, DateTimeFormat.forPattern(DATE_PATTERN))
    } catch (_: Exception) {
        try {
            DateTimeFormat.forPattern(DATE_PATTERN).parseLocalDateTime(this).toDateTime()
        } catch (_: Exception) {
            DateTime.now()
        }
    }
}

fun String?.getCurrentTime(): DateTime {
    return DateTime.now(toDateTimeZoneOrNull() ?: DateTimeZone.getDefault())
}
