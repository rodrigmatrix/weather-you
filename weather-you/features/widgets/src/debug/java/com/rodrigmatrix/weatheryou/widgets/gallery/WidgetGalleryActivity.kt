@file:OptIn(ExperimentalGlanceRemoteViewsApi::class)

package com.rodrigmatrix.weatheryou.widgets.gallery

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.core.view.children
import androidx.core.view.drawToBitmap
import androidx.glance.GlanceTheme
import androidx.glance.action.action
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import com.rodrigmatrix.weatheryou.components.extensions.getGradientList
import com.rodrigmatrix.weatheryou.components.preview.PreviewFutureDaysForecast
import com.rodrigmatrix.weatheryou.components.preview.PreviewHourlyForecast
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.weather.ShapeStyle
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetLook
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetShape
import com.rodrigmatrix.weatheryou.widgets.weather.ui.ForecastContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.LocalWidgetColors
import com.rodrigmatrix.weatheryou.widgets.weather.ui.MoonContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.RainContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.ShapeContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.SunContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.TomorrowContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.UvContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.WidgetBackground
import com.rodrigmatrix.weatheryou.widgets.weather.ui.WidgetColors
import com.rodrigmatrix.weatheryou.widgets.weather.ui.WindContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.shapeBitmap
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import java.io.File
import kotlin.math.roundToInt

/**
 * Debug builds only: every widget at many sizes with made-up weather.
 * adb shell am start -n <package>/com.rodrigmatrix.weatheryou.widgets.gallery.WidgetGalleryActivity
 *   --es scene day|warm|cool --es look Sky|Wallpaper --es page forecast|small|extra|new|shapes
 * Add --ez city true to write the city on the shapes.
 * Page previews has the widgets of the widget picker. Add --ez export true to save each widget as an image.
 * Page layers saves those widgets once per color. .agents/scripts/make-widget-previews.py turns them into the previews.
 * Add --es pin Shape|Sun|Wind|Uv|Moon|Rain|Tomorrow to put the real widget on the home screen.
 */
class WidgetGalleryActivity : Activity() {

    private val scope = MainScope()
    private val remoteViews = GlanceRemoteViews()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent.getStringExtra("pin")?.let { widget ->
            AppWidgetManager.getInstance(this)
                .requestPinAppWidget(ComponentName(this, "com.rodrigmatrix.weatheryou.widgets.weather.${widget}WidgetReceiver"), null, null)
        }
        val look = WidgetLook.valueOf(intent.getStringExtra("look") ?: "Sky")
        val showsCity = intent.getBooleanExtra("city", false)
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
        if (intent.getStringExtra("page") == "layers") {
            scope.launch { exportLayers(column, weather) }
            return
        }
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
            "new" -> {
                val all = listOf<@Composable () -> Unit>(
                    { SunContent(weather) }, { WindContent(weather) }, { UvContent(weather) }, { MoonContent(weather) },
                )
                all.chunked(2).map { pair -> pair.map { DpSize(176.dp, 176.dp) to it } } +
                    all.chunked(2).map { pair -> pair.map { DpSize(176.dp, 76.dp) to it } } +
                    all.map { listOf(DpSize(330.dp, 130.dp) to it) }
            }
            "previews" -> listOf(
                listOf(DpSize(370.dp, 176.dp) to forecast),
                listOf(DpSize(370.dp, 180.dp) to { RainContent(weather) }),
                listOf(DpSize(370.dp, 180.dp) to { TomorrowContent(weather) }),
                listOf(DpSize(176.dp, 176.dp) to { SunContent(weather) }, DpSize(176.dp, 176.dp) to { WindContent(weather) }),
                listOf(DpSize(176.dp, 176.dp) to { UvContent(weather) }, DpSize(176.dp, 176.dp) to { MoonContent(weather) }),
            )
            "shapes" -> emptyList()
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
            if (intent.getStringExtra("page") in listOf("extra", "previews")) {
                val line = LinearLayout(this@WidgetGalleryActivity)
                column.addView(line)
                listOf(176.dp, 90.dp).forEach { side -> line.showShape(side, weather, look, ShapeStyle(showsCity = showsCity)) }
            }
            if (intent.getStringExtra("page") == "shapes") {
                WidgetShape.entries.chunked(3).forEach { shapes ->
                    val line = LinearLayout(this@WidgetGalleryActivity).apply { gravity = Gravity.CENTER }
                    column.addView(line)
                    shapes.forEach { line.showShape(120.dp, weather, look, ShapeStyle(it, showsCity)) }
                }
            }
            if (intent.getBooleanExtra("export", false)) column.post { column.export("${intent.getStringExtra("page")}-$look") }
        }
    }

    /**
     * Everything but the background of the widgets in the picker. The first picture has every wallpaper color in
     * black and each of the next ones has one of them in white, so the difference is where that color goes.
     */
    private suspend fun exportLayers(column: LinearLayout, weather: WeatherLocation) {
        val wide = DpSize(370.dp, 176.dp)
        val square = DpSize(176.dp, 176.dp)
        val widgets = listOf<Triple<String, DpSize, @Composable (WidgetLook) -> Unit>>(
            Triple("forecast", wide) { ForecastContent(weather, it) },
            Triple("rain", wide) { RainContent(weather) },
            Triple("tomorrow", wide) { TomorrowContent(weather) },
            Triple("sun", square) { SunContent(weather) },
            Triple("wind", square) { WindContent(weather) },
            Triple("uv", square) { UvContent(weather) },
            Triple("moon", square) { MoonContent(weather) },
            Triple("shape", square) { ShapeContent(weather, it, ShapeStyle(), action {}, drawsShape = false) },
        )
        val folder = File(getExternalFilesDir(null), "layers").apply { mkdirs() }
        fun save(name: String, bitmap: Bitmap) =
            File(folder, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        for (layer in listOf("sky", "none") + LAYER_COLORS) {
            val look = if (layer == "sky") WidgetLook.Sky else WidgetLook.Wallpaper
            val configuration = Configuration(resources.configuration).apply {
                densityDpi = LAYER_DENSITY * DisplayMetrics.DENSITY_DEFAULT
                mcc = LAYER_COUNTRY
                mnc = LAYER_COLORS.indexOf(layer) + 1
            }
            val layerContext = applicationContext.createConfigurationContext(configuration)
            column.removeAllViews()
            val frames = widgets.map { (name, size, content) ->
                val views = remoteViews.compose(layerContext, size) {
                    CompositionLocalProvider(LocalWidgetColors provides WidgetColors.of(look, weather.isDaylight)) {
                        GlanceTheme { content(look) }
                    }
                }.remoteViews
                val frame = FrameLayout(layerContext)
                frame.addView(views.apply(layerContext, frame), ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                column.addView(frame, size.width.value.toInt() * LAYER_DENSITY, size.height.value.toInt() * LAYER_DENSITY)
                name to frame
            }
            // The hours of the forecast fade in.
            delay(1_000)
            frames.forEach { (name, frame) -> save("$name-$layer", frame.drawToBitmap()) }
        }
        save("shape-outline", shapeBitmap(ShapeStyle().shape, 176 * LAYER_DENSITY))
        File(folder, "sky.txt").writeText(weather.getGradientList().joinToString("\n") { "#%06X".format(it.toArgb() and 0xFFFFFF) })
    }

    private fun ViewGroup.export(name: String) {
        val widgets = children.flatMap { (it as ViewGroup).children }
        widgets.forEachIndexed { index, widget ->
            File(getExternalFilesDir(null), "$name-$index.png").outputStream().use {
                widget.drawToBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }

    private suspend fun LinearLayout.showShape(side: Dp, weather: WeatherLocation, look: WidgetLook, style: ShapeStyle) =
        show(DpSize(side, side), weather, look, { ShapeContent(weather, look, style, action {}) }, hasBackground = false)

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
            name = if (name == "warm") "Los Angeles" else "New York",
            windSpeed = 14.0,
            windDirection = 315.0,
            windGust = 26.0,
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
                    sunrise = start.plusDays(index).withTime(6, 42, 0, 0),
                    sunset = start.plusDays(index).withTime(18, 15, 0, 0),
                    moonPhase = MoonPhase.WaxingGibbous,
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

    private companion object {
        const val LAYER_DENSITY = 3

        /** Colors for this country code, which only test networks use, are in res/values-mcc999*. */
        const val LAYER_COUNTRY = 999
        val LAYER_COLORS = listOf("tile", "current", "accent", "bar", "content", "muted", "cooler", "on_cooler")
    }
}
