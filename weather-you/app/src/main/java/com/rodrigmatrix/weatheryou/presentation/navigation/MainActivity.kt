package com.rodrigmatrix.weatheryou.presentation.navigation

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.analytics.OpenSource
import com.rodrigmatrix.weatheryou.widgets.weather.EXTRA_WIDGET_KIND
import com.rodrigmatrix.weatheryou.widgets.weather.WeatherWidgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.rodrigmatrix.weatheryou.presentation.app.WeatherYouMobileApp
import org.koin.android.ext.android.inject

private const val MAX_SPLASH_HOLD_MILLIS = 2_000L

class MainActivity : AppCompatActivity() {

    private val analytics by inject<Analytics>()

    private var isLaunchContentReady = false

    /** The place of a tapped alert notification, until it is shown. */
    private var alertLocationId by mutableStateOf<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            WeatherYouMobileApp(
                onLaunchContentReady = { isLaunchContentReady = true },
                alertLocationId = alertLocationId,
                onAlertLocationOpened = { alertLocationId = null },
            )
        }
        if (savedInstanceState != null) {
            alertLocationId = savedInstanceState.alertLocationId()
        } else {
            // Reopening from recent apps repeats the last intent.
            if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0) {
                alertLocationId = intent.extras?.alertLocationId()
                logOpened(intent)
            } else {
                analytics.log(AnalyticsEvent.APP_OPENED, AnalyticsParam.SOURCE to OpenSource.RECENTS)
            }
            holdSplashUntilContentReady()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.extras?.alertLocationId()?.let { alertLocationId = it }
        logOpened(intent)
    }

    private fun logOpened(intent: Intent) {
        val widgetKind = intent.getStringExtra(EXTRA_WIDGET_KIND)
        val source = when {
            intent.hasExtra(EXTRA_ALERT_LOCATION_ID) -> OpenSource.ALERT_NOTIFICATION
            widgetKind != null -> OpenSource.WIDGET
            else -> OpenSource.LAUNCHER
        }
        analytics.log(
            AnalyticsEvent.APP_OPENED,
            AnalyticsParam.SOURCE to source,
            AnalyticsParam.WIDGET_KIND to widgetKind,
        )
        if (source == OpenSource.ALERT_NOTIFICATION) {
            analytics.log(
                AnalyticsEvent.ALERT_NOTIFICATION_OPENED,
                AnalyticsParam.SEVERITY to intent.getStringExtra(EXTRA_ALERT_SEVERITY),
            )
        }
    }

    /** The app can restart its screen before the place is shown, to change the theme for example. */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        alertLocationId?.let { outState.putInt(EXTRA_ALERT_LOCATION_ID, it) }
    }

    private fun Bundle.alertLocationId(): Int? =
        if (containsKey(EXTRA_ALERT_LOCATION_ID)) getInt(EXTRA_ALERT_LOCATION_ID) else null

    override fun onStop() {
        super.onStop()
        // Outlives this screen on purpose: the user is on the way to the home screen.
        val context = applicationContext
        CoroutineScope(Dispatchers.Default).launch {
            runCatching { WeatherWidgets.retryEmpty(context) }
        }
    }

    /** Skips drawing until the first city is on screen, so launch goes from splash to weather. */
    private fun holdSplashUntilContentReady() {
        val content = findViewById<View>(android.R.id.content)
        val deadline = SystemClock.uptimeMillis() + MAX_SPLASH_HOLD_MILLIS
        content.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    val canDraw = isLaunchContentReady || SystemClock.uptimeMillis() >= deadline
                    if (canDraw) {
                        content.viewTreeObserver.removeOnPreDrawListener(this)
                    }
                    return canDraw
                }
            }
        )
    }

    companion object {
        const val EXTRA_ALERT_LOCATION_ID = "alert_location_id"
        const val EXTRA_ALERT_SEVERITY = "alert_severity"
    }
}
