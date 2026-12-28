package com.rodrigmatrix.weatheryou.widgets.weather

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.appwidget.GlanceAppWidgetManager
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
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

/** How long a tapped hour stays before the widget goes back to now. */
internal const val PREVIEW_MILLIS = 60_000L

/** Someone who taps again because nothing seemed to happen does not mean to undo the first tap. */
private const val REPEATED_TAP_MILLIS = 2_000L

private val HourKey = longPreferencesKey("preview_hour")
private val UntilKey = longPreferencesKey("preview_until")
private const val WIDGET_ID = "widget_id"

/** The hour picked on this widget, or null while it shows the weather now. */
internal val LocalPreviewHour = staticCompositionLocalOf<WeatherHour?> { null }

internal val LocalAppWidgetId = staticCompositionLocalOf { AppWidgetManager.INVALID_APPWIDGET_ID }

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

/** A tap on an hour. It goes straight to [HourTapReceiver], which draws the widget without a background job. */
internal object HourTap {
    const val HOUR = "hour"
    const val UNDO = "undo"
    private const val NOW = 0L

    /** Shows [hour] on the widget, or the weather now when it is null. */
    fun pickIntent(context: Context, appWidgetId: Int, index: Int, hour: WeatherHour?): Intent =
        intent(context, appWidgetId, "$index").putExtra(HOUR, hour?.dateTime?.millis ?: NOW)

    /** For the hour that is already picked: goes back to the weather now. */
    fun undoIntent(context: Context, appWidgetId: Int): Intent =
        intent(context, appWidgetId, UNDO).putExtra(UNDO, true)

    @RequiresApi(Build.VERSION_CODES.S)
    fun pick(context: Context, appWidgetId: Int, index: Int, hour: WeatherHour?): PendingIntent =
        // The home screen adds whether the button was switched on or off.
        pending(context, pickIntent(context, appWidgetId, index, hour), PendingIntent.FLAG_MUTABLE)

    fun undo(context: Context, appWidgetId: Int): PendingIntent =
        pending(context, undoIntent(context, appWidgetId), PendingIntent.FLAG_IMMUTABLE)

    fun hourOf(intent: Intent): Long? = intent.getLongExtra(HOUR, NOW).takeIf { it != NOW }

    private fun pending(context: Context, intent: Intent, flag: Int) =
        PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or flag)

    /** The address keeps the taps of different hours and widgets apart. */
    private fun intent(context: Context, appWidgetId: Int, target: String) =
        Intent(context, HourTapReceiver::class.java)
            .setData(Uri.parse("weatheryou-widget://$appWidgetId/$target"))
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            .addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
}

class HourTapReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        // The button that was picked before reports that it was switched off.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !intent.getBooleanExtra(RemoteViews.EXTRA_CHECKED, true)) return
        val isUndo = intent.getBooleanExtra(HourTap.UNDO, false)
        // An undo may turn out to be an impatient second tap, so it does not replace the pick before it.
        val pick = if (isUndo) picks[appWidgetId] else picks.merge(appWidgetId, 1, Int::plus)
        val pending = goAsync()
        scope.launch {
            try {
                // One at a time, so the last tap is also the last one drawn.
                order.withLock {
                    // After quick taps only the last one is drawn, instead of fading through all of them.
                    if (picks[appWidgetId] == pick) show(context.applicationContext, appWidgetId, HourTap.hourOf(intent), isUndo)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("HourTapReceiver", "Could not show the hour", e)
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun show(context: Context, appWidgetId: Int, hour: Long?, isUndo: Boolean) {
        val id = GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId)
        if (isUndo) {
            val until = getAppWidgetState(context, PreferencesGlanceStateDefinition, id)[UntilKey]
            if (isRepeatedTap(until, System.currentTimeMillis())) return
        }
        updateAppWidgetState(context, id) {
            if (hour == null) {
                it.remove(HourKey)
                it.remove(UntilKey)
            } else {
                it[HourKey] = hour
                it[UntilKey] = System.currentTimeMillis() + PREVIEW_MILLIS
            }
        }
        withTimeoutOrNull(DRAW_MILLIS) { WeatherWidgets.drawNow(context, appWidgetId) }
        // Slower, but it also gets new weather when the saved one is old.
        WeatherWidgets.update(context, id)
        PreviewEndWorker.schedule(context, appWidgetId, isPreviewing = hour != null)
    }

    private companion object {
        /** Android stops a receiver that takes ten seconds. */
        const val DRAW_MILLIS = 6_000L
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val order = Mutex()

        /** Counts the hours picked on each widget. */
        val picks = ConcurrentHashMap<Int, Int>()
    }
}

/**
 * Redraws the widget once the picked hour has expired. It waits while it runs, because Android puts the app
 * to sleep before the hour is over and then starts delayed work whenever it suits.
 */
internal class PreviewEndWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        val appWidgetId = inputData.getInt(WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        try {
            val id = GlanceAppWidgetManager(applicationContext).getGlanceIdBy(appWidgetId)
            val until = getAppWidgetState(applicationContext, PreferencesGlanceStateDefinition, id)[UntilKey]
            if (until != null) delay((until - System.currentTimeMillis()).coerceIn(0, PREVIEW_MILLIS))
            // A widget that is still running only draws again when something it reads has changed.
            updateAppWidgetState(applicationContext, id) {
                if ((it[UntilKey] ?: 0) <= System.currentTimeMillis()) {
                    it.remove(HourKey)
                    it.remove(UntilKey)
                }
            }
            WeatherWidgets.drawNow(applicationContext, appWidgetId)
            WeatherWidgets.update(applicationContext, id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("PreviewEndWorker", "Could not go back to now", e)
        }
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
                .setInputData(workDataOf(WIDGET_ID to appWidgetId))
                .build()
            manager.enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request)
        }
    }
}
