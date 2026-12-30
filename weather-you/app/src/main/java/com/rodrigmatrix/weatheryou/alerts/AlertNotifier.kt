package com.rodrigmatrix.weatheryou.alerts

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.rodrigmatrix.weatheryou.R
import com.rodrigmatrix.weatheryou.core.extensions.localizedPattern
import com.rodrigmatrix.weatheryou.domain.model.AlertSeverity
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import com.rodrigmatrix.weatheryou.domain.model.severityLevel
import com.rodrigmatrix.weatheryou.presentation.navigation.MainActivity
import org.joda.time.DateTime
import com.rodrigmatrix.weatheryou.domain.R as DomainR

private const val SEVERE_CHANNEL = "severe_weather_alerts"
private const val OTHER_CHANNEL = "weather_alerts"
private const val NOTIFICATION_ID = 1

class AlertNotifier(private val context: Context) {

    private val manager = NotificationManagerCompat.from(context)

    val isAllowed: Boolean
        get() = manager.areNotificationsEnabled()

    /** Only called while [isAllowed]. */
    @SuppressLint("MissingPermission")
    fun show(notification: AlertNotification) {
        createChannels()
        manager.notify(notification.tag, NOTIFICATION_ID, build(notification))
    }

    fun remove(tag: String) = manager.cancel(tag, NOTIFICATION_ID)

    /** Creating them again only updates their names, for a new device language. */
    private fun createChannels() {
        manager.createNotificationChannelsCompat(
            listOf(
                NotificationChannelCompat.Builder(SEVERE_CHANNEL, NotificationManagerCompat.IMPORTANCE_HIGH)
                    .setName(context.getString(DomainR.string.alert_channel_severe))
                    .build(),
                NotificationChannelCompat.Builder(OTHER_CHANNEL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                    .setName(context.getString(DomainR.string.alert_channel_other))
                    .build(),
            ),
        )
    }

    private fun build(notification: AlertNotification): android.app.Notification {
        val alert = notification.alert
        val isSevere = alert.severityLevel >= AlertSeverity.SEVERE
        val places = notification.places.map { it.locationName.placeName() }.distinct().joinToString()
        val summary = listOfNotNull(places.ifBlank { null }, timing(alert)).joinToString(" · ")
        val details = listOfNotNull(
            summary,
            alert.responses.takeIf { it.isNotEmpty() }?.joinToString { responseLabel(it) },
            alert.source.ifBlank { null },
        ).joinToString("\n")
        return NotificationCompat.Builder(context, if (isSevere) SEVERE_CHANNEL else OTHER_CHANNEL)
            .setSmallIcon(R.drawable.ic_weather_alert)
            .setContentTitle(alert.description)
            .setContentText(summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(details))
            .setContentIntent(openIntent(notification))
            .setAutoCancel(true)
            .setSilent(notification.isSilent)
            .setPriority(if (isSevere) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .apply {
                alert.endTime?.let { setTimeoutAfter((it.millis - System.currentTimeMillis()).coerceAtLeast(1)) }
            }
            .build()
    }

    private fun timing(alert: WeatherAlert): String? {
        val start = alert.startTime
        val end = alert.endTime
        return when {
            start?.isAfterNow == true -> context.getString(DomainR.string.alert_from, start.format())
            end?.isAfterNow == true -> context.getString(DomainR.string.weather_alert_until, end.format())
            else -> null
        }
    }

    private fun openIntent(notification: AlertNotification): PendingIntent = PendingIntent.getActivity(
        context,
        notification.tag.hashCode(),
        Intent(context, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_ALERT_LOCATION_ID, notification.places.first().locationId)
            .putExtra(MainActivity.EXTRA_ALERT_SEVERITY, notification.alert.severityLevel.name.lowercase())
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /** Apple Weather sends fixed English codes, other sources send text that is shown as it is. */
    private fun responseLabel(response: String): String = when (response.lowercase()) {
        "shelter" -> DomainR.string.alert_action_shelter
        "evacuate" -> DomainR.string.alert_action_evacuate
        "prepare" -> DomainR.string.alert_action_prepare
        "execute" -> DomainR.string.alert_action_execute
        "avoid" -> DomainR.string.alert_action_avoid
        "monitor" -> DomainR.string.alert_action_monitor
        "assess" -> DomainR.string.alert_action_assess
        "allclear" -> DomainR.string.alert_action_all_clear
        else -> null
    }?.let(context::getString) ?: response

    private fun DateTime.format(): String = localizedPattern("EEEdMMMjmm").print(this)

    /** Places are saved as "city,state,country", with "null" for parts that are not known. */
    private fun String.placeName(): String =
        split(",").map { it.trim() }.firstOrNull { it.isNotEmpty() && it != "null" }.orEmpty()
}
