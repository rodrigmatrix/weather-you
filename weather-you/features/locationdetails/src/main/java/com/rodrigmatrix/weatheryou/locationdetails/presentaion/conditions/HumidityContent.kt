package com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.weatherTextColor
import com.rodrigmatrix.weatheryou.core.extensions.getHourString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import ir.ehsannarmani.compose_charts.LineChart
import ir.ehsannarmani.compose_charts.PopupValue
import ir.ehsannarmani.compose_charts.models.AnimationMode
import ir.ehsannarmani.compose_charts.models.DrawStyle
import ir.ehsannarmani.compose_charts.models.GridProperties
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.models.Line
import ir.ehsannarmani.compose_charts.models.PopupProperties
import ir.ehsannarmani.compose_charts.models.StrokeStyle

@Composable
fun HumidityContent(
    viewState: ConditionsViewState,
    weatherLocation: WeatherLocation,
    day: WeatherDay,
    onPopupStateChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var humidityPopup: PopupValue? by remember { mutableStateOf(null) }
    val isToday = weatherLocation.days.indexOf(day) == 0
    val selectedHour = humidityPopup?.let { day.hours.getOrNull(it.dataIndex) }

    Column(modifier = modifier) {
        if (humidityPopup != null && selectedHour != null) {
            PopupHumidity(
                popup = humidityPopup!!,
                hour = selectedHour,
            )
        } else {
            if (isToday) {
                HumidityHeader(
                    humidityText = weatherLocation.humidity.percentageString(),
                    subtitle = stringResource(
                        R.string.the_dew_point_is_x,
                        weatherLocation.dewPoint.temperatureString(),
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            } else {
                val minHumidity = day.hours.minOfOrNull { it.humidity } ?: day.humidity
                val maxHumidity = day.hours.maxOfOrNull { it.humidity } ?: day.humidity
                HumidityHeader(
                    humidityText = "${minHumidity.percentageString()} - ${maxHumidity.percentageString()}",
                    subtitle = stringResource(R.string.humidity),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        Spacer(Modifier.height(40.dp))
        CurrentDayGraphBox(
            weatherLocation = weatherLocation,
            day = day,
        ) {
            HumidityChart(
                day = day,
                onPopupDisplay = {
                    humidityPopup = it
                    onPopupStateChange(it != null)
                },
            )
        }

        Spacer(Modifier.height(20.dp))

        if (day.hours.isNotEmpty()) {
            val minHumidity = day.hours.minOf { it.humidity }
            val maxHumidity = day.hours.maxOf { it.humidity }
            val avgHumidity = day.hours.map { it.humidity }.average()
            HorizontalDivider(
                color = WeatherYouTheme.colorScheme.onBackground.copy(alpha = 0.12f),
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ConditionStatItem(
                    label = stringResource(R.string.low),
                    value = minHumidity.percentageString(),
                )
                ConditionStatItem(
                    label = stringResource(R.string.high),
                    value = maxHumidity.percentageString(),
                )
                ConditionStatItem(
                    label = stringResource(R.string.humidity),
                    value = avgHumidity.percentageString(),
                )
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun HumidityChart(
    day: WeatherDay,
    onPopupDisplay: (PopupValue?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryColor = WeatherYouTheme.colorScheme.primary
    val tertiaryColor = WeatherYouTheme.colorScheme.tertiary
    val backgroundColor = WeatherYouTheme.colorScheme.background
    val values = remember(day) {
        day.hours.map { it.humidity }.ifEmpty { listOf(day.humidity) }
    }
    LineChart(
        modifier = modifier
            .height(200.dp)
            .padding(horizontal = 22.dp),
        data = remember(day, primaryColor, tertiaryColor) {
            listOf(
                Line(
                    label = "",
                    drawStyle = DrawStyle.Stroke(8.dp),
                    values = values,
                    color = Brush.horizontalGradient(
                        listOf(
                            primaryColor.copy(alpha = 0.8f),
                            tertiaryColor,
                        )
                    ),
                    colors = listOf(
                        primaryColor.copy(alpha = 0.45f),
                        Color.Transparent,
                    ),
                    curvedEdges = true,
                    strokeAnimationSpec = tween(300, easing = EaseInOutCubic),
                    gradientAnimationDelay = 0,
                )
            )
        },
        indicatorProperties = HorizontalIndicatorProperties(
            enabled = true,
            textStyle = WeatherYouTheme.typography.bodyMedium.copy(
                color = WeatherYouTheme.colorScheme.onBackground
            ),
            contentBuilder = {
                it.percentageString()
            }
        ),
        labelHelperProperties = LabelHelperProperties(enabled = false),
        minValue = 0.0,
        maxValue = 100.0,
        popupProperties = PopupProperties(
            containerColor = backgroundColor,
            circleColor = Color.White,
            showCircle = true,
        ),
        gridProperties = GridProperties(
            enabled = true,
            yAxisProperties = GridProperties.AxisProperties(
                style = StrokeStyle.Dashed(),
            ),
        ),
        animationMode = AnimationMode.Together(delayBuilder = {
            it * 500L
        }),
        onPopupDisplay = onPopupDisplay,
    )
}

@Composable
private fun PopupHumidity(
    popup: PopupValue,
    hour: WeatherHour,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    ChartPopupHeader(
        popupValue = popup,
        modifier = modifier,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = hour.dateTime.getHourString(context),
                style = WeatherYouTheme.typography.bodySmall,
                color = WeatherYouTheme.colorScheme.onBackground.copy(alpha = 0.8f),
            )
            Text(
                text = hour.humidity.percentageString(),
                style = WeatherYouTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = WeatherYouTheme.colorScheme.onBackground,
            )
            Text(
                text = "${stringResource(R.string.dew_point)}: ${hour.dewPoint.temperatureString()}",
                style = WeatherYouTheme.typography.bodySmall,
                color = WeatherYouTheme.colorScheme.onBackground.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun HumidityHeader(
    humidityText: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = humidityText,
            style = WeatherYouTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = WeatherYouTheme.colorScheme.onBackground,
        )
        Text(
            text = subtitle,
            style = WeatherYouTheme.typography.bodyMedium,
            color = WeatherYouTheme.colorScheme.weatherTextColor,
        )
    }
}

@Composable
internal fun ConditionStatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = WeatherYouTheme.typography.bodySmall,
            color = WeatherYouTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        )
        Text(
            text = value,
            style = WeatherYouTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = WeatherYouTheme.colorScheme.onBackground,
        )
    }
}

@Preview
@Composable
fun HumidityContentPreview() {
    WeatherYouTheme {
        HumidityContent(
            viewState = ConditionsViewState(),
            weatherLocation = PreviewWeatherLocation,
            onPopupStateChange = { },
            day = PreviewWeatherLocation.days.first(),
        )
    }
}
