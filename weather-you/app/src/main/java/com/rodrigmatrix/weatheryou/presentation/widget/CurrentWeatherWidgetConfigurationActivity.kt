package com.rodrigmatrix.weatheryou.presentation.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.lifecycleScope
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.compose.ScreenViewEffect
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.presentation.app.colorMode
import com.rodrigmatrix.weatheryou.presentation.app.themeMode
import com.rodrigmatrix.weatheryou.widgets.weather.WeatherWidgets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class CurrentWeatherWidgetConfigurationActivity : AppCompatActivity() {

    private val getAppSettingsUseCase by inject<GetAppSettingsUseCase>()
    private val analytics by inject<Analytics>()

    override fun onCreate(savedInstanceState: Bundle?) {
        // The top of the page is the wallpaper with a dark shade, so the icons on it are always white.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        setContent {
            val intent = intent
            val extras = intent.extras
            val widgetId = (extras?.getInt(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            ) ?: AppWidgetManager.INVALID_APPWIDGET_ID)
            ScreenViewEffect(analytics, "widget_settings")
            val settings by remember { getAppSettingsUseCase() }.collectAsState(AppSettings.DEFAULT)
            CompositionLocalProvider(LocalWeatherYouAppSettings provides settings) {
                WeatherYouTheme(themeMode = settings.themeMode(), colorMode = settings.colorMode()) {
                    CurrentWeatherWidgetConfigurationScreen(
                        widgetId = widgetId.toString(),
                        onConfigurationCancelled = {
                            val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                            setResult(RESULT_CANCELED, resultValue)
                            finish()
                        },
                        onConfigurationComplete = { look, shapeStyle ->
                            val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                            lifecycleScope.launch {
                                runCatching {
                                    WeatherWidgets.setLook(this@CurrentWeatherWidgetConfigurationActivity, widgetId, look)
                                    if (shapeStyle != null) {
                                        WeatherWidgets.setShapeStyle(this@CurrentWeatherWidgetConfigurationActivity, widgetId, shapeStyle)
                                    }
                                    WeatherWidgets.updateAll(this@CurrentWeatherWidgetConfigurationActivity)
                                }
                                setResult(RESULT_OK, resultValue)
                                finish()
                            }
                        }
                    )
                }
            }
        }
    }
}