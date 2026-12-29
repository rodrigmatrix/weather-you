package com.rodrigmatrix.weatheryou.wearos.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.components.temperature.HighLowTemperature
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.formatExpressiveLocationName
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.wearos.R
import com.rodrigmatrix.weatheryou.wearos.presentation.components.WeatherIcon

@Composable
fun CurrentConditions(
    weatherLocation: WeatherLocation,
    modifier: Modifier = Modifier,
) {
    val isSkyActive = WeatherYouAppState.appSettings.enableWeatherAnimations
    val primaryTextColor = if (isSkyActive) Color.White else MaterialTheme.colorScheme.onBackground
    val mutedTextColor = if (isSkyActive) {
        WeatherYouExpressiveTokens.SkyMutedText
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val cityName = remember(weatherLocation.name) {
        formatExpressiveLocationName(weatherLocation.name).first
    }
    val conditionText = stringResource(
        weatherLocation.currentCondition.getString(weatherLocation.isDaylight),
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
        ) {
            if (weatherLocation.isCurrentLocation) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = stringResource(DomainR.string.current_location),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(3.dp))
            }
            Text(
                text = cityName,
                style = MaterialTheme.typography.titleSmall,
                color = primaryTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(2.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = weatherLocation.currentWeather.temperatureString(),
                color = primaryTextColor,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp,
                    lineHeight = 50.sp,
                    letterSpacing = (-1.5).sp,
                    fontFeatureSettings = "tnum",
                ),
                maxLines = 1,
                softWrap = false,
            )
            Spacer(Modifier.width(6.dp))
            WeatherIcon(
                weatherCondition = weatherLocation.currentCondition,
                isDaylight = weatherLocation.isDaylight,
                contentDescription = conditionText,
                modifier = Modifier.size(42.dp),
            )
        }

        Text(
            text = conditionText,
            style = MaterialTheme.typography.labelMedium,
            color = primaryTextColor.copy(alpha = 0.94f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
        )

        Spacer(Modifier.height(3.dp))

        val detailStyle = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontFeatureSettings = "tnum",
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth(),
        ) {
            HighLowTemperature(
                high = weatherLocation.maxTemperature.temperatureString(),
                low = weatherLocation.lowestTemperature.temperatureString(),
                color = mutedTextColor,
                style = detailStyle,
                spacing = 8.dp,
            )
            Text(
                text = stringResource(R.string.watch_feels_short, weatherLocation.feelsLike.temperatureString()),
                color = mutedTextColor,
                style = detailStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}
