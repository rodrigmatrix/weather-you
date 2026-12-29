package com.rodrigmatrix.weatheryou.wearos.complications

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.NoDataComplicationData
import com.rodrigmatrix.weatheryou.components.airquality.AirQualityLevel
import com.rodrigmatrix.weatheryou.components.airquality.level
import com.rodrigmatrix.weatheryou.components.details.getUvIndexGradientList
import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.components.extensions.getTemperatureGradient
import com.rodrigmatrix.weatheryou.core.extensions.convertSpeed
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.toTemperatureString
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.wearos.R
import com.rodrigmatrix.weatheryou.wearos.presentation.details.WearDetailSection
import com.rodrigmatrix.weatheryou.wearos.presentation.extension.uvIndexStringRes
import com.rodrigmatrix.weatheryou.wearos.surfaces.WatchWeather
import com.rodrigmatrix.weatheryou.wearos.surfaces.WeatherMoment
import com.rodrigmatrix.weatheryou.wearos.surfaces.inUnit
import com.rodrigmatrix.weatheryou.wearos.surfaces.label
import com.rodrigmatrix.weatheryou.wearos.surfaces.monochromeIcon
import com.rodrigmatrix.weatheryou.wearos.surfaces.shortTime
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import com.rodrigmatrix.weatheryou.domain.R as DomainR

/** Every complication in the manifest, to refresh them together. */
val weatherComplications: List<Class<out WeatherComplicationService>> = listOf(
    CurrentWeatherComplicationProviderService::class.java,
    HighLowComplicationProviderService::class.java,
    PrecipitationChanceComplicationProviderService::class.java,
    UvIndexComplicationProviderService::class.java,
    WindComplicationProviderService::class.java,
    HumidityComplicationProviderService::class.java,
    SunComplicationProviderService::class.java,
    AirQualityComplicationProviderService::class.java,
    WatchFaceWeatherComplicationProviderService::class.java,
)

private val WaterColors = listOf(Color(0xFFBFE3FF), Color(0xFF5ACAF5), Color(0xFF1A70F3))

/** Watch faces accept seven colors at most in a range. */
private val UvColors = getUvIndexGradientList().filterIndexed { index, _ -> index % 2 == 0 }

private fun percentRange(value: Double) = ComplicationRange(value.toFloat(), 0f, 100f, WaterColors)

/** From the low to the high of the day. Stretched when the temperature is already outside of the forecast. */
private fun temperatureRange(weather: WatchWeather, moment: WeatherMoment): ComplicationRange {
    val day = weather.dayAt(moment.time)
    val low = min(day?.minTemperature ?: weather.location.lowestTemperature, moment.temperature)
    val high = max(day?.maxTemperature ?: weather.location.maxTemperature, moment.temperature)
    val unit = weather.settings.temperaturePreference
    return ComplicationRange(
        value = moment.temperature.inUnit(unit).toFloat(),
        min = low.inUnit(unit).toFloat(),
        max = max(high, low + 1).inUnit(unit).toFloat(),
        colors = getTemperatureGradient(low, high, weather.hours).take(7),
    )
}

// The class names below are saved by watch faces that already use them, so they can't change.

open class CurrentWeatherComplicationProviderService : WeatherComplicationService(section = null) {
    override fun contentAt(context: Context, weather: WatchWeather, moment: WeatherMoment): ComplicationContent {
        val temperature = moment.temperature.toTemperatureString(weather.settings.temperaturePreference)
        val condition = context.getString(moment.condition.getString(moment.isDaylight))
        return ComplicationContent(
            text = temperature,
            description = "${weather.cityName}, $temperature, $condition",
            icon = moment.condition.monochromeIcon(moment.isDaylight),
            colorIcon = moment.condition.getStaticIcon(moment.isDaylight),
            longText = "$temperature $condition",
            longTitle = weather.cityName,
            range = temperatureRange(weather, moment),
        )
    }
}

/**
 * Current weather with the low and high of the day, for our own watch face. It fills the whole screen there, so it
 * doesn't open the app when touched, the watch face does that itself.
 */
class WatchFaceWeatherComplicationProviderService : CurrentWeatherComplicationProviderService() {
    override val opensApp = false

    /** The watch face hides the low and high when they are the same. */
    override val unavailableRange = ComplicationRange(0f, 0f, 0f, listOf(Color.Gray, Color.Gray))
}

class HighLowComplicationProviderService : WeatherComplicationService(WearDetailSection.Daily) {
    /** Watch faces print both ends of the range, and made up ones would look like real temperatures. */
    override fun unavailableData(type: ComplicationType): ComplicationData? =
        if (type == ComplicationType.RANGED_VALUE) NoDataComplicationData() else super.unavailableData(type)

    override fun contentAt(context: Context, weather: WatchWeather, moment: WeatherMoment): ComplicationContent {
        val day = weather.dayAt(moment.time)
        val unit = weather.settings.temperaturePreference
        val high = (day?.maxTemperature ?: weather.location.maxTemperature).toTemperatureString(unit)
        val low = (day?.minTemperature ?: weather.location.lowestTemperature).toTemperatureString(unit)
        val sentence = context.getString(R.string.surface_high_low, high, low)
        return ComplicationContent(
            text = "$high $low",
            description = sentence,
            icon = R.drawable.ic_mono_thermometer,
            longText = sentence,
            longTitle = weather.cityName,
            range = temperatureRange(weather, moment),
        )
    }
}

class PrecipitationChanceComplicationProviderService : WeatherComplicationService(WearDetailSection.Precipitation) {
    override fun contentAt(context: Context, weather: WatchWeather, moment: WeatherMoment): ComplicationContent {
        val chance = moment.precipitationProbability.percentageString()
        val isSnow = weather.location.precipitationType == PrecipitationType.Snow
        return ComplicationContent(
            text = chance,
            description = context.getString(DomainR.string.chance_of_precipitation, chance),
            icon = if (isSnow) R.drawable.ic_mono_snow else R.drawable.ic_mono_umbrella,
            longText = chance,
            longTitle = context.getString(DomainR.string.chance_of_precipitation_title),
            range = percentRange(moment.precipitationProbability),
        )
    }
}

class UvIndexComplicationProviderService : WeatherComplicationService(WearDetailSection.UvIndex) {
    override fun contentAt(context: Context, weather: WatchWeather, moment: WeatherMoment): ComplicationContent {
        val index = moment.uvIndex.roundToInt()
        val name = context.getString(DomainR.string.uv_index)
        val level = context.getString(index.coerceAtMost(10).uvIndexStringRes())
        return ComplicationContent(
            text = index.toString(),
            description = "$name $index, $level",
            icon = R.drawable.ic_mono_sunny,
            title = context.getString(R.string.surface_uv),
            longText = "$index, $level",
            longTitle = name,
            range = ComplicationRange(moment.uvIndex.toFloat(), 0f, 11f, UvColors),
        )
    }
}

class WindComplicationProviderService : WeatherComplicationService(WearDetailSection.Wind) {
    override fun contentAt(context: Context, weather: WatchWeather, moment: WeatherMoment): ComplicationContent {
        val speed = moment.windSpeed.convertSpeed(weather.settings.windUnitPreference)
        val unit = context.getString(weather.settings.windUnitPreference.label)
        val name = context.getString(DomainR.string.wind)
        return ComplicationContent(
            text = speed,
            description = "$name $speed $unit",
            icon = R.drawable.ic_mono_wind,
            title = unit,
            longText = "$speed $unit",
            longTitle = name,
        )
    }
}

class HumidityComplicationProviderService : WeatherComplicationService(WearDetailSection.Humidity) {
    override fun contentAt(context: Context, weather: WatchWeather, moment: WeatherMoment): ComplicationContent {
        val humidity = moment.humidity.percentageString()
        val name = context.getString(DomainR.string.humidity)
        return ComplicationContent(
            text = humidity,
            description = "$name $humidity",
            icon = R.drawable.ic_mono_humidity,
            longTitle = name,
            range = percentRange(moment.humidity),
        )
    }
}

class SunComplicationProviderService : WeatherComplicationService(WearDetailSection.Sun) {
    override fun contentAt(context: Context, weather: WatchWeather, moment: WeatherMoment): ComplicationContent? {
        val event = weather.sunEventAfter(moment.time) ?: return null
        val time = event.time.shortTime(context)
        val name = context.getString(if (event.isSunrise) DomainR.string.sunrise else DomainR.string.sunset)
        return ComplicationContent(
            text = time,
            description = "$name $time",
            icon = R.drawable.ic_mono_sunset,
            longTitle = name,
        )
    }
}

class AirQualityComplicationProviderService : WeatherComplicationService(WearDetailSection.AirQuality) {
    override fun contentAt(context: Context, weather: WatchWeather, moment: WeatherMoment): ComplicationContent? {
        val level = weather.location.airQuality?.level ?: return null
        val name = context.getString(DomainR.string.air_quality)
        val value = context.getString(level.title)
        return ComplicationContent(
            text = value,
            description = "$name: $value",
            icon = R.drawable.ic_mono_air_quality,
            longTitle = name,
            range = ComplicationRange(
                value = level.ordinal + 1f,
                min = 0f,
                max = AirQualityLevel.entries.size.toFloat(),
                colors = AirQualityLevel.entries.map { it.color },
            ),
        )
    }
}
