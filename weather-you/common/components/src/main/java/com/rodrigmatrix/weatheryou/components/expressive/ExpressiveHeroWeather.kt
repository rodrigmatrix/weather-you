package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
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
import com.rodrigmatrix.weatheryou.components.temperature.HighLowTemperature
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.formatExpressiveLocationName
import com.rodrigmatrix.weatheryou.core.extensions.getHourString
import com.rodrigmatrix.weatheryou.core.extensions.getTimeZoneHourAndMinutes
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Unboxed Material 3 Expressive Hero Weather Stage.
 * Features a real rolling temperature counter, spring-popping Lottie [WeatherIcon],
 * live hourly preview override when an hourly slot is tapped, inline refresh rotation,
 * pill-dot pager indicator, and Google Material Rounded icons.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveHeroWeather(
    weatherLocation: WeatherLocation,
    modifier: Modifier = Modifier,
    selectedHour: WeatherHour? = null,
    onRefreshClick: (() -> Unit)? = null,
    compact: Boolean = false,
    iconSize: Dp = if (compact) 84.dp else 114.dp,
    alwaysStaticIcon: Boolean = false,
    isUpdating: Boolean = false,
    showHeader: Boolean = true,
) {
    val context = LocalContext.current
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val tempPref = WeatherYouAppState.appSettings.temperaturePreference

    val (cityName, regionName) = remember(weatherLocation.name) {
        formatExpressiveLocationName(weatherLocation.name)
    }
    val activeCondition = selectedHour?.weatherCondition ?: weatherLocation.currentCondition
    val activeDaylight = selectedHour?.isDaylight ?: weatherLocation.isDaylight
    val activeTempC = selectedHour?.temperature ?: weatherLocation.currentWeather
    val activeFeelsC = selectedHour?.feelsLike ?: weatherLocation.feelsLike
    val conditionText = stringResource(activeCondition.getString(activeDaylight))
    val localTime = weatherLocation.timeZone.getTimeZoneHourAndMinutes(context)
    val timeSubtitle = when {
        selectedHour != null -> stringResource(DomainR.string.previewing_hour, selectedHour.dateTime.getHourString(context))
        !regionName.isNullOrBlank() && localTime.isNotEmpty() -> "$regionName\u2003$localTime"
        !regionName.isNullOrBlank() -> regionName
        else -> localTime
    }

    val targetDisplayTemp = remember(activeTempC, tempPref) {
        when (tempPref) {
            TemperaturePreference.METRIC -> activeTempC.roundToInt().toFloat()
            TemperaturePreference.IMPERIAL -> ((activeTempC * 1.8) + 32.0).roundToInt().toFloat()
            TemperaturePreference.KELVIN -> (activeTempC + 273.15).roundToInt().toFloat()
        }
    }

    // M3E spring pop that accompanies the rolling digits
    val tempScale = remember { Animatable(1f) }
    LaunchedEffect(targetDisplayTemp, weatherLocation.id) {
        tempScale.snapTo(0.92f)
        tempScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.42f, stiffness = 380f))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = if (compact) 6.dp else 10.dp),
    ) {
        if (showHeader) {
            // City + Region/Local time header + Refresh button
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
                            text = cityName,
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
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }

                if (!compact && onRefreshClick != null) {
                    Spacer(Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (onRefreshClick != null) {
                            // Spins while updating, then coasts to the next full turn instead of snapping back
                            val refreshRotation = remember { Animatable(0f) }
                            LaunchedEffect(isUpdating) {
                                if (isUpdating) {
                                    while (isExpressiveMotionEnabled()) {
                                        refreshRotation.animateTo(
                                            targetValue = refreshRotation.value + 360f,
                                            animationSpec = tween(durationMillis = 900, easing = LinearEasing),
                                        )
                                    }
                                } else if (refreshRotation.value != 0f) {
                                    refreshRotation.animateTo(
                                        targetValue = ceil(refreshRotation.value / 360f) * 360f,
                                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 140f),
                                    )
                                    refreshRotation.snapTo(0f)
                                }
                            }
                            val refreshInteractionSource = remember { MutableInteractionSource() }
                            val isRefreshFocused by refreshInteractionSource.collectIsFocusedAsState()
                            val refreshScale by animateFloatAsState(
                                targetValue = if (isRefreshFocused) 1.08f else 1f,
                                animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
                                label = "heroRefreshFocusScale",
                            )
                            val refreshBorder = if (isRefreshFocused) {
                                BorderStroke(2.dp, WeatherYouExpressiveTokens.accentColor().copy(alpha = 0.92f))
                            } else {
                                BorderStroke(1.dp, WeatherYouExpressiveTokens.cardBorderColor())
                            }

                            Surface(
                                onClick = onRefreshClick,
                                interactionSource = refreshInteractionSource,
                                shape = CircleShape,
                                color = WeatherYouExpressiveTokens.cardContainerColor(),
                                border = refreshBorder,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = refreshScale
                                    scaleY = refreshScale
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(DomainR.string.refresh),
                                    tint = primaryColor,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(18.dp)
                                        .graphicsLayer { rotationZ = refreshRotation.value },
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(if (compact) 8.dp else 14.dp))
        }

        // Focal Hero Stage: Rolling Emphasized Temp + Spring-Popping Live Lottie Icon
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            ExpressiveRollingNumber(
                value = targetDisplayTemp.roundToInt(),
                color = primaryColor,
                style = if (compact) {
                    WeatherYouExpressiveTokens.CompactHeroTemperatureStyle
                } else {
                    WeatherYouExpressiveTokens.HeroTemperatureStyle
                },
                modifier = Modifier.graphicsLayer {
                    val s = tempScale.value
                    transformOrigin = TransformOrigin(0f, 0.6f)
                    scaleX = s
                    scaleY = s
                },
            )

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

        Spacer(Modifier.height(6.dp))

        AnimatedContent(
            targetState = conditionText,
            transitionSpec = {
                (slideInVertically { it / 2 } + fadeIn()) togetherWith
                    (slideOutVertically { -it / 2 } + fadeOut())
            },
            label = "heroCondition",
            modifier = Modifier.fillMaxWidth(),
        ) { condition ->
            Text(
                text = condition,
                color = primaryColor,
                fontSize = if (compact) 15.sp else 18.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(4.dp))

        val detailStyle = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 14.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(DomainR.string.feels_like_x, activeFeelsC.temperatureString()),
                color = mutedColor,
                style = detailStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            HighLowTemperature(
                high = weatherLocation.maxTemperature.temperatureString(),
                low = weatherLocation.lowestTemperature.temperatureString(),
                color = mutedColor,
                style = detailStyle,
            )
        }
    }
}
