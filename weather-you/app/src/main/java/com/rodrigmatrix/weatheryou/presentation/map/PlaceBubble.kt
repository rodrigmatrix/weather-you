package com.rodrigmatrix.weatheryou.presentation.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import androidx.annotation.DrawableRes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.graphics.shapes.toPath
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WindUnitPreference
import kotlin.math.atan2

internal data class MapPlace(
    val id: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val celsius: Double,
    @DrawableRes val icon: Int,
    val isMain: Boolean,
)

/** Width of the bubble, and how far its middle is above the city. */
internal fun MapPlace.bubbleSizeDp() = if (isMain) MAIN_BUBBLE_DP else BUBBLE_DP

internal const val BUBBLE_POINTER_DP = 7
private const val MAIN_BUBBLE_DP = 68
private const val BUBBLE_DP = 48

internal data class MapUnits(val temperature: TemperaturePreference, val wind: WindUnitPreference)

/** What the bubble over a city says for one layer at one moment. */
internal data class PlaceBubble(
    val value: String,
    val color: Color,
    @DrawableRes val icon: Int? = null,
    /** Direction the wind blows towards, clockwise from north. */
    val windDegrees: Float? = null,
) {
    companion object {
        private val Night = Color(0xFF161B33)

        fun of(place: MapPlace, field: WeatherField, position: Float, units: MapUnits): PlaceBubble {
            val value = field.valueAt(place.latitude, place.longitude, position)
            val color = field.layer.palette.colorAt(value).copy(alpha = 1f)
            return when (field.layer) {
                MapLayer.Precipitation -> PlaceBubble(
                    value = MapValues.degrees(place.celsius, units.temperature),
                    color = Night,
                    icon = place.icon.takeIf { place.isMain },
                )
                MapLayer.Temperature -> PlaceBubble(
                    MapValues.degrees(MapValues.toCelsius(value), units.temperature),
                    color,
                )
                MapLayer.AirQuality -> PlaceBubble(MapValues.toAqi(value).toString(), color)
                MapLayer.Wind -> {
                    val wind = FloatArray(2)
                    field.windAt(MapArea.x(place.longitude), MapArea.y(place.latitude), position, wind)
                    PlaceBubble(
                        value = MapValues.kmhIn(MapValues.toKmh(value), units.wind).toString(),
                        color = color,
                        windDegrees = Math.toDegrees(atan2(wind[0], -wind[1]).toDouble()).toFloat(),
                    )
                }
            }
        }
    }
}

/** Draws the bubble with an expressive outline: a cookie for the main city and a circle for the others. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun PlaceBubble.draw(context: Context, isMain: Boolean): Bitmap {
    val metrics = context.resources.displayMetrics
    val size = (if (isMain) MAIN_BUBBLE_DP else BUBBLE_DP) * metrics.density
    val pointer = BUBBLE_POINTER_DP * metrics.density
    val content = if (color.luminance() > 0.36f) 0xFF14181D.toInt() else 0xFFFFFFFF.toInt()
    val bitmap = createBitmap(size.toInt(), (size + pointer).toInt())
    bitmap.density = metrics.densityDpi
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val center = size / 2

    val outline = Path()
    (if (isMain) MaterialShapes.Cookie9Sided else MaterialShapes.Circle).toPath(outline)
    val inset = 2 * metrics.density
    outline.transform(
        Matrix().apply {
            setScale(size - inset * 2, size - inset * 2)
            postTranslate(inset, inset)
        },
    )
    outline.op(
        Path().apply {
            moveTo(center - pointer, size - pointer * 1.4f)
            lineTo(center + pointer, size - pointer * 1.4f)
            lineTo(center, size + pointer)
            close()
        },
        Path.Op.UNION,
    )
    paint.color = color.toArgb()
    canvas.drawPath(outline, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 1.5f * metrics.density
    paint.color = 0xE6FFFFFF.toInt()
    canvas.drawPath(outline, paint)

    paint.style = Paint.Style.FILL
    paint.color = content
    paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    paint.textAlign = Paint.Align.CENTER
    paint.textSize = size * 0.32f
    val hasExtra = icon != null || windDegrees != null
    val baseline = if (hasExtra) size * 0.49f else center - (paint.ascent() + paint.descent()) / 2
    val opticalShift = if (value.endsWith("\u00B0")) size * 0.03f else 0f
    canvas.drawText(value, center + opticalShift, baseline, paint)

    icon?.let { ContextCompat.getDrawable(context, it) }?.run {
        val iconSize = size * 0.3f
        val top = size * 0.54f
        setBounds(
            (center - iconSize / 2).toInt(),
            top.toInt(),
            (center + iconSize / 2).toInt(),
            (top + iconSize).toInt(),
        )
        draw(canvas)
    }
    windDegrees?.let { degrees ->
        val middle = size * 0.69f
        val half = size * 0.12f
        canvas.save()
        canvas.rotate(degrees, center, middle)
        val arrow = Path().apply {
            moveTo(center, middle - half)
            lineTo(center + half * 0.8f, middle + half)
            lineTo(center, middle + half * 0.5f)
            lineTo(center - half * 0.8f, middle + half)
            close()
        }
        canvas.drawPath(arrow, paint)
        canvas.restore()
    }
    return bitmap
}