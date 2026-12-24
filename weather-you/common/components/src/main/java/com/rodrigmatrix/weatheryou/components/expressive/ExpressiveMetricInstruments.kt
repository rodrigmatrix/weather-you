package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.core.extensions.getHourWithMinutesString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.precipitationString
import com.rodrigmatrix.weatheryou.core.extensions.pressureString
import com.rodrigmatrix.weatheryou.core.extensions.pressureUnitString
import com.rodrigmatrix.weatheryou.core.extensions.speedString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.core.extensions.windDirectionIndicator
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import kotlinx.coroutines.delay
import org.joda.time.DateTime
import kotlin.math.roundToInt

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
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val trackColor = WeatherYouExpressiveTokens.trackColor()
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
        uvIndex < 3 -> "Low"
        uvIndex < 6 -> "Moderate"
        uvIndex < 8 -> "High"
        uvIndex < 11 -> "Very High"
        else -> "Extreme"
    }

    ExpressiveWeatherCard(
        onClick = onClick,
        modifier = modifier.height(132.dp),
    ) {
        ExpressiveSectionHeader(title = stringResource(DomainR.string.uv_index))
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
                    fontSize = 11.sp,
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
                    color = WeatherYouExpressiveTokens.SolarAmber,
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
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val trackColor = WeatherYouExpressiveTokens.trackColor()
    val accentColor = WeatherYouExpressiveTokens.accentColor()

    var animated by remember(windDirection) { mutableStateOf(false) }
    LaunchedEffect(windDirection) {
        delay(160L)
        animated = true
    }
    val animatedAngle by animateFloatAsState(
        targetValue = if (animated) windDirection.toFloat() else (windDirection - 55.0).toFloat(),
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "windBearing",
    )

    ExpressiveWeatherCard(
        onClick = onClick,
        modifier = modifier.height(132.dp),
    ) {
        ExpressiveSectionHeader(title = stringResource(DomainR.string.wind))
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
                Text(
                    text = "${windDirection.windDirectionIndicator()} · ${windGust.speedString()}",
                    color = mutedColor,
                    fontSize = 11.sp,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 3.dp),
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
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val trackColor = WeatherYouExpressiveTokens.trackColor()
    val accentColor = WeatherYouExpressiveTokens.accentColor()

    val dayProgress = remember(sunrise, sunset, currentTime) {
        val total = (sunset.millisOfDay - sunrise.millisOfDay).coerceAtLeast(1)
        ((currentTime.millisOfDay - sunrise.millisOfDay).toFloat() / total.toFloat())
            .coerceIn(0.05f, 0.95f)
    }
    var animated by remember(dayProgress) { mutableStateOf(false) }
    LaunchedEffect(dayProgress) {
        delay(180L)
        animated = true
    }
    val progress by animateFloatAsState(
        targetValue = if (animated) dayProgress else 0.1f,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "sunProgress",
    )

    ExpressiveWeatherCard(
        onClick = onClick,
        modifier = modifier.height(132.dp),
    ) {
        ExpressiveSectionHeader(title = stringResource(DomainR.string.sunset))
        Spacer(Modifier.height(4.dp))
        Text(
            text = sunset.getHourWithMinutesString(context),
            color = primaryColor,
            style = WeatherYouExpressiveTokens.MetricValueStyle.copy(fontSize = 23.sp),
        )
        Spacer(Modifier.height(4.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp),
        ) {
            val horizonY = size.height - 5.dp.toPx()
            drawLine(
                color = trackColor,
                start = Offset(0f, horizonY),
                end = Offset(size.width, horizonY),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
            )
            val path = Path().apply {
                moveTo(4.dp.toPx(), horizonY)
                quadraticTo(
                    size.width / 2f,
                    -4.dp.toPx(),
                    size.width - 4.dp.toPx(),
                    horizonY,
                )
            }
            drawPath(
                path = path,
                color = accentColor,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
            // Compute quadratic Bezier point at t = progress
            val t = progress
            val oneMinusT = 1f - t
            val x = oneMinusT * oneMinusT * 4.dp.toPx() +
                2 * oneMinusT * t * (size.width / 2f) +
                t * t * (size.width - 4.dp.toPx())
            val y = oneMinusT * oneMinusT * horizonY +
                2 * oneMinusT * t * (-4.dp.toPx()) +
                t * t * horizonY
            drawCircle(
                color = WeatherYouExpressiveTokens.SolarAmber,
                radius = 4.5.dp.toPx(),
                center = Offset(x, y),
            )
        }
        Text(
            text = "${stringResource(DomainR.string.sunrise)} ${sunrise.getHourWithMinutesString(context)}",
            color = mutedColor,
            fontSize = 11.sp,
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
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val trackColor = WeatherYouExpressiveTokens.trackColor()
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
        modifier = modifier.height(132.dp),
    ) {
        ExpressiveSectionHeader(title = stringResource(DomainR.string.humidity))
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
                    .background(WeatherYouExpressiveTokens.RainBlue),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${stringResource(DomainR.string.dew_point)} ${dewPoint.temperatureString()}",
            color = mutedColor,
            fontSize = 11.sp,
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
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val trendLabel = when (trend) {
        PressureTrend.Rising -> "Rising"
        PressureTrend.Falling -> "Falling"
        PressureTrend.Steady -> "Steady"
    }

    ExpressiveWeatherCard(
        onClick = onClick,
        modifier = modifier.height(132.dp),
    ) {
        ExpressiveSectionHeader(title = stringResource(DomainR.string.pressure))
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
            fontSize = 11.sp,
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
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val visKm = visibility.roundToInt()

    ExpressiveWeatherCard(
        onClick = onClick,
        modifier = modifier.height(132.dp),
    ) {
        ExpressiveSectionHeader(title = stringResource(DomainR.string.visibility))
        Spacer(Modifier.weight(1f))
        Text(
            text = "$visKm km",
            color = primaryColor,
            style = WeatherYouExpressiveTokens.MetricValueStyle.copy(fontSize = 23.sp),
        )
        Text(
            text = "Cloud ${cloudCover.percentageString()}",
            color = mutedColor,
            fontSize = 11.sp,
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
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val delta = (feelsLike - actual).roundToInt()
    val note = when {
        delta >= 2 -> "Feels warmer than actual"
        delta <= -2 -> "Feels cooler than actual"
        else -> "Similar to actual temp"
    }

    ExpressiveWeatherCard(
        onClick = onClick,
        modifier = modifier.height(132.dp),
    ) {
        ExpressiveSectionHeader(title = stringResource(DomainR.string.feels_like))
        Spacer(Modifier.weight(1f))
        Text(
            text = feelsLike.temperatureString(),
            color = primaryColor,
            style = WeatherYouExpressiveTokens.MetricValueStyle,
        )
        Text(
            text = note,
            color = mutedColor,
            fontSize = 11.sp,
            maxLines = 1,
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
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()

    ExpressiveWeatherCard(
        onClick = onClick,
        modifier = modifier.height(132.dp),
    ) {
        ExpressiveSectionHeader(title = stringResource(DomainR.string.precipitation))
        Spacer(Modifier.weight(1f))
        Text(
            text = probability.percentageString(),
            color = primaryColor,
            style = WeatherYouExpressiveTokens.MetricValueStyle,
        )
        Text(
            text = amount.precipitationString(type),
            color = mutedColor,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 4.dp),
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
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val phaseName = moonPhase.displayName()
    val illumination = moonPhase.illuminationPercent()
    val riseText = moonrise?.getHourWithMinutesString(context) ?: "—"
    val setText = moonset?.getHourWithMinutesString(context) ?: "—"

    ExpressiveWeatherCard(
        onClick = onClick,
        modifier = modifier,
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.moon),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.NightsStay,
                    contentDescription = null,
                    tint = mutedColor,
                    modifier = Modifier.size(16.dp),
                )
            },
            trailingAction = {
                Text(
                    text = "$illumination%",
                    color = WeatherYouExpressiveTokens.accentColor(),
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
                    text = "${stringResource(DomainR.string.moonrise)} $riseText  ·  ${stringResource(DomainR.string.moonset)} $setText",
                    color = mutedColor,
                    style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 13.sp),
                    maxLines = 1,
                )
            }
            ExpressiveMoonSphere(
                moonPhase = moonPhase,
                modifier = Modifier.size(56.dp),
            )
        }
    }
}

fun MoonPhase.displayName(): String = when (this) {
    MoonPhase.New -> "New Moon"
    MoonPhase.WaxingCrescent -> "Waxing Crescent"
    MoonPhase.FirstQuarter -> "First Quarter"
    MoonPhase.WaxingGibbous -> "Waxing Gibbous"
    MoonPhase.Full -> "Full Moon"
    MoonPhase.WaningGibbous -> "Waning Gibbous"
    MoonPhase.ThirdQuarter -> "Third Quarter"
    MoonPhase.WaningCrescent -> "Waning Crescent"
}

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
 * Sculpted textured Moon sphere with lunar maria craters and accurate illumination shadow.
 * Shared between [ExpressiveMoonCard] and the fullscreen Moon page.
 */
@Composable
fun ExpressiveMoonSphere(
    moonPhase: MoonPhase,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f - 2.dp.toPx()
        val c = Offset(size.width / 2f, size.height / 2f)
        val circlePath = Path().apply {
            addOval(Rect(c.x - r, c.y - r, c.x + r, c.y + r))
        }

        // Base lunar surface with subtle 3D sphere shading
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFE6E8EC),
                    Color(0xFFC2C6CE),
                    Color(0xFF8B909B),
                ),
                center = Offset(c.x - r * 0.22f, c.y - r * 0.22f),
                radius = r * 1.25f,
            ),
            radius = r,
            center = c,
        )

        // Subtle lunar maria & crater texture clipped to sphere
        clipPath(circlePath) {
            val maria = listOf(
                Triple(-0.28f, -0.22f, 0.34f),
                Triple(0.18f, -0.14f, 0.26f),
                Triple(-0.12f, 0.26f, 0.28f),
                Triple(0.32f, 0.22f, 0.20f),
                Triple(-0.42f, 0.14f, 0.18f),
                Triple(0.04f, -0.42f, 0.16f),
            )
            maria.forEach { (dx, dy, rm) ->
                drawCircle(
                    color = Color(0xFF5D626E).copy(alpha = 0.28f),
                    radius = r * rm,
                    center = Offset(c.x + dx * r, c.y + dy * r),
                )
            }
            val craters = listOf(
                Triple(0.24f, -0.30f, 0.08f),
                Triple(-0.34f, -0.04f, 0.07f),
                Triple(0.10f, 0.36f, 0.09f),
                Triple(-0.18f, 0.08f, 0.06f),
            )
            craters.forEach { (dx, dy, rm) ->
                drawCircle(
                    color = Color(0xFF474C56).copy(alpha = 0.24f),
                    radius = r * rm,
                    center = Offset(c.x + dx * r, c.y + dy * r),
                )
            }

            // Accurate phase shadow overlay
            val shadow = Color(0xDF121824)
            when (moonPhase) {
                MoonPhase.Full -> Unit
                MoonPhase.New -> drawCircle(color = shadow, radius = r, center = c)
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
                    drawOval(color = shadow, topLeft = Offset(c.x - r * 0.55f, c.y - r), size = Size(r * 1.1f, r * 2f))
                }
                MoonPhase.WaningCrescent -> {
                    drawRect(color = shadow, topLeft = Offset(c.x, c.y - r), size = Size(r, r * 2f))
                    drawOval(color = shadow, topLeft = Offset(c.x - r * 0.55f, c.y - r), size = Size(r * 1.1f, r * 2f))
                }
                MoonPhase.WaxingGibbous -> {
                    drawOval(color = shadow, topLeft = Offset(c.x - r * 1.48f, c.y - r), size = Size(r * 1.1f, r * 2f))
                }
                MoonPhase.WaningGibbous -> {
                    drawOval(color = shadow, topLeft = Offset(c.x + r * 0.38f, c.y - r), size = Size(r * 1.1f, r * 2f))
                }
            }
        }

        // Crisp subtle lunar rim
        drawCircle(
            color = Color.White.copy(alpha = 0.22f),
            radius = r,
            center = c,
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}
