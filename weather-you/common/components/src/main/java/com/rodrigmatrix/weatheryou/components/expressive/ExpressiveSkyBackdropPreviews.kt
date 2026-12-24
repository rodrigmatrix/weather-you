package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition

@Composable
private fun SkyConditionPreviewCard(
    label: String,
    condition: WeatherCondition,
    isDaylight: Boolean,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        ExpressiveWeatherSkyBackdrop(
            condition = condition,
            isDaylight = isDaylight,
            animate = true,
        )
        Text(
            text = label,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp),
        )
    }
}

@Preview(name = "Sky · Clear Day", widthDp = 360, heightDp = 640)
@Composable
private fun SkyClearDayPreview() = SkyConditionPreviewCard("Clear Day", WeatherCondition.Clear, true)

@Preview(name = "Sky · Clear Night", widthDp = 360, heightDp = 640)
@Composable
private fun SkyClearNightPreview() = SkyConditionPreviewCard("Clear Night", WeatherCondition.Clear, false)

@Preview(name = "Sky · Partly Cloudy", widthDp = 360, heightDp = 640)
@Composable
private fun SkyPartlyCloudyPreview() = SkyConditionPreviewCard("Partly Cloudy", WeatherCondition.PartlyCloudy, true)

@Preview(name = "Sky · Rain Showers", widthDp = 360, heightDp = 640)
@Composable
private fun SkyRainPreview() = SkyConditionPreviewCard("Rain Showers", WeatherCondition.Rain, true)

@Preview(name = "Sky · Thunderstorm", widthDp = 360, heightDp = 640)
@Composable
private fun SkyThunderstormPreview() = SkyConditionPreviewCard("Thunderstorm", WeatherCondition.Thunderstorm, false)

@Preview(name = "Sky · Snowfall", widthDp = 360, heightDp = 640)
@Composable
private fun SkySnowPreview() = SkyConditionPreviewCard("Snowfall", WeatherCondition.Snow, true)

@Preview(name = "Sky · Windy", widthDp = 360, heightDp = 640)
@Composable
private fun SkyWindyPreview() = SkyConditionPreviewCard("Windy", WeatherCondition.Windy, true)
