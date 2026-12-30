package com.rodrigmatrix.weatheryou.data.analytics

import android.Manifest
import android.app.Activity
import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.UserProperty
import com.rodrigmatrix.weatheryou.domain.model.PremiumPlanTier
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import com.rodrigmatrix.weatheryou.domain.repository.WeatherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/** Keeps the user properties current while the app is on screen. */
class UserPropertiesTracker(
    private val application: Application,
    private val analytics: Analytics,
    // Lazy, because creating them reads files and a widget or tile that starts the process needs neither.
    settingsRepository: Lazy<SettingsRepository>,
    weatherRepository: Lazy<WeatherRepository>,
) {
    private val settingsRepository by settingsRepository
    private val weatherRepository by weatherRepository
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var isFollowing = false

    /** Widgets and tiles also start the process. Nothing happens until there is a screen. */
    fun start() = application.registerActivityLifecycleCallbacks(
        object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                if (isFollowing) return
                isFollowing = true
                scope.launch { runCatching { followSavedChoices() } }
            }

            /** Permissions and widgets change outside of the app. */
            override fun onActivityResumed(activity: Activity) {
                scope.launch { runCatching { updateFromSystem() } }
            }

            override fun onActivityStarted(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        },
    )

    private fun followSavedChoices() {
        weatherRepository.getLocationsSize().follow { analytics.setUserProperty(UserProperty.SAVED_LOCATIONS, it) }
        settingsRepository.getPremiumPlanTier().follow { analytics.setUserProperty(UserProperty.PLAN_TIER, planTier(it)) }
        settingsRepository.getAppSettings().follow { settings ->
            analytics.setUserProperty(UserProperty.WEATHER_ALERTS, settings.enableAlertNotifications)
            analytics.setUserProperty(UserProperty.SKY_MODE, settings.enableWeatherAnimations)
            analytics.setUserProperty(UserProperty.COLOR_THEME, settings.appColorPreference)
            analytics.setUserProperty(UserProperty.APP_THEME, settings.appThemePreference)
            analytics.setUserProperty(UserProperty.TEMPERATURE_UNIT, settings.temperaturePreference)
        }
    }

    /** The phone only tells the watch whether there is a plan, not which one. */
    private fun planTier(tier: PremiumPlanTier): Any =
        if (tier.isPremium && application.packageManager.hasSystemFeature(PackageManager.FEATURE_WATCH)) "plus" else tier

    private fun <T> Flow<T>.follow(onChange: (T) -> Unit) {
        scope.launch { distinctUntilChanged().catch { }.collect { onChange(it) } }
    }

    private fun updateFromSystem() {
        analytics.setUserProperty(UserProperty.LOCATION_ACCESS, locationAccess())
        analytics.setUserProperty(
            UserProperty.NOTIFICATIONS_ALLOWED,
            NotificationManagerCompat.from(application).areNotificationsEnabled(),
        )
        if (application.packageManager.hasSystemFeature(PackageManager.FEATURE_APP_WIDGETS)) {
            analytics.setUserProperty(UserProperty.WIDGET_COUNT, widgetCount())
        }
    }

    private fun locationAccess(): String = when {
        !isGranted(Manifest.permission.ACCESS_COARSE_LOCATION) -> "none"
        // Before Android 10 the location permission already covers closed apps.
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            isGranted(Manifest.permission.ACCESS_BACKGROUND_LOCATION) -> "always"
        else -> "while_in_use"
    }

    private fun isGranted(permission: String) =
        ContextCompat.checkSelfPermission(application, permission) == PackageManager.PERMISSION_GRANTED

    private fun widgetCount(): Int {
        val manager = AppWidgetManager.getInstance(application) ?: return 0
        return manager.installedProviders
            .filter { it.provider.packageName == application.packageName }
            .sumOf { manager.getAppWidgetIds(it.provider).size }
    }
}
