package com.rodrigmatrix.weatheryou.locationdetails.presentaion.details

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.WeatherYouCard
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.weatherTextColor
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.precipitationString
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType

@Composable
fun PrecipitationCard(
    precipitationAmount: Double,
    precipitationChance: Double,
    precipitationType: PrecipitationType,
    precipitationIntensity: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    WeatherYouCard(
        onClick = onClick,
        modifier = modifier,
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .height(200.dp)
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(
                            com.rodrigmatrix.weatheryou.weathericons.R.drawable.ic_weather_rainyday
                        ),
                        contentDescription = stringResource(R.string.precipitation),
                        tint = WeatherYouTheme.colorScheme.weatherTextColor,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.precipitation),
                        color = WeatherYouTheme.colorScheme.weatherTextColor,
                        style = WeatherYouTheme.typography.titleMedium,
                    )
                }
                Text(
                    text = precipitationAmount.precipitationString(precipitationType),
                    color = WeatherYouTheme.colorScheme.weatherTextColor,
                    style = WeatherYouTheme.typography.titleLarge,
                )
            }
            Column {
                if (precipitationIntensity > 0.0) {
                    Text(
                        text = stringResource(
                            R.string.precipitation_intensity_value,
                            precipitationIntensity,
                        ),
                        color = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.85f),
                        style = WeatherYouTheme.typography.bodyMedium,
                    )
                }
                Text(
                    text = stringResource(
                        R.string.precipitation_today_chance,
                        precipitationChance.percentageString(),
                    ),
                    color = WeatherYouTheme.colorScheme.weatherTextColor,
                    style = WeatherYouTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PrecipitationCardPreview() {
    WeatherYouTheme {
        PrecipitationCard(
            precipitationAmount = 12.4,
            precipitationChance = 65.0,
            precipitationType = PrecipitationType.Rain,
            precipitationIntensity = 2.3,
            onClick = {},
        )
    }
}
