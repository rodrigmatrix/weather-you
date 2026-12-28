package com.rodrigmatrix.weatheryou.widgets.weather

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.weather.utils.localNow
import com.rodrigmatrix.weatheryou.widgets.weather.utils.nextHours
import java.util.concurrent.TimeUnit

/** How long a tapped hour stays before the widget goes back to now. */
internal const val PREVIEW_MILLIS = 60_000L

/** Someone who taps again because nothing seemed to happen does not mean to undo the first tap. */
private const val REPEATED_TAP_MILLIS = 2_000L

private val HourKey = longPreferencesKey("preview_hour")
private val UntilKey = longPreferencesKey("preview_until")
private val HourParameter = ActionParameters.Key<Long>("hour")
private val UndoParameter = ActionParameters.Key<Boolean>("undo")
private const val WIDGET_ID = "widget_id"

/** The hour picked on this widget, or null while it shows the weather now. */
internal val LocalPreviewHour = staticCompositionLocalOf<WeatherHour?> { null }

internal fun WeatherLocation.previewHour(preferences: Preferences, nowMillis: Long = System.currentTimeMillis()): WeatherHour? {
    val until = preferences[UntilKey] ?: return null
    // Also ignores a time that is too far ahead, in case the clock was changed.
    if (until - nowMillis !in 1..PREVIEW_MILLIS) return null
    return hourAt(preferences[HourKey] ?: return null)
}

/** Never the first hour, which is now. */
internal fun WeatherLocation.hourAt(millis: Long): WeatherHour? =
    nextHours(localNow()).drop(1).find { it.dateTime.millis == millis }

/** The same place with the weather of [hour], for everything that only shows one moment. */
internal fun WeatherLocation.at(hour: WeatherHour?): WeatherLocation = if (hour == null) {
    this
} else {
    copy(currentWeather = hour.temperature, currentCondition = hour.weatherCondition, isDaylight = hour.isDaylight)
}

/** Whether an hour that is shown [until] this time was picked too recently for another tap on it to undo that. */
internal fun isRepeatedTap(until: Long?, nowMillis: Long): Boolean =
    until != null && nowMillis - (until - PREVIEW_MILLIS) in 0 until REPEATED_TAP_MILLIS

/** Shows [hour] on the widget, or the weather now when it is null. */
internal fun previewHourAction(hour: WeatherHour?) = actionRunCallback<PreviewHourAction>(
    if (hour == null) actionParametersOf() else actionParametersOf(HourParameter to hour.dateTime.millis),
)

/** For the hour that is already picked: goes back to the weather now. */
internal fun undoPreviewAction() = actionRunCallback<PreviewHourAction>(actionParametersOf(UndoParameter to true))

internal class PreviewHourAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val hour = parameters[HourParameter]
        if (parameters[UndoParameter] == true) {
            val until = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId)[UntilKey]
            if (isRepeatedTap(until, System.currentTimeMillis())) return
        }
        updateAppWidgetState(context, glanceId) {
            if (hour == null) {
                it.remove(HourKey)
                it.remove(UntilKey)
            } else {
                it[HourKey] = hour
                it[UntilKey] = System.currentTimeMillis() + PREVIEW_MILLIS
            }
        }
        WeatherWidgets.update(context, glanceId)
        PreviewEndWorker.schedule(context, WeatherWidgets.appWidgetId(context, glanceId), isPreviewing = hour != null)
    }
}

/** Redraws the widget once the picked hour has expired. */
internal class PreviewEndWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        runCatching { WeatherWidgets.update(applicationContext, inputData.getInt(WIDGET_ID, 0)) }
        return Result.success()
    }

    companion object {
        fun schedule(context: Context, appWidgetId: Int, isPreviewing: Boolean) {
            val name = "widget_preview_$appWidgetId"
            val manager = WorkManager.getInstance(context)
            if (!isPreviewing) {
                manager.cancelUniqueWork(name)
                return
            }
            val request = OneTimeWorkRequestBuilder<PreviewEndWorker>()
                .setInitialDelay(PREVIEW_MILLIS + 500, TimeUnit.MILLISECONDS)
                .setInputData(workDataOf(WIDGET_ID to appWidgetId))
                .build()
            manager.enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request)
        }
    }
}
