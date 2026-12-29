package com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions

import android.content.Context
import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.theme.ExpressiveConditionPalette
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouSpacing
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.expressiveConditionPalette
import com.rodrigmatrix.weatheryou.core.extensions.getFullDate
import com.rodrigmatrix.weatheryou.core.extensions.getHourWithMinutesString
import com.rodrigmatrix.weatheryou.domain.R as StringR
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import org.joda.time.DateTime
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt

private const val MILLIS_PER_DAY = 86_400_000f
private const val MILLIS_PER_MINUTE = 60_000
private const val MILLIS_PER_HOUR = 3_600_000

private val SolarStrokeStart = Color(0xFFFDBA74)
private val SolarStrokePeak = Color(0xFFFACC15)
private val SolarStrokeEnd = Color(0xFFF59E0B)
private val SolarOrbCore = Color(0xFFFEF08A)
private val TwilightStrokeLight = Color(0xFF64748B)
private val TwilightStrokeDark = Color(0xFF475569)
private val TwilightNightFill = Color(0xFF1E293B)
private val TwilightOrbCore = Color(0xFFCBD5E1)
private val TwilightOrbHalo = Color(0xFF64748B)

private data class SolarCurveModel(
    val sunriseMillis: Int,
    val sunsetMillis: Int,
    val noonMillis: Int,
    val firstLightMillis: Int,
    val lastLightMillis: Int,
    val sunriseFrac: Float,
    val sunsetFrac: Float,
    val noonFrac: Float,
    val cosThreshold: Float,
    val normDenom: Float,
) {
    /**
     * Smooth, C-infinity 24-hour solar elevation curve that crosses 0f at exact
     * [sunriseFrac] and [sunsetFrac], peaks at [noonFrac], and dips below 0f at night.
     */
    fun elevationAt(dayFraction: Float): Float {
        val raw = cos(2.0 * PI * (dayFraction - noonFrac)).toFloat() - cosThreshold
        return (raw / normDenom).coerceIn(-1f, 1f)
    }

    @StringRes
    fun phaseAt(millisOfDay: Int): Int = when {
        abs(millisOfDay - noonMillis) <= 25 * MILLIS_PER_MINUTE -> StringR.string.solar_noon
        millisOfDay in firstLightMillis until sunriseMillis -> StringR.string.dawn
        millisOfDay in sunriseMillis..(sunriseMillis + 45 * MILLIS_PER_MINUTE) -> StringR.string.golden_hour
        millisOfDay in (sunsetMillis - 45 * MILLIS_PER_MINUTE)..sunsetMillis -> StringR.string.golden_hour
        millisOfDay in (sunriseMillis + 45 * MILLIS_PER_MINUTE) until (sunsetMillis - 45 * MILLIS_PER_MINUTE) -> StringR.string.daylight
        millisOfDay in (sunsetMillis + 1)..lastLightMillis -> StringR.string.dusk
        else -> StringR.string.night
    }
}

private fun buildSolarCurveModel(day: WeatherDay): SolarCurveModel {
    val rawSunrise = day.sunrise.millisOfDay
    val rawSunset = day.sunset.millisOfDay
    val sunriseMillis = rawSunrise.coerceIn(2 * MILLIS_PER_HOUR, 11 * MILLIS_PER_HOUR)
    val sunsetMillis = rawSunset.coerceIn(sunriseMillis + 2 * MILLIS_PER_HOUR, 23 * MILLIS_PER_HOUR)
    val noonMillis = (sunriseMillis + sunsetMillis) / 2

    val civilRise = day.sunriseCivil.millisOfDay
    val firstLightMillis = if (civilRise in (sunriseMillis - 90 * MILLIS_PER_MINUTE) until (sunriseMillis - MILLIS_PER_MINUTE)) {
        civilRise
    } else {
        (sunriseMillis - 26 * MILLIS_PER_MINUTE).coerceAtLeast(0)
    }

    val civilSet = day.sunsetCivil.millisOfDay
    val lastLightMillis = if (civilSet in (sunsetMillis + MILLIS_PER_MINUTE)..(sunsetMillis + 90 * MILLIS_PER_MINUTE)) {
        civilSet
    } else {
        (sunsetMillis + 26 * MILLIS_PER_MINUTE).coerceAtMost(86_399_999)
    }

    val sunriseFrac = sunriseMillis / MILLIS_PER_DAY
    val sunsetFrac = sunsetMillis / MILLIS_PER_DAY
    val noonFrac = (sunriseFrac + sunsetFrac) / 2f
    val halfDay = (sunsetFrac - sunriseFrac) / 2f
    val cosThreshold = cos(2.0 * PI * halfDay).toFloat()
    val normDenom = (1f + abs(cosThreshold)).coerceAtLeast(0.01f)

    return SolarCurveModel(
        sunriseMillis = sunriseMillis,
        sunsetMillis = sunsetMillis,
        noonMillis = noonMillis,
        firstLightMillis = firstLightMillis,
        lastLightMillis = lastLightMillis,
        sunriseFrac = sunriseFrac,
        sunsetFrac = sunsetFrac,
        noonFrac = noonFrac,
        cosThreshold = cosThreshold,
        normDenom = normDenom,
    )
}

/**
 * Material 3 Expressive Sunrise & Sunset Horizon visualization.
 * Renders a 24-hour astronomical solar elevation curve crossing a crisp horizon line
 * at exact sunrise and sunset times, with an interactive spring-driven scrubber,
 * pulsing atmospheric sun corona, and M3E glass detail tiles.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveSunriseSunsetContent(
    day: WeatherDay,
    currentTime: DateTime,
    palette: ExpressiveConditionPalette,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val model = remember(day) { buildSolarCurveModel(day) }

    val currentFrac = remember(currentTime) {
        (currentTime.millisOfDay / MILLIS_PER_DAY).coerceIn(0f, 1f)
    }
    var scrubbedFrac by remember(day.dateTime) { mutableStateOf<Float?>(null) }
    val isScrubbing = scrubbedFrac != null

    // Entrance sweep for the solar horizon arc + orb glide
    var entered by remember(day.dateTime) { mutableStateOf(false) }
    val drawProgress = remember(day.dateTime) { Animatable(0f) }
    val entranceSpec = WeatherYouExpressiveTokens.defaultSpatialSpec<Float>()
    LaunchedEffect(day.dateTime) {
        entered = true
        drawProgress.animateTo(1f, animationSpec = entranceSpec)
    }

    val targetFrac = scrubbedFrac ?: if (entered) currentFrac else model.sunriseFrac
    val animatedSunFrac by animateFloatAsState(
        targetValue = targetFrac,
        animationSpec = if (isScrubbing) {
            WeatherYouExpressiveTokens.fastSpatialSpec()
        } else {
            WeatherYouExpressiveTokens.defaultSpatialSpec()
        },
        label = "solarOrbFrac",
    )

    // Organic pulsing corona halo when the sun is above the horizon
    val pulseTransition = rememberInfiniteTransition(label = "solarCoronaPulse")
    val coronaScale by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "coronaScale",
    )

    // Haptic tick when scrubbing across sunrise, solar noon, or sunset
    var lastMilestone by remember(day.dateTime) { mutableIntStateOf(-1) }
    fun updateScrub(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 0.999f)
        scrubbedFrac = clamped
        val milestone = when {
            abs(clamped - model.sunriseFrac) < 0.015f -> 1
            abs(clamped - model.noonFrac) < 0.015f -> 2
            abs(clamped - model.sunsetFrac) < 0.015f -> 3
            else -> 0
        }
        if (milestone != 0 && milestone != lastMilestone) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        lastMilestone = milestone
    }

    val activeMillis = (animatedSunFrac * MILLIS_PER_DAY).roundToInt().coerceIn(0, 86_399_999)
    val startOfDay = remember(day.dateTime) { day.dateTime.withTimeAtStartOfDay() }
    val activeDateTime = remember(startOfDay, activeMillis) { startOfDay.plusMillis(activeMillis) }
    val activeElevation = model.elevationAt(animatedSunFrac)
    val isAboveHorizon = activeElevation >= 0f
    val activePhase = stringResource(model.phaseAt(activeMillis))

    val daylightMillis = (model.sunsetMillis - model.sunriseMillis).coerceAtLeast(0)
    val daylightHours = daylightMillis / MILLIS_PER_HOUR
    val daylightMinutes = (daylightMillis % MILLIS_PER_HOUR) / MILLIS_PER_MINUTE
    val daylightDurationText = stringResource(StringR.string.hours_minutes_x_y, daylightHours, daylightMinutes)
    val daylightPercent = ((daylightMillis / MILLIS_PER_DAY) * 100f).roundToInt()

    val firstLightTime = remember(startOfDay, model.firstLightMillis) {
        startOfDay.plusMillis(model.firstLightMillis)
    }
    val lastLightTime = remember(startOfDay, model.lastLightMillis) {
        startOfDay.plusMillis(model.lastLightMillis)
    }
    val solarNoonTime = remember(startOfDay, model.noonMillis) {
        startOfDay.plusMillis(model.noonMillis)
    }

    val sunriseStr = day.sunrise.getHourWithMinutesString(context)
    val sunsetStr = day.sunset.getHourWithMinutesString(context)
    val activeTimeStr = activeDateTime.getHourWithMinutesString(context)

    val pillBgColor by animateColorAsState(
        targetValue = if (isAboveHorizon) SolarStrokePeak else Color(0xFF334155),
        animationSpec = tween(260),
        label = "solarPillBg",
    )
    val pillContentColor by animateColorAsState(
        targetValue = if (isAboveHorizon) Color(0xFF1F1300) else Color(0xFFF1F5F9),
        animationSpec = tween(260),
        label = "solarPillFg",
    )

    val colorScheme = WeatherYouTheme.colorScheme
    val glassBorder = BorderStroke(1.dp, palette.sheetBorder)
    val primaryTextColor = colorScheme.onSurface
    val secondaryTextColor = colorScheme.onSurfaceVariant
    val mutedTextColor = colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
    val axisTextColor = colorScheme.onSurfaceVariant.copy(alpha = 0.80f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
    ) {
        // 1. Emphasized Hero Header
        Column(modifier = Modifier.padding(horizontal = WeatherYouSpacing.Large)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = day.dateTime.getFullDate(),
                    color = mutedTextColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )

                AnimatedVisibility(
                    visible = isScrubbing,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Surface(
                        onClick = { scrubbedFrac = null },
                        shape = CircleShape,
                        color = palette.tileGlass,
                        border = glassBorder,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(StringR.string.sun_reset_time),
                                tint = primaryTextColor,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(StringR.string.now),
                                color = primaryTextColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            val heroHeadline = if (isScrubbing) {
                activeTimeStr
            } else if (currentTime.millisOfDay < model.sunsetMillis && currentTime.millisOfDay >= model.sunriseMillis) {
                sunsetStr
            } else {
                sunriseStr
            }
            val heroContextLabel = if (isScrubbing) {
                activePhase
            } else if (currentTime.millisOfDay < model.sunsetMillis && currentTime.millisOfDay >= model.sunriseMillis) {
                stringResource(StringR.string.sunset)
            } else {
                stringResource(StringR.string.sunrise)
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Crossfade(targetState = heroHeadline, label = "solarHeroVal") { headline ->
                    Text(
                        text = headline,
                        color = primaryTextColor,
                        style = WeatherYouExpressiveTokens.MetricValueStyle.copy(
                            fontSize = 42.sp,
                            lineHeight = 44.sp,
                            letterSpacing = (-1.4).sp,
                        ),
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = pillBgColor.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, pillBgColor.copy(alpha = 0.48f)),
                    modifier = Modifier.padding(bottom = 6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = if (isAboveHorizon) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
                            contentDescription = null,
                            tint = if (isAboveHorizon) SolarStrokePeak else TwilightOrbCore,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = heroContextLabel,
                            color = primaryTextColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = stringResource(StringR.string.sun_daylight_hint, daylightDurationText),
                color = secondaryTextColor,
                fontSize = 13.sp,
            )
        }

        Spacer(Modifier.height(16.dp))

        // 2. Interactive 24h Solar Horizon Card
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = palette.tileGlass,
            border = glassBorder,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Gliding Time + Phase Pill
                var pillWidthPx by remember { mutableIntStateOf(0) }
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                ) {
                    val maxX = (constraints.maxWidth - pillWidthPx).coerceAtLeast(0)
                    val centeredX = ((constraints.maxWidth * animatedSunFrac) - (pillWidthPx / 2f))
                        .roundToInt()
                        .coerceIn(0, maxX)

                    Surface(
                        shape = CircleShape,
                        color = pillBgColor,
                        modifier = Modifier
                            .onSizeChanged { pillWidthPx = it.width }
                            .offset { IntOffset(centeredX, 0) },
                    ) {
                        Text(
                            text = "$activeTimeStr\u2003$activePhase",
                            color = pillContentColor,
                            style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // True 24h Solar Elevation Horizon Canvas
                val textMeasurer = rememberTextMeasurer()
                val markerTextStyle = remember {
                    TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        fontFeatureSettings = "tnum",
                        color = Color(0xE6FEF3C7),
                    )
                }

                val chartDescription = stringResource(
                    StringR.string.sun_chart_description,
                    sunriseStr,
                    sunsetStr,
                    activeTimeStr,
                    activePhase,
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .semantics {
                            contentDescription = chartDescription
                        }
                        .pointerInput(model) {
                            detectTapGestures { offset ->
                                updateScrub(offset.x / size.width.coerceAtLeast(1))
                            }
                        }
                        .pointerInput(model) {
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                updateScrub(change.position.x / size.width.coerceAtLeast(1))
                            }
                        },
                ) {
                    val w = size.width
                    val h = size.height
                    val horizonY = h * 0.57f
                    val topMargin = 24.dp.toPx()
                    val bottomMargin = 20.dp.toPx()
                    val amplitude = min(horizonY - topMargin, h - horizonY - bottomMargin)

                    val sunriseX = model.sunriseFrac * w
                    val sunsetX = model.sunsetFrac * w
                    val noonX = model.noonFrac * w

                    // Subtle sky atmosphere above horizon + twilight floor below horizon
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                SolarStrokeEnd.copy(alpha = 0.08f),
                            ),
                            startY = 0f,
                            endY = horizonY,
                        ),
                        topLeft = Offset.Zero,
                        size = androidx.compose.ui.geometry.Size(w, horizonY),
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                TwilightNightFill.copy(alpha = 0.36f),
                                TwilightNightFill.copy(alpha = 0.14f),
                            ),
                            startY = horizonY,
                            endY = h,
                        ),
                        topLeft = Offset(0f, horizonY),
                        size = androidx.compose.ui.geometry.Size(w, h - horizonY),
                    )

                    // Build smooth 24h solar wave path + closed fill path down to horizonY
                    val samples = 120
                    val wavePath = Path()
                    val fillPath = Path()
                    for (i in 0..samples) {
                        val t = i.toFloat() / samples
                        val x = t * w
                        val y = horizonY - model.elevationAt(t) * amplitude
                        if (i == 0) {
                            wavePath.moveTo(x, y)
                            fillPath.moveTo(x, horizonY)
                            fillPath.lineTo(x, y)
                        } else {
                            wavePath.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                    }
                    fillPath.lineTo(w, horizonY)
                    fillPath.close()

                    val revealWidth = w * drawProgress.value.coerceIn(0f, 1f)

                    // Animated left-to-right entrance reveal
                    clipRect(right = revealWidth) {
                        // Above Horizon: Sunlit golden-amber fill + warm solar gradient stroke
                        clipRect(bottom = horizonY) {
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        SolarStrokePeak.copy(alpha = 0.34f),
                                        SolarStrokeEnd.copy(alpha = 0.14f),
                                        Color.Transparent,
                                    ),
                                    startY = horizonY - amplitude,
                                    endY = horizonY,
                                ),
                            )
                            drawPath(
                                path = wavePath,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        SolarStrokeStart,
                                        SolarStrokePeak,
                                        SolarStrokeEnd,
                                    ),
                                    startX = sunriseX,
                                    endX = sunsetX,
                                ),
                                style = Stroke(
                                    width = 3.2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                ),
                            )
                        }

                        // Below Horizon: Deep twilight indigo fill + muted twilight stroke
                        clipRect(top = horizonY) {
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        TwilightStrokeDark.copy(alpha = 0.30f),
                                        TwilightNightFill.copy(alpha = 0.08f),
                                    ),
                                    startY = horizonY,
                                    endY = horizonY + amplitude,
                                ),
                            )
                            drawPath(
                                path = wavePath,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        TwilightStrokeDark,
                                        TwilightStrokeLight,
                                        TwilightStrokeDark,
                                    ),
                                ),
                                style = Stroke(
                                    width = 2.4.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                ),
                            )
                        }
                    }

                    // Crisp Horizontal Horizon Line
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.14f),
                                Color.White.copy(alpha = 0.44f),
                                Color.White.copy(alpha = 0.14f),
                            ),
                        ),
                        start = Offset(0f, horizonY),
                        end = Offset(w, horizonY),
                        strokeWidth = 1.25.dp.toPx(),
                    )

                    // Subtle Solar Noon reference tick at peak
                    val noonY = horizonY - model.elevationAt(model.noonFrac) * amplitude
                    drawLine(
                        color = Color.White.copy(alpha = 0.14f),
                        start = Offset(noonX, noonY + 6.dp.toPx()),
                        end = Offset(noonX, horizonY),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                    )

                    // Horizon Crossing Markers (Sunrise & Sunset dots + anchored time labels)
                    val sunriseCenter = Offset(sunriseX, horizonY)
                    val sunsetCenter = Offset(sunsetX, horizonY)
                    listOf(
                        Triple(sunriseCenter, sunriseStr, true),
                        Triple(sunsetCenter, sunsetStr, false),
                    ).forEach { (pt, label, isSunrise) ->
                        val markerColor = if (isSunrise) SolarStrokeStart else SolarStrokeEnd
                        // Soft horizon crossing glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    markerColor.copy(alpha = 0.44f),
                                    Color.Transparent,
                                ),
                                center = pt,
                                radius = 12.dp.toPx(),
                            ),
                            radius = 12.dp.toPx(),
                            center = pt,
                        )
                        drawCircle(
                            color = markerColor,
                            radius = 4.dp.toPx(),
                            center = pt,
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 2.dp.toPx(),
                            center = pt,
                        )

                        val measured = textMeasurer.measure(text = label, style = markerTextStyle)
                        val labelX = (pt.x - measured.size.width / 2f)
                            .coerceIn(2.dp.toPx(), (w - measured.size.width - 2.dp.toPx()).coerceAtLeast(2.dp.toPx()))
                        val labelY = horizonY + 8.dp.toPx()
                        // Subtle dark pill backdrop behind crossing time for crisp legibility
                        drawRoundRect(
                            color = Color(0x660B1324),
                            topLeft = Offset(labelX - 5.dp.toPx(), labelY - 2.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(
                                width = measured.size.width + 10.dp.toPx(),
                                height = measured.size.height + 4.dp.toPx(),
                            ),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()),
                        )
                        drawText(
                            textLayoutResult = measured,
                            topLeft = Offset(labelX, labelY),
                        )
                    }

                    // Live Vertical Guide Hairline at active/scrubbed time
                    val sunX = animatedSunFrac * w
                    val sunY = horizonY - activeElevation * amplitude
                    val sunCenter = Offset(sunX, sunY)

                    drawLine(
                        color = if (isAboveHorizon) {
                            SolarStrokePeak.copy(alpha = 0.45f)
                        } else {
                            TwilightOrbCore.copy(alpha = 0.30f)
                        },
                        start = Offset(sunX, 4.dp.toPx()),
                        end = Offset(sunX, h - 4.dp.toPx()),
                        strokeWidth = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                    )

                    // Glowing Sun Orb (Pulsing corona above horizon; dimmed twilight orb below)
                    if (isAboveHorizon) {
                        val outerRadius = 26.dp.toPx() * coronaScale
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SolarStrokePeak.copy(alpha = 0.46f),
                                    SolarStrokeEnd.copy(alpha = 0.16f),
                                    Color.Transparent,
                                ),
                                center = sunCenter,
                                radius = outerRadius,
                            ),
                            radius = outerRadius,
                            center = sunCenter,
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SolarOrbCore,
                                    SolarStrokePeak,
                                    SolarStrokeEnd,
                                ),
                                center = sunCenter,
                                radius = 8.dp.toPx(),
                            ),
                            radius = 7.dp.toPx(),
                            center = sunCenter,
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = 7.dp.toPx(),
                            center = sunCenter,
                            style = Stroke(width = 1.4.dp.toPx()),
                        )
                    } else {
                        val nightHaloRadius = 15.dp.toPx()
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    TwilightOrbHalo.copy(alpha = 0.34f),
                                    Color.Transparent,
                                ),
                                center = sunCenter,
                                radius = nightHaloRadius,
                            ),
                            radius = nightHaloRadius,
                            center = sunCenter,
                        )
                        drawCircle(
                            color = TwilightStrokeLight,
                            radius = 5.5.dp.toPx(),
                            center = sunCenter,
                        )
                        drawCircle(
                            color = TwilightOrbCore.copy(alpha = 0.75f),
                            radius = 5.5.dp.toPx(),
                            center = sunCenter,
                            style = Stroke(width = 1.3.dp.toPx()),
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                // 24h Time Axis
                val axisLabels = remember(context) { build24hAxisLabels(context) }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    axisLabels.forEach { label ->
                        Text(
                            text = label,
                            color = axisTextColor,
                            style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 10.sp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // 3. 2-Column M3E Glass Detail Tiles: Sunrise / Sunset & Daylight / Solar Noon
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            SolarMetricGlassTile(
                icon = Icons.Rounded.WbTwilight,
                iconTint = SolarStrokeStart,
                label = stringResource(StringR.string.sunrise),
                value = sunriseStr,
                subtitle = "${stringResource(StringR.string.dawn)} ${firstLightTime.getHourWithMinutesString(context)}",
                tileColor = palette.tileGlass,
                border = glassBorder,
                primaryTextColor = primaryTextColor,
                mutedTextColor = mutedTextColor,
                subtitleTextColor = axisTextColor,
                modifier = Modifier.weight(1f),
            )
            SolarMetricGlassTile(
                icon = Icons.Rounded.WbTwilight,
                iconTint = SolarStrokeEnd,
                label = stringResource(StringR.string.sunset),
                value = sunsetStr,
                subtitle = "${stringResource(StringR.string.dusk)} ${lastLightTime.getHourWithMinutesString(context)}",
                tileColor = palette.tileGlass,
                border = glassBorder,
                primaryTextColor = primaryTextColor,
                mutedTextColor = mutedTextColor,
                subtitleTextColor = axisTextColor,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            SolarMetricGlassTile(
                icon = Icons.Rounded.WbSunny,
                iconTint = SolarStrokePeak,
                label = stringResource(StringR.string.daylight),
                value = daylightDurationText,
                subtitle = stringResource(StringR.string.percent_of_day, "$daylightPercent%"),
                tileColor = palette.tileGlass,
                border = glassBorder,
                primaryTextColor = primaryTextColor,
                mutedTextColor = mutedTextColor,
                subtitleTextColor = axisTextColor,
                modifier = Modifier.weight(1f),
            )
            SolarMetricGlassTile(
                icon = Icons.Rounded.Schedule,
                iconTint = palette.accent,
                label = stringResource(StringR.string.solar_noon),
                value = solarNoonTime.getHourWithMinutesString(context),
                subtitle = stringResource(StringR.string.sun_highest),
                tileColor = palette.tileGlass,
                border = glassBorder,
                primaryTextColor = primaryTextColor,
                mutedTextColor = mutedTextColor,
                subtitleTextColor = axisTextColor,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SolarMetricGlassTile(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    subtitle: String,
    tileColor: Color,
    border: BorderStroke,
    primaryTextColor: Color,
    mutedTextColor: Color,
    subtitleTextColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = tileColor,
        border = border,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = label,
                    color = mutedTextColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                color = primaryTextColor,
                style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                color = subtitleTextColor,
                style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
            )
        }
    }
}

private fun build24hAxisLabels(context: Context): List<String> =
    if (DateFormat.is24HourFormat(context)) {
        listOf("00:00", "06:00", "12:00", "18:00", "24:00")
    } else {
        listOf("12 AM", "6 AM", "12 PM", "6 PM", "12 AM")
    }

private fun previewSolarDay(): WeatherDay {
    val base = DateTime(2026, 6, 21, 0, 0)
    return WeatherDay(
        dateTime = base,
        weatherCondition = WeatherCondition.Clear,
        temperature = 26.0,
        maxTemperature = 29.0,
        minTemperature = 17.0,
        hours = emptyList(),
        precipitationProbability = 5.0,
        precipitationAmount = 0.0,
        snowfallAmount = 0.0,
        solarMidnight = base,
        solarNoon = base.withTime(12, 10, 0, 0),
        moonPhase = MoonPhase.WaxingGibbous,
        sunriseAstronomical = base.withTime(3, 55, 0, 0),
        sunsetAstronomical = base.withTime(20, 25, 0, 0),
        sunriseNautical = base.withTime(4, 28, 0, 0),
        sunsetNautical = base.withTime(19, 52, 0, 0),
        sunriseCivil = base.withTime(4, 52, 0, 0),
        sunsetCivil = base.withTime(19, 24, 0, 0),
        precipitationType = PrecipitationType.Clear,
        windSpeed = 12.0,
        humidity = 48.0,
        sunrise = base.withTime(5, 18, 0, 0),
        sunset = base.withTime(18, 53, 0, 0),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF102A4C)
@Composable
private fun ExpressiveSunriseSunsetDaylightPreview() {
    val palette = expressiveConditionPalette(WeatherCondition.Clear, isDaylight = true)
    WeatherYouTheme {
        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(palette.skyStops))
                .padding(vertical = 16.dp),
        ) {
            ExpressiveSunriseSunsetContent(
                day = previewSolarDay(),
                currentTime = DateTime(2026, 6, 21, 18, 20),
                palette = palette,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A1024)
@Composable
private fun ExpressiveSunriseSunsetNightPreview() {
    val palette = expressiveConditionPalette(WeatherCondition.Clear, isDaylight = false)
    WeatherYouTheme {
        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(palette.skyStops))
                .padding(vertical = 16.dp),
        ) {
            ExpressiveSunriseSunsetContent(
                day = previewSolarDay(),
                currentTime = DateTime(2026, 6, 21, 22, 40),
                palette = palette,
            )
        }
    }
}
