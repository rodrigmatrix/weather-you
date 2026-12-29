package com.rodrigmatrix.weatheryou.locationdetails.presentaion.details

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.WeatherYouCard
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.weatherTextColor
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.domain.R

@Composable
fun CloudCoverCard(
    cloudCover: Double,
    cloudCoverLow: Double,
    cloudCoverMid: Double,
    cloudCoverHigh: Double,
    modifier: Modifier = Modifier,
) {
    val hasAltitudeLayers = cloudCoverLow > 0.0 || cloudCoverMid > 0.0 || cloudCoverHigh > 0.0
    WeatherYouCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(
                            com.rodrigmatrix.weatheryou.weathericons.R.drawable.ic_weather_partly_cloudy
                        ),
                        contentDescription = stringResource(R.string.cloud_cover),
                        tint = WeatherYouTheme.colorScheme.weatherTextColor,
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.cloud_cover),
                        color = WeatherYouTheme.colorScheme.weatherTextColor,
                        style = WeatherYouTheme.typography.titleMedium,
                    )
                }
                Text(
                    text = cloudCover.percentageString(),
                    color = WeatherYouTheme.colorScheme.weatherTextColor,
                    style = WeatherYouTheme.typography.titleLarge,
                )
            }
            Spacer(Modifier.height(12.dp))
            if (hasAltitudeLayers) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CloudLayerRow(
                        label = stringResource(R.string.cloud_layer_high),
                        percentage = cloudCoverHigh,
                    )
                    CloudLayerRow(
                        label = stringResource(R.string.cloud_layer_mid),
                        percentage = cloudCoverMid,
                    )
                    CloudLayerRow(
                        label = stringResource(R.string.cloud_layer_low),
                        percentage = cloudCoverLow,
                    )
                }
            } else {
                val fraction = (cloudCover / 100.0).toFloat().coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.16f)),
                ) {
                    if (fraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.85f)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CloudLayerRow(
    label: String,
    percentage: Double,
) {
    val fraction = (percentage / 100.0).toFloat().coerceIn(0f, 1f)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            style = WeatherYouTheme.typography.labelMedium,
            color = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.8f),
            modifier = Modifier.width(40.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.16f)),
        ) {
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.85f)),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = percentage.percentageString(),
            style = WeatherYouTheme.typography.labelMedium,
            color = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.85f),
            modifier = Modifier.width(38.dp),
        )
    }
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CloudCoverCardPreview() {
    WeatherYouTheme {
        CloudCoverCard(
            cloudCover = 68.0,
            cloudCoverLow = 45.0,
            cloudCoverMid = 30.0,
            cloudCoverHigh = 80.0,
        )
    }
}
