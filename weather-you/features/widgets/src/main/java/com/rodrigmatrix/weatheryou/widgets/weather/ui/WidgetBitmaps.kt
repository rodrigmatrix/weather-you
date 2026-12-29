package com.rodrigmatrix.weatheryou.widgets.weather.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import androidx.graphics.shapes.toPath
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetShape
import kotlin.math.roundToInt

private val barColors = intArrayOf(0xFF5ACAF5.toInt(), 0xFFFFD25A.toInt())

private fun Paint.vertical(colors: List<Color>, height: Float) = apply {
    shader = LinearGradient(0f, 0f, 0f, height, colors.map { it.toArgb() }.toIntArray(), null, Shader.TileMode.CLAMP)
    isDither = true
}

/** The sky behind a whole widget. Android rounds the corners itself when [radius] is 0. */
internal fun skyBitmap(colors: List<Color>, width: Int, height: Int, radius: Float): Bitmap {
    val bitmap = createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1))
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).vertical(colors, bitmap.height.toFloat())
    Canvas(bitmap).drawRoundRect(0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat(), radius, radius, paint)
    return bitmap
}

/** Fills [size] as far as the shape allows and centers it. */
internal fun Path.fitted(size: Float): Path {
    val path = this
    val bounds = RectF().also { path.computeBounds(it, true) }
    val scale = size / maxOf(bounds.width(), bounds.height())
    path.transform(
        Matrix().apply {
            setTranslate(-bounds.centerX(), -bounds.centerY())
            postScale(scale, scale)
            postTranslate(size / 2, size / 2)
        },
    )
    return path
}

/** The outline of the shape widget. White when [colors] is null, ready to be tinted. */
fun shapeBitmap(shape: WidgetShape, size: Int, colors: List<Color>? = null): Bitmap {
    val bitmap = createBitmap(size.coerceAtLeast(1), size.coerceAtLeast(1))
    val side = bitmap.width.toFloat()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    if (colors == null) paint.color = android.graphics.Color.WHITE else paint.vertical(colors, side)
    Canvas(bitmap).drawPath(shape.polygon.toPath(Path()).fitted(side), paint)
    return bitmap
}

/** Part of a temperature bar, from [start] to [end] of its width. White when not [colorful], ready to be tinted. */
internal fun rangeBitmap(
    width: Int,
    height: Int,
    start: Float,
    end: Float,
    colorful: Boolean,
    alpha: Int = 255,
    reversed: Boolean = false,
): Bitmap {
    val bitmap = createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1))
    val radius = height / 2f
    val left = (start * width).coerceAtMost(width - height.toFloat()).coerceAtLeast(0f)
    val right = (end * width).coerceAtLeast(left + height)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    if (colorful) {
        paint.shader = LinearGradient(left, 0f, right, 0f, if (reversed) barColors.reversedArray() else barColors, null, Shader.TileMode.CLAMP)
    } else {
        paint.color = android.graphics.Color.WHITE
        paint.alpha = alpha
    }
    Canvas(bitmap).drawRoundRect(left, 0f, right, height.toFloat(), radius, radius, paint)
    return bitmap
}

internal fun Float.toPx(density: Float) = (this * density).roundToInt()
