package com.rodrigmatrix.weatheryou.widgets.weather.ui

import androidx.graphics.shapes.RoundedPolygon
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max

/**
 * The best place for the icon and the temperature inside a shape.
 *
 * @property scale how big they are, where 1 is the size that fills a cookie together with the city
 * @property x the middle of the content, as a share of the side of the widget
 * @property y the same from the top
 */
internal data class ShapeFit(val scale: Float, val x: Float, val y: Float)

/**
 * What people see of one line, without the empty space around letters. Shares of the side at scale 1.
 *
 * @property bottom the line that letters stand on
 * @property tail how far letters like g reach below it
 */
internal class ShapeLine(val top: Float, val bottom: Float, val width: Float, val tail: Float = 0f)

internal val IconLine = ShapeLine(top = 0f, bottom = 0.23f, width = 0.27f)
internal val TemperatureLine = ShapeLine(top = 0.29f, bottom = 0.48f, width = 0.42f)
internal val CityLine = ShapeLine(top = 0.55f, bottom = 0.61f, width = 0.46f, tail = 0.02f)

private val PlainLines = listOf(IconLine, TemperatureLine)
private val CityLines = PlainLines + CityLine

private const val GRID = 100
private const val CURVE_STEPS = 12
private const val MAX_SCALE = 1.2f
private const val MAX_CITY_SCALE = 1.05f
private const val MIN_SCALE = 0.4f

/** Free space between the content and the edge, as a share of the side. */
private const val MARGIN = 0.035f

/** Content in the middle looks best, so moving it away has to make it clearly bigger. */
private const val OFF_CENTER_COST = 1.2f

/** Tries every place and size and keeps the biggest one that stays inside the outline. */
internal fun shapeFit(polygon: RoundedPolygon, showsCity: Boolean): ShapeFit {
    val filled = polygon.filledCells()
    val lines = if (showsCity) CityLines else PlainLines
    val height = lines.last().bottom
    val maxScale = if (showsCity) MAX_CITY_SCALE else MAX_SCALE

    fun fits(scale: Float, x: Float, y: Float): Boolean = lines.all { line ->
        val top = y + (line.top - height / 2) * scale - MARGIN
        val bottom = y + (line.bottom + line.tail - height / 2) * scale + MARGIN
        val half = line.width / 2 * scale + MARGIN
        (0..4).all { step -> filled.contains(x - half, x + half, top + (bottom - top) * step / 4) }
    }

    var best = ShapeFit(MIN_SCALE, 0.5f, 0.5f)
    var bestScore = Float.NEGATIVE_INFINITY
    for (row in 25..75) for (column in 30..70) {
        val x = column / 100f
        val y = row / 100f
        val cost = OFF_CENTER_COST * max(abs(x - 0.5f), abs(y - 0.5f))
        var scale = maxScale
        // Smaller sizes at this place cannot win any more.
        while (scale >= MIN_SCALE && scale - cost > bestScore) {
            if (fits(scale, x, y)) {
                best = ShapeFit(scale, x, y)
                bestScore = scale - cost
            }
            scale -= 0.02f
        }
    }
    return best
}

/** For each row, how many cells before a column are inside the shape. */
private class FilledCells(private val counts: Array<IntArray>) {
    fun contains(left: Float, right: Float, y: Float): Boolean {
        val from = (left * GRID).toInt()
        val to = ceil(right * GRID).toInt() - 1
        val row = (y * GRID).toInt()
        if (left < 0 || y < 0 || to >= GRID || row >= GRID) return false
        return counts[row][to + 1] - counts[row][from] == to + 1 - from
    }
}

/** The outline scaled and centered like the one that is drawn, as a grid of cells. */
private fun RoundedPolygon.filledCells(): FilledCells {
    val xs = ArrayList<Float>()
    val ys = ArrayList<Float>()
    cubics.forEach { curve ->
        for (step in 0 until CURVE_STEPS) {
            val t = step / CURVE_STEPS.toFloat()
            val u = 1 - t
            fun at(a: Float, b: Float, c: Float, d: Float) = u * u * u * a + 3 * u * u * t * b + 3 * u * t * t * c + t * t * t * d
            xs += at(curve.anchor0X, curve.control0X, curve.control1X, curve.anchor1X)
            ys += at(curve.anchor0Y, curve.control0Y, curve.control1Y, curve.anchor1Y)
        }
    }
    val side = max(xs.max() - xs.min(), ys.max() - ys.min())
    val left = (xs.max() + xs.min() - side) / 2
    val top = (ys.max() + ys.min() - side) / 2
    val counts = Array(GRID) { row ->
        val y = top + side * (row + 0.5f) / GRID
        val crossings = xs.indices.mapNotNull { i ->
            val j = (i + 1) % xs.size
            if ((ys[i] > y) == (ys[j] > y)) null else xs[i] + (y - ys[i]) / (ys[j] - ys[i]) * (xs[j] - xs[i])
        }
        IntArray(GRID + 1).also { line ->
            for (column in 0 until GRID) {
                val x = left + side * (column + 0.5f) / GRID
                line[column + 1] = line[column] + crossings.count { it > x } % 2
            }
        }
    }
    return FilledCells(counts)
}
