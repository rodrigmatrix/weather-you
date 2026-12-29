package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.R as ComponentsR
import com.rodrigmatrix.weatheryou.components.theme.expressiveSkyPalette
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import kotlin.coroutines.coroutineContext
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.flow.first

private enum class SkyVisualKind {
    ClearDay,
    ClearNight,
    PartlyCloudy,
    OvercastFog,
    Rain,
    Thunderstorm,
    Snow,
    Windy,
}

private data class SkyParticleSeed(
    val x: Float,
    val y: Float,
    val speed: Float,
    val size: Float,
    val phase: Float,
    val alpha: Float,
)

/**
 * Zero-recomposition GPU Canvas atmospheric sky & weather condition renderer.
 * Reads animation progress strictly inside the Canvas draw phase so parent Composables
 * never recompose per frame (eliminating scrolling/UI lag on Mobile, Tablet, and TV).
 */
@Composable
fun ExpressiveWeatherSkyBackdrop(
    condition: WeatherCondition,
    isDaylight: Boolean,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
) {
    val visualKind = remember(condition, isDaylight) {
        condition.toSkyVisualKind(isDaylight)
    }
    val targetStops = remember(condition, isDaylight) {
        expressiveSkyPalette(condition, isDaylight)
    }
    val resources = LocalContext.current.resources
    val cloudSprites = remember(resources) {
        listOfNotNull(
            runCatching { ImageBitmap.imageResource(resources, ComponentsR.drawable.img_cloud_sprite) }.getOrNull(),
            runCatching { ImageBitmap.imageResource(resources, ComponentsR.drawable.img_cloud_wispy) }.getOrNull(),
            runCatching { ImageBitmap.imageResource(resources, ComponentsR.drawable.img_cloud_billow) }.getOrNull(),
        )
    }

    val topColor by animateColorAsState(
        targetValue = targetStops[0],
        animationSpec = tween(durationMillis = 650),
        label = "skyTopColor",
    )
    val midColor by animateColorAsState(
        targetValue = targetStops[1],
        animationSpec = tween(durationMillis = 650),
        label = "skyMidColor",
    )
    val bottomColor by animateColorAsState(
        targetValue = targetStops[2],
        animationSpec = tween(durationMillis = 650),
        label = "skyBottomColor",
    )

    // Deterministic particle seeds — allocated once, never per frame
    val seeds = remember {
        List(46) { i ->
            val f = (i * 1.6180339f) % 1f
            val g = ((i * 37 + 13) % 97) / 97f
            SkyParticleSeed(
                x = f,
                y = g,
                speed = 0.65f + ((i * 19) % 10) * 0.11f,
                size = 0.6f + ((i * 7) % 5) * 0.25f,
                phase = (i * 0.73f) % (2f * PI.toFloat()),
                alpha = 0.28f + ((i * 11) % 7) * 0.08f,
            )
        }
    }

    // Seconds since the sky appeared. It only ever grows: a clock that started over would move every
    // cloud and raindrop back to where it began, in the middle of the screen.
    val clock = remember { mutableDoubleStateOf(0.0) }
    if (animate) {
        LaunchedEffect(Unit) {
            val motion = coroutineContext[MotionDurationScale]
            var last = withInfiniteAnimationFrameNanos { it }
            while (true) {
                if (motion?.scaleFactor == 0f) {
                    // Holds still while animations are off, and goes on when they are turned back on.
                    snapshotFlow { motion.scaleFactor }.first { it != 0f }
                    last = withInfiniteAnimationFrameNanos { it }
                }
                withInfiniteAnimationFrameNanos { now ->
                    // Coming back from the background continues where the sky was left.
                    clock.doubleValue += ((now - last) / 1e9).coerceIn(0.0, MAX_FRAME_SECONDS)
                    last = now
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val seconds = clock.doubleValue
        val fast = if (animate) seconds / FAST_CYCLE_SECONDS else 0.35
        val slow = if (animate) seconds / SLOW_CYCLE_SECONDS else 0.25
        val pulse = if (animate) pingPong(seconds / PULSE_CYCLE_SECONDS) else 0.5f

        // Base atmospheric vertical sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(topColor, midColor, bottomColor),
            ),
        )

        when (visualKind) {
            SkyVisualKind.ClearDay -> drawClearDay(pulse, slow, seeds)
            SkyVisualKind.ClearNight -> drawClearNight(pulse, slow, seeds)
            SkyVisualKind.PartlyCloudy -> {
                if (isDaylight) drawSolarGlow(pulse, alphaScale = 0.65f) else drawStars(pulse, seeds, 24)
                drawCloudBands(slow, isDaylight = isDaylight, density = 0.68f, cloudSprites = cloudSprites)
            }
            SkyVisualKind.OvercastFog -> {
                drawCloudBands(slow, isDaylight = isDaylight, density = 1.0f, cloudSprites = cloudSprites)
            }
            SkyVisualKind.Rain -> {
                drawCloudBands(slow, isDaylight = isDaylight, density = 0.62f, cloudSprites = cloudSprites, stormy = true)
                drawRainStreaks(fast, seeds, heavy = condition == WeatherCondition.HeavyRain)
            }
            SkyVisualKind.Thunderstorm -> {
                drawCloudBands(slow, isDaylight = false, density = 0.78f, cloudSprites = cloudSprites, stormy = true)
                drawRainStreaks(fast, seeds, heavy = true)
                drawLightningBloom(wrap(fast, 1f))
            }
            SkyVisualKind.Snow -> {
                drawCloudBands(slow, isDaylight = isDaylight, density = 0.50f, cloudSprites = cloudSprites)
                drawSnowflakes(fast, slow, seeds)
            }
            SkyVisualKind.Windy -> {
                drawWindRibbons(fast, isDaylight)
            }
        }

        // Subtle top atmospheric contrast scrim over daylight sky/clouds so white Hero typography stays crisp
        if (isDaylight) {
            val scrimHeight = size.height * 0.36f
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x470A1322), Color.Transparent),
                    startY = 0f,
                    endY = scrimHeight,
                ),
                size = Size(size.width, scrimHeight),
            )
        }
    }
}

private const val FAST_CYCLE_SECONDS = 3.6
private const val SLOW_CYCLE_SECONDS = 18.0
private const val PULSE_CYCLE_SECONDS = 6.4
private const val MAX_FRAME_SECONDS = 0.1

/** [value] brought into 0..[span], also when it is negative. Double keeps it exact after hours. */
internal fun wrap(value: Double, span: Float): Float = value.mod(span.toDouble()).toFloat()

/**
 * Left edge of a cloud, in screen widths. It travels from fully off the left side to fully off the
 * right one before it starts again, so nobody sees it jump.
 */
internal fun cloudLeft(cycles: Double, start: Float, width: Float, speed: Float): Float =
    wrap(start - 0.52f + width + cycles * speed, 1f + width) - width

/** How far a wind ribbon reaches to the left and to the right of its middle, in pixels. */
internal const val RIBBON_BEFORE = 120f
internal const val RIBBON_AFTER = 140f
private const val RIBBON_STROKE = 2.2f

/** Middle of a wind ribbon, in pixels. Like the clouds, it starts and ends fully off the screen. */
internal fun ribbonShift(cycles: Double, screenWidth: Float): Float =
    wrap(cycles, 1f) * (screenWidth + RIBBON_BEFORE + RIBBON_AFTER + 2 * RIBBON_STROKE) - RIBBON_AFTER - RIBBON_STROKE

/** Goes from 0 to 1 and back, one way per cycle. */
internal fun pingPong(cycles: Double): Float = wrap(cycles, 2f).let { if (it > 1f) 2f - it else it }

private fun wave(cycles: Double, phase: Float): Float = sin(wrap(cycles, 1f) * 2f * PI.toFloat() + phase)

private fun DrawScope.drawSolarGlow(pulse: Float, alphaScale: Float = 1f) {
    val cx = size.width * 0.84f
    val cy = size.height * 0.14f
    val r = size.minDimension * (0.58f + pulse * 0.08f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFE49E).copy(alpha = 0.34f * alphaScale),
                Color(0xFFF4B852).copy(alpha = 0.12f * alphaScale),
                Color.Transparent,
            ),
            center = Offset(cx, cy),
            radius = r,
        ),
        radius = r,
        center = Offset(cx, cy),
    )
}

private fun DrawScope.drawClearDay(pulse: Float, slow: Double, seeds: List<SkyParticleSeed>) {
    drawSolarGlow(pulse, alphaScale = 1f)
    // Gentle sunlit atmospheric motes
    seeds.take(16).forEach { s ->
        val x = wrap(s.x + slow * 0.12f * s.speed, 1f) * size.width
        val y = s.y * size.height * 0.55f + wave(slow, s.phase) * 10f
        drawCircle(
            color = Color.White.copy(alpha = 0.12f + 0.08f * sin(pulse * PI.toFloat() + s.phase).coerceAtLeast(0f)),
            radius = 2.2f * s.size,
            center = Offset(x, y),
        )
    }
}

private fun DrawScope.drawClearNight(pulse: Float, slow: Double, seeds: List<SkyParticleSeed>) {
    // Subtle moonlit horizon bloom
    val mx = size.width * 0.82f
    val my = size.height * 0.16f
    val mr = size.minDimension * 0.42f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x28D6E4FF), Color.Transparent),
            center = Offset(mx, my),
            radius = mr,
        ),
        radius = mr,
        center = Offset(mx, my),
    )
    drawStars(pulse, seeds, count = 40)
}

private fun DrawScope.drawStars(pulse: Float, seeds: List<SkyParticleSeed>, count: Int) {
    seeds.take(count).forEach { s ->
        val x = s.x * size.width
        val y = s.y * size.height * 0.58f
        val twinkle = 0.25f + 0.75f * ((sin(pulse * 2f * PI.toFloat() + s.phase) + 1f) * 0.5f)
        drawCircle(
            color = Color(0xFFEAF2FF).copy(alpha = (s.alpha * twinkle).coerceIn(0.1f, 0.9f)),
            radius = 1.6f * s.size,
            center = Offset(x, y),
        )
    }
}

private fun DrawScope.drawCloudBands(
    slow: Double,
    isDaylight: Boolean,
    density: Float,
    cloudSprites: List<ImageBitmap>,
    stormy: Boolean = false,
) {
    if (cloudSprites.isEmpty()) return

    // spriteIndex: 0 = fluffy cumulus, 1 = high-altitude wispy cirrus, 2 = wide stratocumulus bank
    data class CloudSpec(
        val spriteIndex: Int,
        val startX: Float,
        val yFrac: Float,
        val widthFrac: Float,
        val heightScale: Float,
        val speed: Float,
        val alpha: Float,
        val flipX: Boolean,
    )

    val clouds = if (density > 0.8f || stormy) {
        listOf(
            // High distant wispy veil
            CloudSpec(1, 0.04f, 0.01f, 1.18f, 0.82f, 0.14f, 0.34f, false),
            // Heavy foreground stratocumulus banks of varied sizes
            CloudSpec(2, 0.52f, 0.04f, 1.24f, 1.05f, 0.19f, 0.48f, true),
            CloudSpec(0, 0.14f, 0.12f, 0.56f, 0.92f, 0.31f, 0.38f, false),
            CloudSpec(2, 0.78f, 0.18f, 1.04f, 0.96f, 0.23f, 0.40f, false),
            CloudSpec(1, 0.32f, 0.25f, 0.92f, 0.78f, 0.28f, 0.28f, true),
            CloudSpec(0, 0.66f, 0.32f, 0.48f, 0.88f, 0.38f, 0.24f, true),
        )
    } else {
        listOf(
            // High feathery cirrus streak
            CloudSpec(1, 0.10f, 0.02f, 1.12f, 0.76f, 0.13f, 0.38f * density, false),
            // Large sunlit hero cumulus
            CloudSpec(0, 0.58f, 0.08f, 0.88f, 1.02f, 0.22f, 0.52f * density, true),
            // Small fast-drifting mid-layer puff
            CloudSpec(0, 0.22f, 0.17f, 0.44f, 0.90f, 0.36f, 0.40f * density, false),
            // Wide soft stratocumulus drift
            CloudSpec(2, 0.76f, 0.23f, 0.96f, 0.88f, 0.18f, 0.34f * density, false),
            // Subtle lower wisp
            CloudSpec(1, 0.42f, 0.31f, 0.78f, 0.72f, 0.29f, 0.24f * density, true),
        )
    }

    val tintFilter = when {
        stormy && !isDaylight -> ColorFilter.tint(Color(0xFF6B7D99), androidx.compose.ui.graphics.BlendMode.Modulate)
        stormy -> ColorFilter.tint(Color(0xFFC2CFD9), androidx.compose.ui.graphics.BlendMode.Modulate)
        !isDaylight -> ColorFilter.tint(Color(0xFF7B90B4), androidx.compose.ui.graphics.BlendMode.Modulate)
        else -> null
    }

    clouds.forEach { cloud ->
        val sprite = cloudSprites[cloud.spriteIndex % cloudSprites.size]
        val aspect = sprite.height.toFloat() / sprite.width.toFloat().coerceAtLeast(1f)
        val wrapX = cloudLeft(slow, cloud.startX, cloud.widthFrac, cloud.speed)
        val dstW = (size.width * cloud.widthFrac).roundToInt().coerceAtLeast(1)
        val dstH = (dstW * aspect * cloud.heightScale).roundToInt().coerceAtLeast(1)
        val leftPx = (wrapX * size.width).roundToInt()
        val topPx = (cloud.yFrac * size.height).roundToInt()
        // Slightly soften lower cloud sprites so frosted card interiors remain calm and legible
        val lowerSoftening = if (cloud.yFrac > 0.25f) 0.70f else 1f
        val effectiveAlpha = (cloud.alpha * lowerSoftening).coerceIn(0.06f, 0.74f)

        if (cloud.flipX) {
            val pivotX = leftPx + dstW / 2f
            val pivotY = topPx + dstH / 2f
            scale(scaleX = -1f, scaleY = 1f, pivot = Offset(pivotX, pivotY)) {
                drawImage(
                    image = sprite,
                    dstOffset = IntOffset(leftPx, topPx),
                    dstSize = IntSize(dstW, dstH),
                    alpha = effectiveAlpha,
                    colorFilter = tintFilter,
                )
            }
        } else {
            drawImage(
                image = sprite,
                dstOffset = IntOffset(leftPx, topPx),
                dstSize = IntSize(dstW, dstH),
                alpha = effectiveAlpha,
                colorFilter = tintFilter,
            )
        }
    }
}

private fun DrawScope.drawRainStreaks(fast: Double, seeds: List<SkyParticleSeed>, heavy: Boolean) {
    // Subtle wet atmospheric mist near bottom horizon
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color(0x208AC4E8)),
            startY = size.height * 0.55f,
            endY = size.height,
        ),
    )

    // Layer 1: Mid-distance density-scaled rain droplets (clean tapered strokes, no thin 1px hairlines)
    val farCount = if (heavy) 38 else 26
    seeds.take(farCount).forEach { s ->
        val progress = wrap(s.y + fast * (1.45f + s.speed * 0.85f), 1.18f) - 0.09f
        val x = wrap(s.x - fast * 0.14f, 1f) * size.width
        val y = progress * size.height
        val length = ((14f + s.size * 10f) * if (heavy) 1.2f else 1f).dp.toPx()
        val slant = length * 0.17f
        val start = Offset(x, y)
        val end = Offset(x - slant, y + length)
        val strokePx = (1.35f + s.size * 0.55f).dp.toPx()
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFB3DCFF).copy(alpha = (s.alpha * if (heavy) 0.48f else 0.36f).coerceIn(0.14f, 0.52f)),
                ),
                start = start,
                end = end,
            ),
            start = start,
            end = end,
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )
    }

    // Layer 2: Crisp foreground raindrops with full-bodied density-scaled tapered tails & droplet heads
    val nearCount = if (heavy) 30 else 20
    seeds.take(nearCount).forEachIndexed { idx, s ->
        val progress = wrap(s.y + 0.37f + fast * (2.2f + s.speed * 1.25f), 1.22f) - 0.11f
        val x = wrap(s.x + idx * 0.07f - fast * 0.22f, 1f) * size.width
        val y = progress * size.height
        val length = ((22f + s.size * 14f) * if (heavy) 1.25f else 1f).dp.toPx()
        val slant = length * 0.19f
        val start = Offset(x, y)
        val end = Offset(x - slant, y + length)
        val strokePx = (2.1f + s.size * 0.85f).dp.toPx()

        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFCDEAFF).copy(alpha = (s.alpha * 0.70f).coerceIn(0.22f, 0.68f)),
                    Color(0xFFF2FAFF).copy(alpha = (s.alpha + 0.24f).coerceIn(0.40f, 0.90f)),
                ),
                start = start,
                end = end,
            ),
            start = start,
            end = end,
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )
        // Smooth luminous teardrop head matching stroke thickness
        drawCircle(
            color = Color(0xFFEAF7FF).copy(alpha = (s.alpha + 0.18f).coerceIn(0.32f, 0.78f)),
            radius = (1.35f + s.size * 0.55f).dp.toPx(),
            center = end,
        )
    }
}

private fun DrawScope.drawLightningBloom(fast: Float) {
    // Realistic double-flicker storm timing: two distinct strikes with natural decay
    val strikeA = when {
        fast in 0.14f..0.165f -> 1f - ((fast - 0.14f) / 0.025f)
        fast in 0.175f..0.205f -> (1f - ((fast - 0.175f) / 0.030f)) * 0.85f
        else -> 0f
    }
    val strikeB = when {
        fast in 0.61f..0.64f -> (1f - ((fast - 0.61f) / 0.030f)) * 0.92f
        else -> 0f
    }
    val intensity = maxOf(strikeA, strikeB)
    if (intensity <= 0.01f) return

    val originX = if (strikeA >= strikeB) size.width * 0.64f else size.width * 0.34f
    val originY = size.height * 0.06f

    // 1. Wide cloud under-illumination bloom
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFD6E6FF).copy(alpha = 0.36f * intensity),
                Color(0xFF818CF8).copy(alpha = 0.16f * intensity),
                Color.Transparent,
            ),
            center = Offset(originX, originY + size.height * 0.10f),
            radius = size.maxDimension * 0.78f,
        ),
    )

    // 2. Jagged branching lightning bolt path
    val dir = if (strikeA >= strikeB) 1f else -1f
    val h = size.height
    val w = size.width
    val boltPts = listOf(
        Offset(originX, originY),
        Offset(originX - dir * w * 0.045f, originY + h * 0.075f),
        Offset(originX + dir * w * 0.020f, originY + h * 0.135f),
        Offset(originX - dir * w * 0.055f, originY + h * 0.215f),
        Offset(originX + dir * w * 0.012f, originY + h * 0.285f),
        Offset(originX - dir * w * 0.035f, originY + h * 0.365f),
    )
    val mainBolt = Path().apply {
        moveTo(boltPts.first().x, boltPts.first().y)
        boltPts.drop(1).forEach { lineTo(it.x, it.y) }
    }
    // Fork 1 branching off segment 2
    val fork1 = Path().apply {
        moveTo(boltPts[2].x, boltPts[2].y)
        lineTo(boltPts[2].x + dir * w * 0.065f, boltPts[2].y + h * 0.065f)
        lineTo(boltPts[2].x + dir * w * 0.045f, boltPts[2].y + h * 0.115f)
    }
    // Fork 2 branching off segment 3
    val fork2 = Path().apply {
        moveTo(boltPts[3].x, boltPts[3].y)
        lineTo(boltPts[3].x - dir * w * 0.060f, boltPts[3].y + h * 0.055f)
        lineTo(boltPts[3].x - dir * w * 0.085f, boltPts[3].y + h * 0.095f)
    }

    // Outer electric violet-blue glow
    val glowStroke = Stroke(width = 14f, cap = StrokeCap.Round)
    val midStroke = Stroke(width = 6f, cap = StrokeCap.Round)
    val coreStroke = Stroke(width = 2.4f, cap = StrokeCap.Round)
    val forkCore = Stroke(width = 1.6f, cap = StrokeCap.Round)

    drawPath(mainBolt, color = Color(0xFF93C5FD).copy(alpha = 0.34f * intensity), style = glowStroke)
    drawPath(mainBolt, color = Color(0xFFE0ECFF).copy(alpha = 0.65f * intensity), style = midStroke)
    drawPath(mainBolt, color = Color.White.copy(alpha = 0.96f * intensity), style = coreStroke)

    drawPath(fork1, color = Color(0xFF93C5FD).copy(alpha = 0.26f * intensity), style = midStroke)
    drawPath(fork1, color = Color.White.copy(alpha = 0.82f * intensity), style = forkCore)
    drawPath(fork2, color = Color(0xFF93C5FD).copy(alpha = 0.22f * intensity), style = midStroke)
    drawPath(fork2, color = Color.White.copy(alpha = 0.75f * intensity), style = forkCore)
}

private fun DrawScope.drawSnowflakes(fast: Double, slow: Double, seeds: List<SkyParticleSeed>) {
    // Layer 1: Distant fine drifting flurries
    seeds.take(30).forEach { s ->
        val progress = wrap(s.y + slow * (0.9f + s.speed * 0.6f), 1.08f) - 0.04f
        val sway = wave(fast, s.phase) * 14f * s.size
        val x = (s.x * size.width + sway + size.width) % size.width
        val y = progress * size.height
        drawCircle(
            color = Color(0xFFEBF6FF).copy(alpha = (s.alpha * 0.65f).coerceIn(0.18f, 0.55f)),
            radius = 1.7f * s.size,
            center = Offset(x, y),
        )
    }

    // Layer 2: Mid & foreground soft-glowing bokeh snowflakes
    seeds.drop(14).take(24).forEachIndexed { idx, s ->
        val progress = wrap(s.y + idx * 0.09f + slow * (1.45f + s.speed * 0.85f), 1.12f) - 0.06f
        val sway = wave(fast * 0.85f, s.phase) * 28f * s.size
        val x = ((s.x * 1.13f + idx * 0.05f) % 1f * size.width + sway + size.width) % size.width
        val y = progress * size.height
        val radius = (3.8f + s.size * 3.8f)
        val center = Offset(x, y)
        val a = (s.alpha + 0.25f).coerceIn(0.35f, 0.85f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = a),
                    Color(0xFFD6EEFF).copy(alpha = a * 0.55f),
                    Color.Transparent,
                ),
                center = center,
                radius = radius * 1.6f,
            ),
            radius = radius * 1.6f,
            center = center,
        )
    }
}

private fun DrawScope.drawWindRibbons(fast: Double, isDaylight: Boolean) {
    val color = if (isDaylight) Color.White.copy(alpha = 0.22f) else Color(0xFFBBD6FF).copy(alpha = 0.18f)
    for (i in 0 until 5) {
        val baseY = size.height * (0.14f + i * 0.13f)
        val shift = ribbonShift(fast + i * 0.21f, size.width)
        val path = Path().apply {
            moveTo(shift - RIBBON_BEFORE, baseY)
            cubicTo(
                shift - 40f, baseY - 18f,
                shift + 40f, baseY + 18f,
                shift + RIBBON_AFTER, baseY - 6f,
            )
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = RIBBON_STROKE, cap = StrokeCap.Round),
        )
    }
}

private fun WeatherCondition.toSkyVisualKind(isDaylight: Boolean): SkyVisualKind = when (this) {
    WeatherCondition.Clear,
    WeatherCondition.Hot,
    WeatherCondition.MostlyClear -> if (isDaylight) SkyVisualKind.ClearDay else SkyVisualKind.ClearNight

    WeatherCondition.PartlyCloudy -> SkyVisualKind.PartlyCloudy

    WeatherCondition.Cloudy,
    WeatherCondition.MostlyCloudy,
    WeatherCondition.Fog,
    WeatherCondition.Haze,
    WeatherCondition.Smoke,
    WeatherCondition.Dust -> SkyVisualKind.OvercastFog

    WeatherCondition.Thunderstorm,
    WeatherCondition.Thunderstorms,
    WeatherCondition.SevereThunderstorm,
    WeatherCondition.ScatteredThunderstorms,
    WeatherCondition.IsolatedThunderstorms -> SkyVisualKind.Thunderstorm

    WeatherCondition.Rain,
    WeatherCondition.HeavyRain,
    WeatherCondition.Drizzle,
    WeatherCondition.Showers,
    WeatherCondition.ScatteredShowers,
    WeatherCondition.MixedRainfall,
    WeatherCondition.FreezingRain,
    WeatherCondition.FreezingDrizzle,
    WeatherCondition.Hail,
    WeatherCondition.Sleet,
    WeatherCondition.MixedRainAndSleet -> SkyVisualKind.Rain

    WeatherCondition.Snow,
    WeatherCondition.HeavySnow,
    WeatherCondition.Flurries,
    WeatherCondition.Blizzard,
    WeatherCondition.SnowShowers,
    WeatherCondition.ScatteredSnowShowers,
    WeatherCondition.MixedRainAndSnow,
    WeatherCondition.MixedSnowAndSleet,
    WeatherCondition.BlowingSnow,
    WeatherCondition.Frigid -> SkyVisualKind.Snow

    WeatherCondition.Windy,
    WeatherCondition.Breezy,
    WeatherCondition.Hurricane,
    WeatherCondition.Tornado,
    WeatherCondition.TropicalStorm -> SkyVisualKind.Windy
}
