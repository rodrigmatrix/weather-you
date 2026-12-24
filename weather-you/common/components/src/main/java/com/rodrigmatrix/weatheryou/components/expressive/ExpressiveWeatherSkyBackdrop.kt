package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
        skyPaletteFor(condition, isDaylight)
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

    val infiniteTransition = rememberInfiniteTransition(label = "expressiveSkyClock")
    val fastCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "fastSkyCycle",
    )
    val slowCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "slowSkyCycle",
    )
    val pulseCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseSkyCycle",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val fast = if (animate) fastCycle else 0.35f
        val slow = if (animate) slowCycle else 0.25f
        val pulse = if (animate) pulseCycle else 0.5f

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
                drawCloudBands(slow, isDaylight = isDaylight, density = 0.65f)
            }
            SkyVisualKind.OvercastFog -> {
                drawCloudBands(slow, isDaylight = isDaylight, density = 1.0f)
            }
            SkyVisualKind.Rain -> {
                drawCloudBands(slow, isDaylight = isDaylight, density = 0.5f)
                drawRainStreaks(fast, seeds, heavy = condition == WeatherCondition.HeavyRain)
            }
            SkyVisualKind.Thunderstorm -> {
                drawCloudBands(slow, isDaylight = false, density = 0.6f)
                drawRainStreaks(fast, seeds, heavy = true)
                drawLightningBloom(fast)
            }
            SkyVisualKind.Snow -> {
                drawCloudBands(slow, isDaylight = isDaylight, density = 0.45f)
                drawSnowflakes(fast, slow, seeds)
            }
            SkyVisualKind.Windy -> {
                drawWindRibbons(fast, isDaylight)
            }
        }
    }
}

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

private fun DrawScope.drawClearDay(pulse: Float, slow: Float, seeds: List<SkyParticleSeed>) {
    drawSolarGlow(pulse, alphaScale = 1f)
    // Gentle sunlit atmospheric motes
    seeds.take(16).forEach { s ->
        val x = ((s.x + slow * 0.12f * s.speed) % 1f) * size.width
        val y = s.y * size.height * 0.55f + sin(slow * 2f * PI.toFloat() + s.phase) * 10f
        drawCircle(
            color = Color.White.copy(alpha = 0.12f + 0.08f * sin(pulse * PI.toFloat() + s.phase).coerceAtLeast(0f)),
            radius = 2.2f * s.size,
            center = Offset(x, y),
        )
    }
}

private fun DrawScope.drawClearNight(pulse: Float, slow: Float, seeds: List<SkyParticleSeed>) {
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

private fun DrawScope.drawCloudBands(slow: Float, isDaylight: Boolean, density: Float) {
    val highlightColor = if (isDaylight) Color(0xFFFFFFFF) else Color(0xFFB5C7E0)
    val bodyColor = if (isDaylight) Color(0xFFEAF2FC) else Color(0xFF7B90B0)
    val shadeColor = if (isDaylight) Color(0xFFA9C1DE) else Color(0xFF475A78)

    data class CloudSpec(
        val startX: Float,
        val yFrac: Float,
        val scale: Float,
        val speed: Float,
        val alpha: Float,
    )

    val clouds = if (density > 0.8f) {
        listOf(
            CloudSpec(0.08f, 0.10f, 1.15f, 0.30f, 0.30f),
            CloudSpec(0.55f, 0.14f, 1.35f, 0.22f, 0.28f),
            CloudSpec(0.28f, 0.22f, 1.05f, 0.40f, 0.26f),
            CloudSpec(0.82f, 0.26f, 1.25f, 0.26f, 0.24f),
            CloudSpec(0.15f, 0.34f, 0.95f, 0.48f, 0.20f),
            CloudSpec(0.64f, 0.38f, 1.10f, 0.34f, 0.18f),
        )
    } else {
        listOf(
            CloudSpec(0.12f, 0.11f, 1.08f, 0.32f, 0.28f * density),
            CloudSpec(0.62f, 0.17f, 1.22f, 0.24f, 0.26f * density),
            CloudSpec(0.34f, 0.26f, 0.92f, 0.44f, 0.22f * density),
            CloudSpec(0.78f, 0.33f, 1.00f, 0.36f, 0.18f * density),
        )
    }

    clouds.forEach { cloud ->
        val wrapX = ((cloud.startX + slow * cloud.speed) % 1.55f) - 0.28f
        val cx = wrapX * size.width
        val cy = cloud.yFrac * size.height
        val unit = size.width * 0.14f * cloud.scale

        // Sculpted multi-puff cumulus silhouette: 6 overlapping billows + soft underside
        val puffs = listOf(
            Triple(-1.55f, 0.32f, 0.68f),
            Triple(-0.88f, -0.05f, 0.92f),
            Triple(-0.10f, -0.34f, 1.12f),
            Triple(0.76f, -0.10f, 0.96f),
            Triple(1.48f, 0.28f, 0.72f),
            Triple(0.15f, 0.28f, 0.88f),
        )

        // Subtle atmospheric underside shadow
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(shadeColor.copy(alpha = cloud.alpha * 0.85f), Color.Transparent),
                center = Offset(cx, cy + unit * 0.48f),
                radius = unit * 2.2f,
            ),
            topLeft = Offset(cx - unit * 2.15f, cy + unit * 0.05f),
            size = Size(unit * 4.3f, unit * 0.95f),
        )

        // Billowing cloud puffs with soft sunlit top rim
        puffs.forEach { (dx, dy, rMul) ->
            val px = cx + dx * unit
            val py = cy + dy * unit
            val pr = unit * rMul
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        highlightColor.copy(alpha = cloud.alpha),
                        bodyColor.copy(alpha = cloud.alpha * 0.78f),
                        Color.Transparent,
                    ),
                    center = Offset(px - pr * 0.18f, py - pr * 0.28f),
                    radius = pr * 1.18f,
                ),
                radius = pr * 1.15f,
                center = Offset(px, py),
            )
        }
    }
}

private fun DrawScope.drawRainStreaks(fast: Float, seeds: List<SkyParticleSeed>, heavy: Boolean) {
    val count = if (heavy) 44 else 30
    val streakColor = Color(0xFFC8E8FF)
    seeds.take(count).forEach { s ->
        val progress = (s.y + fast * (1.4f + s.speed)) % 1.15f - 0.08f
        val x = ((s.x - fast * 0.22f + 1f) % 1f) * size.width
        val y = progress * size.height
        val length = (22f + s.size * 18f) * if (heavy) 1.25f else 1f
        val slant = length * 0.22f
        drawLine(
            color = streakColor.copy(alpha = s.alpha * if (heavy) 0.82f else 0.62f),
            start = Offset(x, y),
            end = Offset(x - slant, y + length),
            strokeWidth = (1.1f + s.size * 0.6f),
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawLightningBloom(fast: Float) {
    // Brief, non-jarring atmospheric lightning sheet flash twice per cycle
    val flashWindow = when {
        fast in 0.18f..0.215f -> 1f - ((fast - 0.18f) / 0.035f)
        fast in 0.64f..0.665f -> (1f - ((fast - 0.64f) / 0.025f)) * 0.7f
        else -> 0f
    }
    if (flashWindow > 0.01f) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFEAF4FF).copy(alpha = 0.28f * flashWindow),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.62f, size.height * 0.18f),
                radius = size.maxDimension * 0.75f,
            ),
        )
    }
}

private fun DrawScope.drawSnowflakes(fast: Float, slow: Float, seeds: List<SkyParticleSeed>) {
    seeds.take(40).forEach { s ->
        val progress = (s.y + slow * (1.2f + s.speed * 0.7f)) % 1.08f - 0.04f
        val sway = sin(fast * 2f * PI.toFloat() + s.phase) * 18f * s.size
        val x = (s.x * size.width + sway + size.width) % size.width
        val y = progress * size.height
        drawCircle(
            color = Color.White.copy(alpha = (s.alpha + 0.18f).coerceAtMost(0.85f)),
            radius = 2.4f * s.size,
            center = Offset(x, y),
        )
    }
}

private fun DrawScope.drawWindRibbons(fast: Float, isDaylight: Boolean) {
    val color = if (isDaylight) Color.White.copy(alpha = 0.22f) else Color(0xFFBBD6FF).copy(alpha = 0.18f)
    for (i in 0 until 5) {
        val baseY = size.height * (0.14f + i * 0.13f)
        val shift = ((fast + i * 0.21f) % 1f) * size.width * 1.4f - size.width * 0.2f
        val path = Path().apply {
            moveTo(shift - 120f, baseY)
            cubicTo(
                shift - 40f, baseY - 18f,
                shift + 40f, baseY + 18f,
                shift + 140f, baseY - 6f,
            )
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.2f, cap = StrokeCap.Round),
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

private fun skyPaletteFor(condition: WeatherCondition, isDaylight: Boolean): List<Color> = when {
    condition in listOf(
        WeatherCondition.Thunderstorm,
        WeatherCondition.Thunderstorms,
        WeatherCondition.SevereThunderstorm,
        WeatherCondition.ScatteredThunderstorms,
        WeatherCondition.IsolatedThunderstorms,
    ) -> listOf(Color(0xFF1A2233), Color(0xFF28334A), Color(0xFF39465E))

    condition in listOf(
        WeatherCondition.Snow,
        WeatherCondition.HeavySnow,
        WeatherCondition.Flurries,
        WeatherCondition.Blizzard,
        WeatherCondition.SnowShowers,
        WeatherCondition.ScatteredSnowShowers,
        WeatherCondition.MixedRainAndSnow,
        WeatherCondition.BlowingSnow,
    ) -> if (isDaylight) {
        listOf(Color(0xFF475C75), Color(0xFF6A819B), Color(0xFF98AEC2))
    } else {
        listOf(Color(0xFF162030), Color(0xFF263449), Color(0xFF3A4C66))
    }

    condition in listOf(
        WeatherCondition.Rain,
        WeatherCondition.HeavyRain,
        WeatherCondition.Drizzle,
        WeatherCondition.Showers,
        WeatherCondition.ScatteredShowers,
        WeatherCondition.MixedRainfall,
        WeatherCondition.Cloudy,
        WeatherCondition.MostlyCloudy,
    ) -> if (isDaylight) {
        listOf(Color(0xFF475769), Color(0xFF607185), Color(0xFF8393A6))
    } else {
        listOf(Color(0xFF18202C), Color(0xFF232E3F), Color(0xFF313F54))
    }

    condition in listOf(
        WeatherCondition.Fog,
        WeatherCondition.Haze,
        WeatherCondition.Smoke,
        WeatherCondition.Dust,
    ) -> listOf(Color(0xFF5A6770), Color(0xFF7B8890), Color(0xFFA2ADB3))

    isDaylight -> listOf(Color(0xFF24589C), Color(0xFF3A79BC), Color(0xFF629FD8))

    else -> listOf(Color(0xFF0A1024), Color(0xFF1B2444), Color(0xFF31446B))
}
