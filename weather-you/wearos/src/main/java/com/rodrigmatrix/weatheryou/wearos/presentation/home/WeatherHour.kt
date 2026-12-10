package com.rodrigmatrix.weatheryou.wearos.presentation.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.rodrigmatrix.weatheryou.core.extensions.getHourString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.wearos.presentation.components.WeatherIcon

@Composable
fun WeatherHour(
    weatherHour: WeatherHour,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(horizontal = 6.dp),
    ) {
        Text(
            text = weatherHour.dateTime.getHourString(context),
            style = MaterialTheme.typography.caption2,
        )
        Spacer(Modifier.height(2.dp))
        WeatherIcon(
            weatherCondition = weatherHour.weatherCondition,
            isDaylight = weatherHour.isDaylight,
            alwaysStatic = true,
            modifier = Modifier.size(20.dp),
        )
        if (weatherHour.precipitationProbability > 0.0) {
            Text(
                text = weatherHour.precipitationProbability.percentageString(),
                style = MaterialTheme.typography.caption3,
                color = MaterialTheme.colors.primary,
            )
        } else {
            Spacer(Modifier.height(2.dp))
        }
        Text(
            text = weatherHour.temperature.temperatureString(),
            style = MaterialTheme.typography.caption1,
        )
    }
}
