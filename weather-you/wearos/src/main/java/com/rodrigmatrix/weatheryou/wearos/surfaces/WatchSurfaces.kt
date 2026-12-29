package com.rodrigmatrix.weatheryou.wearos.surfaces

import android.content.ComponentName
import android.content.Context
import androidx.core.content.edit
import androidx.wear.tiles.TileService
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.rodrigmatrix.weatheryou.domain.usecase.UpdateLocationsUseCase
import com.rodrigmatrix.weatheryou.wearos.complications.weatherComplications
import com.rodrigmatrix.weatheryou.wearos.tiles.weatherTiles
import kotlinx.coroutines.flow.firstOrNull
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

/** Keeps the tiles and complications in step with the weather. */
object WatchSurfaces {

    private const val WORK_NAME = "watch_surfaces_refresh"
    private const val PREFERENCES = "watch_surfaces"
    private const val LAST_SHOWN = "last_shown"
    private val UNUSED_AFTER_MILLIS = TimeUnit.DAYS.toMillis(1)

    /** Draws every tile and complication in use again with the saved weather. */
    fun redraw(context: Context) {
        weatherComplications.forEach { service ->
            ComplicationDataSourceUpdateRequester
                .create(context, ComponentName(context, service))
                .requestUpdateAll()
        }
        val updater = TileService.getUpdater(context)
        weatherTiles.forEach { updater.requestUpdate(it) }
    }

    /** Called whenever a tile or complication asks for weather, so new weather is only downloaded while one is in use. */
    fun onShown(context: Context) {
        context.preferences().edit { putLong(LAST_SHOWN, System.currentTimeMillis()) }
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<WatchRefreshWorker>(1, TimeUnit.HOURS)
                .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
                .build(),
        )
    }

    internal fun isInUse(context: Context): Boolean =
        System.currentTimeMillis() - context.preferences().getLong(LAST_SHOWN, 0L) < UNUSED_AFTER_MILLIS

    internal fun stopRefreshing(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    private fun Context.preferences() = getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
}

class WatchRefreshWorker(
    context: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(context, parameters), KoinComponent {

    private val updateLocations: UpdateLocationsUseCase by inject()
    private val weatherSource: WatchWeatherSource by inject()

    override suspend fun doWork(): Result {
        if (!WatchSurfaces.isInUse(applicationContext) || !weatherSource.hasAccess()) {
            WatchSurfaces.stopRefreshing(applicationContext)
            return Result.success()
        }
        // Only downloads the cities whose saved forecast has expired.
        updateLocations().firstOrNull()
        WatchSurfaces.redraw(applicationContext)
        return Result.success()
    }
}
