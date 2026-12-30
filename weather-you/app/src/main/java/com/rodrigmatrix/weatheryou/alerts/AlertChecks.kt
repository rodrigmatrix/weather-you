package com.rodrigmatrix.weatheryou.alerts

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

private const val HOURLY_WORK = "alert_checks"
private const val SINGLE_WORK = "alert_check_now"

object AlertChecks {

    private val needsNetwork = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    /** Keeps the hourly check in step with the settings, for as long as the app runs. */
    suspend fun followSettings(context: Context, getAppSettings: GetAppSettingsUseCase) {
        var wasEnabled = false
        getAppSettings()
            .map { Triple(it.enableAlertNotifications, it.alertLevelPreference, it.alertPlacesPreference) }
            .distinctUntilChanged()
            .collect { (isEnabled) ->
                if (isEnabled) {
                    scheduleHourly(context)
                    // A changed choice shows its effect right away. New hourly work starts with a check by itself.
                    if (wasEnabled) checkNow(context)
                } else {
                    WorkManager.getInstance(context).run {
                        cancelUniqueWork(HOURLY_WORK)
                        cancelUniqueWork(SINGLE_WORK)
                    }
                }
                wasEnabled = isEnabled
            }
    }

    fun checkNow(context: Context) {
        WorkManager.getInstance(context).enqueueUniqueWork(
            SINGLE_WORK,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<AlertCheckWorker>().setConstraints(needsNetwork).build(),
        )
    }

    private fun scheduleHourly(context: Context) {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            HOURLY_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<AlertCheckWorker>(1, TimeUnit.HOURS).setConstraints(needsNetwork).build(),
        )
    }
}
