package com.rodrigmatrix.weatheryou.wearos.surfaces

import android.content.Context
import android.text.format.DateFormat
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WindUnitPreference
import com.rodrigmatrix.weatheryou.wearos.R
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.weathericons.R as IconsR
import org.joda.time.DateTime

/** Without a leading zero, so it fits the few characters of a small complication. */
fun DateTime.shortTime(context: Context): String =
    toString(if (DateFormat.is24HourFormat(context)) "H:mm" else "h:mm a")

fun DateTime.shortHour(context: Context): String =
    toString(if (DateFormat.is24HourFormat(context)) "H:00" else "h a")

fun Double.inUnit(unit: TemperaturePreference): Double = when (unit) {
    TemperaturePreference.METRIC -> this
    TemperaturePreference.IMPERIAL -> this * 1.8 + 32
    TemperaturePreference.KELVIN -> this + 273.15
}

@get:StringRes
val WindUnitPreference.label: Int
    get() = when (this) {
        WindUnitPreference.KPH -> DomainR.string.kilometers_per_hour
        WindUnitPreference.MPH -> DomainR.string.miles_per_hour
        WindUnitPreference.MS -> DomainR.string.meters_per_second
        WindUnitPreference.KN -> DomainR.string.knots
    }

/**
 * Watch faces paint these in a single color, which turns the usual weather icons into a blob.
 * Follows the groups of [getStaticIcon].
 */
@DrawableRes
fun WeatherCondition.monochromeIcon(isDaylight: Boolean): Int = when (getStaticIcon(isDaylight)) {
    IconsR.drawable.ic_weather_sunny -> R.drawable.ic_mono_sunny
    IconsR.drawable.ic_weather_night -> R.drawable.ic_mono_moon
    IconsR.drawable.ic_weather_partly_cloudy -> R.drawable.ic_mono_partly_day
    IconsR.drawable.ic_weather_cloudynight -> R.drawable.ic_mono_partly_night
    IconsR.drawable.ic_weather_mist -> when (this) {
        WeatherCondition.Fog, WeatherCondition.Haze, WeatherCondition.Dust, WeatherCondition.Smoke ->
            R.drawable.ic_mono_fog
        else -> R.drawable.ic_mono_wind
    }
    IconsR.drawable.ic_weather_partly_shower, IconsR.drawable.ic_weather_rainynight -> R.drawable.ic_mono_rain
    IconsR.drawable.ic_weather_snow_sunny, IconsR.drawable.ic_weather_snownight -> R.drawable.ic_mono_snow
    IconsR.drawable.ic_weather_stormshowersday, IconsR.drawable.ic_weather_storm -> R.drawable.ic_mono_storm
    else -> R.drawable.ic_mono_cloud
}
