package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.R as ComponentsR
import com.rodrigmatrix.weatheryou.components.airquality.level
import com.rodrigmatrix.weatheryou.components.theme.ExpressiveMetric
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.expressiveMetricColors
import com.rodrigmatrix.weatheryou.core.extensions.distanceString
import com.rodrigmatrix.weatheryou.core.extensions.getHourWithMinutesString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.precipitationString
import com.rodrigmatrix.weatheryou.core.extensions.pressureString
import com.rodrigmatrix.weatheryou.core.extensions.pressureUnitString
import com.rodrigmatrix.weatheryou.core.extensions.speedString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.core.extensions.windDirectionIndicator
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.AirQuality
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import org.joda.time.DateTime

/**
 * Reusable Material 3 Expressive Metric Instrument Cards.
 * Built in common/components so Phone, Tablet/Foldable, TV, and Wear OS can all share them.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveUvIndexCard(
    uvIndex: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = expressiveMetricColors(ExpressiveMetric.UvIndex)
    val primaryColor = colors.content
    val mutedColor = colors.muted
    val trackColor = colors.track
    val targetFraction = (uvIndex / 11.0).toFloat().coerceIn(0.05f, 1f)
    var animated by remember(uvIndex) { mutableStateOf(false) }
    LaunchedEffect(uvIndex) {
        delay(140L)
        animated = true
    }
    val sweepFraction by animateFloatAsState(
        targetValue = if (animated) targetFraction else 0f,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "uvSweep",
    )
    val uvLabel = when {
        uvIndex < 3 -> stringResource(DomainR.string.low)
        uvIndex < 6 -> stringResource(DomainR.string.moderate)
        uvIndex < 8 -> stringResource(DomainR.string.high)
        uvIndex < 11 -> stringResource(DomainR.string.very_high)
        else -> stringResource(DomainR.string.extreme)
    }

    ExpressiveWeatherCard(
        onClick = onClick,
        containerColor = colors.container,
        borderColor = colors.border,
        modifier = modifier.height(138.dp),
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.uv_index),
            contentColor = primaryColor,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(15.dp),
                )
            },
        )
        Spacer(Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Text(
                    text = uvIndex.roundToInt().toString(),
                    color = primaryColor,
                    style = WeatherYouExpressiveTokens.MetricValueStyle,
                )
                Text(
                    text = uvLabel,
                    color = mutedColor,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Canvas(modifier = Modifier.size(width = 56.dp, height = 34.dp)) {
                val stroke = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                val arcSize = Size(size.width - 10.dp.toPx(), (size.width - 10.dp.toPx()))
                val topLeft = Offset(5.dp.toPx(), 4.dp.toPx())
                drawArc(
                    color = trackColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke,
                )
                drawArc(
                    color = colors.accent,
                    startAngle = 180f,
                    sweepAngle = 180f * sweepFraction,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveWindCard(
    windSpeed: Double,
    windDirection: Double,
    windGust: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = expressiveMetricColors(ExpressiveMetric.Wind)
    val primaryColor = colors.content
    val mutedColor = colors.muted
    val trackColor = colors.track
    val accentColor = colors.accent

    var animated by remember(windDirection) { mutableStateOf(false) }
    LaunchedEffect(windDirection) {
        delay(160L)
        animated = true
    }
    val animatedAngle by animateFloatAsState(
        targetValue = if (animated) windDirection.toFloat() else (windDirection - 55.0).toFloat(),
        // Under-damped so the needle hunts around its bearing before settling, like a real compass
        animationSpec = spring(dampingRatio = 0.28f, stiffness = 90f),
        label = "windBearing",
    )

    ExpressiveWeatherCard(
        onClick = onClick,
        containerColor = colors.container,
        borderColor = colors.border,
        modifier = modifier.height(138.dp),
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.wind),
            contentColor = primaryColor,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Air,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(15.dp),
                )
            },
        )
        Spacer(Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = windSpeed.speedString(),
                    color = primaryColor,
                    style = WeatherYouExpressiveTokens.MetricValueStyle.copy(fontSize = 22.sp),
                    maxLines = 1,
                )
            }
            Canvas(modifier = Modifier.size(40.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f - 3.dp.toPx()
                drawCircle(
                    color = trackColor,
                    radius = radius,
                    center = center,
                    style = Stroke(width = 1.8.dp.toPx()),
                )
                rotate(degrees = animatedAngle, pivot = center) {
                    val topY = center.y - radius + 5.dp.toPx()
                    val botY = center.y + radius - 5.dp.toPx()
                    drawLine(
                        color = accentColor,
                        start = Offset(center.x, botY),
                        end = Offset(center.x, topY),
                        strokeWidth = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = accentColor,
                        start = Offset(center.x, topY),
                        end = Offset(center.x - 4.dp.toPx(), topY + 5.dp.toPx()),
                        strokeWidth = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = accentColor,
                        start = Offset(center.x, topY),
                        end = Offset(center.x + 4.dp.toPx(), topY + 5.dp.toPx()),
                        strokeWidth = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
        Text(
            text = "${windDirection.windDirectionIndicator()}\u2003${stringResource(DomainR.string.gusts)} ${windGust.speedString()}",
            color = mutedColor,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveSunriseSunsetCard(
    sunrise: DateTime,
    sunset: DateTime,
    currentTime: DateTime,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colors = expressiveMetricColors(ExpressiveMetric.SunriseSunset)
    val primaryColor = colors.content
    val mutedColor = colors.muted
    val trackColor = colors.track
    // Pale yellows fade into the light card
    val isLightSurface = WeatherYouExpressiveTokens.isLightSurface()
    val sunriseColor = if (isLightSurface) Color(0xFFB8420F) else Color(0xFFFDBA74)
    val noonColor = if (isLightSurface) Color(0xFFA65300) else Color(0xFFFACC15)
    val sunsetColor = if (isLightSurface) Color(0xFFB8420F) else Color(0xFFF59E0B)
    val nightDotColor = if (isLightSurface) Color(0xFF475569) else Color(0xFF94A3B8)
    val nightCurveColor = if (WeatherYouExpressiveTokens.isSkyBackdropActive()) {
        Color(0xFF64748B).copy(alpha = 0.80f)
    } else {
        nightDotColor
    }

    val millisPerDay = 86_400_000f
    val sunriseFrac = remember(sunrise) {
        (sunrise.millisOfDay / millisPerDay).coerceIn(0.08f, 0.45f)
    }
    val sunsetFrac = remember(sunset, sunriseFrac) {
        (sunset.millisOfDay / millisPerDay).coerceIn(sunriseFrac + 0.14f, 0.92f)
    }
    val noonFrac = (sunriseFrac + sunsetFrac) / 2f
    val halfDay = (sunsetFrac - sunriseFrac) / 2f
    val cosThreshold = remember(halfDay) { cos(2.0 * PI * halfDay).toFloat() }
    val normDenom = remember(cosThreshold) { (1f + abs(cosThreshold)).coerceAtLeast(0.01f) }
    val currentFrac = remember(currentTime) {
        (currentTime.millisOfDay / millisPerDay).coerceIn(0f, 1f)
    }

    var animated by remember(currentFrac) { mutableStateOf(false) }
    LaunchedEffect(currentFrac) {
        delay(180L)
        animated = true
    }
    val animatedFrac by animateFloatAsState(
        targetValue = if (animated) currentFrac else sunriseFrac,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "sunHorizonProgress",
    )

    val pulseTransition = rememberInfiniteTransition(label = "cardSunCoronaPulse")
    val coronaScale by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cardCoronaScale",
    )

    fun solarElevation(t: Float): Float =
        ((cos(2.0 * PI * (t - noonFrac)).toFloat() - cosThreshold) / normDenom).coerceIn(-1f, 1f)

    ExpressiveWeatherCard(
        onClick = onClick,
        containerColor = colors.container,
        borderColor = colors.border,
        modifier = modifier.height(138.dp),
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.sunset),
            contentColor = primaryColor,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.WbTwilight,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(15.dp),
                )
            },
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = sunset.getHourWithMinutesString(context),
            color = primaryColor,
            style = WeatherYouExpressiveTokens.MetricValueStyle.copy(fontSize = 23.sp),
        )
        Spacer(Modifier.height(2.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
        ) {
            val w = size.width
            val h = size.height
            val horizonY = h * 0.58f
            val amplitude = min(horizonY - 5.dp.toPx(), h - horizonY - 4.dp.toPx())
            val padX = 2.dp.toPx()
            val spanW = (w - padX * 2f).coerceAtLeast(1f)

            val wavePath = Path()
            val fillPath = Path()
            val steps = 48
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val x = padX + t * spanW
                val y = horizonY - solarElevation(t) * amplitude
                if (i == 0) {
                    wavePath.moveTo(x, y)
                    fillPath.moveTo(x, horizonY)
                    fillPath.lineTo(x, y)
                } else {
                    wavePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(padX + spanW, horizonY)
            fillPath.close()

            val sunriseX = padX + sunriseFrac * spanW
            val sunsetX = padX + sunsetFrac * spanW

            // Above horizon: warm golden-amber daylight arc + soft sunlit fill
            clipRect(bottom = horizonY) {
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFACC15).copy(alpha = 0.28f),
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
                            sunriseColor,
                            noonColor,
                            sunsetColor,
                        ),
                        startX = sunriseX,
                        endX = sunsetX,
                    ),
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Below horizon: muted twilight indigo night wave + subtle fill
            clipRect(top = horizonY) {
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF475569).copy(alpha = 0.28f),
                            Color.Transparent,
                        ),
                        startY = horizonY,
                        endY = horizonY + amplitude,
                    ),
                )
                drawPath(
                    path = wavePath,
                    color = nightCurveColor,
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Crisp Horizon Line + Sunrise/Sunset crossing dots
            drawLine(
                color = trackColor,
                start = Offset(0f, horizonY),
                end = Offset(w, horizonY),
                strokeWidth = 1.dp.toPx(),
            )
            drawCircle(
                color = sunriseColor,
                radius = 2.dp.toPx(),
                center = Offset(sunriseX, horizonY),
            )
            drawCircle(
                color = sunsetColor,
                radius = 2.dp.toPx(),
                center = Offset(sunsetX, horizonY),
            )

            // Glowing Sun Orb positioned accurately at current time (above or below horizon)
            val sunElev = solarElevation(animatedFrac)
            val sunCenter = Offset(
                x = padX + animatedFrac * spanW,
                y = horizonY - sunElev * amplitude,
            )
            if (sunElev >= 0f) {
                val haloRadius = 11.dp.toPx() * coronaScale
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFACC15).copy(alpha = 0.45f),
                            Color.Transparent,
                        ),
                        center = sunCenter,
                        radius = haloRadius,
                    ),
                    radius = haloRadius,
                    center = sunCenter,
                )
                drawCircle(
                    color = Color(0xFFFEF08A),
                    radius = 4.dp.toPx(),
                    center = sunCenter,
                )
                drawCircle(
                    color = sunsetColor,
                    radius = 4.dp.toPx(),
                    center = sunCenter,
                    style = Stroke(width = 1.2.dp.toPx()),
                )
            } else {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF64748B).copy(alpha = 0.35f),
                            Color.Transparent,
                        ),
                        center = sunCenter,
                        radius = 8.dp.toPx(),
                    ),
                    radius = 8.dp.toPx(),
                    center = sunCenter,
                )
                drawCircle(
                    color = nightDotColor,
                    radius = 3.2.dp.toPx(),
                    center = sunCenter,
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = "${stringResource(DomainR.string.sunrise)} ${sunrise.getHourWithMinutesString(context)}",
            color = mutedColor,
            fontSize = 12.sp,
            maxLines = 1,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveHumidityCard(
    humidity: Double,
    dewPoint: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = expressiveMetricColors(ExpressiveMetric.Humidity)
    val primaryColor = colors.content
    val mutedColor = colors.muted
    val trackColor = colors.track
    var animated by remember(humidity) { mutableStateOf(false) }
    LaunchedEffect(humidity) {
        delay(180L)
        animated = true
    }
    val fill by animateFloatAsState(
        targetValue = if (animated) (humidity / 100.0).toFloat().coerceIn(0.05f, 1f) else 0.05f,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "humidityFill",
    )

    ExpressiveWeatherCard(
        onClick = onClick,
        containerColor = colors.container,
        borderColor = colors.border,
        modifier = modifier.height(138.dp),
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.humidity),
            contentColor = primaryColor,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(15.dp),
                )
            },
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = humidity.percentageString(),
            color = primaryColor,
            style = WeatherYouExpressiveTokens.MetricValueStyle,
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(trackColor),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fill)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(colors.accent),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${stringResource(DomainR.string.dew_point)} ${dewPoint.temperatureString()}",
            color = mutedColor,
            fontSize = 12.sp,
            maxLines = 1,
        )
    }
}

@Composable
fun ExpressivePressureCard(
    pressure: Double,
    trend: PressureTrend,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = expressiveMetricColors(ExpressiveMetric.Pressure)
    val primaryColor = colors.content
    val mutedColor = colors.muted
    val trendLabel = when (trend) {
        PressureTrend.Rising -> stringResource(DomainR.string.pressure_rising)
        PressureTrend.Falling -> stringResource(DomainR.string.pressure_falling)
        PressureTrend.Steady -> stringResource(DomainR.string.pressure_steady)
    }

    ExpressiveWeatherCard(
        onClick = onClick,
        containerColor = colors.container,
        borderColor = colors.border,
        modifier = modifier.height(138.dp),
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.pressure),
            contentColor = primaryColor,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(15.dp),
                )
            },
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = "${pressure.pressureString()} ${pressure.pressureUnitString()}",
            color = primaryColor,
            style = WeatherYouExpressiveTokens.MetricValueStyle.copy(fontSize = 21.sp),
            maxLines = 1,
        )
        Text(
            text = trendLabel,
            color = mutedColor,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
fun ExpressiveVisibilityCard(
    visibility: Double,
    cloudCover: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = expressiveMetricColors(ExpressiveMetric.Visibility)
    val primaryColor = colors.content
    val mutedColor = colors.muted

    ExpressiveWeatherCard(
        onClick = onClick,
        containerColor = colors.container,
        borderColor = colors.border,
        modifier = modifier.height(138.dp),
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.visibility),
            contentColor = primaryColor,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(15.dp),
                )
            },
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = visibility.distanceString(),
            color = primaryColor,
            style = WeatherYouExpressiveTokens.MetricValueStyle.copy(fontSize = 23.sp),
            maxLines = 1,
        )
        Text(
            text = "${stringResource(DomainR.string.cloud_cover)} ${cloudCover.percentageString()}",
            color = mutedColor,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
fun ExpressiveFeelsLikeCard(
    actual: Double,
    feelsLike: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = expressiveMetricColors(ExpressiveMetric.FeelsLike)
    val primaryColor = colors.content
    val mutedColor = colors.muted
    val delta = (feelsLike - actual).roundToInt()
    val note = when {
        delta >= 2 -> stringResource(DomainR.string.feels_like_warmer_desc)
        delta <= -2 -> stringResource(DomainR.string.feels_like_cooler_desc)
        else -> stringResource(DomainR.string.feels_like_same_desc)
    }

    ExpressiveWeatherCard(
        onClick = onClick,
        containerColor = colors.container,
        borderColor = colors.border,
        modifier = modifier.height(138.dp),
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.feels_like),
            contentColor = primaryColor,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Thermostat,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(15.dp),
                )
            },
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = feelsLike.temperatureString(),
            color = primaryColor,
            style = WeatherYouExpressiveTokens.MetricValueStyle,
        )
        Text(
            text = note,
            color = mutedColor,
            fontSize = 12.sp,
            maxLines = 2,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
fun ExpressivePrecipitationCard(
    probability: Double,
    amount: Double,
    type: PrecipitationType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = expressiveMetricColors(ExpressiveMetric.Precipitation)
    val primaryColor = colors.content
    val mutedColor = colors.muted

    ExpressiveWeatherCard(
        onClick = onClick,
        containerColor = colors.container,
        borderColor = colors.border,
        modifier = modifier.height(138.dp),
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.precipitation),
            contentColor = primaryColor,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(15.dp),
                )
            },
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = probability.percentageString(),
            color = primaryColor,
            style = WeatherYouExpressiveTokens.MetricValueStyle,
        )
        Text(
            text = amount.precipitationString(type),
            color = mutedColor,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/**
 * Material 3 Expressive Cloud Cover card matching [ExpressiveMoonCard] & [ExpressiveHumidityCard].
 * Renders total cloud coverage plus optional High / Mid / Low altitude layer bars when available.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveCloudCoverCard(
    cloudCover: Double,
    cloudCoverLow: Double,
    cloudCoverMid: Double,
    cloudCoverHigh: Double,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = expressiveMetricColors(ExpressiveMetric.CloudCover)
    val primaryColor = colors.content
    val mutedColor = colors.muted
    val trackColor = colors.track
    val accentColor = colors.accent
    val hasAltitudeLayers = cloudCoverLow > 0.0 || cloudCoverMid > 0.0 || cloudCoverHigh > 0.0

    var animated by remember(cloudCover, cloudCoverLow, cloudCoverMid, cloudCoverHigh) {
        mutableStateOf(false)
    }
    LaunchedEffect(cloudCover, cloudCoverLow, cloudCoverMid, cloudCoverHigh) {
        delay(160L)
        animated = true
    }

    ExpressiveWeatherCard(
        onClick = onClick,
        containerColor = colors.container,
        borderColor = colors.border,
        modifier = modifier,
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.cloud_cover),
            contentColor = primaryColor,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Cloud,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(15.dp),
                )
            },
            trailingAction = {
                Text(
                    text = cloudCover.percentageString(),
                    color = accentColor,
                    style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            },
        )

        Spacer(Modifier.height(12.dp))

        if (hasAltitudeLayers) {
            ExpressiveCloudLayers(
                low = cloudCoverLow,
                mid = cloudCoverMid,
                high = cloudCoverHigh,
                primaryColor = primaryColor,
                mutedColor = mutedColor,
                trackColor = trackColor,
                barColor = colors.accent,
            )
        } else {
            val fill by animateFloatAsState(
                targetValue = if (animated) (cloudCover / 100.0).toFloat().coerceIn(0.04f, 1f) else 0.04f,
                animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
                label = "cloudCoverTotalFill",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(trackColor),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fill)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(colors.accent),
                )
            }
        }
    }
}

/** How much of the sky is covered at each height. */
@Composable
fun ExpressiveCloudLayers(
    low: Double,
    mid: Double,
    high: Double,
    primaryColor: Color,
    mutedColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    barColor: Color? = null,
) {
    var animated by remember(low, mid, high) { mutableStateOf(false) }
    LaunchedEffect(low, mid, high) {
        delay(160L)
        animated = true
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        listOf(
            Triple(DomainR.string.cloud_layer_high, high, barColor?.copy(alpha = 0.55f) ?: Color(0xFFBAE6FD)),
            Triple(DomainR.string.cloud_layer_mid, mid, barColor?.copy(alpha = 0.78f) ?: Color(0xFF93C5FD)),
            Triple(DomainR.string.cloud_layer_low, low, barColor ?: WeatherYouExpressiveTokens.RainBlue),
        ).forEach { (label, percentage, barColor) ->
            ExpressiveCloudLayerRow(
                label = stringResource(label),
                percentage = percentage,
                animated = animated,
                primaryColor = primaryColor,
                mutedColor = mutedColor,
                trackColor = trackColor,
                barColor = barColor,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveCloudLayerRow(
    label: String,
    percentage: Double,
    animated: Boolean,
    primaryColor: Color,
    mutedColor: Color,
    trackColor: Color,
    barColor: Color,
) {
    val fill by animateFloatAsState(
        targetValue = if (animated) (percentage / 100.0).toFloat().coerceIn(0f, 1f) else 0f,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "cloudLayerFill_$label",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            color = mutedColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(72.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(CircleShape)
                .background(trackColor),
        ) {
            if (fill > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fill.coerceAtLeast(0.04f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(barColor),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = percentage.percentageString(),
            color = primaryColor,
            style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            ),
            textAlign = TextAlign.End,
            modifier = Modifier.width(38.dp),
        )
    }
}

@Composable
fun ExpressiveMoonCard(
    moonPhase: MoonPhase,
    modifier: Modifier = Modifier,
    moonrise: DateTime? = null,
    moonset: DateTime? = null,
    onClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val colors = expressiveMetricColors(ExpressiveMetric.Moon)
    val primaryColor = colors.content
    val mutedColor = colors.muted
    val phaseName = moonPhase.displayName()
    val illumination = moonPhase.illuminationPercent()
    val riseText = moonrise?.getHourWithMinutesString(context) ?: "—"
    val setText = moonset?.getHourWithMinutesString(context) ?: "—"

    ExpressiveWeatherCard(
        onClick = onClick,
        containerColor = colors.container,
        borderColor = colors.border,
        modifier = modifier,
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.moon),
            contentColor = primaryColor,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.NightsStay,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(16.dp),
                )
            },
            trailingAction = {
                Text(
                    text = "$illumination%",
                    color = colors.accent,
                    style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            },
        )
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = phaseName,
                    color = primaryColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${stringResource(DomainR.string.moonrise)} $riseText\n${stringResource(DomainR.string.moonset)} $setText",
                    color = mutedColor,
                    style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 13.sp),
                    maxLines = 2,
                )
            }
            ExpressiveMoonSphere(
                moonPhase = moonPhase,
                modifier = Modifier.size(56.dp),
            )
        }
    }
}

@Composable
fun MoonPhase.displayName(): String = stringResource(when (this) {
    MoonPhase.New -> DomainR.string.moon_phase_new
    MoonPhase.WaxingCrescent -> DomainR.string.moon_phase_waxing_crescent
    MoonPhase.FirstQuarter -> DomainR.string.moon_phase_first_quarter
    MoonPhase.WaxingGibbous -> DomainR.string.moon_phase_waxing_gibbous
    MoonPhase.Full -> DomainR.string.moon_phase_full
    MoonPhase.WaningGibbous -> DomainR.string.moon_phase_waning_gibbous
    MoonPhase.ThirdQuarter -> DomainR.string.moon_phase_third_quarter
    MoonPhase.WaningCrescent -> DomainR.string.moon_phase_waning_crescent
})

fun MoonPhase.illuminationPercent(): Int = when (this) {
    MoonPhase.New -> 1
    MoonPhase.WaxingCrescent -> 24
    MoonPhase.FirstQuarter -> 50
    MoonPhase.WaxingGibbous -> 84
    MoonPhase.Full -> 100
    MoonPhase.WaningGibbous -> 88
    MoonPhase.ThirdQuarter -> 50
    MoonPhase.WaningCrescent -> 20
}

/**
 * Photorealistic NASA LRO Moon sphere with accurate curved phase terminator shadow.
 * Shared between [ExpressiveMoonCard] and the fullscreen Moon page.
 */
@Composable
fun ExpressiveMoonSphere(
    moonPhase: MoonPhase,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape),
    ) {
        Image(
            painter = painterResource(id = ComponentsR.drawable.img_moon_surface),
            contentDescription = moonPhase.displayName(),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Accurate curved phase terminator shadow & subtle spherical limb rim
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            val shadow = Color(0xEB0C1220)

            when (moonPhase) {
                MoonPhase.Full -> Unit
                MoonPhase.New -> drawCircle(color = Color(0xD80C1220), radius = r, center = c)
                MoonPhase.FirstQuarter -> drawRect(
                    color = shadow,
                    topLeft = Offset(c.x - r, c.y - r),
                    size = Size(r, r * 2f),
                )
                MoonPhase.ThirdQuarter -> drawRect(
                    color = shadow,
                    topLeft = Offset(c.x, c.y - r),
                    size = Size(r, r * 2f),
                )
                MoonPhase.WaxingCrescent -> {
                    drawRect(color = shadow, topLeft = Offset(c.x - r, c.y - r), size = Size(r, r * 2f))
                    drawOval(
                        color = shadow,
                        topLeft = Offset(c.x - r * 0.56f, c.y - r),
                        size = Size(r * 1.12f, r * 2f),
                    )
                }
                MoonPhase.WaningCrescent -> {
                    drawRect(color = shadow, topLeft = Offset(c.x, c.y - r), size = Size(r, r * 2f))
                    drawOval(
                        color = shadow,
                        topLeft = Offset(c.x - r * 0.56f, c.y - r),
                        size = Size(r * 1.12f, r * 2f),
                    )
                }
                MoonPhase.WaxingGibbous -> {
                    drawOval(
                        color = shadow,
                        topLeft = Offset(c.x - r * 1.48f, c.y - r),
                        size = Size(r * 1.12f, r * 2f),
                    )
                }
                MoonPhase.WaningGibbous -> {
                    drawOval(
                        color = shadow,
                        topLeft = Offset(c.x + r * 0.36f, c.y - r),
                        size = Size(r * 1.12f, r * 2f),
                    )
                }
            }

            // Subtle crisp lunar limb rim
            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = r - 0.75.dp.toPx(),
                center = c,
                style = Stroke(width = 1.dp.toPx()),
            )
        }
    }
}

/**
 * Material 3 Expressive Air Quality (US EPA 1–6) card.
 * Shown only when optional WeatherAPI enrichment returns AQI data.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveAirQualityCard(
    airQuality: AirQuality,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val trackColor = WeatherYouExpressiveTokens.trackColor()

    val label = stringResource(airQuality.level.title)
    val badgeColor = airQuality.level.color

    val targetFraction = ((airQuality.usEpaIndex - 1).coerceIn(0, 5) / 5f).coerceIn(0.04f, 0.96f)
    var animated by remember(airQuality.usEpaIndex) { mutableStateOf(false) }
    LaunchedEffect(airQuality.usEpaIndex) {
        delay(160L)
        animated = true
    }
    val markerFraction by animateFloatAsState(
        targetValue = if (animated) targetFraction else 0.04f,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "aqiMarker",
    )

    ExpressiveWeatherCard(onClick = onClick, modifier = modifier) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.air_quality),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Air,
                    contentDescription = null,
                    tint = WeatherYouExpressiveTokens.headerIconColor(),
                    modifier = Modifier.size(15.dp),
                )
            },
            trailingAction = {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeColor.copy(alpha = 0.20f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = label,
                        color = badgeColor,
                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            },
        )

        Spacer(Modifier.height(10.dp))

        // Semantic EPA Rainbow Scale Bar with Animated Marker
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp),
        ) {
            val barH = 6.dp.toPx()
            val cy = size.height / 2f
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF4ADE80),
                        Color(0xFFFACC15),
                        Color(0xFFFB923C),
                        Color(0xFFF87171),
                        Color(0xFFC084FC),
                        Color(0xFF991B1B),
                    ),
                ),
                start = Offset(barH / 2f, cy),
                end = Offset(size.width - barH / 2f, cy),
                strokeWidth = barH,
                cap = StrokeCap.Round,
            )
            val dotX = (barH / 2f) + markerFraction * (size.width - barH)
            drawCircle(
                color = badgeColor.copy(alpha = 0.35f),
                radius = 7.dp.toPx(),
                center = Offset(dotX, cy),
            )
            drawCircle(
                color = Color.White,
                radius = 4.5.dp.toPx(),
                center = Offset(dotX, cy),
            )
        }

        Spacer(Modifier.height(12.dp))

        // Compact Pollutant Telemetry Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            listOf(
                "PM2.5" to "${airQuality.pm2_5.roundToInt()}",
                "PM10" to "${airQuality.pm10.roundToInt()}",
                "O₃" to "${airQuality.o3.roundToInt()}",
                "NO₂" to "${airQuality.no2.roundToInt()}",
            ).forEach { (name, value) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(trackColor)
                        .padding(vertical = 7.dp, horizontal = 4.dp),
                ) {
                    Text(
                        text = name,
                        color = mutedColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = value,
                        color = primaryColor,
                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }
    }
}
