package com.rodrigmatrix.weatheryou.alerts

import com.rodrigmatrix.weatheryou.domain.model.AlertSeverity
import com.rodrigmatrix.weatheryou.domain.model.LocationAlerts
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import com.rodrigmatrix.weatheryou.domain.model.severityLevel
import kotlinx.serialization.Serializable
import org.joda.time.DateTime

/** An alert the user already got a notification about. */
@Serializable
data class NotifiedAlert(
    val alertId: String,
    /** Identifies the notification. An alert that replaces another one takes it over. */
    val tag: String,
    val event: String,
    val severity: AlertSeverity,
    val locationIds: Set<Int>,
    val endsAt: Long?,
    val rememberUntil: Long,
    /** False once the alert ended or was withdrawn. It is still remembered, in case a weather service brings it back. */
    val isShown: Boolean = true,
)

data class AlertNotification(
    val tag: String,
    val alert: WeatherAlert,
    /** The places the alert covers. The first one opens on tap. */
    val places: List<LocationAlerts>,
    val isSilent: Boolean,
)

data class AlertPlan(
    val notifications: List<AlertNotification>,
    /** Tags of notifications about alerts that ended or were withdrawn. */
    val outdated: List<String>,
    val notified: List<NotifiedAlert>,
)

/** Alerts without an end are remembered this long after they were last seen. */
private const val NO_END_DAYS = 2

/** An alert can be extended just before it ends, which is only noticed at the next check. */
private const val REMEMBER_HOURS = 6

/**
 * Picks the alerts that need a notification. An alert makes a sound once, for all its places. After
 * that its notification only changes silently, unless the alert got worse. Weather services also
 * replace an alert with a new one to update it, which counts as the same alert unless it is extreme.
 *
 * Places that could not be checked keep their notifications. Places that are not in [places] any
 * more lose them.
 */
fun planAlertNotifications(
    places: List<LocationAlerts>,
    notified: List<NotifiedAlert>,
    minimumSeverity: AlertSeverity,
    now: DateTime,
): AlertPlan {
    val configuredIds = places.map { it.locationId }.toSet()
    val (known, forgotten) = notified
        .map { it.copy(locationIds = it.locationIds.intersect(configuredIds)) }
        .partition { it.rememberUntil > now.millis }
    val checked = places.filter { it.alerts != null }
    val current = checked
        .flatMap { place -> place.alerts.orEmpty().map { place to it } }
        .filter { (_, alert) -> alert.severityLevel >= minimumSeverity && alert.endTime?.isAfter(now) != false }
        .groupBy { (_, alert) -> alert.id }
    val checkedIds = checked.map { it.locationId }.toSet()
    val usedTags = known.map { it.tag }.toMutableSet()
    // Known alerts that none of the checked places has any more.
    val gone = known.filter { it.alertId !in current }.toMutableList()

    val notifications = mutableListOf<AlertNotification>()
    val seen = current.map { (id, found) ->
        val alert = found.first().second
        val alertPlaces = found.map { it.first }
        val locationIds = alertPlaces.map { it.locationId }.toSet()
        val same = known.find { it.alertId == id }
        val replaced = if (same != null) {
            null
        } else {
            gone.find {
                it.event == alert.event &&
                    it.locationIds.any(locationIds::contains) &&
                    checkedIds.containsAll(it.locationIds) &&
                    it.reaches(alert)
            }?.also(gone::remove)
        }
        val previous = same ?: replaced
        val tag = previous?.tag ?: if (id in usedTags) "$id|${now.millis}" else id
        usedTags += tag
        val isWorse = previous == null ||
            alert.severityLevel > previous.severity ||
            (replaced != null && alert.severityLevel == AlertSeverity.EXTREME)
        val hasChanged = same == null ||
            !same.isShown ||
            same.endsAt != alert.endTime?.millis ||
            !same.locationIds.containsAll(locationIds)
        if (isWorse || hasChanged) {
            notifications += AlertNotification(tag, alert, alertPlaces, isSilent = !isWorse)
        }
        NotifiedAlert(
            alertId = id,
            tag = tag,
            event = alert.event,
            severity = alert.severityLevel,
            locationIds = locationIds + previous?.locationIds.orEmpty().filter { it !in checkedIds },
            endsAt = alert.endTime?.millis,
            rememberUntil = (alert.endTime?.plusHours(REMEMBER_HOURS) ?: now.plusDays(NO_END_DAYS)).millis,
        )
    }
    val (outdated, unchecked) = gone.partition {
        checkedIds.containsAll(it.locationIds) || (it.endsAt != null && it.endsAt <= now.millis)
    }
    return AlertPlan(
        notifications = notifications,
        outdated = (forgotten + outdated).filter { it.isShown }.map { it.tag },
        notified = unchecked + outdated.map { it.copy(isShown = false) } + seen,
    )
}

val WeatherAlert.startTime: DateTime?
    get() = eventOnsetTime ?: effectiveTime

val WeatherAlert.endTime: DateTime?
    get() = eventEndTime ?: expireTime

/** Whether [alert] can be an update of this one. A second storm later that day is not. */
private fun NotifiedAlert.reaches(alert: WeatherAlert): Boolean {
    val start = alert.startTime ?: return true
    return endsAt == null || start.millis <= endsAt
}

/** The same for all updates of an alert. Storms on two days are two events. */
private val WeatherAlert.event: String
    get() = "$description|${startTime?.toLocalDate() ?: ""}"
