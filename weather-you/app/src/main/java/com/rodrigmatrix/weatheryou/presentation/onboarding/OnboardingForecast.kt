package com.rodrigmatrix.weatheryou.presentation.onboarding

import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import org.joda.time.DateTime

/** Made-up weather where every hour has a different sky. */
internal object OnboardingForecast {

    private val start = DateTime.now().withTime(14, 0, 0, 0)

    val hours: List<WeatherHour> = listOf(
        hour(0, 24.0, WeatherCondition.PartlyCloudy, rain = 5.0, wind = 9.0),
        hour(1, 27.0, WeatherCondition.Clear, rain = 0.0, wind = 7.0),
        hour(2, 22.0, WeatherCondition.Rain, rain = 80.0, wind = 18.0),
        hour(3, 18.0, WeatherCondition.Thunderstorm, rain = 95.0, wind = 34.0),
        hour(4, 15.0, WeatherCondition.Windy, rain = 20.0, wind = 46.0),
        hour(5, 9.0, WeatherCondition.Clear, rain = 0.0, wind = 12.0, isDaylight = false),
        hour(6, 1.0, WeatherCondition.Snow, rain = 70.0, wind = 10.0, isDaylight = false, type = PrecipitationType.Snow),
    )

    val location = WeatherLocation(
        id = 0,
        widgetId = "",
        orderIndex = 0,
        name = "",
        latitude = 0.0,
        longitude = 0.0,
        isCurrentLocation = false,
        currentWeather = hours.first().temperature,
        feelsLike = hours.first().feelsLike,
        maxTemperature = 27.0,
        lowestTemperature = 1.0,
        currentCondition = hours.first().weatherCondition,
        isDaylight = hours.first().isDaylight,
        currentTime = start,
        timeZone = "",
        precipitationProbability = 0.0,
        precipitationType = PrecipitationType.Clear,
        humidity = 60.0,
        dewPoint = 12.0,
        windSpeed = 9.0,
        windDirection = 0.0,
        uvIndex = 5.0,
        sunrise = start.withHourOfDay(6),
        sunset = start.withHourOfDay(18),
        visibility = 10.0,
        pressure = 1013.0,
        expirationDate = start.plusDays(1),
        minWeekTemperature = 1.0,
        maxWeekTemperature = 27.0,
        cloudCover = 0.4,
        countryCode = "",
        pressureTrend = PressureTrend.Steady,
        windGust = 20.0,
    )

    private fun hour(
        offset: Int,
        temperature: Double,
        condition: WeatherCondition,
        rain: Double,
        wind: Double,
        isDaylight: Boolean = true,
        type: PrecipitationType = PrecipitationType.Rain,
    ) = WeatherHour(
        temperature = temperature,
        dateTime = start.plusHours(offset),
        isDaylight = isDaylight,
        weatherCondition = condition,
        precipitationProbability = rain,
        feelsLike = temperature - 1,
        cloudCover = 0.4,
        precipitationType = type,
        humidity = 60.0,
        visibility = 10.0,
        precipitationAmount = rain / 40,
        windSpeed = wind,
        windDirection = 90,
        windGust = wind * 1.4,
        uvIndex = 3.0,
        snowfallIntensity = 0.0,
        pressure = 1013.0,
        pressureTrend = PressureTrend.Steady,
    )
}
