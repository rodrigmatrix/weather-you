package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.WeatherIcon
import com.rodrigmatrix.weatheryou.components.extensions.toGradientList
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.core.extensions.getDayString
import com.rodrigmatrix.weatheryou.core.extensions.getHourString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.NextHourForecast
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.weathericons.R as IconsR
import kotlinx.coroutines.delay

/**
 * Expressive 12-bar animated next-hour precipitation wave.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveNextHourRainCard(
    nextHourForecast: NextHourForecast,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val accentColor = WeatherYouExpressiveTokens.accentColor()

    // Bucket up to 60 minutes into 12 bars
    val minutes = nextHourForecast.minutes
    val buckets = remember(minutes) {
        if (minutes.isEmpty()) {
            List(12) { 0.12f }
        } else {
            val chunkSize = (minutes.size / 12).coerceAtLeast(1)
            List(12) { idx ->
                val slice = minutes.drop(idx * chunkSize).take(chunkSize)
                val maxChance = slice.maxOfOrNull { it.precipitationChance } ?: 0.0
                val maxIntensity = slice.maxOfOrNull { it.precipitationIntensity } ?: 0.0
                val normalized = when {
                    maxIntensity > 0.0 -> (maxIntensity / 6.0).toFloat().coerceIn(0.18f, 1f)
                    maxChance > 0.0 -> maxChance.toFloat().coerceIn(0.12f, 1f)
                    else -> 0.10f
                }
                normalized
            }
        }
    }

    var animateBars by remember { mutableStateOf(false) }
    LaunchedEffect(buckets) { animateBars = true }

    ExpressiveWeatherCard(
        onClick = onClick,
        modifier = modifier,
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.next_hour_precipitation),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = mutedColor,
                    modifier = Modifier.size(15.dp),
                )
            },
            trailingAction = {
                val summaryText = nextHourForecast.summary.firstOrNull()?.condition
                    ?.replaceFirstChar { it.uppercase() }
                    ?: stringResource(DomainR.string.next_hour_now)
                Text(
                    text = summaryText,
                    color = accentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            },
        )

        Spacer(Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
        ) {
            buckets.forEachIndexed { index, targetFraction ->
                var barVisible by remember(buckets) { mutableStateOf(false) }
                LaunchedEffect(buckets) {
                    delay(index * 28L)
                    barVisible = true
                }
                val animatedFraction by animateFloatAsState(
                    targetValue = if (barVisible) targetFraction else 0.10f,
                    animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
                    label = "rainBar_$index",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(animatedFraction.coerceIn(0.10f, 1f))
                        .clip(CircleShape)
                        .background(
                            WeatherYouExpressiveTokens.RainBlue.copy(
                                alpha = if (targetFraction < 0.25f) 0.35f else 0.92f,
                            ),
                        ),
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            listOf("Now", "20m", "40m", "60m").forEach { label ->
                Text(
                    text = label,
                    color = mutedColor,
                    style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 10.sp),
                )
            }
        }
    }
}

/**
 * Material 3 Expressive Hourly Forecast card with a smooth connected temperature trend curve,
 * WeatherYou's live Lottie [WeatherIcon]s, and spring-morphing active hour pill.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveHourlyForecastCard(
    hoursList: List<WeatherHour>,
    selectedIndex: Int = 0,
    onHourSelected: (Int) -> Unit = { },
    onDetailsClick: () -> Unit,
    modifier: Modifier = Modifier,
    alwaysStaticIcons: Boolean = false,
) {
    if (hoursList.isEmpty()) return
    val context = LocalContext.current
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val accentColor = WeatherYouExpressiveTokens.accentColor()
    val highlightColor = WeatherYouExpressiveTokens.cardHighlightColor()

    val previewTemps = remember(hoursList) { hoursList.take(8).map { it.temperature } }

    ExpressiveWeatherCard(
        modifier = modifier,
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.daily_forecast),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = mutedColor,
                    modifier = Modifier.size(15.dp),
                )
            },
            trailingAction = {
                Text(
                    text = "${stringResource(DomainR.string.conditions)} →",
                    color = accentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onDetailsClick)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            },
        )

        Spacer(Modifier.height(8.dp))

        // Connected temperature trend curve
        if (previewTemps.size >= 2) {
            val minT = previewTemps.minOrNull() ?: 0.0
            val maxT = previewTemps.maxOrNull() ?: 1.0
            val span = (maxT - minT).takeIf { it > 0.1 } ?: 1.0
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .padding(horizontal = 12.dp),
            ) {
                val stepX = size.width / (previewTemps.size - 1).coerceAtLeast(1)
                val points = previewTemps.mapIndexed { idx, temp ->
                    val normalized = ((temp - minT) / span).toFloat()
                    Offset(
                        x = idx * stepX,
                        y = size.height - 4.dp.toPx() - normalized * (size.height - 8.dp.toPx()),
                    )
                }
                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val curr = points[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }
                drawPath(
                    path = path,
                    color = accentColor,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
                )
                points.forEachIndexed { idx, pt ->
                    val isSel = idx == selectedIndex.coerceAtMost(points.lastIndex)
                    drawCircle(
                        color = if (isSel) accentColor else primaryColor.copy(alpha = 0.5f),
                        radius = if (isSel) 4.dp.toPx() else 2.2.dp.toPx(),
                        center = pt,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(hoursList) { index, hour ->
                val isSelected = index == selectedIndex
                val pillRadius by animateDpAsState(
                    targetValue = if (isSelected) 24.dp else 16.dp,
                    animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
                    label = "hourPillRadius_$index",
                )
                val pillBg = if (isSelected) highlightColor else Color.Transparent

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .width(62.dp)
                        .clip(RoundedCornerShape(pillRadius))
                        .background(pillBg)
                        .clickable {
                            onHourSelected(index)
                        }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                ) {
                    Text(
                        text = if (index == 0) "Now" else hour.dateTime.getHourString(context),
                        color = if (isSelected) primaryColor else mutedColor,
                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        maxLines = 1,
                    )
                    WeatherIcon(
                        weatherCondition = hour.weatherCondition,
                        isDaylight = hour.isDaylight,
                        alwaysStatic = alwaysStaticIcons,
                        modifier = Modifier.size(34.dp),
                    )
                    Text(
                        text = hour.temperature.temperatureString(),
                        color = primaryColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    if (hour.precipitationProbability >= 20.0) {
                        Text(
                            text = hour.precipitationProbability.percentageString(),
                            color = WeatherYouExpressiveTokens.RainBlue,
                            style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 10.sp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Material 3 Expressive 10-Day Forecast card — positioned immediately after Hourly Forecast.
 * Uses WeatherYou's live Lottie [WeatherIcon]s and [toGradientList] thermal scale bars.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveTenDayForecastCard(
    futureDaysList: List<WeatherDay>,
    minWeekTemperature: Double,
    maxWeekTemperature: Double,
    onDayClick: (WeatherDay) -> Unit,
    modifier: Modifier = Modifier,
    alwaysStaticIcons: Boolean = false,
) {
    if (futureDaysList.isEmpty()) return
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val trackColor = WeatherYouExpressiveTokens.trackColor()
    val weekSpan = (maxWeekTemperature - minWeekTemperature).takeIf { it > 0.1 } ?: 1.0

    var animateBars by remember { mutableStateOf(false) }
    LaunchedEffect(futureDaysList) { animateBars = true }

    ExpressiveWeatherCard(
        modifier = modifier,
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.next_x_days_forecast, futureDaysList.size),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = mutedColor,
                    modifier = Modifier.size(15.dp),
                )
            },
            trailingAction = {
                Text(
                    text = "Low / High",
                    color = mutedColor,
                    style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 12.sp),
                )
            },
        )

        Spacer(Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            futureDaysList.forEachIndexed { index, day ->
                val startFraction = ((day.minTemperature - minWeekTemperature) / weekSpan)
                    .toFloat().coerceIn(0f, 0.85f)
                val endFraction = ((day.maxTemperature - minWeekTemperature) / weekSpan)
                    .toFloat().coerceIn(startFraction + 0.12f, 1f)
                var rowAnimated by remember(futureDaysList) { mutableStateOf(false) }
                LaunchedEffect(futureDaysList) {
                    delay(index * 45L)
                    rowAnimated = true
                }
                val animatedWidth by animateFloatAsState(
                    targetValue = if (rowAnimated) (endFraction - startFraction) else 0.08f,
                    animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
                    label = "dayBar_$index",
                )
                val barGradient = listOf(day.minTemperature, day.maxTemperature).toGradientList()

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onDayClick(day) }
                        .padding(horizontal = 6.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = if (index == 0) {
                            stringResource(DomainR.string.today)
                        } else {
                            day.dateTime.getDayString()
                        },
                        color = primaryColor,
                        fontSize = 15.sp,
                        fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.width(58.dp),
                        maxLines = 1,
                    )

                    WeatherIcon(
                        weatherCondition = day.weatherCondition,
                        isDaylight = true,
                        alwaysStatic = alwaysStaticIcons,
                        modifier = Modifier.size(30.dp),
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = day.minTemperature.temperatureString(),
                        color = mutedColor,
                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 14.sp),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(36.dp),
                    )

                    Spacer(Modifier.width(8.dp))

                    // Thermal range bar
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(trackColor),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            if (startFraction > 0.01f) {
                                Spacer(Modifier.weight(startFraction))
                            }
                            Box(
                                modifier = Modifier
                                    .weight(animatedWidth.coerceAtLeast(0.05f))
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Brush.horizontalGradient(barGradient)),
                            )
                            val remaining = (1f - startFraction - animatedWidth).coerceAtLeast(0f)
                            if (remaining > 0.01f) {
                                Spacer(Modifier.weight(remaining))
                            }
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = day.maxTemperature.temperatureString(),
                        color = primaryColor,
                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(36.dp),
                    )
                }
            }
        }
    }
}
