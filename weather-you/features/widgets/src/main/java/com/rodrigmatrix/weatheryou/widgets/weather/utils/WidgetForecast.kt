package com.rodrigmatrix.weatheryou.widgets.weather.utils

import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.joda.time.Hours

private const val HOURS_AHEAD = 12
private const val LIKELY_CHANCE = 50.0
private const val SOON_HOURS = 3
private const val TREND_FROM_HOUR = 19
private const val TREND_DEGREES = 3.0

/** What the widget says first. */
internal sealed interface Headline {
    data class WetFrom(val time: DateTime, val snow: Boolean) : Headline
    data class WetUntil(val time: DateTime, val snow: Boolean) : Headline
    /** The current condition, and when it changes if that is within the next hours. */
    data class Condition(val until: DateTime?) : Headline
}

internal enum class Trend { Warmer, Cooler, Similar }

/** Today's high next to tomorrow's, in Celsius like the rest of the weather data. */
internal data class TomorrowTrend(val trend: Trend, val today: Double, val tomorrow: Double)

/** The current time where the weather is, so a widget drawn from stored data stays right. */
internal fun WeatherLocation.localNow(now: DateTime = DateTime.now()): DateTime {
    val zone = runCatching { DateTimeZone.forID(timeZone) }.getOrNull() ?: currentTime.zone
    return now.withZone(zone)
}

/** The running hour shows the measured weather, so "Now" agrees with the widget's big number. */
internal fun WeatherLocation.nextHours(now: DateTime): List<WeatherHour> =
    hours.upcomingHours(now).take(HOURS_AHEAD).mapIndexed { index, hour ->
        if (index == 0 && !hour.dateTime.isAfter(now)) {
            hour.copy(temperature = currentWeather, weatherCondition = currentCondition, isDaylight = isDaylight)
        } else {
            hour
        }
    }

private val WeatherHour.isWet get() = precipitationProbability >= LIKELY_CHANCE

private val WeatherHour.isSnow get() = precipitationType == PrecipitationType.Snow

internal fun WeatherLocation.headline(now: DateTime): Headline {
    val next = nextHours(now)
    val firstWet = next.indexOfFirst { it.isWet }
    if (firstWet > 0) return Headline.WetFrom(next[firstWet].dateTime, next[firstWet].isSnow)
    if (firstWet == 0) {
        next.firstOrNull { !it.isWet }?.let { return Headline.WetUntil(it.dateTime, next[0].isSnow) }
        return Headline.Condition(until = null)
    }
    val icon = currentCondition.getStaticIcon(isDaylight = true)
    val name = currentCondition.getString(isDaylight = true)
    // Several icons share a name, and "Rain until 5" is wrong when the next hour also reads "Rain".
    val change = next.drop(1).firstOrNull {
        it.weatherCondition.getStaticIcon(isDaylight = true) != icon &&
            it.weatherCondition.getString(isDaylight = true) != name
    }
    return Headline.Condition(until = change?.dateTime)
}

/** Rain or snow now or in the next hours matters more than tomorrow's temperature. */
internal fun Headline.isWetSoon(now: DateTime): Boolean = when (this) {
    is Headline.WetUntil -> true
    is Headline.WetFrom -> Hours.hoursBetween(now, time).hours < SOON_HOURS
    is Headline.Condition -> false
}

/** Null when the forecast has no tomorrow. */
internal fun WeatherLocation.tomorrowTrend(now: DateTime): TomorrowTrend? {
    val date = now.toLocalDate()
    val tomorrow = days.find { it.dateTime.toLocalDate() == date.plusDays(1) }?.maxTemperature ?: return null
    val today = todayHigh(now)
    val trend = when {
        tomorrow - today >= TREND_DEGREES -> Trend.Warmer
        today - tomorrow >= TREND_DEGREES -> Trend.Cooler
        else -> Trend.Similar
    }
    return TomorrowTrend(trend, today, tomorrow)
}

/** The trend worth interrupting the forecast for: only in the evening and only a clear change. */
internal fun WeatherLocation.eveningTrend(now: DateTime): TomorrowTrend? =
    tomorrowTrend(now)?.takeIf { now.hourOfDay >= TREND_FROM_HOUR && it.trend != Trend.Similar }

internal fun WeatherLocation.todayHigh(now: DateTime): Double =
    days.find { it.dateTime.toLocalDate() == now.toLocalDate() }?.maxTemperature ?: maxTemperature

internal fun WeatherLocation.todayLow(now: DateTime): Double =
    days.find { it.dateTime.toLocalDate() == now.toLocalDate() }?.minTemperature ?: lowestTemperature

/**
 * The next time the sun rises or sets.
 *
 * @property other the rise or set of the same day that is not next
 * @property progress how far the sun is from rise to set, or null at night
 */
internal data class SunEvent(val isSunrise: Boolean, val time: DateTime, val other: DateTime, val progress: Float?)

/** Compares times of day, because stored weather can be from an earlier day. */
internal fun WeatherLocation.nextSunEvent(now: DateTime): SunEvent {
    val today = days.find { it.dateTime.toLocalDate() == now.toLocalDate() }
    val rise = today?.sunrise ?: sunrise
    val set = today?.sunset ?: sunset
    val millis = now.toLocalTime().millisOfDay
    val riseMillis = rise.toLocalTime().millisOfDay
    val setMillis = set.toLocalTime().millisOfDay
    return when {
        millis < riseMillis -> SunEvent(isSunrise = true, time = rise, other = set, progress = null)
        millis < setMillis -> SunEvent(
            isSunrise = false,
            time = set,
            other = rise,
            progress = (millis - riseMillis).toFloat() / (setMillis - riseMillis),
        )
        else -> {
            val tomorrow = days.find { it.dateTime.toLocalDate() == now.toLocalDate().plusDays(1) }
            SunEvent(isSunrise = true, time = tomorrow?.sunrise ?: rise, other = tomorrow?.sunset ?: set, progress = null)
        }
    }
}
