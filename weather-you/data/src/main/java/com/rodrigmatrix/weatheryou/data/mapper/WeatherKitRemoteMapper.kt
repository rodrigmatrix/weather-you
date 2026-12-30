package com.rodrigmatrix.weatheryou.data.mapper

import com.rodrigmatrix.weatheryou.data.model.weatherkit.Day
import com.rodrigmatrix.weatheryou.data.model.weatherkit.DaytimeForecast
import com.rodrigmatrix.weatheryou.data.model.weatherkit.ForecastNextHour
import com.rodrigmatrix.weatheryou.data.model.weatherkit.Hour
import com.rodrigmatrix.weatheryou.data.model.weatherkit.OvernightForecast
import com.rodrigmatrix.weatheryou.data.model.weatherkit.WeatherAlertSummary
import com.rodrigmatrix.weatheryou.data.model.weatherkit.WeatherKitLocationResponse
import com.rodrigmatrix.weatheryou.domain.model.DayPartForecast
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.NextHourForecast
import com.rodrigmatrix.weatheryou.domain.model.NextHourMinute
import com.rodrigmatrix.weatheryou.domain.model.NextHourSummary
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import java.math.RoundingMode
import java.text.DecimalFormat
import java.util.Locale
import java.util.Locale.getDefault

class WeatherKitRemoteMapper(
    private val weatherKitConditionMapper: WeatherKitConditionMapper
) {

    fun map(
        source: WeatherKitLocationResponse,
        latitude: Double,
        longitude: Double,
        timezone: String,
        countryCode: String,
    ): WeatherLocation {
        val daysList = source.forecastDaily?.days?.mapDaysList(
            source.forecastHourly?.hours,
            timezone,
        ).orEmpty()
        return WeatherLocation(
            id = 0,
            name = "",
            countryCode = countryCode,
            latitude = latitude,
            longitude = longitude,
            isCurrentLocation = false,
            currentWeather = source.currentWeather?.temperature.round(),
            feelsLike = source.currentWeather?.temperatureApparent.round(),
            maxTemperature = source.forecastDaily?.days?.first()?.temperatureMax.round(),
            lowestTemperature = source.forecastDaily?.days?.first()?.temperatureMin.round(),
            currentCondition = weatherKitConditionMapper.map(
                source = source.currentWeather?.conditionCode
            ),
            currentTime = timezone.getCurrentTime(),
            timeZone = timezone,
            precipitationProbability = source.forecastDaily?.days?.first()?.precipitationChance.toPercentage(),
            precipitationType = source.forecastDaily?.days?.first()?.precipitationType.toPrecipitationType(),
            precipitationIntensity = source.currentWeather?.precipitationIntensity ?: 0.0,
            isDaylight = source.currentWeather?.daylight == true,
            humidity = source.currentWeather?.humidity.toPercentage(),
            dewPoint = source.currentWeather?.temperatureDewPoint ?: 0.0,
            windSpeed = source.currentWeather?.windSpeed ?: 0.0,
            windDirection = source.currentWeather?.windDirection?.toDouble() ?: 0.0,
            windGust = source.currentWeather?.windGust ?: 0.0,
            uvIndex = source.currentWeather?.uvIndex?.toDouble() ?: 0.0,
            sunrise = source.forecastDaily?.days?.first()?.sunrise.toDateTime(timezone),
            sunset = source.forecastDaily?.days?.first()?.sunset.toDateTime(timezone),
            visibility = ((source.currentWeather?.visibility ?: 1000.0) / 1000),
            pressure = source.currentWeather?.pressure ?: 0.0,
            days = daysList,
            hours = source.forecastHourly?.hours?.getTodayForecast(timezone).orEmpty(),
            alerts = mapAlerts(source, timezone),
            nextHourForecast = source.forecastNextHour?.toNextHourForecast(timezone),
            expirationDate = source.currentWeather?.metadata?.expireTime.toDateTime(timezone),
            maxWeekTemperature = daysList.maxOf { it.maxTemperature },
            minWeekTemperature = daysList.minOf { it.minTemperature },
            cloudCover = source.currentWeather?.cloudCover.toPercentage(),
            cloudCoverLow = source.currentWeather?.cloudCoverLowAltPct.toPercentage(),
            cloudCoverMid = source.currentWeather?.cloudCoverMidAltPct.toPercentage(),
            cloudCoverHigh = source.currentWeather?.cloudCoverHighAltPct.toPercentage(),
            pressureTrend = source.currentWeather?.pressureTrend.toPressureTrend(),
        )
    }

    fun mapAlerts(source: WeatherKitLocationResponse, timezone: String): List<WeatherAlert> =
        source.weatherAlerts?.alerts?.mapNotNull { it.toWeatherAlert(timezone) }.orEmpty()

    private fun List<Day>.mapDaysList(
        hours: List<Hour>?,
        timezone: String,
    ): List<WeatherDay> {
        return this.map {
            WeatherDay(
                dateTime = it.forecastStart.toDateTime(timezone),
                weatherCondition = weatherKitConditionMapper.map(source = it.conditionCode),
                temperature = it.temperatureMax.round(),
                maxTemperature = it.temperatureMax.round(),
                minTemperature = it.temperatureMin.round(),
                hours = hours?.mapHoursList(it.forecastStart, timezone).orEmpty(),
                precipitationProbability = it.precipitationChance.toPercentage(),
                precipitationType = it.precipitationType.toPrecipitationType(),
                windSpeed = it.windSpeedAvg ?: 0.0,
                humidity = hours.orEmpty().maxOf { it.humidity.toPercentage() },
                sunrise = it.sunrise.toDateTime(timezone),
                sunset = it.sunset.toDateTime(timezone),
                moonrise = it.moonrise?.toDateTimeOrNull(timezone),
                moonset = it.moonset?.toDateTimeOrNull(timezone),
                maxUvIndex = it.maxUvIndex?.toDouble() ?: 0.0,
                windSpeedMax = it.windSpeedMax ?: 0.0,
                windGustSpeedMax = it.windGustSpeedMax ?: 0.0,
                daytimeForecast = it.daytimeForecast?.toDayPartForecast(),
                overnightForecast = it.overnightForecast?.toDayPartForecast(),
                precipitationAmount = it.precipitationAmount ?: 0.0,
                snowfallAmount = it.snowfallAmount ?: 0.0,
                solarNoon = it.solarNoon.toDateTime(timezone),
                solarMidnight = it.solarMidnight.toDateTime(timezone),
                moonPhase = parseMoonPhase(it.moonPhase, it.forecastStart.toDateTime(timezone)),
                sunriseAstronomical = it.sunriseAstronomical.toDateTime(timezone),
                sunsetAstronomical = it.sunsetAstronomical.toDateTime(timezone),
                sunriseNautical = it.sunriseNautical.toDateTime(timezone),
                sunsetNautical = it.sunsetNautical.toDateTime(timezone),
                sunriseCivil = it.sunriseCivil.toDateTime(timezone),
                sunsetCivil = it.sunsetCivil.toDateTime(timezone),
            )
        }
    }

    private fun List<Hour>.getTodayForecast(timezone: String): List<WeatherHour> {
        val dateTimeNow = timezone.getCurrentTime().minusHours(1)
        val tomorrowDateTime = dateTimeNow.plusHours(24)

        return this.filter {
            val forecastStart = it.forecastStart.toDateTime(timezone)
            forecastStart.isAfter(dateTimeNow) &&
                    forecastStart.isBefore(tomorrowDateTime)
        }.map {
            WeatherHour(
                dateTime = it.forecastStart.toDateTime(timezone),
                weatherCondition = weatherKitConditionMapper.map(it.conditionCode),
                temperature = it.temperature.round(),
                isDaylight = it.daylight == true,
                precipitationProbability = it.precipitationChance.toPercentage(),
                precipitationType = it.precipitationType.toPrecipitationType(),
                precipitationAmount = it.precipitationAmount ?: 0.0,
                cloudCover = it.cloudCover.toPercentage(),
                feelsLike = it.temperatureApparent ?: 0.0,
                humidity = it.humidity.toPercentage(),
                visibility = (it.visibility ?: 0.0) / 1000.0,
                windSpeed = it.windSpeed ?: 0.0,
                windDirection = it.windDirection ?: 0,
                uvIndex = it.uvIndex?.toDouble() ?: 0.0,
                snowfallIntensity = it.snowfallIntensity ?: 0.0,
                pressureTrend = it.pressureTrend.toPressureTrend(),
                pressure = it.pressure ?: 0.0,
                windGust = it.windGust ?: 0.0,
                dewPoint = it.temperatureDewPoint ?: 0.0,
                precipitationIntensity = it.precipitationIntensity ?: 0.0,
            )
        }
    }

    private fun List<Hour>.mapHoursList(date: String?, timezone: String): List<WeatherHour> {
        var plusOne = false
        return this.filter {
            if (date.toDateTime(timezone).isSameDay(it.forecastStart.toDateTime(timezone))) {
                plusOne = true
                true
            } else if (plusOne) {
                plusOne = false
                true
            } else {
                false
            }
        }.map {
            WeatherHour(
                dateTime = it.forecastStart.toDateTime(timezone),
                weatherCondition = weatherKitConditionMapper.map(it.conditionCode),
                isDaylight = it.daylight == true,
                temperature = it.temperature.round(),
                precipitationProbability = it.precipitationChance.toPercentage(),
                precipitationType = it.precipitationType.toPrecipitationType(),
                precipitationAmount = it.precipitationAmount ?: 0.0,
                cloudCover = it.cloudCover.toPercentage(),
                feelsLike = it.temperatureApparent ?: 0.0,
                humidity = it.humidity.toPercentage(),
                visibility = (it.visibility ?: 0.0) / 1000.0,
                windSpeed = it.windSpeed ?: 0.0,
                windDirection = it.windDirection ?: 0,
                uvIndex = it.uvIndex?.toDouble() ?: 0.0,
                snowfallIntensity = it.snowfallIntensity ?: 0.0,
                pressureTrend = it.pressureTrend.toPressureTrend(),
                pressure = it.pressure ?: 0.0,
                windGust = it.windGust ?: 0.0,
                dewPoint = it.temperatureDewPoint ?: 0.0,
                precipitationIntensity = it.precipitationIntensity ?: 0.0,
            )
        }
    }

    private fun DateTime.isSameDay(dateTime: DateTime): Boolean {
        return this.year == dateTime.year &&
                this.monthOfYear == dateTime.monthOfYear &&
                this.dayOfMonth == dateTime.dayOfMonth
    }

    private fun Double?.round(): Double {
        val df = DecimalFormat("#.##")
        df.roundingMode = RoundingMode.CEILING
        return try {
            df.format(this ?: 0.0).toDouble()
        } catch (e: Exception) {
            this ?: 0.0
        }
    }

    private fun ForecastNextHour.toNextHourForecast(timezone: String): NextHourForecast? {
        val mappedMinutes = minutes.orEmpty().mapNotNull { minute ->
            val time = minute.startTime?.toDateTimeOrNull(timezone) ?: return@mapNotNull null
            NextHourMinute(
                startTime = time,
                precipitationChance = minute.precipitationChance.toPercentage(),
                precipitationIntensity = minute.precipitationIntensity ?: 0.0,
            )
        }
        val mappedSummary = summary.orEmpty().mapNotNull { item ->
            val time = item.startTime?.toDateTimeOrNull(timezone) ?: return@mapNotNull null
            NextHourSummary(
                startTime = time,
                condition = item.condition.orEmpty(),
                precipitationChance = item.precipitationChance.toPercentage(),
                precipitationIntensity = item.precipitationIntensity ?: 0.0,
            )
        }
        if (mappedMinutes.isEmpty() && mappedSummary.isEmpty()) return null
        return NextHourForecast(
            forecastStart = forecastStart?.toDateTimeOrNull(timezone),
            forecastEnd = forecastEnd?.toDateTimeOrNull(timezone),
            minutes = mappedMinutes,
            summary = mappedSummary,
        )
    }

    private fun DaytimeForecast.toDayPartForecast() = DayPartForecast(
        weatherCondition = weatherKitConditionMapper.map(conditionCode),
        temperatureMax = temperatureMax.round(),
        temperatureMin = temperatureMin.round(),
        humidity = humidity.toPercentage(),
        cloudCover = cloudCover.toPercentage(),
        precipitationChance = precipitationChance.toPercentage(),
        precipitationAmount = precipitationAmount ?: 0.0,
        windSpeed = windSpeed ?: 0.0,
        windSpeedMax = windSpeedMax ?: 0.0,
        windGustSpeedMax = windGustSpeedMax ?: 0.0,
    )

    private fun OvernightForecast.toDayPartForecast() = DayPartForecast(
        weatherCondition = weatherKitConditionMapper.map(conditionCode),
        temperatureMax = temperatureMax.round(),
        temperatureMin = temperatureMin.round(),
        humidity = humidity.toPercentage(),
        cloudCover = cloudCover.toPercentage(),
        precipitationChance = precipitationChance.toPercentage(),
        precipitationAmount = precipitationAmount ?: 0.0,
        windSpeed = windSpeed ?: 0.0,
        windSpeedMax = windSpeedMax ?: 0.0,
        windGustSpeedMax = windGustSpeedMax ?: 0.0,
    )

    private fun WeatherAlertSummary.toWeatherAlert(timezone: String): WeatherAlert? {
        val alertDescription = description?.takeIf { it.isNotBlank() }
            ?: areaName?.takeIf { it.isNotBlank() }
            ?: source?.takeIf { it.isNotBlank() }
            ?: return null
        return WeatherAlert(
            id = id.orEmpty().ifBlank { "$alertDescription-${effectiveTime.orEmpty()}" },
            areaId = areaId.orEmpty(),
            areaName = areaName.orEmpty(),
            certainty = certainty.orEmpty(),
            countryCode = countryCode.orEmpty(),
            description = alertDescription,
            detailsUrl = detailsUrl.orEmpty(),
            effectiveTime = effectiveTime?.toDateTimeOrNull(timezone),
            eventEndTime = eventEndTime?.toDateTimeOrNull(timezone),
            eventOnsetTime = eventOnsetTime?.toDateTimeOrNull(timezone),
            expireTime = expireTime?.toDateTimeOrNull(timezone),
            issuedTime = issuedTime?.toDateTimeOrNull(timezone),
            responses = responses.orEmpty(),
            severity = severity.orEmpty(),
            source = source.orEmpty(),
            urgency = urgency.orEmpty(),
        )
    }

    private fun String.toDateTimeOrNull(timezone: String): DateTime? {
        return try {
            if (timezone.isEmpty()) {
                DateTime.parse(this)
            } else {
                DateTime.parse(this).toDateTime(DateTimeZone.forID(timezone))
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun String?.toDateTime(timezone: String): DateTime {
        return try {
            if (timezone.isEmpty()) {
                DateTime.parse(this)
            } else {
                DateTime.parse(this).toDateTime(DateTimeZone.forID(timezone))
            }
        } catch (_: Exception) {
            DateTime.now()
        }
    }

    private fun Double?.toPercentage(): Double {
        return this?.times(100.0) ?: 0.0
    }

    private fun String?.toPressureTrend(): PressureTrend {
        return try {
            PressureTrend.valueOf(this.orEmpty().replaceFirstChar { if (it.isLowerCase()) it.titlecase(getDefault()) else it.toString() })
        } catch (_: Exception) {
            PressureTrend.Steady
        }
    }

    private fun parseMoonPhase(raw: String?, date: DateTime): MoonPhase {
        val cleaned = raw.orEmpty().trim()
        if (cleaned.isNotEmpty()) {
            MoonPhase.entries.firstOrNull { it.name.equals(cleaned, ignoreCase = true) }?.let {
                return it
            }
            when (cleaned.lowercase()) {
                "lastquarter" -> return MoonPhase.ThirdQuarter
            }
        }
        // Real astronomical synodic lunar phase fallback (known New Moon: 2000-01-06 18:14 UTC)
        val synodicMonthDays = 29.53058867
        val epochMillis = 947182440000L
        val daysSince = (date.millis - epochMillis) / 86_400_000.0
        val cycle = ((daysSince % synodicMonthDays) + synodicMonthDays) % synodicMonthDays
        val fraction = cycle / synodicMonthDays
        return when {
            fraction < 0.0625 || fraction >= 0.9375 -> MoonPhase.New
            fraction < 0.1875 -> MoonPhase.WaxingCrescent
            fraction < 0.3125 -> MoonPhase.FirstQuarter
            fraction < 0.4375 -> MoonPhase.WaxingGibbous
            fraction < 0.5625 -> MoonPhase.Full
            fraction < 0.6875 -> MoonPhase.WaningGibbous
            fraction < 0.8125 -> MoonPhase.ThirdQuarter
            else -> MoonPhase.WaningCrescent
        }
    }
}