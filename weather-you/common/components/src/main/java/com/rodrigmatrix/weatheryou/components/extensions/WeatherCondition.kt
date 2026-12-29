package com.rodrigmatrix.weatheryou.components.extensions

import com.rodrigmatrix.weatheryou.weathericons.R
import com.rodrigmatrix.weatheryou.domain.R as StringsR
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition

fun WeatherCondition.getAnimatedIcon(isDaylight: Boolean): Int = when (this) {
    WeatherCondition.Clear -> if (isDaylight) R.raw.weather_sunny else R.raw.weather_night

    WeatherCondition.Hot -> if (isDaylight) R.raw.weather_hot else R.raw.weather_night

    WeatherCondition.Frigid -> R.raw.weather_frigid

    WeatherCondition.PartlyCloudy,
    WeatherCondition.MostlyClear -> if (isDaylight) R.raw.weather_partly_cloudy else R.raw.weather_cloudynight

    WeatherCondition.MostlyCloudy -> if (isDaylight) R.raw.weather_mostly_cloudy else R.raw.weather_mostly_cloudy_night

    WeatherCondition.Cloudy -> R.raw.weather_windy

    WeatherCondition.Fog -> R.raw.weather_mist

    WeatherCondition.Haze -> if (isDaylight) R.raw.weather_haze else R.raw.weather_haze_night

    WeatherCondition.Dust -> R.raw.weather_dust

    WeatherCondition.Smoke -> R.raw.weather_smoke

    WeatherCondition.Breezy,
    WeatherCondition.Windy -> R.raw.weather_wind

    WeatherCondition.Tornado -> R.raw.weather_tornado

    WeatherCondition.Hurricane,
    WeatherCondition.TropicalStorm -> R.raw.weather_hurricane

    WeatherCondition.Drizzle -> R.raw.weather_drizzle

    WeatherCondition.Rain,
    WeatherCondition.MixedRainfall -> R.raw.weather_rain

    WeatherCondition.HeavyRain -> R.raw.weather_heavy_rain

    WeatherCondition.Showers,
    WeatherCondition.ScatteredShowers -> if (isDaylight) R.raw.weather_partly_shower else R.raw.weather_rainynight

    WeatherCondition.Sleet,
    WeatherCondition.MixedRainAndSleet,
    WeatherCondition.MixedRainAndSnow,
    WeatherCondition.MixedSnowAndSleet -> R.raw.weather_sleet

    WeatherCondition.FreezingDrizzle,
    WeatherCondition.FreezingRain -> R.raw.weather_freezing_rain

    WeatherCondition.Hail -> R.raw.weather_hail

    WeatherCondition.Snow -> R.raw.weather_snow

    WeatherCondition.Flurries,
    WeatherCondition.SnowShowers,
    WeatherCondition.ScatteredSnowShowers -> if (isDaylight) R.raw.weather_snow_sunny else R.raw.weather_snownight

    WeatherCondition.HeavySnow -> R.raw.weather_heavy_snow

    WeatherCondition.BlowingSnow,
    WeatherCondition.Blizzard -> R.raw.weather_blizzard

    WeatherCondition.IsolatedThunderstorms -> R.raw.weather_thunder

    WeatherCondition.Thunderstorm,
    WeatherCondition.Thunderstorms,
    WeatherCondition.ScatteredThunderstorms -> if (isDaylight) R.raw.weather_stormshowersday else R.raw.weather_storm

    WeatherCondition.SevereThunderstorm -> R.raw.weather_severe_storm
}

/** The still picture of [getAnimatedIcon], for widgets, tiles and other places without Lottie. */
fun WeatherCondition.getStaticIcon(isDaylight: Boolean): Int = when (this) {
    WeatherCondition.Clear -> if (isDaylight) R.drawable.ic_weather_sunny else R.drawable.ic_weather_night

    WeatherCondition.Hot -> if (isDaylight) R.drawable.ic_weather_hot else R.drawable.ic_weather_night

    WeatherCondition.Frigid -> R.drawable.ic_weather_frigid

    WeatherCondition.PartlyCloudy,
    WeatherCondition.MostlyClear -> if (isDaylight) R.drawable.ic_weather_partly_cloudy else R.drawable.ic_weather_cloudynight

    WeatherCondition.MostlyCloudy -> if (isDaylight) R.drawable.ic_weather_mostly_cloudy else R.drawable.ic_weather_mostly_cloudy_night

    WeatherCondition.Cloudy -> R.drawable.ic_weather_windy

    WeatherCondition.Fog -> R.drawable.ic_weather_mist

    WeatherCondition.Haze -> if (isDaylight) R.drawable.ic_weather_haze else R.drawable.ic_weather_haze_night

    WeatherCondition.Dust -> R.drawable.ic_weather_dust

    WeatherCondition.Smoke -> R.drawable.ic_weather_smoke

    WeatherCondition.Breezy,
    WeatherCondition.Windy -> R.drawable.ic_weather_wind

    WeatherCondition.Tornado -> R.drawable.ic_weather_tornado

    WeatherCondition.Hurricane,
    WeatherCondition.TropicalStorm -> R.drawable.ic_weather_hurricane

    WeatherCondition.Drizzle -> R.drawable.ic_weather_drizzle

    WeatherCondition.Rain,
    WeatherCondition.MixedRainfall -> R.drawable.ic_weather_rain

    WeatherCondition.HeavyRain -> R.drawable.ic_weather_heavy_rain

    WeatherCondition.Showers,
    WeatherCondition.ScatteredShowers -> if (isDaylight) R.drawable.ic_weather_partly_shower else R.drawable.ic_weather_rainynight

    WeatherCondition.Sleet,
    WeatherCondition.MixedRainAndSleet,
    WeatherCondition.MixedRainAndSnow,
    WeatherCondition.MixedSnowAndSleet -> R.drawable.ic_weather_sleet

    WeatherCondition.FreezingDrizzle,
    WeatherCondition.FreezingRain -> R.drawable.ic_weather_freezing_rain

    WeatherCondition.Hail -> R.drawable.ic_weather_hail

    WeatherCondition.Snow -> R.drawable.ic_weather_snow

    WeatherCondition.Flurries,
    WeatherCondition.SnowShowers,
    WeatherCondition.ScatteredSnowShowers -> if (isDaylight) R.drawable.ic_weather_snow_sunny else R.drawable.ic_weather_snownight

    WeatherCondition.HeavySnow -> R.drawable.ic_weather_heavy_snow

    WeatherCondition.BlowingSnow,
    WeatherCondition.Blizzard -> R.drawable.ic_weather_blizzard

    WeatherCondition.IsolatedThunderstorms -> R.drawable.ic_weather_thunder

    WeatherCondition.Thunderstorm,
    WeatherCondition.Thunderstorms,
    WeatherCondition.ScatteredThunderstorms -> if (isDaylight) R.drawable.ic_weather_stormshowersday else R.drawable.ic_weather_storm

    WeatherCondition.SevereThunderstorm -> R.drawable.ic_weather_severe_storm
}

fun WeatherCondition.getString(isDaylight: Boolean): Int = when (this) {
    WeatherCondition.Clear -> StringsR.string.condition_clear

    WeatherCondition.Frigid,
    WeatherCondition.Hot -> if (isDaylight) {
        StringsR.string.condition_sunny
    } else {
        StringsR.string.condition_clear
    }

    WeatherCondition.MostlyClear -> StringsR.string.condition_mostly_clear

    WeatherCondition.PartlyCloudy -> StringsR.string.condition_partly_cloudy

    WeatherCondition.MostlyCloudy -> StringsR.string.condition_mostly_cloudy

    WeatherCondition.Cloudy,
    WeatherCondition.Hurricane -> StringsR.string.condition_cloudy

    WeatherCondition.Fog -> StringsR.string.condition_fog

    WeatherCondition.Haze -> StringsR.string.condition_haze

    WeatherCondition.Dust,
    WeatherCondition.Smoke,
    WeatherCondition.Breezy,
    WeatherCondition.Tornado,
    WeatherCondition.TropicalStorm,
    WeatherCondition.Windy -> StringsR.string.condition_windy

    WeatherCondition.HeavyRain -> StringsR.string.condition_heavy_rain

    WeatherCondition.Hail -> StringsR.string.condition_hail

    WeatherCondition.Rain,
    WeatherCondition.Drizzle,
    WeatherCondition.Sleet,
    WeatherCondition.FreezingDrizzle,
    WeatherCondition.FreezingRain,
    WeatherCondition.Showers,
    WeatherCondition.MixedRainAndSleet,
    WeatherCondition.ScatteredShowers,
    WeatherCondition.MixedRainfall -> StringsR.string.condition_rain

    WeatherCondition.Snow,
    WeatherCondition.HeavySnow,
    WeatherCondition.BlowingSnow,
    WeatherCondition.Flurries,
    WeatherCondition.Blizzard,
    WeatherCondition.ScatteredSnowShowers,
    WeatherCondition.SnowShowers,
    WeatherCondition.MixedSnowAndSleet,
    WeatherCondition.MixedRainAndSnow -> StringsR.string.condition_snow

    WeatherCondition.IsolatedThunderstorms -> StringsR.string.condition_isolated_thunderstorm

    WeatherCondition.Thunderstorm,
    WeatherCondition.SevereThunderstorm,
    WeatherCondition.Thunderstorms,
    WeatherCondition.ScatteredThunderstorms -> StringsR.string.condition_thunderstorm
}
    