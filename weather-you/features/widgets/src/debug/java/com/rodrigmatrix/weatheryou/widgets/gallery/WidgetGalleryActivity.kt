@file:OptIn(ExperimentalGlanceRemoteViewsApi::class)

package com.rodrigmatrix.weatheryou.widgets.gallery

import android.app.Activity
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceTheme
import androidx.glance.action.action
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import com.rodrigmatrix.weatheryou.components.preview.PreviewFutureDaysForecast
import com.rodrigmatrix.weatheryou.components.preview.PreviewHourlyForecast
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetLook
import com.rodrigmatrix.weatheryou.widgets.weather.ui.ForecastContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.LocalWidgetColors
import com.rodrigmatrix.weatheryou.widgets.weather.ui.RainContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.ShapeContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.TomorrowContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.WidgetBackground
import com.rodrigmatrix.weatheryou.widgets.weather.ui.WidgetColors
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import kotlin.math.roundToInt

/**
 * Debug builds only: every widget at many sizes with made-up weather.
 * adb shell am start -n <package>/com.rodrigmatrix.weatheryou.widgets.gallery.WidgetGalleryActivity
 *   --es scene day|warm|cool --es look Sky|Wallpaper --es page forecast|small|extra
 */
class WidgetGalleryActivity : Activity() {

    private val scope = MainScope()
    private val remoteViews = GlanceRemoteViews()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val look = WidgetLook.valueOf(intent.getStringExtra("look") ?: "Sky")
        val weather = scene(intent.getStringExtra("scene") ?: "day")
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, 60.px, 0, 40.px)
        }
        window.decorView.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(0xFF8FA7A0.toInt(), 0xFFC9B79C.toInt(), 0xFFA9705C.toInt()),
        )
        setContentView(ScrollView(this).apply { addView(column) })
        val forecast = @Composable { ForecastContent(weather, look) }
        val rows: List<List<Pair<DpSize, @Composable () -> Unit>>> = when (intent.getStringExtra("page")) {
            "small" -> listOf(
                listOf(DpSize(170.dp, 90.dp) to forecast, DpSize(150.dp, 60.dp) to forecast),
                listOf(DpSize(370.dp, 90.dp) to forecast),
                listOf(DpSize(260.dp, 64.dp) to forecast),
                listOf(DpSize(176.dp, 176.dp) to forecast, DpSize(150.dp, 130.dp) to forecast),
            )
            "extra" -> listOf(
                listOf(DpSize(370.dp, 180.dp) to { RainContent(weather) }),
                listOf(DpSize(176.dp, 176.dp) to { RainContent(weather) }, DpSize(176.dp, 176.dp) to { TomorrowContent(weather) }),
                listOf(DpSize(370.dp, 180.dp) to { TomorrowContent(weather) }),
                listOf(DpSize(270.dp, 70.dp) to { TomorrowContent(weather) }),
            )
            else -> listOf(
                listOf(DpSize(370.dp, 176.dp) to forecast),
                listOf(DpSize(270.dp, 130.dp) to forecast),
                listOf(DpSize(340.dp, 150.dp) to forecast),
                listOf(DpSize(370.dp, 400.dp) to forecast),
            )
        }
        scope.launch {
            rows.forEach { row ->
                val line = LinearLayout(this@WidgetGalleryActivity).apply { gravity = Gravity.CENTER }
                column.addView(line)
                row.forEach { (size, content) -> line.show(size, weather, look, content, hasBackground = true) }
            }
            if (intent.getStringExtra("page") == "extra") {
                val line = LinearLayout(this@WidgetGalleryActivity)
                column.addView(line)
                listOf(176.dp, 90.dp).forEach { side ->
                    line.show(DpSize(side, side), weather, look, { ShapeContent(weather, look, action {}) }, hasBackground = false)
                }
            }
        }
    }

    private suspend fun LinearLayout.show(
        size: DpSize,
        weather: WeatherLocation,
        look: WidgetLook,
        content: @Composable () -> Unit,
        hasBackground: Boolean,
    ) {
        val views = remoteViews.compose(this@WidgetGalleryActivity, size) {
            CompositionLocalProvider(LocalWidgetColors provides WidgetColors.of(look, weather.isDaylight)) {
                GlanceTheme {
                    if (hasBackground) WidgetBackground(look, weather, action {}, content) else content()
                }
            }
        }.remoteViews
        val frame = FrameLayout(this@WidgetGalleryActivity)
        frame.addView(views.apply(this@WidgetGalleryActivity, frame), ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        addView(
            frame,
            LinearLayout.LayoutParams(size.width.value.roundToInt().px, size.height.value.roundToInt().px)
                .apply { setMargins(6.px, 6.px, 6.px, 6.px) },
        )
    }

    /** The clock of the made-up city is chosen so that it is noon by day and nine in the evening otherwise. */
    private fun scene(name: String): WeatherLocation {
        val isDay = name == "day"
        val offset = (if (isDay) 12 else 21) - DateTime.now(DateTimeZone.UTC).hourOfDay
        val zone = DateTimeZone.forOffsetHours(if (offset > 14) offset - 24 else offset)
        val start = DateTime.now(zone).withMinuteOfHour(0)
        val isCool = name == "cool"
        val chances = if (isDay) listOf(5, 5, 10, 30, 60, 70, 80, 65, 45, 25, 10, 5) else List(12) { if (it > 6) 20 else 5 }
        val sampleHour = PreviewHourlyForecast.first()
        val sampleDay = PreviewFutureDaysForecast.first()
        val highs = if (isCool || isDay) listOf(23, 16, 17, 20, 22, 21, 24, 19) else listOf(15, 21, 22, 20, 17, 19, 23, 24)
        val skies = listOf(
            WeatherCondition.PartlyCloudy, if (isCool) WeatherCondition.Rain else WeatherCondition.Clear,
            WeatherCondition.PartlyCloudy, WeatherCondition.Clear, WeatherCondition.ScatteredShowers,
            WeatherCondition.Cloudy, WeatherCondition.Clear, WeatherCondition.Snow,
        )
        return PreviewWeatherLocation.copy(
            name = "New York",
            isCurrentLocation = false,
            timeZone = zone.id,
            isDaylight = isDay,
            sunrise = start.withHourOfDay(7),
            sunset = start.withHourOfDay(18),
            currentCondition = if (isDay || isCool) WeatherCondition.PartlyCloudy else WeatherCondition.Clear,
            currentWeather = if (isDay) 21.0 else if (isCool) 18.0 else 10.0,
            hours = chances.mapIndexed { index, chance ->
                val time = start.plusHours(index)
                sampleHour.copy(
                    dateTime = time,
                    isDaylight = time.hourOfDay in 7..17,
                    temperature = (if (isDay) 21 + minOf(index, 4 - index) else 10 - index / 2).toDouble(),
                    weatherCondition = when {
                        chance >= 50 -> WeatherCondition.Rain
                        isDay || isCool || index > 2 -> WeatherCondition.PartlyCloudy
                        else -> WeatherCondition.Clear
                    },
                    precipitationProbability = chance.toDouble(),
                    precipitationType = PrecipitationType.Rain,
                )
            },
            days = highs.mapIndexed { index, high ->
                sampleDay.copy(
                    dateTime = start.withTimeAtStartOfDay().plusDays(index),
                    weatherCondition = skies[index],
                    maxTemperature = high.toDouble(),
                    minTemperature = (high - 7 - index % 4 * 2).toDouble(),
                )
            },
        )
    }

    private val Int.px get() = (this * resources.displayMetrics.density).roundToInt()

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
