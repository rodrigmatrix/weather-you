package com.rodrigmatrix.weatheryou.wearos.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.rodrigmatrix.weatheryou.components.R as ComponentsDrawables
import com.rodrigmatrix.weatheryou.core.extensions.distanceString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.pressureString
import com.rodrigmatrix.weatheryou.core.extensions.pressureUnitString
import com.rodrigmatrix.weatheryou.core.extensions.speedString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.core.extensions.windDirectionIndicator
import com.rodrigmatrix.weatheryou.domain.R as DomainStrings
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.weathericons.R as WeatherIcons

@Composable
fun WearWindCard(
    weatherLocation: WeatherLocation,
    modifier: Modifier = Modifier,
) {
    MetricCardContainer(
        title = stringResource(DomainStrings.string.wind),
        value = weatherLocation.windSpeed.speedString(),
        subtitle = buildString {
            append(weatherLocation.windDirection.windDirectionIndicator())
            if (weatherLocation.windGust > 0.0) {
                append(" · ")
                append(stringResource(DomainStrings.string.gusts))
                append(": ")
                append(weatherLocation.windGust.speedString())
            }
        },
        modifier = modifier,
    )
}

@Composable
fun WearHumidityCard(
    weatherLocation: WeatherLocation,
    modifier: Modifier = Modifier,
) {
    MetricCardContainer(
        title = stringResource(DomainStrings.string.humidity),
        value = weatherLocation.humidity.percentageString(),
        subtitle = stringResource(
            DomainStrings.string.the_dew_point_is_x,
            weatherLocation.dewPoint.temperatureString(),
        ),
        modifier = modifier,
    )
}

@Composable
fun WearPressureAndVisibilityRow(
    weatherLocation: WeatherLocation,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .background(
                    color = Color.Black.copy(alpha = 0.28f),
                    shape = RoundedCornerShape(16.dp),
                )
                .padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(DomainStrings.string.pressure),
                    style = MaterialTheme.typography.caption2,
                    color = MaterialTheme.colors.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    painter = painterResource(
                        when (weatherLocation.pressureTrend) {
                            PressureTrend.Rising -> ComponentsDrawables.drawable.ic_arrow_warmup
                            PressureTrend.Falling -> ComponentsDrawables.drawable.ic_arrow_cooldown
                            PressureTrend.Steady -> WeatherIcons.drawable.ic_equal
                        }
                    ),
                    contentDescription = null,
                    tint = MaterialTheme.colors.primary,
                    modifier = Modifier.size(12.dp),
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${weatherLocation.pressure.pressureString()} ${weatherLocation.pressure.pressureUnitString()}",
                style = MaterialTheme.typography.caption1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .background(
                    color = Color.Black.copy(alpha = 0.28f),
                    shape = RoundedCornerShape(16.dp),
                )
                .padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Text(
                text = stringResource(DomainStrings.string.visibility),
                style = MaterialTheme.typography.caption2,
                color = MaterialTheme.colors.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = weatherLocation.visibility.distanceString(),
                style = MaterialTheme.typography.caption1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MetricCardContainer(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .background(
                color = Color.Black.copy(alpha = 0.28f),
                shape = RoundedCornerShape(16.dp),
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.caption2,
            color = MaterialTheme.colors.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.title3,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.caption2,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
