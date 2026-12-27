package com.rodrigmatrix.weatheryou.presentation.navigation

import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.rodrigmatrix.weatheryou.widgets.weather.WeatherWidgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.rodrigmatrix.weatheryou.presentation.app.WeatherYouMobileApp

private const val MAX_SPLASH_HOLD_MILLIS = 2_000L

class MainActivity : AppCompatActivity() {

    private var isLaunchContentReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            WeatherYouMobileApp(onLaunchContentReady = { isLaunchContentReady = true })
        }
        if (savedInstanceState == null) {
            holdSplashUntilContentReady()
        }
    }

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
}
