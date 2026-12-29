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
import com.rodrigmatrix.weatheryou.components.details.extensions.visibilityConditionsStringRes
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.weatherTextColor
import com.rodrigmatrix.weatheryou.core.extensions.distanceString
import com.rodrigmatrix.weatheryou.core.extensions.getHourString
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.DistanceUnitPreference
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
import kotlin.math.roundToInt

@Composable
fun VisibilityContent(
    viewState: ConditionsViewState,
    weatherLocation: WeatherLocation,
    day: WeatherDay,
    onPopupStateChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var visibilityPopup: PopupValue? by remember { mutableStateOf(null) }
    val isToday = weatherLocation.days.indexOf(day) == 0
    val selectedHour = visibilityPopup?.let { day.hours.getOrNull(it.dataIndex) }
    val distanceUnit = WeatherYouAppState.appSettings.distanceUnitPreference

    Column(modifier = modifier) {
        if (visibilityPopup != null && selectedHour != null) {
            PopupVisibility(
                popup = visibilityPopup!!,
                hour = selectedHour,
            )
        } else {
            if (isToday) {
                VisibilityHeader(
                    visibilityText = weatherLocation.visibility.distanceString(distanceUnit),
                    subtitle = stringResource(weatherLocation.visibility.visibilityConditionsStringRes()),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            } else {
                val minVisibility = day.hours.minOfOrNull { it.visibility } ?: weatherLocation.visibility
                val maxVisibility = day.hours.maxOfOrNull { it.visibility } ?: weatherLocation.visibility
                val headerText = if (minVisibility.roundToInt() == maxVisibility.roundToInt()) {
                    maxVisibility.distanceString(distanceUnit)
                } else {
                    "${minVisibility.distanceValue(distanceUnit)} - ${maxVisibility.distanceString(distanceUnit)}"
                }
                VisibilityHeader(
                    visibilityText = headerText,
                    subtitle = stringResource(minVisibility.visibilityConditionsStringRes()),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        Spacer(Modifier.height(40.dp))
        CurrentDayGraphBox(
            weatherLocation = weatherLocation,
            day = day,
        ) {
            VisibilityChart(
                day = day,
                distanceUnit = distanceUnit,
                onPopupDisplay = {
                    visibilityPopup = it
                    onPopupStateChange(it != null)
                },
            )
        }

        Spacer(Modifier.height(20.dp))

        if (day.hours.isNotEmpty()) {
            val minVisibility = day.hours.minOf { it.visibility }
            val maxVisibility = day.hours.maxOf { it.visibility }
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
                    value = minVisibility.distanceString(distanceUnit),
                )
                ConditionStatItem(
                    label = stringResource(R.string.high),
                    value = maxVisibility.distanceString(distanceUnit),
                )
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun VisibilityChart(
    day: WeatherDay,
    distanceUnit: DistanceUnitPreference,
    onPopupDisplay: (PopupValue?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryColor = WeatherYouTheme.colorScheme.primary
    val secondaryColor = WeatherYouTheme.colorScheme.secondary
    val backgroundColor = WeatherYouTheme.colorScheme.background
    val values = remember(day) {
        day.hours.map { it.visibility }.ifEmpty { listOf(0.0) }
    }
    val maxVal = remember(values) {
        val peak = values.maxOrNull() ?: 10.0
        (peak * 1.2).coerceAtLeast(10.0)
    }

    LineChart(
        modifier = modifier
            .height(200.dp)
            .padding(horizontal = 22.dp),
        data = remember(day, primaryColor, secondaryColor) {
            listOf(
                Line(
                    label = "",
                    drawStyle = DrawStyle.Stroke(8.dp),
                    values = values,
                    color = Brush.horizontalGradient(
                        listOf(
                            secondaryColor,
                            primaryColor,
                        )
                    ),
                    colors = listOf(
                        primaryColor.copy(alpha = 0.4f),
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
                it.distanceValue(distanceUnit)
            }
        ),
        labelHelperProperties = LabelHelperProperties(enabled = false),
        minValue = 0.0,
        maxValue = maxVal,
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
private fun PopupVisibility(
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
                text = hour.visibility.distanceString(),
                style = WeatherYouTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = WeatherYouTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun VisibilityHeader(
    visibilityText: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = visibilityText,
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

private fun Double.distanceValue(preference: DistanceUnitPreference): String {
    return when (preference) {
        DistanceUnitPreference.KM -> this.roundToInt().toString()
        DistanceUnitPreference.MI -> (this * 0.621371).roundToInt().toString()
    }
}

@Preview
@Composable
fun VisibilityContentPreview() {
    WeatherYouTheme {
        VisibilityContent(
            viewState = ConditionsViewState(),
            weatherLocation = PreviewWeatherLocation,
            onPopupStateChange = { },
            day = PreviewWeatherLocation.days.first(),
        )
    }
}
