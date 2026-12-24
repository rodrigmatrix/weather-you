package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.WeatherIcon
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.core.extensions.getHourString
import com.rodrigmatrix.weatheryou.core.extensions.getTimeZoneHourAndMinutes
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import kotlin.math.roundToInt

/**
 * Unboxed Material 3 Expressive Hero Weather Stage.
 * Features a real rolling temperature counter, spring-popping Lottie [WeatherIcon],
 * live hourly preview override when an hourly slot is tapped, and Google Material Rounded icons.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveHeroWeather(
    weatherLocation: WeatherLocation,
    modifier: Modifier = Modifier,
    selectedHour: WeatherHour? = null,
    onRefreshClick: (() -> Unit)? = null,
    compact: Boolean = false,
    iconSize: Dp = if (compact) 84.dp else 118.dp,
    alwaysStaticIcon: Boolean = false,
) {
    val context = LocalContext.current
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val tempPref = WeatherYouAppState.appSettings.temperaturePreference

    val activeCondition = selectedHour?.weatherCondition ?: weatherLocation.currentCondition
    val activeDaylight = selectedHour?.isDaylight ?: weatherLocation.isDaylight
    val activeTempC = selectedHour?.temperature ?: weatherLocation.currentWeather
    val activeFeelsC = selectedHour?.feelsLike ?: weatherLocation.feelsLike
    val conditionText = stringResource(activeCondition.getString(activeDaylight))
    val timeSubtitle = if (selectedHour != null) {
        "Previewing ${selectedHour.dateTime.getHourString(context)}"
    } else {
        weatherLocation.timeZone.getTimeZoneHourAndMinutes(context)
    }

    val targetDisplayTemp = remember(activeTempC, tempPref) {
        when (tempPref) {
            TemperaturePreference.METRIC -> activeTempC.roundToInt().toFloat()
            TemperaturePreference.IMPERIAL -> ((activeTempC * 1.8) + 32.0).roundToInt().toFloat()
            TemperaturePreference.KELVIN -> (activeTempC + 273.15).roundToInt().toFloat()
        }
    }

    // Rolling temperature counter + M3E spring scale pop
    val rollingTemp = remember { Animatable(targetDisplayTemp - 5f) }
    val tempScale = remember { Animatable(1f) }
    val fastSpatial = WeatherYouExpressiveTokens.fastSpatialSpec<Float>()

    LaunchedEffect(targetDisplayTemp, weatherLocation.id) {
        tempScale.snapTo(0.90f)
        tempScale.animateTo(1.06f, animationSpec = fastSpatial)
        tempScale.animateTo(1f, animationSpec = fastSpatial)
    }
    LaunchedEffect(targetDisplayTemp, weatherLocation.id) {
        rollingTemp.animateTo(
            targetValue = targetDisplayTemp,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = if (compact) 6.dp else 10.dp),
    ) {
        // City + Local time header + M3E Refresh button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (weatherLocation.isCurrentLocation) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = stringResource(DomainR.string.current_location),
                            tint = primaryColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        text = weatherLocation.name,
                        color = primaryColor,
                        fontSize = if (compact) 20.sp else 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (timeSubtitle.isNotEmpty()) {
                    Text(
                        text = timeSubtitle,
                        color = if (selectedHour != null) WeatherYouExpressiveTokens.accentColor() else mutedColor,
                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }

            if (onRefreshClick != null && !compact) {
                Surface(
                    onClick = onRefreshClick,
                    shape = CircleShape,
                    color = WeatherYouExpressiveTokens.cardContainerColor(),
                    border = BorderStroke(1.dp, WeatherYouExpressiveTokens.cardBorderColor()),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh",
                        tint = primaryColor,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(18.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(if (compact) 8.dp else 14.dp))

        // Asymmetric Hero Stage: Rolling Emphasized Temp + Spring-Popping Live Lottie Icon
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${rollingTemp.value.roundToInt()}°",
                    color = primaryColor,
                    style = if (compact) {
                        WeatherYouExpressiveTokens.CompactHeroTemperatureStyle
                    } else {
                        WeatherYouExpressiveTokens.HeroTemperatureStyle
                    },
                    maxLines = 1,
                    modifier = Modifier.graphicsLayer {
                        val s = tempScale.value
                        scaleX = s
                        scaleY = s
                    },
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = conditionText,
                    color = primaryColor,
                    fontSize = if (compact) 15.sp else 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "${stringResource(DomainR.string.feels_like_x, activeFeelsC.temperatureString())}  ·  " +
                        "H ${weatherLocation.maxTemperature.temperatureString()}  " +
                        "L ${weatherLocation.lowestTemperature.temperatureString()}",
                    color = mutedColor,
                    style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 14.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            val iconScale = remember(weatherLocation.id, activeCondition, activeDaylight) {
                Animatable(0.74f)
            }
            val iconSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Float>()
            LaunchedEffect(weatherLocation.id, activeCondition, activeDaylight) {
                iconScale.animateTo(1f, animationSpec = iconSpec)
            }

            WeatherIcon(
                weatherCondition = activeCondition,
                isDaylight = activeDaylight,
                alwaysStatic = alwaysStaticIcon,
                contentDescription = conditionText,
                modifier = Modifier
                    .size(iconSize)
                    .graphicsLayer {
                        val s = iconScale.value
                        scaleX = s
                        scaleY = s
                        rotationZ = (1f - s) * -28f
                    },
            )
        }
    }
}
