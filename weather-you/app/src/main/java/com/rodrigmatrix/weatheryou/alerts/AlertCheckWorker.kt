package com.rodrigmatrix.weatheryou.alerts

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.model.AlertPlacesPreference
import com.rodrigmatrix.weatheryou.domain.model.severityLevel
import com.rodrigmatrix.weatheryou.domain.usecase.FetchAlertsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.joda.time.DateTime
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

private const val TAG = "AlertCheckWorker"
private const val MAX_ATTEMPTS = 3

/** The hourly check and one that was asked for can meet, and would both announce the same alert. */
private val checkMutex = Mutex()

class AlertCheckWorker(
    context: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(context, parameters), KoinComponent {

    private val getAppSettings by inject<GetAppSettingsUseCase>()
    private val fetchAlerts by inject<FetchAlertsUseCase>()
    private val analytics by inject<Analytics>()

    override suspend fun doWork(): Result = checkMutex.withLock {
        try {
            check()
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Alert check failed: ${e.javaClass.simpleName}")
            if (runAttemptCount + 1 < MAX_ATTEMPTS) Result.retry() else Result.failure()
        }
    }

    private suspend fun check() {
        val settings = getAppSettings().first()
        val notifier = AlertNotifier(applicationContext)
        if (!settings.enableAlertNotifications || !notifier.isAllowed) return
        val places = fetchAlerts(
            onlyCurrentLocation = settings.alertPlacesPreference == AlertPlacesPreference.CURRENT_LOCATION,
        ).first()
        val store = NotifiedAlertsStore(applicationContext)
        val plan = planAlertNotifications(
            places = places,
            notified = store.read(),
            minimumSeverity = settings.alertLevelPreference.minimumSeverity,
            now = DateTime.now(),
        )
        // Nothing here suspends, so a cancelled check cannot forget what it just announced.
        plan.outdated.forEach(notifier::remove)
        plan.notifications.forEach(notifier::show)
        store.write(plan.notified)
        // Silent ones replace a notification that was counted before.
        plan.notifications.filterNot { it.isSilent }.forEach {
            analytics.log(AnalyticsEvent.ALERT_NOTIFICATION_SHOWN, AnalyticsParam.SEVERITY to it.alert.severityLevel)
        }
    }
}
