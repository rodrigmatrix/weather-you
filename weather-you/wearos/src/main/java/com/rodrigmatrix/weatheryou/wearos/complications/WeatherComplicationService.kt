package com.rodrigmatrix.weatheryou.wearos.complications

import android.content.Context
import android.graphics.drawable.Icon
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.wear.watchface.complications.data.ColorRamp
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.MonochromaticImageComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.RangedValueComplicationData
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.data.SmallImage
import androidx.wear.watchface.complications.data.SmallImageComplicationData
import androidx.wear.watchface.complications.data.SmallImageType
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceService
import androidx.wear.watchface.complications.datasource.ComplicationDataTimeline
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.TimeInterval
import androidx.wear.watchface.complications.datasource.TimelineEntry
import com.rodrigmatrix.weatheryou.wearos.R
import com.rodrigmatrix.weatheryou.wearos.presentation.details.WearDetailSection
import com.rodrigmatrix.weatheryou.wearos.surfaces.PreviewWatchWeather
import com.rodrigmatrix.weatheryou.wearos.surfaces.WatchSurfaces
import com.rodrigmatrix.weatheryou.wearos.surfaces.WatchWeather
import com.rodrigmatrix.weatheryou.wearos.surfaces.WatchWeatherSource
import com.rodrigmatrix.weatheryou.wearos.surfaces.WeatherMoment
import com.rodrigmatrix.weatheryou.wearos.surfaces.openAppIntent
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.joda.time.DateTime
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** What a complication says, whatever shape the watch face gives it. */
data class ComplicationContent(
    /** Seven characters at most, or watch faces cut it. */
    val text: String,
    val description: String,
    @DrawableRes val icon: Int,
    /** For slots that show an image in full color. */
    @DrawableRes val colorIcon: Int = icon,
    val title: String? = null,
    val longText: String = text,
    val longTitle: String? = null,
    val range: ComplicationRange? = null,
)

/** [value], [min] and [max] are in the unit the user picked, because watch faces can print them. */
data class ComplicationRange(val value: Float, val min: Float, val max: Float, val colors: List<Color>)

/**
 * Sends the watch face the conditions now together with the ones for the next hours, so it can
 * move on by itself without waking the app.
 */
abstract class WeatherComplicationService(
    private val section: WearDetailSection?,
) : ComplicationDataSourceService(), KoinComponent {

    private val weatherSource: WatchWeatherSource by inject()

    protected open val opensApp = true
    protected open val unavailableRange = ComplicationRange(0f, 0f, 1f, listOf(Color.Gray, Color.Gray))

    abstract fun contentAt(context: Context, weather: WatchWeather, moment: WeatherMoment): ComplicationContent?

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        val weather = PreviewWatchWeather
        return contentAt(this, weather, weather.current)?.toData(type)
    }

    override fun onComplicationRequest(request: ComplicationRequest, listener: ComplicationRequestListener) {
        // The watch often closes the service before the weather is read, so this must not end with it.
        requestScope.launch {
            val timeline = try {
                timelineFor(request.complicationType)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w(TAG, "Could not read the weather for a complication", exception)
                null
            }
            listener.onComplicationDataTimeline(timeline)
        }
    }

    private suspend fun timelineFor(type: ComplicationType): ComplicationDataTimeline? {
        WatchSurfaces.onShown(this)
        val weather = weatherSource.load()
        val current = weather
            ?.let { contentAt(this, it, it.current) }
            ?.toData(type)
            ?: return unavailableData(type)?.let { ComplicationDataTimeline(it, emptyList()) }
        val later = weather.laterMoments.take(TIMELINE_HOURS).mapNotNull { moment ->
            contentAt(this, weather, moment)?.toData(type)?.let { TimelineEntry(moment.time.hourInterval(), it) }
        }
        return ComplicationDataTimeline(current, later)
    }

    /** Shown without a city or without access to the watch app. */
    protected open fun unavailableData(type: ComplicationType): ComplicationData? = unavailable().toData(type)

    private fun unavailable() = ComplicationContent(
        text = "--",
        description = getString(R.string.surface_open_app),
        icon = R.drawable.ic_mono_partly_day,
        longText = getString(R.string.surface_open_app),
        range = unavailableRange,
    )

    private fun ComplicationContent.toData(type: ComplicationType): ComplicationData? {
        val description = description.asText()
        val image = MonochromaticImage.Builder(Icon.createWithResource(this@WeatherComplicationService, icon)).build()
        // Lets a watch face show the weather in color next to the text.
        val colorImage = SmallImage.Builder(
            Icon.createWithResource(this@WeatherComplicationService, colorIcon),
            SmallImageType.ICON,
        ).setAmbientImage(Icon.createWithResource(this@WeatherComplicationService, icon)).build()
        val textImage = colorImage.takeIf { colorIcon != icon }
        val open = if (opensApp) openAppIntent(this@WeatherComplicationService, section) else null
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(text.asText(), description)
                .setTitle(title?.asText())
                .setMonochromaticImage(image)
                .setSmallImage(textImage)
                .setTapAction(open)
                .build()

            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(longText.asText(), description)
                .setTitle(longTitle?.asText())
                .setMonochromaticImage(image)
                .setSmallImage(textImage)
                .setTapAction(open)
                .build()

            ComplicationType.RANGED_VALUE -> range?.let { range ->
                RangedValueComplicationData.Builder(
                    value = range.value.coerceIn(range.min, range.max),
                    min = range.min,
                    max = range.max,
                    contentDescription = description,
                )
                    .setColorRamp(ColorRamp(range.colors.map { it.toArgb() }.toIntArray(), interpolated = true))
                    .setText(text.asText())
                    .setTitle(title?.asText())
                    .setMonochromaticImage(image)
                    .setSmallImage(textImage)
                    .setTapAction(open)
                    .build()
            }

            ComplicationType.MONOCHROMATIC_IMAGE -> MonochromaticImageComplicationData.Builder(image, description)
                .setTapAction(open)
                .build()

            ComplicationType.SMALL_IMAGE -> SmallImageComplicationData.Builder(colorImage, description)
                .setTapAction(open)
                .build()

            else -> null
        }
    }

    private fun String.asText() = PlainComplicationText.Builder(this).build()

    private fun DateTime.hourInterval() =
        TimeInterval(Instant.ofEpochMilli(millis), Instant.ofEpochMilli(plusHours(1).millis))

    private companion object {
        const val TAG = "WeatherComplication"
        const val TIMELINE_HOURS = 12
        val requestScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    }
}
