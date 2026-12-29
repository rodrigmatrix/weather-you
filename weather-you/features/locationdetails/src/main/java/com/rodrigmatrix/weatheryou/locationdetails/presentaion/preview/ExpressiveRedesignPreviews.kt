package com.rodrigmatrix.weatheryou.locationdetails.presentaion.preview

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.rodrigmatrix.weatheryou.components.preview.PreviewFutureDaysForecast
import com.rodrigmatrix.weatheryou.components.preview.PreviewHourlyForecast
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.ConditionType
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.ConditionsViewState
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.ExpressiveConditionsSheetContent
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.details.ExpressiveWeatherDetailsContent
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.details.WeatherDetailsViewState

private fun sampleDetailsState(): WeatherDetailsViewState = WeatherDetailsViewState(
    weatherLocation = PreviewWeatherLocation.copy(
        days = PreviewFutureDaysForecast,
        hours = PreviewHourlyForecast,
    ),
    todayWeatherHoursList = PreviewHourlyForecast,
    futureDaysList = PreviewFutureDaysForecast,
)

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Expressive Details · Phone Light", device = Devices.PIXEL_7, showSystemUi = true)
@Preview(
    name = "Expressive Details · Phone Dark",
    device = Devices.PIXEL_7,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showSystemUi = true,
)
@Composable
private fun ExpressiveDetailsPhonePreview() {
    WeatherYouTheme(
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(showWeatherAnimations = false, enableExpressiveUi = true),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WeatherYouTheme.colorScheme.background),
        ) {
            ExpressiveWeatherDetailsContent(
                viewState = sampleDetailsState(),
                isUpdating = false,
                onOpenConditionsClick = { _, _, _ -> },
                onWeatherCardListOrderChange = { },
                paddingValues = PaddingValues(),
                alwaysStaticIcons = true,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Expressive Details · Phone Live Sky", device = Devices.PIXEL_7, showSystemUi = true)
@Composable
private fun ExpressiveDetailsPhoneSkyPreview() {
    WeatherYouTheme(
        themeMode = ThemeMode.Dark,
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(showWeatherAnimations = true, enableExpressiveUi = true),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2E659D), Color(0xFF3E7DB9), Color(0xFF66A0DB)),
                    ),
                ),
        ) {
            ExpressiveWeatherDetailsContent(
                viewState = sampleDetailsState(),
                isUpdating = false,
                onOpenConditionsClick = { _, _, _ -> },
                onWeatherCardListOrderChange = { },
                paddingValues = PaddingValues(),
                alwaysStaticIcons = true,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Expressive Details · Tablet", device = Devices.TABLET, showSystemUi = true)
@Composable
private fun ExpressiveDetailsTabletPreview() {
    WeatherYouTheme(
        themeMode = ThemeMode.Dark,
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(showWeatherAnimations = true, enableExpressiveUi = true),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2E659D), Color(0xFF3E7DB9), Color(0xFF66A0DB)),
                    ),
                ),
        ) {
            ExpressiveWeatherDetailsContent(
                viewState = sampleDetailsState(),
                isUpdating = false,
                onOpenConditionsClick = { _, _, _ -> },
                onWeatherCardListOrderChange = { },
                paddingValues = PaddingValues(),
                alwaysStaticIcons = true,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Expressive Conditions Sheet · Fullscreen Blur", device = Devices.PIXEL_7, showSystemUi = true)
@Composable
private fun ExpressiveConditionsSheetPreview() {
    val location = PreviewWeatherLocation.copy(
        days = PreviewFutureDaysForecast,
        hours = PreviewHourlyForecast,
    )
    WeatherYouTheme(
        themeMode = ThemeMode.Dark,
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(showWeatherAnimations = true, enableExpressiveUi = true),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1A3A64), Color(0xFF234D80), Color(0xFF14243D)),
                    ),
                ),
        ) {
            ExpressiveConditionsSheetContent(
                viewState = ConditionsViewState(
                    weatherLocation = location,
                    day = PreviewFutureDaysForecast.first(),
                    type = ConditionType.Conditions,
                ),
                scrollState = rememberScrollState(),
                onClick = { },
                onTypeChange = { },
                onTemperatureTypeChange = { },
                onCloseClicked = { },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Expressive Moon Page · Fullscreen Blur", device = Devices.PIXEL_7, showSystemUi = true)
@Composable
private fun ExpressiveMoonFullscreenPreview() {
    val location = PreviewWeatherLocation.copy(
        days = PreviewFutureDaysForecast,
        hours = PreviewHourlyForecast,
    )
    WeatherYouTheme(
        themeMode = ThemeMode.Dark,
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(showWeatherAnimations = true, enableExpressiveUi = true),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF141C2E), Color(0xFF23324E), Color(0xFF101624)),
                    ),
                ),
        ) {
            ExpressiveConditionsSheetContent(
                viewState = ConditionsViewState(
                    weatherLocation = location,
                    day = PreviewFutureDaysForecast.first(),
                    type = ConditionType.Moon,
                ),
                scrollState = rememberScrollState(),
                onClick = { },
                onTypeChange = { },
                onTemperatureTypeChange = { },
                onCloseClicked = { },
            )
        }
    }
}
