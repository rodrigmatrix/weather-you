package com.rodrigmatrix.weatheryou.data.mapper

import com.rodrigmatrix.weatheryou.data.local.model.AirQualityEntity
import com.rodrigmatrix.weatheryou.data.local.model.DayPartForecastEntity
import com.rodrigmatrix.weatheryou.data.local.model.NextHourForecastEntity
import com.rodrigmatrix.weatheryou.data.local.model.NextHourMinuteEntity
import com.rodrigmatrix.weatheryou.data.local.model.NextHourSummaryEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherAlertEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherDayEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherHourEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherLocationEntity
import com.rodrigmatrix.weatheryou.domain.model.AirQuality
import com.rodrigmatrix.weatheryou.domain.model.DayPartForecast
import com.rodrigmatrix.weatheryou.domain.model.NextHourForecast
import com.rodrigmatrix.weatheryou.domain.model.NextHourMinute
import com.rodrigmatrix.weatheryou.domain.model.NextHourSummary
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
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
    currentCondition = WeatherCondition.valueOf(currentCondition),
    maxTemperature = maxTemperature,
    lowestTemperature = lowestTemperature,
    feelsLike = feelsLike,
    currentTime = currentTime.toDateTime(timeZone),
    isCurrentLocation = isCurrentLocation,
    isDaylight = isDaylight,
    expirationDate = expirationDate.toDateTime(timeZone),
    timeZone = timeZone,
    precipitationProbability = precipitationProbability,
    precipitationType = precipitationType.toPrecipitationType(),
    precipitationIntensity = precipitationIntensity,
    humidity = humidity,
    dewPoint = dewPoint,
    windSpeed = windSpeed,
    windDirection = windDirection,
    uvIndex = uvIndex,
    sunrise = sunrise.toDateTime(timeZone),
    sunset = sunset.toDateTime(timeZone),
    visibility = visibility,
    pressure = pressure,
    days = days.map { it.toWeatherDay(timeZone) },
    hours = hours.map { it.toWeatherHour(timeZone) },
    alerts = alerts.map { it.toWeatherAlert(timeZone) },
    airQuality = airQuality?.toAirQuality(),
    nextHourForecast = nextHourForecast?.toNextHourForecast(timeZone),
    countryCode = countryCode,
    minWeekTemperature = minWeekTemperature,
    maxWeekTemperature = maxWeekTemperature,
    cloudCover = cloudCover,
    cloudCoverLow = cloudCoverLow,
    cloudCoverMid = cloudCoverMid,
    cloudCoverHigh = cloudCoverHigh,
    pressureTrend = PressureTrend.valueOf(pressureTrend),
    windGust = windGust,
)

fun WeatherDayEntity.toWeatherDay(timeZone: String) = WeatherDay(
    dateTime = dateTime.toDateTime(timeZone),
    maxTemperature = maxTemperature,
    minTemperature = minTemperature,
    weatherCondition = WeatherCondition.valueOf(weatherCondition),
    hours = hours.map { it.toWeatherHour(timeZone) },
    precipitationProbability = precipitationProbability,
    precipitationType = precipitationType.toPrecipitationType(),
    windSpeed = windSpeed,
    humidity = humidity,
    sunrise = sunrise.toDateTime(timeZone),
    sunset = sunset.toDateTime(timeZone),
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
    moonrise = moonrise?.toDateTime(timeZone),
    moonset = moonset?.toDateTime(timeZone),
    maxUvIndex = maxUvIndex,
    windSpeedMax = windSpeedMax,
    windGustSpeedMax = windGustSpeedMax,
    daytimeForecast = daytimeForecast?.toDayPartForecast(),
    overnightForecast = overnightForecast?.toDayPartForecast(),
)

fun WeatherHourEntity.toWeatherHour(timeZone: String) = WeatherHour(
    temperature = temperature,
    weatherCondition = WeatherCondition.valueOf(weatherCondition),
    isDaylight = isDaylight,
    dateTime = dateTime.toDateTime(timeZone),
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
    pressureTrend = PressureTrend.valueOf(pressureTrend),
    pressure = pressure,
    windGust = windGust,
    dewPoint = dewPoint,
    precipitationIntensity = precipitationIntensity,
)

fun WeatherLocation.toWeatherEntity(
    enrichmentUpdatedAt: Long = 0L,
) = WeatherEntity(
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
    precipitationIntensity = precipitationIntensity,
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
    alerts = alerts.map { it.toWeatherAlertEntity() },
    airQuality = airQuality?.toAirQualityEntity(),
    enrichmentUpdatedAt = enrichmentUpdatedAt,
    nextHourForecast = nextHourForecast?.toNextHourForecastEntity(),
    countryCode = countryCode,
    minWeekTemperature = minWeekTemperature,
    maxWeekTemperature = maxWeekTemperature,
    cloudCover = cloudCover,
    cloudCoverLow = cloudCoverLow,
    cloudCoverMid = cloudCoverMid,
    cloudCoverHigh = cloudCoverHigh,
    pressureTrend = pressureTrend.name,
    windGust = windGust,
)

fun WeatherAlertEntity.toWeatherAlert(timeZone: String) = WeatherAlert(
    id = id,
    areaId = areaId,
    areaName = areaName,
    certainty = certainty,
    countryCode = countryCode,
    description = description,
    detailsUrl = detailsUrl,
    effectiveTime = effectiveTime?.let { it.toDateTime(timeZone) },
    eventEndTime = eventEndTime?.let { it.toDateTime(timeZone) },
    eventOnsetTime = eventOnsetTime?.let { it.toDateTime(timeZone) },
    expireTime = expireTime?.let { it.toDateTime(timeZone) },
    issuedTime = issuedTime?.let { it.toDateTime(timeZone) },
    responses = responses,
    severity = severity,
    source = source,
    urgency = urgency,
)

fun WeatherAlert.toWeatherAlertEntity() = WeatherAlertEntity(
    id = id,
    areaId = areaId,
    areaName = areaName,
    certainty = certainty,
    countryCode = countryCode,
    description = description,
    detailsUrl = detailsUrl,
    effectiveTime = effectiveTime?.toEntityString(),
    eventEndTime = eventEndTime?.toEntityString(),
    eventOnsetTime = eventOnsetTime?.toEntityString(),
    expireTime = expireTime?.toEntityString(),
    issuedTime = issuedTime?.toEntityString(),
    responses = responses,
    severity = severity,
    source = source,
    urgency = urgency,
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
    moonrise = moonrise?.toEntityString(),
    moonset = moonset?.toEntityString(),
    maxUvIndex = maxUvIndex,
    windSpeedMax = windSpeedMax,
    windGustSpeedMax = windGustSpeedMax,
    daytimeForecast = daytimeForecast?.toDayPartForecastEntity(),
    overnightForecast = overnightForecast?.toDayPartForecastEntity(),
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
    dewPoint = dewPoint,
    precipitationIntensity = precipitationIntensity,
)

fun NextHourForecastEntity.toNextHourForecast(timeZone: String) = NextHourForecast(
    forecastStart = forecastStart?.toDateTime(timeZone),
    forecastEnd = forecastEnd?.toDateTime(timeZone),
    minutes = minutes.map {
        NextHourMinute(
            startTime = it.startTime.toDateTime(timeZone),
            precipitationChance = it.precipitationChance,
            precipitationIntensity = it.precipitationIntensity,
        )
    },
    summary = summary.map {
        NextHourSummary(
            startTime = it.startTime.toDateTime(timeZone),
            condition = it.condition,
            precipitationChance = it.precipitationChance,
            precipitationIntensity = it.precipitationIntensity,
        )
    },
)

fun NextHourForecast.toNextHourForecastEntity() = NextHourForecastEntity(
    forecastStart = forecastStart?.toEntityString(),
    forecastEnd = forecastEnd?.toEntityString(),
    minutes = minutes.map {
        NextHourMinuteEntity(
            startTime = it.startTime.toEntityString(),
            precipitationChance = it.precipitationChance,
            precipitationIntensity = it.precipitationIntensity,
        )
    },
    summary = summary.map {
        NextHourSummaryEntity(
            startTime = it.startTime.toEntityString(),
            condition = it.condition,
            precipitationChance = it.precipitationChance,
            precipitationIntensity = it.precipitationIntensity,
        )
    },
)

fun DayPartForecastEntity.toDayPartForecast() = DayPartForecast(
    weatherCondition = try {
        WeatherCondition.valueOf(weatherCondition)
    } catch (_: Exception) {
        WeatherCondition.Clear
    },
    temperatureMax = temperatureMax,
    temperatureMin = temperatureMin,
    humidity = humidity,
    cloudCover = cloudCover,
    precipitationChance = precipitationChance,
    precipitationAmount = precipitationAmount,
    windSpeed = windSpeed,
    windSpeedMax = windSpeedMax,
    windGustSpeedMax = windGustSpeedMax,
)

fun DayPartForecast.toDayPartForecastEntity() = DayPartForecastEntity(
    weatherCondition = weatherCondition.name,
    temperatureMax = temperatureMax,
    temperatureMin = temperatureMin,
    humidity = humidity,
    cloudCover = cloudCover,
    precipitationChance = precipitationChance,
    precipitationAmount = precipitationAmount,
    windSpeed = windSpeed,
    windSpeedMax = windSpeedMax,
    windGustSpeedMax = windGustSpeedMax,
)

fun AirQualityEntity.toAirQuality() = AirQuality(
    usEpaIndex = usEpaIndex,
    gbDefraIndex = gbDefraIndex,
    pm2_5 = pm2_5,
    pm10 = pm10,
    o3 = o3,
    no2 = no2,
    so2 = so2,
    co = co,
)

fun AirQuality.toAirQualityEntity() = AirQualityEntity(
    usEpaIndex = usEpaIndex,
    gbDefraIndex = gbDefraIndex,
    pm2_5 = pm2_5,
    pm10 = pm10,
    o3 = o3,
    no2 = no2,
    so2 = so2,
    co = co,
)