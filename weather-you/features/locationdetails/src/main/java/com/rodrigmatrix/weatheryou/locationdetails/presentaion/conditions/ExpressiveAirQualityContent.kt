package com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.airquality.AirQualityLevel
import com.rodrigmatrix.weatheryou.components.airquality.PollutantReading
import com.rodrigmatrix.weatheryou.components.airquality.level
import com.rodrigmatrix.weatheryou.components.airquality.readings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R as StringR
import com.rodrigmatrix.weatheryou.domain.model.AirQuality

/** Air quality page of the conditions sheet: what the level means, where it sits and what is in the air. */
@Composable
internal fun ExpressiveAirQualityContent(
    airQuality: AirQuality?,
    tileColor: Color,
    tileBorder: BorderStroke,
    modifier: Modifier = Modifier,
) {
    val colorScheme = WeatherYouTheme.colorScheme
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        if (airQuality == null) {
            Text(
                text = stringResource(StringR.string.air_quality_unavailable),
                color = colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                modifier = Modifier.padding(vertical = 24.dp),
            )
            return@Column
        }
        val level = airQuality.level
        Column(Modifier.padding(horizontal = 2.dp)) {
            Text(
                text = stringResource(StringR.string.now),
                color = colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(level.title),
                color = colorScheme.onSurface,
                style = WeatherYouExpressiveTokens.MetricValueStyle.copy(
                    fontSize = 36.sp,
                    lineHeight = 40.sp,
                    letterSpacing = (-1).sp,
                ),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(level.advice),
                color = colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
        }

        Surface(shape = RoundedCornerShape(26.dp), color = tileColor, border = tileBorder) {
            Column(Modifier.padding(16.dp)) {
                LevelScale(level)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth()) {
                    ScaleLabel(AirQualityLevel.Good, TextAlign.Start, Modifier.weight(1f))
                    ScaleLabel(AirQualityLevel.Hazardous, TextAlign.End, Modifier.weight(1f))
                }
            }
        }

        Surface(shape = RoundedCornerShape(26.dp), color = tileColor, border = tileBorder) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                Text(
                    text = stringResource(StringR.string.air_quality_pollutants),
                    color = colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
                airQuality.readings().forEach { PollutantRow(it) }
                Text(
                    text = stringResource(StringR.string.air_quality_guideline_note),
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }
    }
}

@Composable
private fun ScaleLabel(level: AirQualityLevel, align: TextAlign, modifier: Modifier) {
    Text(
        text = stringResource(level.title),
        color = WeatherYouTheme.colorScheme.onSurfaceVariant,
        fontSize = 12.sp,
        textAlign = align,
        modifier = modifier,
    )
}

/** Six steps, with the current one standing taller than the rest. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LevelScale(level: AirQualityLevel) {
    val isShown = rememberShown(level)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(30.dp),
    ) {
        AirQualityLevel.entries.forEach { step ->
            val growth by animateFloatAsState(
                targetValue = if (isShown && step == level) 1f else 0f,
                animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
                label = "airQualityStep",
            )
            Box(
                Modifier
                    .weight(1f + growth.coerceAtLeast(0f) * 0.6f)
                    .height((10 + 18 * growth.coerceAtLeast(0f)).dp)
                    .clip(CircleShape)
                    .background(step.color.copy(alpha = if (step == level) 1f else 0.45f)),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PollutantRow(reading: PollutantReading) {
    val colorScheme = WeatherYouTheme.colorScheme
    val isShown = rememberShown(reading)
    val fraction by animateFloatAsState(
        targetValue = if (isShown) reading.barFraction else 0.02f,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "pollutantBar",
    )
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(reading.pollutant.title),
                color = colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = reading.pollutant.symbol,
                color = colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp),
            )
            Text(
                text = reading.text,
                color = colorScheme.onSurface,
                style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                textAlign = TextAlign.End,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(colorScheme.onSurface.copy(alpha = 0.12f)),
            )
            Box(
                Modifier
                    .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(reading.color),
            )
            Box(
                Modifier
                    .align(Alignment.Center)
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(colorScheme.onSurface),
            )
        }
    }
}

/** False on the first frame, so bars grow in when the page opens. */
@Composable
private fun rememberShown(key: Any): Boolean {
    var isShown by remember(key) { mutableStateOf(false) }
    LaunchedEffect(key) { isShown = true }
    return isShown
}
