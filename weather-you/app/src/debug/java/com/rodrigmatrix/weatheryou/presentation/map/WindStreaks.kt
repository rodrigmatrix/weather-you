package com.rodrigmatrix.weatheryou.presentation.map

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlin.random.Random

/** Streaks that travel with the wind. When animations are off they are drawn once and stay still. */
@Composable
internal fun WindStreaks(
    field: WeatherField,
    area: () -> MapArea?,
    position: () -> Float,
    animate: Boolean,
    modifier: Modifier = Modifier,
    places: List<MapPlace> = emptyList(),
    dpPerStreak: Int = 480,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val streaks = remember(field) { WindStreakState(field) }
    var frameTime by remember { mutableLongStateOf(0L) }
    LaunchedEffect(streaks, animate) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                withFrameNanos { frameTime = it }
            }
        }
    }
    Canvas(modifier) {
        val visible = area() ?: return@Canvas
        val now = frameTime
        val count = (size.width.toDp().value * size.height.toDp().value / dpPerStreak).toInt()
        streaks.advance(now, visible, size.width, density, position(), count, animate)
        drawIntoCanvas { canvas ->
            val bubbles = places.map { it.bubbleCircle(visible, size.width, size.height, density) }
            streaks.draw(canvas.nativeCanvas, visible, size.width, size.height, 1.3.dp.toPx(), bubbles)
        }
    }
}

private class BubbleCircle(val x: Float, val y: Float, val radius: Float) {
    fun contains(pointX: Float, pointY: Float): Boolean {
        val dx = pointX - x
        val dy = pointY - y
        return dx * dx + dy * dy < radius * radius
    }
}

/** The streaks are drawn above the map, so they stay out of the city bubbles. */
private fun MapPlace.bubbleCircle(area: MapArea, width: Float, height: Float, density: Float): BubbleCircle {
    val radius = bubbleSizeDp() / 2f * density
    val x = ((MapArea.x(longitude) - area.left) / area.width * width).toFloat()
    val y = ((MapArea.y(latitude) - area.top) / area.height * height).toFloat()
    return BubbleCircle(x, y - BUBBLE_POINTER_DP * density - radius, radius)
}
private class WindStreakState(private val field: WeatherField) {
    private var count = 0
    private var head = 0
    private var trailX = DoubleArray(0)
    private var trailY = DoubleArray(0)
    private var remaining = FloatArray(0)
    private var lines = FloatArray(0)
    private val wind = FloatArray(2)
    private var lastFrame = 0L
    private var sinceStep = 0f
    private var stillArea: MapArea? = null
    private val random = Random(7)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        strokeCap = Paint.Cap.BUTT
    }

    fun advance(
        now: Long,
        area: MapArea,
        widthPx: Float,
        density: Float,
        position: Float,
        wanted: Int,
        animate: Boolean,
    ) {
        val unitsPerDp = area.width / widthPx * density
        if (wanted != count) {
            count = wanted
            trailX = DoubleArray(count * TRAIL)
            trailY = DoubleArray(count * TRAIL)
            remaining = FloatArray(count)
            lines = FloatArray(count * 4)
            repeat(count) { respawn(it, area) }
            repeat(TRAIL) { step(STEP_SECONDS, area, unitsPerDp, position) }
            stillArea = area
        }
        if (!animate) {
            if (area != stillArea) {
                repeat(count) { respawn(it, area) }
                repeat(TRAIL) { step(STEP_SECONDS, area, unitsPerDp, position) }
                stillArea = area
            }
            return
        }
        sinceStep += ((now - lastFrame) / 1_000_000_000f).coerceIn(0f, 0.1f)
        lastFrame = now
        while (sinceStep >= STEP_SECONDS) {
            step(STEP_SECONDS, area, unitsPerDp, position)
            sinceStep -= STEP_SECONDS
        }
    }

    private fun step(seconds: Float, area: MapArea, unitsPerDp: Double, position: Float) {
        val next = (head + 1) % TRAIL
        for (i in 0 until count) {
            val x = trailX[i * TRAIL + head]
            val y = trailY[i * TRAIL + head]
            remaining[i] -= seconds
            val isOutside = x < area.left || x > area.left + area.width ||
                y < area.top || y > area.top + area.height || y !in 0.01..0.99
            if (remaining[i] <= 0 || isOutside) {
                respawn(i, area)
            } else {
                field.windAt(x, y, position, wind)
                trailX[i * TRAIL + next] = x + wind[0] * DP_PER_METRE * seconds * unitsPerDp
                trailY[i * TRAIL + next] = y + wind[1] * DP_PER_METRE * seconds * unitsPerDp
            }
        }
        head = next
    }

    private fun respawn(index: Int, area: MapArea) {
        val x = area.left + random.nextDouble() * area.width
        val y = area.top + random.nextDouble() * area.height
        trailX.fill(x, index * TRAIL, (index + 1) * TRAIL)
        trailY.fill(y, index * TRAIL, (index + 1) * TRAIL)
        remaining[index] = 0.6f + random.nextFloat() * 2.4f
    }

    fun draw(
        canvas: android.graphics.Canvas,
        area: MapArea,
        width: Float,
        height: Float,
        stroke: Float,
        bubbles: List<BubbleCircle>,
    ) {
        paint.strokeWidth = stroke
        val scaleX = width / area.width
        val scaleY = height / area.height
        for (age in 1 until TRAIL) {
            val from = (head + age) % TRAIL
            val to = (head + age + 1) % TRAIL
            var used = 0
            for (i in 0 until count) {
                val startX = ((trailX[i * TRAIL + from] - area.left) * scaleX).toFloat()
                val startY = ((trailY[i * TRAIL + from] - area.top) * scaleY).toFloat()
                val endX = ((trailX[i * TRAIL + to] - area.left) * scaleX).toFloat()
                val endY = ((trailY[i * TRAIL + to] - area.top) * scaleY).toFloat()
                if (bubbles.any { it.contains(endX, endY) }) continue
                lines[used++] = startX
                lines[used++] = startY
                lines[used++] = endX
                lines[used++] = endY
            }
            paint.alpha = 200 * age / TRAIL
            canvas.drawLines(lines, 0, used, paint)
        }
    }

    private companion object {
        const val TRAIL = 14
        const val STEP_SECONDS = 1 / 45f
        const val DP_PER_METRE = 6.5
    }
}