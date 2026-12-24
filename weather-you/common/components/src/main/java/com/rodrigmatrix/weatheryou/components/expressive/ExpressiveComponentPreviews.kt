package com.rodrigmatrix.weatheryou.components.expressive

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.preview.PreviewFutureDaysForecast
import com.rodrigmatrix.weatheryou.components.preview.PreviewHourlyForecast
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import org.joda.time.DateTime

@Preview(name = "Hero · Light", showBackground = true)
@Preview(name = "Hero · Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ExpressiveHeroPreview() {
    WeatherYouTheme(
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        Box(
            modifier = Modifier
                .background(WeatherYouTheme.colorScheme.background)
                .padding(16.dp),
        ) {
            ExpressiveHeroWeather(
                weatherLocation = PreviewWeatherLocation,
                alwaysStaticIcon = true,
            )
        }
    }
}

@Preview(name = "Hero · Live Sky", showBackground = true)
@Composable
private fun ExpressiveHeroSkyPreview() {
    WeatherYouTheme(
        themeMode = ThemeMode.Dark,
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(showWeatherAnimations = true, enableExpressiveUi = true),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2E659D), Color(0xFF3E7DB9), Color(0xFF66A0DB)),
                    ),
                )
                .padding(16.dp),
        ) {
            ExpressiveHeroWeather(
                weatherLocation = PreviewWeatherLocation,
                alwaysStaticIcon = true,
            )
        }
    }
}

@Preview(name = "Hourly & 10-Day · Sky", showBackground = true)
@Composable
private fun ExpressiveForecastStackPreview() {
    WeatherYouTheme(
        themeMode = ThemeMode.Dark,
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(showWeatherAnimations = true, enableExpressiveUi = true),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2E659D), Color(0xFF3E7DB9), Color(0xFF66A0DB)),
                    ),
                )
                .padding(16.dp),
        ) {
            ExpressiveHourlyForecastCard(
                hoursList = PreviewHourlyForecast,
                onDetailsClick = { },
                alwaysStaticIcons = true,
            )
            ExpressiveTenDayForecastCard(
                futureDaysList = PreviewFutureDaysForecast,
                minWeekTemperature = 14.0,
                maxWeekTemperature = 31.0,
                onDayClick = { },
                alwaysStaticIcons = true,
            )
        }
    }
}

@Preview(name = "Metric Instruments · Light", showBackground = true)
@Preview(name = "Metric Instruments · Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ExpressiveMetricInstrumentsPreview() {
    WeatherYouTheme(
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .background(WeatherYouTheme.colorScheme.background)
                .padding(16.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ExpressiveUvIndexCard(uvIndex = 6.0, onClick = { }, modifier = Modifier.weight(1f))
                ExpressiveWindCard(
                    windSpeed = 18.0,
                    windDirection = 135.0,
                    windGust = 26.0,
                    onClick = { },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ExpressiveSunriseSunsetCard(
                    sunrise = DateTime.now().withTime(5, 19, 0, 0),
                    sunset = DateTime.now().withTime(18, 52, 0, 0),
                    currentTime = DateTime.now().withTime(16, 10, 0, 0),
                    onClick = { },
                    modifier = Modifier.weight(1f),
                )
                ExpressiveHumidityCard(
                    humidity = 68.0,
                    dewPoint = 17.0,
                    onClick = { },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ExpressivePressureCard(
                    pressure = 1014.0,
                    trend = PressureTrend.Steady,
                    onClick = { },
                    modifier = Modifier.weight(1f),
                )
                ExpressiveVisibilityCard(
                    visibility = 10.0,
                    cloudCover = 42.0,
                    onClick = { },
                    modifier = Modifier.weight(1f),
                )
            }
            ExpressiveMoonCard(moonPhase = MoonPhase.WaxingGibbous)
        }
    }
}
