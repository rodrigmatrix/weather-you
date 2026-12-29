package com.rodrigmatrix.weatheryou.domain.model

data class DayPartForecast(
    val weatherCondition: WeatherCondition,
    val temperatureMax: Double,
    val temperatureMin: Double,
    val humidity: Double,
    val cloudCover: Double,
    val precipitationChance: Double,
    val precipitationAmount: Double,
    val windSpeed: Double,
    val windSpeedMax: Double,
    val windGustSpeedMax: Double,
)
