package com.rodrigmatrix.weatheryou.wearos.presentation.details

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.rodrigmatrix.weatheryou.components.airquality.level
import com.rodrigmatrix.weatheryou.components.expressive.displayName
import com.rodrigmatrix.weatheryou.components.expressive.illuminationPercent
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.core.extensions.distanceString
import com.rodrigmatrix.weatheryou.core.extensions.getHourWithMinutesString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.precipitationString
import com.rodrigmatrix.weatheryou.core.extensions.pressureString
import com.rodrigmatrix.weatheryou.core.extensions.pressureUnitString
import com.rodrigmatrix.weatheryou.core.extensions.speedString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.core.extensions.windDirectionIndicator
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.wearos.R
import com.rodrigmatrix.weatheryou.wearos.presentation.extension.uvIndexStringRes
import com.rodrigmatrix.weatheryou.wearos.presentation.home.formatShortWatchHour
import org.joda.time.Duration
import kotlin.math.roundToInt

private const val CHART_HOURS = 24
private val AmberColor = Color(0xFFFACC15)
private val TealColor = Color(0xFF5EEAD4)
private val CloudColor = Color(0xFFBAE6FD)

/** What a detail page shows below its title. Empty parts are left out. */
class WearDetailContent(
    val value: String,
    val caption: String? = null,
    val chart: WearChart? = null,
    val facts: List<Pair<String, String>> = emptyList(),
    val days: List<Pair<WeatherDay, String>> = emptyList(),
)

/** Null for the pages that have their own layout, or when the reading is missing. */
@Composable
fun wearDetailContent(section: WearDetailSection, location: WeatherLocation): WearDetailContent? {
    val context = LocalContext.current
    val hours = location.hours.take(CHART_HOURS)
    val today = location.days.firstOrNull()
    val highest = stringResource(R.string.watch_max)
    val lowest = stringResource(R.string.watch_min)

    fun chart(
        color: Color,
        isBars: Boolean = false,
        range: ClosedFloatingPointRange<Float>? = null,
        format: @Composable (Float) -> String,
        value: (WeatherHour) -> Double,
    ) = WearChart(hours.map { value(it).toFloat() }, hours.map { it.dateTime }, color, isBars, range, format)

    return when (section) {
        WearDetailSection.Alerts, WearDetailSection.Hourly, WearDetailSection.Daily -> null

        WearDetailSection.Precipitation -> {
            val peak = hours.maxByOrNull { it.precipitationProbability }?.takeIf { it.precipitationProbability >= 1.0 }
            WearDetailContent(
                value = location.precipitationProbability.percentageString(),
                caption = stringResource(DomainR.string.chance_of_precipitation_title),
                chart = chart(WeatherYouExpressiveTokens.RainBlue, true, 0f..100f, { it.toDouble().percentageString() }) {
                    it.precipitationProbability
                },
                facts = listOfNotNull(
                    today?.let {
                        stringResource(DomainR.string.precipitation_total) to
                            it.precipitationAmount.precipitationString(location.precipitationType)
                    },
                    peak?.let {
                        stringResource(R.string.watch_peak) to
                            "${it.dateTime.formatShortWatchHour(context)}, ${it.precipitationProbability.percentageString()}"
                    },
                ),
                days = location.days.map { it to it.precipitationProbability.percentageString() },
            )
        }

        WearDetailSection.Wind -> WearDetailContent(
            value = location.windSpeed.speedString(),
            caption = location.windDirection.windDirectionIndicator(),
            chart = chart(TealColor, format = { it.toDouble().speedString() }) { it.windSpeed },
            facts = listOfNotNull(
                stringResource(DomainR.string.gusts) to location.windGust.speedString(),
                hours.maxOfOrNull { it.windSpeed }?.let { highest to it.speedString() },
                hours.minOfOrNull { it.windSpeed }?.let { lowest to it.speedString() },
            ),
            days = location.days.map { it to maxOf(it.windSpeedMax, it.windSpeed).speedString() },
        )

        WearDetailSection.Humidity -> WearDetailContent(
            value = location.humidity.percentageString(),
            caption = stringResource(R.string.watch_dew_point_short, location.dewPoint.temperatureString()),
            chart = chart(WeatherYouExpressiveTokens.RainBlue, range = 0f..100f, format = { it.toDouble().percentageString() }) {
                it.humidity
            },
            facts = listOfNotNull(
                stringResource(DomainR.string.dew_point) to location.dewPoint.temperatureString(),
                hours.takeIf { it.isNotEmpty() }?.let { all ->
                    stringResource(R.string.watch_average) to all.map { it.humidity }.average().percentageString()
                },
            ),
        )

        WearDetailSection.FeelsLike -> WearDetailContent(
            value = location.feelsLike.temperatureString(),
            caption = stringResource(DomainR.string.actual_temperature, location.currentWeather.temperatureString()),
            chart = chart(WeatherYouExpressiveTokens.SolarAmber, format = { it.toDouble().temperatureString() }) { it.feelsLike },
            facts = listOfNotNull(
                hours.maxOfOrNull { it.feelsLike }?.let { highest to it.temperatureString() },
                hours.minOfOrNull { it.feelsLike }?.let { lowest to it.temperatureString() },
            ),
        )

        WearDetailSection.UvIndex -> {
            val peak = hours.maxByOrNull { it.uvIndex }?.takeIf { it.uvIndex >= 1.0 }
            WearDetailContent(
                value = location.uvIndex.roundToInt().toString(),
                caption = stringResource(location.uvIndex.roundToInt().coerceIn(0, 10).uvIndexStringRes()),
                chart = chart(AmberColor, true, 0f..11f, { it.roundToInt().toString() }) { it.uvIndex },
                facts = listOfNotNull(
                    peak?.let {
                        stringResource(R.string.watch_peak) to
                            "${it.dateTime.formatShortWatchHour(context)}, ${it.uvIndex.roundToInt()}"
                    },
                ),
                days = location.days
                    .takeIf { days -> days.any { it.maxUvIndex > 0.0 } }.orEmpty()
                    .map { it to it.maxUvIndex.roundToInt().toString() },
            )
        }

        WearDetailSection.CloudCover -> {
            val hasLayers = with(location) { cloudCoverLow > 0.0 || cloudCoverMid > 0.0 || cloudCoverHigh > 0.0 }
            WearDetailContent(
                value = location.cloudCover.percentageString(),
                caption = stringResource(location.currentCondition.getString(location.isDaylight)),
                chart = chart(CloudColor, true, 0f..100f, { it.toDouble().percentageString() }) { it.cloudCover },
                facts = listOfNotNull(
                    hours.minByOrNull { it.cloudCover }?.let {
                        stringResource(DomainR.string.cloud_clearest) to it.dateTime.formatShortWatchHour(context)
                    },
                    hours.maxByOrNull { it.cloudCover }?.let {
                        stringResource(DomainR.string.cloud_cloudiest) to it.dateTime.formatShortWatchHour(context)
                    },
                ) + if (hasLayers) {
                    listOf(
                        stringResource(DomainR.string.cloud_layer_high) to location.cloudCoverHigh.percentageString(),
                        stringResource(DomainR.string.cloud_layer_mid) to location.cloudCoverMid.percentageString(),
                        stringResource(DomainR.string.cloud_layer_low) to location.cloudCoverLow.percentageString(),
                    )
                } else {
                    emptyList()
                },
            )
        }

        WearDetailSection.Visibility -> WearDetailContent(
            value = location.visibility.distanceString(),
            chart = chart(CloudColor, format = { it.toDouble().distanceString() }) { it.visibility },
            facts = listOfNotNull(
                hours.maxOfOrNull { it.visibility }?.let { highest to it.distanceString() },
                hours.minOfOrNull { it.visibility }?.let { lowest to it.distanceString() },
            ),
        )

        WearDetailSection.Pressure -> WearDetailContent(
            value = "${location.pressure.pressureString()} ${location.pressure.pressureUnitString()}",
            caption = stringResource(location.pressureTrend.label),
            chart = chart(PressureColor, format = { it.toDouble().pressureString() }) { it.pressure },
            facts = listOfNotNull(
                hours.maxOfOrNull { it.pressure }?.let { highest to it.pressureString() },
                hours.minOfOrNull { it.pressure }?.let { lowest to it.pressureString() },
            ),
        )

        WearDetailSection.Sun -> {
            val daylight = Duration(location.sunrise, location.sunset).standardMinutes.toInt().coerceAtLeast(0)
            WearDetailContent(
                value = stringResource(DomainR.string.hours_minutes_x_y, daylight / 60, daylight % 60),
                caption = stringResource(R.string.watch_day_length),
                facts = listOfNotNull(
                    today?.let { stringResource(R.string.watch_first_light) to it.sunriseCivil.getHourWithMinutesString(context) },
                    stringResource(DomainR.string.sunrise) to location.sunrise.getHourWithMinutesString(context),
                    stringResource(DomainR.string.sunset) to location.sunset.getHourWithMinutesString(context),
                    today?.let { stringResource(R.string.watch_last_light) to it.sunsetCivil.getHourWithMinutesString(context) },
                ),
            )
        }

        WearDetailSection.Moon -> today?.let { day ->
            WearDetailContent(
                value = day.moonPhase.displayName(),
                caption = stringResource(R.string.watch_illuminated, "${day.moonPhase.illuminationPercent()}%"),
                facts = listOfNotNull(
                    day.moonrise?.let { stringResource(DomainR.string.moonrise) to it.getHourWithMinutesString(context) },
                    day.moonset?.let { stringResource(DomainR.string.moonset) to it.getHourWithMinutesString(context) },
                ),
                days = location.days.map { it to it.moonPhase.displayName() },
            )
        }

        WearDetailSection.AirQuality -> location.airQuality?.let {
            WearDetailContent(value = stringResource(it.level.title), caption = stringResource(it.level.advice))
        }
    }
}

private val PressureColor = Color(0xFFA8C7FA)

internal val PressureTrend.label: Int
    get() = when (this) {
        PressureTrend.Rising -> R.string.watch_rising
        PressureTrend.Falling -> R.string.watch_falling
        PressureTrend.Steady -> R.string.watch_steady
    }
