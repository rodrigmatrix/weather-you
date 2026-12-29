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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.details.PressureGauge
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.weatherTextColor
import com.rodrigmatrix.weatheryou.core.extensions.getHourString
import com.rodrigmatrix.weatheryou.core.extensions.pressureString
import com.rodrigmatrix.weatheryou.core.extensions.pressureUnitString
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.PressureUnitPreference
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
fun PressureContent(
    viewState: ConditionsViewState,
    weatherLocation: WeatherLocation,
    day: WeatherDay,
    onPopupStateChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pressurePopup: PopupValue? by remember { mutableStateOf(null) }
    val isToday = weatherLocation.days.indexOf(day) == 0
    val selectedHour = pressurePopup?.let { day.hours.getOrNull(it.dataIndex) }

    Column(modifier = modifier) {
        if (pressurePopup != null && selectedHour != null) {
            PopupPressure(
                popup = pressurePopup!!,
                hour = selectedHour,
            )
        } else {
            if (isToday) {
                PressureHeader(
                    pressureText = weatherLocation.pressure.pressureString(),
                    unitText = weatherLocation.pressure.pressureUnitString(),
                    trend = weatherLocation.pressureTrend,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            } else {
                val minPressure = day.hours.minOfOrNull { it.pressure } ?: weatherLocation.pressure
                val maxPressure = day.hours.maxOfOrNull { it.pressure } ?: weatherLocation.pressure
                val headerText = if (minPressure.roundToInt() == maxPressure.roundToInt()) {
                    maxPressure.pressureString()
                } else {
                    "${minPressure.pressureString()} - ${maxPressure.pressureString()}"
                }
                PressureHeader(
                    pressureText = headerText,
                    unitText = maxPressure.pressureUnitString(),
                    trend = null,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        Spacer(Modifier.height(40.dp))
        CurrentDayGraphBox(
            weatherLocation = weatherLocation,
            day = day,
        ) {
            PressureChart(
                day = day,
                fallbackPressure = weatherLocation.pressure,
                onPopupDisplay = {
                    pressurePopup = it
                    onPopupStateChange(it != null)
                },
            )
        }

        Spacer(Modifier.height(20.dp))

        if (day.hours.isNotEmpty()) {
            val minPressure = day.hours.minOf { it.pressure }
            val maxPressure = day.hours.maxOf { it.pressure }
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
                    value = "${minPressure.pressureString()} ${minPressure.pressureUnitString()}",
                )
                ConditionStatItem(
                    label = stringResource(R.string.high),
                    value = "${maxPressure.pressureString()} ${maxPressure.pressureUnitString()}",
                )
            }
        }

        if (isToday) {
            Spacer(Modifier.height(24.dp))
            PressureGauge(
                pressure = weatherLocation.pressure,
                trend = weatherLocation.pressureTrend,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(180.dp),
            )
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun PressureChart(
    day: WeatherDay,
    fallbackPressure: Double,
    onPopupDisplay: (PopupValue?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryColor = WeatherYouTheme.colorScheme.primary
    val tertiaryColor = WeatherYouTheme.colorScheme.tertiary
    val backgroundColor = WeatherYouTheme.colorScheme.background
    val pressureUnit = WeatherYouAppState.appSettings.pressureUnitPreference
    val values = remember(day, fallbackPressure) {
        day.hours.map { it.pressure }.ifEmpty { listOf(fallbackPressure) }
    }
    val minVal = remember(values) { (values.minOrNull() ?: 1013.0) - 5.0 }
    val maxVal = remember(values) { (values.maxOrNull() ?: 1013.0) + 5.0 }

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
                            primaryColor,
                            tertiaryColor,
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
                it.formatPressure(pressureUnit)
            }
        ),
        labelHelperProperties = LabelHelperProperties(enabled = false),
        minValue = minVal,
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
private fun PopupPressure(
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
            PressureHeader(
                pressureText = hour.pressure.pressureString(),
                unitText = hour.pressure.pressureUnitString(),
                trend = hour.pressureTrend,
            )
        }
    }
}

@Composable
private fun PressureHeader(
    pressureText: String,
    unitText: String,
    trend: PressureTrend?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = pressureText,
                style = WeatherYouTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = WeatherYouTheme.colorScheme.onBackground,
            )
            if (trend != null) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    painter = painterResource(
                        when (trend) {
                            PressureTrend.Rising -> com.rodrigmatrix.weatheryou.components.R.drawable.ic_arrow_warmup
                            PressureTrend.Falling -> com.rodrigmatrix.weatheryou.components.R.drawable.ic_arrow_cooldown
                            PressureTrend.Steady -> com.rodrigmatrix.weatheryou.weathericons.R.drawable.ic_equal
                        }
                    ),
                    contentDescription = stringResource(R.string.pressure),
                    tint = WeatherYouTheme.colorScheme.onBackground,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Text(
            text = unitText,
            style = WeatherYouTheme.typography.bodyMedium,
            color = WeatherYouTheme.colorScheme.weatherTextColor,
        )
    }
}

private fun Double.formatPressure(preference: PressureUnitPreference): String {
    return when (preference) {
        PressureUnitPreference.MBAR -> "%,d".format(this.roundToInt())
        PressureUnitPreference.HPA -> "%,d".format(this.roundToInt())
        PressureUnitPreference.INHG -> "%.2f".format(this * 0.02953)
        PressureUnitPreference.MMHG -> "%.1f".format(this * 0.750062)
        PressureUnitPreference.KPA -> "%.2f".format(this * 0.1)
    }
}

@Preview
@Composable
fun PressureContentPreview() {
    WeatherYouTheme {
        PressureContent(
            viewState = ConditionsViewState(),
            weatherLocation = PreviewWeatherLocation,
            onPopupStateChange = { },
            day = PreviewWeatherLocation.days.first(),
        )
    }
}
