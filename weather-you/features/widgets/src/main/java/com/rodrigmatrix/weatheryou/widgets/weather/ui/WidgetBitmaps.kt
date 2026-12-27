package com.rodrigmatrix.weatheryou.widgets.weather.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val COOKIE_SIDES = 9
private const val COOKIE_DEPTH = 0.055f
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

/** The scalloped shape of the city bubbles on the maps. White when [colors] is null, ready to be tinted. */
internal fun cookieBitmap(size: Int, colors: List<Color>?): Bitmap {
    val bitmap = createBitmap(size.coerceAtLeast(1), size.coerceAtLeast(1))
    val center = bitmap.width / 2f
    val radius = center / (1 + COOKIE_DEPTH)
    val path = Path()
    for (degree in 0 until 360) {
        val angle = degree * PI / 180
        val distance = radius * (1 + COOKIE_DEPTH * cos(COOKIE_SIDES * angle))
        val x = (center + distance * sin(angle)).toFloat()
        val y = (center - distance * cos(angle)).toFloat()
        if (degree == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    if (colors == null) paint.color = android.graphics.Color.WHITE else paint.vertical(colors, bitmap.height.toFloat())
    Canvas(bitmap).drawPath(path, paint)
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
