package com.rodrigmatrix.weatheryou.wearos.surfaces

import android.content.Context
import android.text.format.DateFormat
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WindUnitPreference
import com.rodrigmatrix.weatheryou.wearos.R
import com.rodrigmatrix.weatheryou.domain.R as DomainR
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

/** Watch faces paint these in a single color, which turns the usual weather icons into a blob. */
@DrawableRes
fun WeatherCondition.monochromeIcon(isDaylight: Boolean): Int = when (this) {
    WeatherCondition.Clear,
    WeatherCondition.Hot -> if (isDaylight) R.drawable.ic_mono_sunny else R.drawable.ic_mono_moon

    WeatherCondition.Frigid -> R.drawable.ic_mono_frigid

    WeatherCondition.PartlyCloudy,
    WeatherCondition.MostlyClear -> if (isDaylight) R.drawable.ic_mono_partly_day else R.drawable.ic_mono_partly_night

    WeatherCondition.Cloudy,
    WeatherCondition.MostlyCloudy -> R.drawable.ic_mono_cloud

    WeatherCondition.Fog,
    WeatherCondition.Haze,
    WeatherCondition.Dust,
    WeatherCondition.Smoke -> R.drawable.ic_mono_fog

    WeatherCondition.Breezy,
    WeatherCondition.Windy -> R.drawable.ic_mono_wind

    WeatherCondition.Tornado -> R.drawable.ic_mono_tornado

    WeatherCondition.Hurricane,
    WeatherCondition.TropicalStorm -> R.drawable.ic_mono_hurricane

    WeatherCondition.Drizzle -> R.drawable.ic_mono_drizzle

    WeatherCondition.Rain,
    WeatherCondition.MixedRainfall,
    WeatherCondition.Showers,
    WeatherCondition.ScatteredShowers -> R.drawable.ic_mono_rain

    WeatherCondition.HeavyRain -> R.drawable.ic_mono_heavy_rain

    WeatherCondition.Sleet,
    WeatherCondition.MixedRainAndSleet,
    WeatherCondition.MixedRainAndSnow,
    WeatherCondition.MixedSnowAndSleet,
    WeatherCondition.FreezingDrizzle,
    WeatherCondition.FreezingRain -> R.drawable.ic_mono_sleet

    WeatherCondition.Hail -> R.drawable.ic_mono_hail

    WeatherCondition.Snow,
    WeatherCondition.Flurries,
    WeatherCondition.SnowShowers,
    WeatherCondition.ScatteredSnowShowers -> R.drawable.ic_mono_snow

    WeatherCondition.HeavySnow,
    WeatherCondition.BlowingSnow,
    WeatherCondition.Blizzard -> R.drawable.ic_mono_heavy_snow

    WeatherCondition.IsolatedThunderstorms,
    WeatherCondition.Thunderstorm,
    WeatherCondition.Thunderstorms,
    WeatherCondition.ScatteredThunderstorms,
    WeatherCondition.SevereThunderstorm -> R.drawable.ic_mono_storm
}
