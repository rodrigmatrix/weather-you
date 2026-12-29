package com.rodrigmatrix.weatheryou.domain.model

enum class WeatherCard(
    val fullSpan: Boolean,
) {
    Hours(
        fullSpan = true,
    ),
    FutureDays(
        fullSpan = true,
    ),
    Wind(
        fullSpan = false,
    ),
    FeelsLike(
        fullSpan = false,
    ),
    Visibility(
        fullSpan = false,
    ),
    UvIndex(
        fullSpan = false,
    ),
    Pressure(
        fullSpan = false,
    ),
    Humidity(
        fullSpan = false,
    ),
    Precipitation(
        fullSpan = false,
    ),
    Moon(
        fullSpan = false,
    ),
    CloudCover(
        fullSpan = true,
    ),
    SunriseSunset(
        fullSpan = true,
    ),
}