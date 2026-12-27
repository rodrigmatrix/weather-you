package com.rodrigmatrix.weatheryou.presentation.map

import androidx.compose.runtime.Composable
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation

/** Preview card shown on the details screen. Debug builds only while the map uses sample data. */
internal val weatherMapCard: (@Composable (WeatherLocation) -> Unit)? = { WeatherMapCard(it) }