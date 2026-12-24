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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
) {
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val trackColor = WeatherYouExpressiveTokens.trackColor()
    val phaseName = moonPhase.name.replace(Regex("([a-z])([A-Z])"), "$1 $2")
    val (illuminationPct, phaseSubtitle) = when (moonPhase) {
        MoonPhase.New -> 0 to "New moon · Dark sky"
        MoonPhase.WaxingCrescent -> 22 to "22% illuminated · Growing"
        MoonPhase.FirstQuarter -> 50 to "50% illuminated · Half moon"
        MoonPhase.WaxingGibbous -> 84 to "84% illuminated · Near full"
        MoonPhase.Full -> 100 to "100% illuminated · Full moon"
        MoonPhase.WaningGibbous -> 78 to "78% illuminated · Waning"
        MoonPhase.ThirdQuarter -> 50 to "50% illuminated · Half moon"
        MoonPhase.WaningCrescent -> 18 to "18% illuminated · Crescent"
    }

    ExpressiveWeatherCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.NightsStay,
                        contentDescription = null,
                        tint = mutedColor,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = "Moon phase",
                        color = mutedColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = phaseName,
                    color = primaryColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = phaseSubtitle,
                    color = mutedColor,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Canvas(modifier = Modifier.size(42.dp)) {
                val r = size.minDimension / 2f - 2.dp.toPx()
                val center = Offset(size.width / 2f, size.height / 2f)
                val moonGold = Color(0xFFF4D37B)
                val darkDisk = Color(0xFF1A2538)

                // Base dark disk
                drawCircle(color = trackColor, radius = r, center = center)

                when (moonPhase) {
                    MoonPhase.New -> {
                        drawCircle(color = darkDisk, radius = r, center = center)
                    }
                    MoonPhase.Full -> {
                        drawCircle(color = moonGold, radius = r, center = center)
                    }
                    MoonPhase.FirstQuarter -> {
                        drawArc(
                            color = moonGold,
                            startAngle = -90f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(center.x - r, center.y - r),
                            size = Size(r * 2f, r * 2f),
                        )
                    }
                    MoonPhase.ThirdQuarter -> {
                        drawArc(
                            color = moonGold,
                            startAngle = 90f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(center.x - r, center.y - r),
                            size = Size(r * 2f, r * 2f),
                        )
                    }
                    MoonPhase.WaxingCrescent -> {
                        drawArc(
                            color = moonGold,
                            startAngle = -90f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(center.x - r, center.y - r),
                            size = Size(r * 2f, r * 2f),
                        )
                        drawOval(
                            color = darkDisk,
                            topLeft = Offset(center.x - r * 0.55f, center.y - r),
                            size = Size(r * 1.1f, r * 2f),
                        )
                    }
                    MoonPhase.WaningCrescent -> {
                        drawArc(
                            color = moonGold,
                            startAngle = 90f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(center.x - r, center.y - r),
                            size = Size(r * 2f, r * 2f),
                        )
                        drawOval(
                            color = darkDisk,
                            topLeft = Offset(center.x - r * 0.55f, center.y - r),
                            size = Size(r * 1.1f, r * 2f),
                        )
                    }
                    MoonPhase.WaxingGibbous -> {
                        drawArc(
                            color = moonGold,
                            startAngle = -90f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(center.x - r, center.y - r),
                            size = Size(r * 2f, r * 2f),
                        )
                        drawOval(
                            color = moonGold,
                            topLeft = Offset(center.x - r * 0.55f, center.y - r),
                            size = Size(r * 1.1f, r * 2f),
                        )
                    }
                    MoonPhase.WaningGibbous -> {
                        drawArc(
                            color = moonGold,
                            startAngle = 90f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(center.x - r, center.y - r),
                            size = Size(r * 2f, r * 2f),
                        )
                        drawOval(
                            color = moonGold,
                            topLeft = Offset(center.x - r * 0.55f, center.y - r),
                            size = Size(r * 1.1f, r * 2f),
                        )
                    }
                }
            }
        }
    }
}
