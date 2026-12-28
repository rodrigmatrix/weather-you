package com.rodrigmatrix.weatheryou.presentation.map

import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.roundToInt

/** Finds how rain moved between two hours, so it can travel across the map instead of only fading. */
internal object RainMotion {
    const val STEP = 4
    private const val PASSES = 6
    private const val LIMIT = 3f
    private const val STEADINESS = 0.0004f

    /** East and south movement in cells of the original grids, one value for every [STEP] cells. */
    fun between(from: WeatherGrid, to: WeatherGrid): Pair<WeatherGrid, WeatherGrid> {
        val width = from.columns / STEP
        val height = (from.rows - 1) / STEP + 1
        val before = Plane(width, height).also { it.shrink(from) }.blurred(0.5f)
        val after = Plane(width, height).also { it.shrink(to) }.blurred(0.5f)
        val wetness = Plane(width, height)
        for (i in wetness.values.indices) {
            wetness.values[i] = maxOf(before.values[i], after.values[i]) + 0.001f
        }
        var moveX = Plane(width, height)
        var moveY = Plane(width, height)
        repeat(PASSES) {
            // Least squares over a neighbourhood: the shift that best explains the remaining difference.
            val xx = Plane(width, height)
            val xy = Plane(width, height)
            val yy = Plane(width, height)
            val xt = Plane(width, height)
            val yt = Plane(width, height)
            for (y in 0 until height) for (x in 0 until width) {
                val i = y * width + x
                val halfX = moveX.values[i] / 2
                val halfY = moveY.values[i] / 2
                val gradientX = (before.at(x - halfX + 1, y - halfY) - before.at(x - halfX - 1, y - halfY) +
                    after.at(x + halfX + 1, y + halfY) - after.at(x + halfX - 1, y + halfY)) / 4
                val gradientY = (before.at(x - halfX, y - halfY + 1) - before.at(x - halfX, y - halfY - 1) +
                    after.at(x + halfX, y + halfY + 1) - after.at(x + halfX, y + halfY - 1)) / 4
                val difference = after.at(x + halfX, y + halfY) - before.at(x - halfX, y - halfY)
                xx.values[i] = gradientX * gradientX
                xy.values[i] = gradientX * gradientY
                yy.values[i] = gradientY * gradientY
                xt.values[i] = gradientX * difference
                yt.values[i] = gradientY * difference
            }
            val sumXX = xx.blurred(WINDOW)
            val sumXY = xy.blurred(WINDOW)
            val sumYY = yy.blurred(WINDOW)
            val sumXT = xt.blurred(WINDOW)
            val sumYT = yt.blurred(WINDOW)
            for (i in moveX.values.indices) {
                val a = sumXX.values[i] + STEADINESS
                val b = sumXY.values[i]
                val c = sumYY.values[i] + STEADINESS
                val determinant = a * c - b * b
                val stepX = -(c * sumXT.values[i] - b * sumYT.values[i]) / determinant
                val stepY = -(a * sumYT.values[i] - b * sumXT.values[i]) / determinant
                moveX.values[i] = ((moveX.values[i] + stepX).coerceIn(-LIMIT, LIMIT)) * wetness.values[i]
                moveY.values[i] = ((moveY.values[i] + stepY).coerceIn(-LIMIT, LIMIT)) * wetness.values[i]
            }
            // Wet areas decide how the dry areas around them move.
            val weight = wetness.blurred(SMOOTHING)
            moveX = moveX.blurred(SMOOTHING)
            moveY = moveY.blurred(SMOOTHING)
            for (i in moveX.values.indices) {
                moveX.values[i] /= weight.values[i]
                moveY.values[i] /= weight.values[i]
            }
        }
        return moveX.encoded() to moveY.encoded()
    }

    private const val WINDOW = 3f
    private const val SMOOTHING = 1.6f

    private fun Plane.encoded() = WeatherGrid(
        width,
        height,
        ByteArray(values.size) {
            (values[it] * STEP * WeatherField.TRAVEL_SCALE + WeatherField.VECTOR_ZERO)
                .roundToInt().coerceIn(0, 255).toByte()
        },
    )

    /** Values around the world: columns wrap and rows stop at the poles. */
    private class Plane(val width: Int, val height: Int) {
        val values = FloatArray(width * height)

        fun shrink(grid: WeatherGrid) {
            for (y in 0 until height) for (x in 0 until width) {
                var sum = 0
                for (dy in -STEP / 2..STEP / 2) for (dx in -STEP / 2..STEP / 2) {
                    sum += grid.raw(x * STEP + dx, y * STEP + dy)
                }
                values[y * width + x] = sum / (255f * (STEP + 1) * (STEP + 1))
            }
        }

        fun at(x: Float, y: Float): Float {
            val left = floor(x).toInt()
            val safeY = y.coerceIn(0f, height - 1.001f)
            val top = safeY.toInt()
            val fx = x - left
            val fy = safeY - top
            val column = left.mod(width)
            val next = if (column + 1 == width) 0 else column + 1
            val row = top * width
            val upper = values[row + column] + (values[row + next] - values[row + column]) * fx
            val lower = values[row + width + column] +
                (values[row + width + next] - values[row + width + column]) * fx
            return upper + (lower - upper) * fy
        }

        fun blurred(sigma: Float): Plane {
            val radius = (sigma * 2.5f).toInt() + 1
            val weights = FloatArray(radius * 2 + 1) { exp(-(it - radius) * (it - radius) / (2 * sigma * sigma)) }
            val total = weights.sum()
            for (i in weights.indices) weights[i] /= total
            val rowsDone = Plane(width, height)
            val result = Plane(width, height)
            for (y in 0 until height) for (x in 0 until width) {
                var sum = 0f
                for (k in -radius..radius) {
                    var column = x + k
                    if (column < 0) column += width else if (column >= width) column -= width
                    sum += values[y * width + column] * weights[k + radius]
                }
                rowsDone.values[y * width + x] = sum
            }
            for (y in 0 until height) for (k in -radius..radius) {
                val source = (y + k).coerceIn(0, height - 1) * width
                val weight = weights[k + radius]
                val target = y * width
                for (x in 0 until width) result.values[target + x] += rowsDone.values[source + x] * weight
            }
            return result
        }
    }
}