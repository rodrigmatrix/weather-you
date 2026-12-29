package com.rodrigmatrix.weatheryou.widgets.weather.ui

import android.content.Context
import android.os.Build
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.widgets.R
import com.rodrigmatrix.weatheryou.widgets.weather.HourTap

private val Buttons = intArrayOf(R.id.widget_hour_1, R.id.widget_hour_2, R.id.widget_hour_3, R.id.widget_hour_4, R.id.widget_hour_5, R.id.widget_hour_6, R.id.widget_hour_7, R.id.widget_hour_8, R.id.widget_hour_9)
private val Cells = intArrayOf(R.id.widget_hour_cell_1, R.id.widget_hour_cell_2, R.id.widget_hour_cell_3, R.id.widget_hour_cell_4, R.id.widget_hour_cell_5, R.id.widget_hour_cell_6, R.id.widget_hour_cell_7, R.id.widget_hour_cell_8, R.id.widget_hour_cell_9)
private val Icons = intArrayOf(R.id.widget_hour_icon_1, R.id.widget_hour_icon_2, R.id.widget_hour_icon_3, R.id.widget_hour_icon_4, R.id.widget_hour_icon_5, R.id.widget_hour_icon_6, R.id.widget_hour_icon_7, R.id.widget_hour_icon_8, R.id.widget_hour_icon_9)
private val Undos = intArrayOf(R.id.widget_hour_undo_1, R.id.widget_hour_undo_2, R.id.widget_hour_undo_3, R.id.widget_hour_undo_4, R.id.widget_hour_undo_5, R.id.widget_hour_undo_6, R.id.widget_hour_undo_7, R.id.widget_hour_undo_8, R.id.widget_hour_undo_9)

internal class HourButton(val hour: WeatherHour, val time: String, val temperature: String)

/** Text sizes in sp and heights in dp. */
internal class HourButtonSizes(val time: Float, val temperature: Float, val icon: Float, val showsTemperature: Boolean)

internal enum class HourButtonColors { Day, Night, Wallpaper }

/**
 * The hours as radio buttons. The home screen moves the highlight by itself, without waiting for the app
 * that then fills in the rest of the widget.
 */
@RequiresApi(Build.VERSION_CODES.S)
internal fun hourButtons(
    context: Context,
    appWidgetId: Int,
    hours: List<HourButton>,
    picked: Int,
    sizes: HourButtonSizes,
    colors: HourButtonColors,
): RemoteViews = RemoteViews(context.packageName, R.layout.widget_hours).apply {
    hours.take(Buttons.size).forEachIndexed { index, button ->
        val id = Buttons[index]
        val hour = button.hour
        setViewVisibility(id, View.VISIBLE)
        setViewVisibility(Cells[index], View.VISIBLE)
        setInt(id, "setBackgroundResource", background(index, hours.lastIndex, colors))
        if (colors == HourButtonColors.Wallpaper) {
            setColorStateList(id, "setTextColor", R.color.widget_hour_text)
        } else {
            setTextColor(id, android.graphics.Color.WHITE)
        }
        setTextViewText(id, label(context, button.time, button.temperature, sizes))
        setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_SP, sizes.time)
        setContentDescription(
            id,
            "${button.time}, ${button.temperature}, ${context.getString(hour.weatherCondition.getString(hour.isDaylight))}",
        )
        setImageViewResource(Icons[index], hour.weatherCondition.getStaticIcon(hour.isDaylight))
        setViewLayoutWidth(Icons[index], sizes.icon, TypedValue.COMPLEX_UNIT_DIP)
        setViewLayoutHeight(Icons[index], sizes.icon, TypedValue.COMPLEX_UNIT_DIP)
        // Without a temperature under it, the icon belongs in the lower part of the tile.
        if (!sizes.showsTemperature) {
            setViewLayoutMargin(Icons[index], RemoteViews.MARGIN_TOP, sizes.time, TypedValue.COMPLEX_UNIT_SP)
        }
        setOnCheckedChangeResponse(
            id,
            RemoteViews.RemoteResponse.fromPendingIntent(HourTap.pick(context, appWidgetId, index, hour.takeUnless { index == 0 })),
        )
        // A checked button ignores taps, so a view above it takes the one that goes back to now. The home screen
        // keeps its views between updates, so it has to be hidden again or this hour could not be picked twice.
        setOnClickPendingIntent(Undos[index], HourTap.undo(context, appWidgetId))
        setViewVisibility(Undos[index], if (index == picked && index > 0) View.VISIBLE else View.GONE)
    }
    setRadioGroupChecked(R.id.widget_hours, Buttons[picked])
}

/** The colours are part of the backgrounds, because a tint would change at once instead of fading. */
private fun background(index: Int, last: Int, colors: HourButtonColors) = when (colors) {
    HourButtonColors.Day -> position(index, last, R.drawable.widget_hour_first_day, R.drawable.widget_hour_middle_day, R.drawable.widget_hour_last_day)
    HourButtonColors.Night -> position(index, last, R.drawable.widget_hour_first_night, R.drawable.widget_hour_middle_night, R.drawable.widget_hour_last_night)
    HourButtonColors.Wallpaper ->
        position(index, last, R.drawable.widget_hour_first_wallpaper, R.drawable.widget_hour_middle_wallpaper, R.drawable.widget_hour_last_wallpaper)
}

private fun position(index: Int, last: Int, first: Int, middle: Int, end: Int) = when (index) {
    0 -> first
    last -> end
    else -> middle
}

/** The time and the temperature, with an empty line between them that leaves room for the icon. */
private fun label(context: Context, time: String, temperature: String, sizes: HourButtonSizes): CharSequence {
    val metrics = context.resources.displayMetrics
    val text = SpannableStringBuilder(time).append('\n')
    val gap = text.length
    text.append('\u00A0')
    // A line is about 1.17 times as tall as its text.
    text.setSpan(AbsoluteSizeSpan((sizes.icon * metrics.density / 1.17f).toInt()), gap, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    if (sizes.showsTemperature) {
        val start = text.append('\n').length
        text.append(temperature)
        val size = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizes.temperature, metrics)
        text.setSpan(AbsoluteSizeSpan(size.toInt()), start, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    return text
}
