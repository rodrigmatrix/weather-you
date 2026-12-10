package com.rodrigmatrix.weatheryou.wearos.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.rodrigmatrix.weatheryou.core.extensions.getDayString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.R as DomainStrings
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.wearos.presentation.components.WeatherIcon
import com.rodrigmatrix.weatheryou.wearos.theme.LowestTemperatureColor
import com.rodrigmatrix.weatheryou.wearos.theme.MaxTemperatureColor

@Composable
fun WearFutureDaysForecast(
    days: List<WeatherDay>,
    modifier: Modifier = Modifier,
) {
    if (days.isEmpty()) return

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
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
            text = stringResource(DomainStrings.string.daily_forecast),
            style = MaterialTheme.typography.caption1,
            color = MaterialTheme.colors.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        days.take(7).forEachIndexed { index, day ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (index == 0) {
                        stringResource(DomainStrings.string.today)
                    } else {
                        day.dateTime.getDayString()
                    },
                    style = MaterialTheme.typography.caption2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (day.precipitationProbability > 0.0) {
                    Text(
                        text = day.precipitationProbability.percentageString(),
                        style = MaterialTheme.typography.caption3,
                        color = MaterialTheme.colors.primary,
                    )
                    Spacer(Modifier.width(4.dp))
                }
                WeatherIcon(
                    weatherCondition = day.weatherCondition,
                    isDaylight = true,
                    alwaysStatic = true,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = day.minTemperature.temperatureString(),
                    style = MaterialTheme.typography.caption2,
                    color = LowestTemperatureColor,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = day.maxTemperature.temperatureString(),
                    style = MaterialTheme.typography.caption2,
                    color = MaxTemperatureColor,
                )
            }
        }
    }
}
