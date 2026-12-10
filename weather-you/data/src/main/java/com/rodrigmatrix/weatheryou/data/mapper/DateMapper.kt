package com.rodrigmatrix.weatheryou.data.mapper

import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.joda.time.format.DateTimeFormat

private const val DATE_PATTERN = "yyyy-MM-dd HH:mm:ss"

internal fun resolveDateTimeZone(timezone: String?): DateTimeZone {
    val zoneId = timezone?.trim().orEmpty()
    if (zoneId.isEmpty()) {
        return DateTimeZone.getDefault()
    }
    return runCatching { DateTimeZone.forID(zoneId) }
        .getOrElse { DateTimeZone.getDefault() }
}

fun DateTime.toEntityString(): String {
    return this.toString(DATE_PATTERN)
}

fun String.toDateTime(timezone: String): DateTime {
    val zone = resolveDateTimeZone(timezone)
    return try {
        DateTime.parse(
            this, DateTimeFormat.forPattern(DATE_PATTERN)
        ).toDateTime(zone)
    } catch (_: Exception) {
        this.toDateTime().toDateTime(zone)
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
    return DateTime.now(resolveDateTimeZone(this))
}
