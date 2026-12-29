package com.rodrigmatrix.weatheryou.widgets.weather.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.TypedValue
import androidx.annotation.DrawableRes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import java.util.concurrent.ConcurrentHashMap

private const val INK_PIXELS = 64
private const val VISIBLE_ALPHA = 40
private val iconInks = ConcurrentHashMap<Int, RectF>()

/** The part of a weather icon that is not empty, as shares of its size. */
internal fun iconInk(context: Context, @DrawableRes icon: Int): RectF = iconInks.getOrPut(icon) {
    val full = RectF(0f, 0f, 1f, 1f)
    val drawable = ContextCompat.getDrawable(context, icon) ?: return@getOrPut full
    val bitmap = createBitmap(INK_PIXELS, INK_PIXELS)
    drawable.setBounds(0, 0, INK_PIXELS, INK_PIXELS)
    drawable.draw(Canvas(bitmap))
    val pixels = IntArray(INK_PIXELS * INK_PIXELS)
    bitmap.getPixels(pixels, 0, INK_PIXELS, 0, 0, INK_PIXELS, INK_PIXELS)
    val visible = pixels.indices.filter { pixels[it] ushr 24 > VISIBLE_ALPHA }
    if (visible.isEmpty()) return@getOrPut full
    RectF(
        visible.minOf { it % INK_PIXELS } / INK_PIXELS.toFloat(),
        visible.first() / INK_PIXELS / INK_PIXELS.toFloat(),
        (visible.maxOf { it % INK_PIXELS } + 1) / INK_PIXELS.toFloat(),
        (visible.last() / INK_PIXELS + 1) / INK_PIXELS.toFloat(),
    )
}

/** Where a line of bold text puts its letters. */
internal class TextLine(val height: Dp, val baseline: Dp, val degreeWidth: Dp)

internal fun textLine(context: Context, size: TextUnit): TextLine {
    val screen = context.resources.displayMetrics
    val paint = Paint().apply {
        typeface = Typeface.DEFAULT_BOLD
        // Android makes large text grow less than small text, so it has to do this conversion itself.
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, size.value, screen) / screen.density
    }
    val metrics = paint.fontMetrics
    return TextLine(
        height = (metrics.bottom - metrics.top).dp,
        baseline = -metrics.top.dp,
        degreeWidth = paint.measureText("°").dp,
    )
}
