package com.rodrigmatrix.weatheryou.presentation.map

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector
import com.rodrigmatrix.weatheryou.R
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WindUnitPreference
import kotlin.math.ln
import kotlin.math.roundToInt

/** A kind of weather the map can show. Stored map values go from 0 to 255 and mean different things per layer. */
internal enum class MapLayer(
    @StringRes val label: Int,
    @StringRes val cardTitle: Int,
    val icon: ImageVector,
    val assetName: String,
    val hoursPerFrame: Int,
    val palette: MapPalette,
) {
    Precipitation(
        R.string.weather_map_precipitation,
        R.string.weather_map_card_precipitation,
        Icons.Rounded.WaterDrop,
        "rain",
        1,
        MapPalettes.precipitation,
    ),
    Temperature(
        R.string.weather_map_temperature,
        R.string.weather_map_card_temperature,
        Icons.Rounded.Thermostat,
        "temperature",
        3,
        MapPalettes.temperature,
    ),
    Wind(
        R.string.weather_map_wind,
        R.string.weather_map_card_wind,
        Icons.Rounded.Air,
        "wind",
        3,
        MapPalettes.wind,
    ),
    AirQuality(
        R.string.weather_map_air_quality,
        R.string.weather_map_card_air_quality,
        Icons.Rounded.Grain,
        "air",
        3,
        MapPalettes.airQuality,
    ),
}

/** Converts between stored map values and real units. */
internal object MapValues {
    private const val HEAVIEST_RAIN = 50.0

    fun fromRain(millimetresPerHour: Double) =
        (255 * ln(1 + millimetresPerHour / 0.1) / ln(1 + HEAVIEST_RAIN / 0.1)).toFloat()

    fun fromCelsius(celsius: Double) = ((celsius + 65) * 2).toFloat()

    fun toCelsius(value: Float) = value / 2.0 - 65

    fun fromKmh(kmh: Double) = (kmh / 3.6 * 5).toFloat()

    fun toKmh(value: Float) = value / 5.0 * 3.6

    fun fromAqi(aqi: Double) = (aqi / 2).toFloat()

    fun toAqi(value: Float) = (value * 2).roundToInt()

    fun kmhIn(kmh: Double, unit: WindUnitPreference) = when (unit) {
        WindUnitPreference.KPH -> kmh
        WindUnitPreference.MPH -> kmh * 0.621371
        WindUnitPreference.MS -> kmh / 3.6
        WindUnitPreference.KN -> kmh / 1.852
    }.roundToInt()

    fun degrees(celsius: Double, unit: TemperaturePreference) = when (unit) {
        TemperaturePreference.METRIC -> celsius
        TemperaturePreference.IMPERIAL -> celsius * 1.8 + 32
        TemperaturePreference.KELVIN -> celsius + 273.15
    }.roundToInt().toString() + "\u00B0"
}