package com.rodrigmatrix.weatheryou.wearos.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.core.extensions.getHourWithMinutesString
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.wearos.R
import com.rodrigmatrix.weatheryou.wearos.theme.WearFrostedCardBorder
import com.rodrigmatrix.weatheryou.wearos.theme.WearFrostedCardColor
import org.joda.time.DateTime
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min

@Composable
fun SunriseSunset(
    sunrise: DateTime,
    sunset: DateTime,
    modifier: Modifier = Modifier,
    currentTime: DateTime = DateTime.now(),
    transformation: SurfaceTransformation? = null,
    onClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val isSkyActive = WeatherYouAppState.appSettings.enableWeatherAnimations
    val primaryColor = if (isSkyActive) Color.White else MaterialTheme.colorScheme.onSurface
    val mutedColor = if (isSkyActive) {
        WeatherYouExpressiveTokens.SkyMutedText
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSkyActive) WearFrostedCardColor else MaterialTheme.colorScheme.surfaceContainer,
            contentColor = primaryColor,
        ),
        border = if (isSkyActive) BorderStroke(1.dp, WearFrostedCardBorder) else null,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        transformation = transformation,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = Icons.Rounded.WbTwilight,
                contentDescription = stringResource(DomainR.string.sunrise_sunset),
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = stringResource(DomainR.string.sunrise_sunset),
                style = MaterialTheme.typography.labelSmall,
                color = mutedColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.height(6.dp))

        SunArc(
            sunrise = sunrise,
            sunset = sunset,
            currentTime = currentTime,
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
        )

        Spacer(Modifier.height(6.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = stringResource(R.string.sunrise),
                    color = mutedColor,
                    fontSize = 10.sp,
                    maxLines = 1,
                )
                Text(
                    text = sunrise.getHourWithMinutesString(context),
                    color = primaryColor,
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum",
                    ),
                    maxLines = 1,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.sunset),
                    color = mutedColor,
                    fontSize = 10.sp,
                    maxLines = 1,
                )
                Text(
                    text = sunset.getHourWithMinutesString(context),
                    color = primaryColor,
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum",
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

/** Path of the sun over the day, with the sun where it is now. */
@Composable
internal fun SunArc(
    sunrise: DateTime,
    sunset: DateTime,
    currentTime: DateTime,
    modifier: Modifier = Modifier,
) {
    val isSkyActive = WeatherYouAppState.appSettings.enableWeatherAnimations
    val trackColor = if (isSkyActive) {
        WeatherYouExpressiveTokens.SkyTrack
    } else {
        MaterialTheme.colorScheme.outlineVariant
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

    val reveal = rememberWearReveal(sunrise)

    fun solarElevation(t: Float): Float =
        ((cos(2.0 * PI * (t - noonFrac)).toFloat() - cosThreshold) / normDenom).coerceIn(-1f, 1f)

    Canvas(modifier = modifier) {
        val w = size.width
        // Sun climbs from sunrise to its current position
        val sunFrac = (sunriseFrac + (currentFrac - sunriseFrac) * reveal.value).coerceIn(0f, 1f)
        val h = size.height
        val horizonY = h * 0.60f
        val amplitude = min(horizonY - 4.dp.toPx(), h - horizonY - 3.dp.toPx()).coerceAtLeast(4f)
        val padX = 2.dp.toPx()
        val spanW = (w - padX * 2f).coerceAtLeast(1f)

        val wavePath = Path()
        val fillPath = Path()
        val steps = 40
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

        clipRect(bottom = horizonY) {
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF4B852).copy(alpha = 0.28f),
                        Color.Transparent,
                    ),
                    startY = horizonY - amplitude,
                    endY = horizonY,
                ),
            )
            drawPath(
                path = wavePath,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFFDBA74), Color(0xFFFACC15), Color(0xFFF59E0B)),
                    startX = sunriseX,
                    endX = sunsetX,
                ),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        clipRect(top = horizonY) {
            drawPath(
                path = wavePath,
                color = Color(0xFF64748B).copy(alpha = 0.72f),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        drawLine(
            color = trackColor,
            start = Offset(0f, horizonY),
            end = Offset(w, horizonY),
            strokeWidth = 1.dp.toPx(),
        )
        drawCircle(
            color = Color(0xFFFDBA74),
            radius = 2.dp.toPx(),
            center = Offset(sunriseX, horizonY),
        )
        drawCircle(
            color = Color(0xFFF59E0B),
            radius = 2.dp.toPx(),
            center = Offset(sunsetX, horizonY),
        )

        val sunElev = solarElevation(sunFrac)
        val sunCenter = Offset(
            x = padX + sunFrac * spanW,
            y = horizonY - sunElev * amplitude,
        )
        if (sunElev >= 0f) {
            drawCircle(
                color = Color(0xFFF4B852).copy(alpha = 0.40f),
                radius = 6.5.dp.toPx(),
                center = sunCenter,
            )
            drawCircle(
                color = Color(0xFFFEF08A),
                radius = 3.5.dp.toPx(),
                center = sunCenter,
            )
        } else {
            drawCircle(
                color = Color(0xFF94A3B8),
                radius = 3.dp.toPx(),
                center = sunCenter,
            )
        }
    }
}
