package com.rodrigmatrix.weatheryou.wearos.surfaces

import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.domain.model.AirQuality
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import org.joda.time.DateTime

/** Shown in the complication picker before there is any real weather. */
val PreviewWatchWeather: WatchWeather
    get() {
        val noon = DateTime.now().withTime(12, 0, 0, 0)
        return WatchWeather(
            location = PreviewWeatherLocation.copy(
                currentWeather = 21.0,
                maxTemperature = 24.0,
                lowestTemperature = 15.0,
                currentCondition = WeatherCondition.PartlyCloudy,
                isDaylight = true,
                currentTime = noon,
                precipitationProbability = 40.0,
                humidity = 62.0,
                windSpeed = 14.0,
                uvIndex = 5.0,
                sunrise = noon.withTime(6, 24, 0, 0),
                sunset = noon.withTime(18, 42, 0, 0),
                airQuality = AirQuality(usEpaIndex = 1),
            ),
            settings = AppSettings.DEFAULT,
            now = noon,
        )
    }
