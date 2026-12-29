package com.rodrigmatrix.weatheryou.locationdetails.presentaion.details

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.WeatherYouCard
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.rain
import com.rodrigmatrix.weatheryou.components.theme.weatherTextColor
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.NextHourForecast
import com.rodrigmatrix.weatheryou.domain.model.NextHourMinute
import org.joda.time.DateTime
import java.util.Locale

fun NextHourForecast.hasUpcomingPrecipitation(): Boolean {
    return minutes.any { it.precipitationIntensity > 0.0 || it.precipitationChance >= 20.0 }
}

@Composable
fun NextHourPrecipitationCard(
    nextHourForecast: NextHourForecast,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val minutes = nextHourForecast.minutes.take(60)
    if (minutes.isEmpty()) return

    val firstWetIndex = minutes.indexOfFirst {
        it.precipitationIntensity > 0.0 || it.precipitationChance >= 20.0
    }
    if (firstWetIndex == -1) return

    val headline = when {
        firstWetIndex == 0 -> {
            val dryAfter = minutes.indexOfFirst {
                it.precipitationIntensity <= 0.0 && it.precipitationChance < 20.0
            }
            if (dryAfter > 0) {
                stringResource(R.string.next_hour_rain_now, dryAfter)
            } else {
                stringResource(R.string.next_hour_rain_continuing)
            }
        }
        else -> stringResource(R.string.next_hour_rain_starting, firstWetIndex)
    }

    val barColor = WeatherYouTheme.colorScheme.rain
    val trackColor = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.14f)

    WeatherYouCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(com.rodrigmatrix.weatheryou.weathericons.R.drawable.ic_weather_rainyday),
                    contentDescription = stringResource(R.string.next_hour_precipitation),
                    tint = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.next_hour_precipitation).uppercase(Locale.getDefault()),
                    style = WeatherYouTheme.typography.labelLarge,
                    color = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.7f),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = headline,
                style = WeatherYouTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = WeatherYouTheme.colorScheme.weatherTextColor,
            )
            Spacer(Modifier.height(12.dp))
            val maxIntensity = (minutes.maxOfOrNull { it.precipitationIntensity } ?: 0.0).coerceAtLeast(4.0)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
            ) {
                val count = minutes.size
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.65f).coerceAtLeast(2f)
                val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

                drawLine(
                    color = trackColor,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 2f,
                )

                minutes.forEachIndexed { index, minute ->
                    val normalized = if (minute.precipitationIntensity > 0.0) {
                        (minute.precipitationIntensity / maxIntensity).toFloat().coerceIn(0.15f, 1f)
                    } else if (minute.precipitationChance >= 20.0) {
                        (minute.precipitationChance / 100.0).toFloat().coerceIn(0.1f, 0.4f)
                    } else {
                        0f
                    }
                    if (normalized > 0f) {
                        val barHeight = size.height * normalized
                        val left = index * slotWidth + (slotWidth - barWidth) / 2f
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(left, size.height - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = corner,
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                listOf(
                    stringResource(R.string.next_hour_now),
                    "15m",
                    "30m",
                    "45m",
                    "60m",
                ).forEach { label ->
                    Text(
                        text = label,
                        style = WeatherYouTheme.typography.labelSmall,
                        color = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun NextHourPrecipitationCardPreview() {
    WeatherYouTheme {
        val now = DateTime.now()
        NextHourPrecipitationCard(
            nextHourForecast = NextHourForecast(
                minutes = List(60) { index ->
                    NextHourMinute(
                        startTime = now.plusMinutes(index),
                        precipitationChance = if (index in 5..35) 80.0 else 0.0,
                        precipitationIntensity = if (index in 5..35) {
                            (3.0 - kotlin.math.abs(index - 20) * 0.15).coerceAtLeast(0.4)
                        } else {
                            0.0
                        },
                    )
                },
            ),
            onClick = {},
        )
    }
}
