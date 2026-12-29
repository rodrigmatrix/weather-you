package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation

/** Weather map preview for the details screen, or null when the app has no map to offer. */
val LocalWeatherMapCard = staticCompositionLocalOf<(@Composable (WeatherLocation) -> Unit)?> { null }