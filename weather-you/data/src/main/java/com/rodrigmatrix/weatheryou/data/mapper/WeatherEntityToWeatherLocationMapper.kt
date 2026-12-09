package com.rodrigmatrix.weatheryou.data.mapper

import com.rodrigmatrix.weatheryou.data.local.model.WeatherDayEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherHourEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherLocationEntity
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation

fun WeatherEntity.toWeatherLocation(
    id: Int,
    widgetId: String = "",
    orderIndex: Int,
) = WeatherLocation(
    id = id,
    widgetId = widgetId,
    orderIndex = orderIndex,
    name = name,
    latitude = latitude,
    longitude = longitude,
    currentWeather = currentWeather,
    currentCondition = currentCondition.toSafeWeatherCondition(),
    maxTemperature = maxTemperature,
    lowestTemperature = lowestTemperature,
    feelsLike = feelsLike,
    currentTime = currentTime.toDateTime(),
    isCurrentLocation = isCurrentLocation,
    isDaylight = isDaylight,
    expirationDate = expirationDate.toDateTime(),
    timeZone = timeZone,
    precipitationProbability = precipitationProbability,
    precipitationType = precipitationType.toPrecipitationType(),
    humidity = humidity,
    dewPoint = dewPoint,
    windSpeed = windSpeed,
    windDirection = windDirection,
    uvIndex = uvIndex,
    sunrise = sunrise.toDateTime(),
    sunset = sunset.toDateTime(),
    visibility = visibility,
    pressure = pressure,
    days = days.map { it.toWeatherDay(timeZone) },
    hours = hours.map { it.toWeatherHour(timeZone) },
    countryCode = countryCode,
    minWeekTemperature = minWeekTemperature,
    maxWeekTemperature = maxWeekTemperature,
    cloudCover = cloudCover,
    pressureTrend = pressureTrend.toSafePressureTrend(),
    windGust = windGust,
)

fun WeatherDayEntity.toWeatherDay(timeZone: String) = WeatherDay(
    dateTime = dateTime.toDateTime(timeZone),
    maxTemperature = maxTemperature,
    minTemperature = minTemperature,
    weatherCondition = weatherCondition.toSafeWeatherCondition(),
    hours = hours.map { it.toWeatherHour(timeZone) },
    precipitationProbability = precipitationProbability,
    precipitationType = precipitationType.toPrecipitationType(),
    windSpeed = windSpeed,
    humidity = humidity,
    sunrise = sunrise.toDateTime(),
    sunset = sunset.toDateTime(),
    temperature = temperature,
    precipitationAmount = precipitationAmount,
    snowfallAmount = snowfallAmount,
    solarNoon = solarNoon.toDateTime(timeZone),
    solarMidnight = solarMidnight.toDateTime(timeZone),
    moonPhase = moonPhase.toMoonPhase(),
    sunriseAstronomical = sunriseAstronomical.toDateTime(timeZone),
    sunsetAstronomical = sunsetAstronomical.toDateTime(timeZone),
    sunriseNautical = sunriseNautical.toDateTime(timeZone),
    sunsetNautical = sunsetNautical.toDateTime(timeZone),
    sunriseCivil = sunriseCivil.toDateTime(timeZone),
    sunsetCivil = sunsetCivil.toDateTime(timeZone),
)

fun WeatherHourEntity.toWeatherHour(timeZone: String) = WeatherHour(
    temperature = temperature,
    weatherCondition = weatherCondition.toSafeWeatherCondition(),
    isDaylight = isDaylight,
    dateTime = dateTime.toDateTime(),
    precipitationProbability = precipitationProbability,
    precipitationType = precipitationType.toPrecipitationType(),
    feelsLike = feelsLike,
    cloudCover = cloudCover,
    humidity = humidity,
    visibility = visibility,
    precipitationAmount = precipitationAmount,
    windSpeed = windSpeed,
    windDirection = windDirection,
    uvIndex = uvIndex,
    snowfallIntensity = snowfallIntensity,
    pressureTrend = pressureTrend.toSafePressureTrend(),
    pressure = pressure,
    windGust = windGust,
)

fun WeatherLocation.toWeatherEntity() = WeatherEntity(
    name = name,
    latitude = latitude,
    longitude = longitude,
    currentWeather = currentWeather,
    currentCondition = currentCondition.name,
    maxTemperature = maxTemperature,
    lowestTemperature = lowestTemperature,
    feelsLike = feelsLike,
    currentTime = currentTime.toEntityString(),
    isCurrentLocation = isCurrentLocation,
    isDaylight = isDaylight,
    expirationDate = expirationDate.toEntityString(),
    timeZone = timeZone,
    precipitationProbability = precipitationProbability,
    precipitationType = precipitationType.name,
    humidity = humidity,
    dewPoint = dewPoint,
    windSpeed = windSpeed,
    windDirection = windDirection,
    uvIndex = uvIndex,
    sunrise = sunrise.toEntityString(),
    sunset = sunset.toEntityString(),
    visibility = visibility,
    pressure = pressure,
    days = days.map { it.toWeatherDay() },
    hours = hours.map { it.toWeatherHour() },
    countryCode = countryCode,
    minWeekTemperature = minWeekTemperature,
    maxWeekTemperature = maxWeekTemperature,
    cloudCover = cloudCover,
    pressureTrend = pressureTrend.name,
    windGust = windGust,
)

fun WeatherLocation.toWeatherLocationEntity() = WeatherLocationEntity(
    id = id,
    name = name,
    latitude = latitude,
    longitude = longitude,
    timeZone = timeZone,
    orderIndex = orderIndex,
    countryCode = countryCode,
)

fun WeatherDay.toWeatherDay() = WeatherDayEntity(
    dateTime = dateTime.toEntityString(),
    maxTemperature = maxTemperature,
    minTemperature = minTemperature,
    weatherCondition = weatherCondition.name,
    hours = hours.map { it.toWeatherHour() },
    precipitationProbability = precipitationProbability,
    precipitationType = precipitationType.name,
    windSpeed = windSpeed,
    humidity = humidity,
    sunrise = sunrise.toEntityString(),
    sunset = sunset.toEntityString(),
    temperature = temperature,
    precipitationAmount = precipitationAmount,
    snowfallAmount = snowfallAmount,
    solarNoon = solarNoon.toEntityString(),
    solarMidnight = solarMidnight.toEntityString(),
    moonPhase = moonPhase.name,
    sunriseAstronomical = sunriseAstronomical.toEntityString(),
    sunsetAstronomical = sunsetAstronomical.toEntityString(),
    sunriseNautical = sunriseNautical.toEntityString(),
    sunsetNautical = sunsetNautical.toEntityString(),
    sunriseCivil = sunriseCivil.toEntityString(),
    sunsetCivil = sunsetCivil.toEntityString(),
)

fun WeatherHour.toWeatherHour() = WeatherHourEntity(
    temperature = temperature,
    weatherCondition = weatherCondition.name,
    isDaylight = isDaylight,
    dateTime = dateTime.toEntityString(),
    precipitationProbability = precipitationProbability,
    precipitationType = precipitationType.name,
    feelsLike = feelsLike,
    cloudCover = cloudCover,
    humidity = humidity,
    visibility = visibility,
    precipitationAmount = precipitationAmount,
    windSpeed = windSpeed,
    windDirection = windDirection,
    uvIndex = uvIndex,
    snowfallIntensity = snowfallIntensity,
    pressure = pressure,
    pressureTrend = pressureTrend.name,
    windGust = windGust,
)

private fun String.toSafeWeatherCondition(): WeatherCondition {
    return runCatching { WeatherCondition.valueOf(this) }.getOrDefault(WeatherCondition.Clear)
}

private fun String.toSafePressureTrend(): PressureTrend {
    return runCatching { PressureTrend.valueOf(this) }.getOrDefault(PressureTrend.Steady)
}