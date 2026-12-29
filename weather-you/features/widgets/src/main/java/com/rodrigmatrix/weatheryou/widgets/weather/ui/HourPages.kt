package com.rodrigmatrix.weatheryou.widgets.weather.ui

import android.content.Context
import android.content.res.ColorStateList
import android.os.Build
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.RelativeSizeSpan
import android.text.style.TypefaceSpan
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.appwidget.AndroidRemoteViews
import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.R
import com.rodrigmatrix.weatheryou.widgets.weather.LocalPreviewHour

private val Pages = intArrayOf(R.id.widget_page_2, R.id.widget_page_3, R.id.widget_page_4, R.id.widget_page_5, R.id.widget_page_6, R.id.widget_page_7, R.id.widget_page_8, R.id.widget_page_9)
private val Temperatures = intArrayOf(R.id.widget_page_temperature_2, R.id.widget_page_temperature_3, R.id.widget_page_temperature_4, R.id.widget_page_temperature_5, R.id.widget_page_temperature_6, R.id.widget_page_temperature_7, R.id.widget_page_temperature_8, R.id.widget_page_temperature_9)
private val Details = intArrayOf(R.id.widget_page_details_2, R.id.widget_page_details_3, R.id.widget_page_details_4, R.id.widget_page_details_5, R.id.widget_page_details_6, R.id.widget_page_details_7, R.id.widget_page_details_8, R.id.widget_page_details_9)
private val Titles = intArrayOf(R.id.widget_page_title_2, R.id.widget_page_title_3, R.id.widget_page_title_4, R.id.widget_page_title_5, R.id.widget_page_title_6, R.id.widget_page_title_7, R.id.widget_page_title_8, R.id.widget_page_title_9)
private val DetailLines = intArrayOf(R.id.widget_page_detail_2, R.id.widget_page_detail_3, R.id.widget_page_detail_4, R.id.widget_page_detail_5, R.id.widget_page_detail_6, R.id.widget_page_detail_7, R.id.widget_page_detail_8, R.id.widget_page_detail_9)
private val Icons = intArrayOf(R.id.widget_page_icon_2, R.id.widget_page_icon_3, R.id.widget_page_icon_4, R.id.widget_page_icon_5, R.id.widget_page_icon_6, R.id.widget_page_icon_7, R.id.widget_page_icon_8, R.id.widget_page_icon_9)

/** The first page: the weather now, with the message about tomorrow in place of the details when there is one. */
internal class NowPage(val weather: WeatherLocation, val title: String, val detail: String, val trend: NowTrend? = null) {
    /** Read aloud in place of the texts, which would be announced as buttons. */
    @Composable
    fun description() = listOfNotNull(
        weather.currentWeather.temperatureString(),
        trend?.title ?: title.ifEmpty { null },
        trend?.detail ?: detail.ifEmpty { null },
    ).joinToString()
}

internal class NowTrend(
    val title: String,
    val detail: String,
    val icon: Int,
    val container: Int,
    val content: Int,
    val titleSize: Float,
    val detailSize: Float,
    val height: Float,
)

/** Which parts of an hour fit, and the size of its temperature in sp. */
internal class HourPageStyle(val temperature: Float, val showsDetails: Boolean, val showsIcon: Boolean)

/**
 * The weather [now] and the weather of every other hour in [hours] on top of each other, with only the picked one visible.
 * All of them are on the home screen already, so it can fade from one to the other when the pick changes.
 */
@RequiresApi(Build.VERSION_CODES.S)
@Composable
internal fun HourPages(hours: List<WeatherHour>, now: NowPage, style: HourPageStyle, modifier: GlanceModifier) {
    val context = LocalContext.current
    val colors = LocalWidgetColors.current
    val preview = LocalPreviewHour.current
    val temperatureSize = textSize(style.temperature).value
    val titleSize = textSize(16f).value
    val detailSize = textSize(13f).value
    val views = RemoteViews(context.packageName, R.layout.widget_pages).apply {
        var isPicked = false
        var description = now.description()
        hours.drop(1).take(Pages.size).forEachIndexed { index, hour ->
            val isThis = preview != null && hour.dateTime.isEqual(preview.dateTime)
            isPicked = isPicked || isThis
            setViewVisibility(Pages[index], View.VISIBLE)
            check(isThis, Temperatures[index], Titles[index], DetailLines[index], Icons[index])
            if (isThis) description = "${hour.temperature.temperatureString()}, ${hour.title(context)}, ${hour.details(context)}"
            text(Temperatures[index], hour.temperature.temperatureString(), temperatureSize)
            setViewVisibility(Details[index], if (style.showsDetails) View.VISIBLE else View.GONE)
            text(Titles[index], hour.title(context), titleSize)
            text(DetailLines[index], hour.details(context), detailSize)
            if (colors.seeThrough) {
                setTextColor(Temperatures[index], android.graphics.Color.WHITE)
                setTextColor(Titles[index], android.graphics.Color.WHITE)
                setTextColor(DetailLines[index], MUTED_ON_SKY)
            } else {
                setColor(Temperatures[index], "setTextColor", R.color.widget_content)
                setColor(Titles[index], "setTextColor", R.color.widget_content)
                setColor(DetailLines[index], "setTextColor", R.color.widget_muted)
            }
            setViewVisibility(Icons[index], if (style.showsIcon) View.VISIBLE else View.GONE)
            setInt(Icons[index], "setBackgroundResource", hour.weatherCondition.getStaticIcon(hour.isDaylight))
        }
        check(
            !isPicked, R.id.widget_now_temperature, R.id.widget_now_title, R.id.widget_now_pin, R.id.widget_now_detail,
            R.id.widget_now_trend_text, R.id.widget_now_trend_icon, R.id.widget_now_icon,
        )
        setContentDescription(R.id.widget_pages, description)
        now(now, style, colors.seeThrough, temperatureSize, titleSize, detailSize)
        if (now.trend != null) trend(now.trend)
    }
    // Without Glance content in it: that would reuse the ids of the rest of the widget.
    AndroidRemoteViews(views, modifier)
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
private fun RemoteViews.now(
    now: NowPage,
    style: HourPageStyle,
    seeThrough: Boolean,
    temperatureSize: Float,
    titleSize: Float,
    detailSize: Float,
) {
    val hasTrend = now.trend != null
    text(R.id.widget_now_temperature, now.weather.currentWeather.temperatureString(), temperatureSize)
    setViewVisibility(R.id.widget_now_details, if (style.showsDetails && !hasTrend) View.VISIBLE else View.GONE)
    setViewVisibility(R.id.widget_now_trend, if (hasTrend) View.VISIBLE else View.GONE)
    setViewVisibility(R.id.widget_now_icon, if (style.showsIcon && !hasTrend) View.VISIBLE else View.GONE)
    text(R.id.widget_now_title, now.title, titleSize)
    text(R.id.widget_now_detail, now.detail, detailSize)
    setViewVisibility(R.id.widget_now_pin, if (now.weather.isCurrentLocation) View.VISIBLE else View.GONE)
    if (seeThrough) {
        setTextColor(R.id.widget_now_temperature, android.graphics.Color.WHITE)
        setTextColor(R.id.widget_now_title, android.graphics.Color.WHITE)
        setTextColor(R.id.widget_now_detail, MUTED_ON_SKY)
        setColorStateList(R.id.widget_now_pin, "setBackgroundTintList", ColorStateList.valueOf(MUTED_ON_SKY))
    } else {
        setColor(R.id.widget_now_temperature, "setTextColor", R.color.widget_content)
        setColor(R.id.widget_now_title, "setTextColor", R.color.widget_content)
        setColor(R.id.widget_now_detail, "setTextColor", R.color.widget_muted)
        setColorStateList(R.id.widget_now_pin, "setBackgroundTintList", R.color.widget_muted)
    }
    setInt(R.id.widget_now_icon, "setBackgroundResource", now.weather.currentCondition.getStaticIcon(now.weather.isDaylight))
}

@RequiresApi(Build.VERSION_CODES.S)
private fun RemoteViews.trend(trend: NowTrend) {
    val text = SpannableStringBuilder(trend.title).append('\n')
    val start = text.length
    text.append(trend.detail)
    text.setSpan(RelativeSizeSpan(trend.detailSize / trend.titleSize), start, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    text.setSpan(TypefaceSpan("sans-serif-medium"), start, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    setTextViewText(R.id.widget_now_trend_text, text)
    setTextViewTextSize(R.id.widget_now_trend_text, TypedValue.COMPLEX_UNIT_SP, trend.titleSize)
    setTextColor(R.id.widget_now_trend_text, trend.content)
    setColorStateList(R.id.widget_now_trend_text, "setBackgroundTintList", ColorStateList.valueOf(trend.container))
    setViewLayoutHeight(R.id.widget_now_trend_text, trend.height, TypedValue.COMPLEX_UNIT_DIP)
    setInt(R.id.widget_now_trend_icon, "setBackgroundResource", trend.icon)
    setColorStateList(R.id.widget_now_trend_icon, "setBackgroundTintList", ColorStateList.valueOf(trend.content))
}

@RequiresApi(Build.VERSION_CODES.S)
private fun RemoteViews.check(isChecked: Boolean, vararg ids: Int) = ids.forEach { setCompoundButtonChecked(it, isChecked) }

private const val MUTED_ON_SKY = 0xE6FFFFFF.toInt()

private fun RemoteViews.text(id: Int, text: String, size: Float) {
    setTextViewText(id, text)
    setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_SP, size)
}

@Composable
internal fun WeatherHour.title(context: Context) =
    "${dateTime.shortTime(context)}, ${context.getString(weatherCondition.getString(isDaylight))}"

@Composable
internal fun WeatherHour.details(context: Context): String {
    val rain = context.getString(R.string.widget_rain_chance, precipitationProbability.percentageString())
    return "$rain\u2003${context.getString(R.string.widget_wind, windSpeed.windString(context))}"
}
