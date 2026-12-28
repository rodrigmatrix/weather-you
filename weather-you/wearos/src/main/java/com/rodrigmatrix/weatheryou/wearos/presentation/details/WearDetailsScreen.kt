package com.rodrigmatrix.weatheryou.wearos.presentation.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.rodrigmatrix.weatheryou.components.airquality.AirQualityLevel
import com.rodrigmatrix.weatheryou.components.airquality.PollutantReading
import com.rodrigmatrix.weatheryou.components.airquality.level
import com.rodrigmatrix.weatheryou.components.airquality.readings
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveMoonSphere
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.components.temperature.HighLowTemperature
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.core.extensions.getDayString
import com.rodrigmatrix.weatheryou.core.extensions.getHourWithMinutesString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.speedString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.wearos.R
import com.rodrigmatrix.weatheryou.wearos.presentation.components.WearPanel
import com.rodrigmatrix.weatheryou.wearos.presentation.components.WearSkyBackground
import com.rodrigmatrix.weatheryou.wearos.presentation.components.WearSkyColors
import com.rodrigmatrix.weatheryou.wearos.presentation.components.WeatherIcon
import com.rodrigmatrix.weatheryou.wearos.presentation.components.wearNumberStyle
import com.rodrigmatrix.weatheryou.wearos.presentation.home.SunArc
import com.rodrigmatrix.weatheryou.wearos.presentation.home.formatShortWatchHour

/** Full page about one kind of weather in one city. */
@Composable
fun WearDetailsScreen(section: WearDetailSection, location: WeatherLocation) {
    val listState = rememberTransformingLazyColumnState()
    val content = wearDetailContent(section, location)
    WearSkyBackground(location) {
        ScreenScaffold(
            scrollState = listState,
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 28.dp, bottom = 40.dp),
        ) { contentPadding ->
            TransformingLazyColumn(
                state = listState,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize(),
            ) {
                item(key = "title") { Title(section) }
                when (section) {
                    WearDetailSection.Alerts -> items(location.alerts) { AlertPanel(it) }
                    WearDetailSection.Hourly -> hourlyPage(location.hours.take(24))
                    WearDetailSection.Daily -> items(location.days) { DayPanel(it, isToday = it == location.days.first()) }
                    else -> metricPage(section, location, content)
                }
            }
        }
    }
}

private fun TransformingLazyColumnScope.metricPage(
    section: WearDetailSection,
    location: WeatherLocation,
    content: WearDetailContent?,
) {
    if (content == null) {
        item(key = "missing") {
            Text(
                text = stringResource(R.string.watch_unavailable),
                color = WearSkyColors.muted,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp),
            )
        }
        return
    }
    if (section == WearDetailSection.Moon) {
        item(key = "moon") {
            ExpressiveMoonSphere(location.days.first().moonPhase, Modifier.size(64.dp))
        }
    }
    item(key = "value") { Reading(content) }
    if (section == WearDetailSection.Sun) {
        item(key = "arc") {
            WearPanel {
                SunArc(
                    sunrise = location.sunrise,
                    sunset = location.sunset,
                    currentTime = location.currentTime,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                )
            }
        }
    }
    val airQuality = location.airQuality
    if (section == WearDetailSection.AirQuality && airQuality != null) {
        item(key = "scale") { WearPanel { LevelScale(airQuality.level) } }
        item(key = "pollutants") {
            WearPanel(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                airQuality.readings().forEach { PollutantRow(it) }
                Text(
                    text = stringResource(DomainR.string.air_quality_guideline_note),
                    color = WearSkyColors.muted,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                )
            }
        }
    }
    if (content.chart != null && content.chart.values.size > 1) {
        item(key = "chart") { WearHourlyChart(content.chart) }
    }
    if (content.facts.isNotEmpty()) {
        item(key = "facts") {
            WearPanel(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                content.facts.forEach { (label, value) -> FactRow(label, value) }
            }
        }
    }
    if (content.days.size > 1) {
        item(key = "days") {
            WearPanel(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                content.days.forEachIndexed { index, (day, value) ->
                    FactRow(if (index == 0) stringResource(DomainR.string.today) else day.dateTime.getDayString(), value)
                }
            }
        }
    }
}

private fun TransformingLazyColumnScope.hourlyPage(hours: List<WeatherHour>) {
    item(key = "chart") {
        WearHourlyChart(
            WearChart(
                values = hours.map { it.temperature.toFloat() },
                times = hours.map { it.dateTime },
                color = WeatherYouExpressiveTokens.SolarAmber,
                format = { it.toDouble().temperatureString() },
            ),
        )
    }
    items(hours) { HourPanel(it) }
}

@Composable
private fun Title(section: WearDetailSection) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
    ) {
        Icon(section.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.height(2.dp))
        Text(
            text = stringResource(section.title),
            color = WearSkyColors.primary,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun Reading(content: WearDetailContent) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = content.value,
            color = WearSkyColors.primary,
            style = wearNumberStyle(if (content.value.length > 9) 20 else 32),
            textAlign = TextAlign.Center,
        )
        content.caption?.let {
            Spacer(Modifier.height(2.dp))
            Text(
                text = it,
                color = WearSkyColors.muted,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun FactRow(label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
    ) {
        Text(
            text = label,
            color = WearSkyColors.muted,
            fontSize = 12.sp,
            lineHeight = 14.sp,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Text(text = value, color = WearSkyColors.primary, style = wearNumberStyle(13), textAlign = TextAlign.End)
    }
}

@Composable
private fun HourPanel(hour: WeatherHour) {
    WearPanel {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {},
        ) {
            Text(
                text = hour.dateTime.formatShortWatchHour(LocalContext.current),
                color = WearSkyColors.muted,
                style = wearNumberStyle(12, FontWeight.Medium),
                modifier = Modifier.width(38.dp),
            )
            WeatherIcon(
                weatherCondition = hour.weatherCondition,
                isDaylight = hour.isDaylight,
                alwaysStatic = true,
                contentDescription = stringResource(hour.weatherCondition.getString(hour.isDaylight)),
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = hour.precipitationProbability.percentageString(),
                    color = WeatherYouExpressiveTokens.RainBlue,
                    style = wearNumberStyle(11, FontWeight.Medium),
                )
                Text(
                    text = hour.windSpeed.speedString(),
                    color = WearSkyColors.muted,
                    style = wearNumberStyle(11, FontWeight.Normal),
                )
            }
            Text(text = hour.temperature.temperatureString(), color = WearSkyColors.primary, style = wearNumberStyle(16))
        }
    }
}

@Composable
private fun DayPanel(day: WeatherDay, isToday: Boolean) {
    WearPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (isToday) stringResource(DomainR.string.today) else day.dateTime.getDayString(),
                    color = WearSkyColors.primary,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = stringResource(day.weatherCondition.getString(true)),
                    color = WearSkyColors.muted,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                )
            }
            WeatherIcon(day.weatherCondition, isDaylight = true, alwaysStatic = true, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(6.dp))
        HighLowTemperature(
            high = day.maxTemperature.temperatureString(),
            low = day.minTemperature.temperatureString(),
            color = WearSkyColors.primary,
            style = wearNumberStyle(14),
        )
        Spacer(Modifier.height(6.dp))
        FactRow(stringResource(DomainR.string.precipitation), day.precipitationProbability.percentageString())
        Spacer(Modifier.height(3.dp))
        FactRow(stringResource(DomainR.string.wind), maxOf(day.windSpeedMax, day.windSpeed).speedString())
    }
}

@Composable
private fun AlertPanel(alert: WeatherAlert) {
    val context = LocalContext.current
    WearPanel {
        Text(text = alert.description, color = WearSkyColors.primary, style = MaterialTheme.typography.titleSmall)
        (alert.eventEndTime ?: alert.expireTime)?.let { end ->
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(
                    DomainR.string.weather_alert_until,
                    "${end.getDayString()} ${end.getHourWithMinutesString(context)}",
                ),
                color = WearSkyColors.primary,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        listOf(alert.areaName.replace(Regex(",(?=\\S)"), ", "), alert.source).filter { it.isNotBlank() }.forEach {
            Spacer(Modifier.height(3.dp))
            Text(text = it, color = WearSkyColors.muted, fontSize = 11.sp, lineHeight = 14.sp)
        }
    }
}

@Composable
private fun LevelScale(level: AirQualityLevel) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(18.dp),
    ) {
        AirQualityLevel.entries.forEach { step ->
            Box(
                Modifier
                    .weight(if (step == level) 1.6f else 1f)
                    .height(if (step == level) 18.dp else 7.dp)
                    .clip(CircleShape)
                    .background(step.color.copy(alpha = if (step == level) 1f else 0.5f)),
            )
        }
    }
}

@Composable
private fun PollutantRow(reading: PollutantReading) {
    Column {
        FactRow(stringResource(reading.pollutant.title), reading.text)
        Spacer(Modifier.height(4.dp))
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(WearSkyColors.track),
            )
            Box(
                Modifier
                    .fillMaxWidth(reading.barFraction)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(reading.color),
            )
            Box(
                Modifier
                    .align(Alignment.Center)
                    .width(1.5.dp)
                    .fillMaxHeight()
                    .background(WearSkyColors.primary),
            )
        }
    }
}
