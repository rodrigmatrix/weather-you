package com.rodrigmatrix.weatheryou.wearos.tiles

import androidx.annotation.DrawableRes
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.DimensionBuilders.weight
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_END
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_START
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.LayoutElementBuilders.VERTICAL_ALIGN_BOTTOM
import androidx.wear.protolayout.LayoutElementBuilders.VERTICAL_ALIGN_CENTER
import androidx.wear.protolayout.layout.box
import androidx.wear.protolayout.layout.column
import androidx.wear.protolayout.layout.row
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.material3.Typography
import androidx.wear.protolayout.material3.card
import androidx.wear.protolayout.material3.primaryLayout
import androidx.wear.protolayout.material3.text
import androidx.wear.protolayout.material3.textEdgeButton
import androidx.wear.protolayout.modifiers.LayoutModifier
import androidx.wear.protolayout.modifiers.background
import androidx.wear.protolayout.modifiers.clickable
import androidx.wear.protolayout.modifiers.clip
import androidx.wear.protolayout.modifiers.contentDescription
import androidx.wear.protolayout.modifiers.padding
import androidx.wear.protolayout.types.layoutString
import com.rodrigmatrix.weatheryou.components.airquality.level
import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.core.extensions.convertSpeed
import com.rodrigmatrix.weatheryou.core.extensions.getDayString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.toTemperatureString
import com.rodrigmatrix.weatheryou.wearos.R
import com.rodrigmatrix.weatheryou.wearos.presentation.details.WearDetailSection
import com.rodrigmatrix.weatheryou.wearos.surfaces.WatchWeather
import com.rodrigmatrix.weatheryou.wearos.surfaces.label
import com.rodrigmatrix.weatheryou.wearos.surfaces.shortHour
import kotlin.math.roundToInt
import com.rodrigmatrix.weatheryou.domain.R as DomainR

/** The weather right now. */
class CurrentWeatherTileService : WeatherTileService() {
    override fun MaterialScope.weatherLayout(weather: WatchWeather): LayoutElement {
        val current = weather.current
        val unit = weather.settings.temperaturePreference
        val today = weather.dayAt(weather.now)
        val high = (today?.maxTemperature ?: weather.location.maxTemperature).toTemperatureString(unit)
        val low = (today?.minTemperature ?: weather.location.lowestTemperature).toTemperatureString(unit)
        return primaryLayout(
            titleSlot = { text(weather.cityName.layoutString) },
            mainSlot = {
                column(
                    row(
                        weatherImage(current.condition.getStaticIcon(current.isDaylight), if (isLargeScreen) 56f else 46f),
                        horizontalSpace(6f),
                        text(
                            text = current.temperature.toTemperatureString(unit).layoutString,
                            typography = if (isLargeScreen) Typography.NUMERAL_LARGE else Typography.NUMERAL_MEDIUM,
                            color = colorScheme.onSurface,
                        ),
                        verticalAlignment = VERTICAL_ALIGN_CENTER,
                    ),
                    text(
                        text = getString(current.condition.getString(current.isDaylight)).layoutString,
                        typography = Typography.TITLE_MEDIUM,
                        color = colorScheme.onSurface,
                    ),
                    verticalSpace(2f),
                    row(
                        weatherImage(R.drawable.ic_arrow_upward, 14f, colorScheme.tertiary),
                        horizontalSpace(2f),
                        text(high.layoutString, typography = Typography.BODY_MEDIUM, color = colorScheme.onSurfaceVariant),
                        horizontalSpace(10f),
                        weatherImage(R.drawable.ic_arrow_downward, 14f, colorScheme.primary),
                        horizontalSpace(2f),
                        text(low.layoutString, typography = Typography.BODY_MEDIUM, color = colorScheme.onSurfaceVariant),
                        verticalAlignment = VERTICAL_ALIGN_CENTER,
                        modifier = LayoutModifier.contentDescription(getString(R.string.surface_high_low, high, low)),
                    ),
                    width = expand(),
                    height = expand(),
                    horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
                    modifier = LayoutModifier.clickable(open()),
                )
            },
            bottomSlot = {
                textEdgeButton(onClick = open(WearDetailSection.Hourly)) {
                    text(getString(R.string.watch_hourly).layoutString)
                }
            },
        )
    }
}

/** The next four hours, five on a large watch. */
class HourlyTileService : WeatherTileService() {
    override fun MaterialScope.weatherLayout(weather: WatchWeather): LayoutElement {
        val unit = weather.settings.temperaturePreference
        val columns = weather.hours.take(if (isLargeScreen) 5 else 4).map { hour ->
            column(
                text(
                    text = hour.dateTime.shortHour(this@HourlyTileService).layoutString,
                    typography = Typography.BODY_SMALL,
                    color = colorScheme.onSurfaceVariant,
                ),
                verticalSpace(4f),
                weatherImage(hour.weatherCondition.getStaticIcon(hour.isDaylight), 28f),
                verticalSpace(4f),
                text(
                    text = hour.temperature.toTemperatureString(unit).layoutString,
                    typography = Typography.TITLE_MEDIUM,
                    color = colorScheme.onSurface,
                ),
                verticalSpace(2f),
                text(
                    text = hour.precipitationProbability.percentageString().layoutString,
                    typography = Typography.BODY_EXTRA_SMALL,
                    color = colorScheme.primary,
                ),
                width = weight(1f),
                horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
            )
        }
        return primaryLayout(
            titleSlot = { text(weather.cityName.layoutString) },
            mainSlot = {
                card(
                    onClick = open(WearDetailSection.Hourly),
                    width = expand(),
                    height = expand(),
                    modifier = LayoutModifier.background(colorScheme.surfaceContainer).clip(shapes.extraLarge),
                    contentPadding = padding(horizontal = 12f, vertical = 6f),
                ) { row(*columns.toTypedArray(), width = expand(), verticalAlignment = VERTICAL_ALIGN_CENTER) }
            },
        )
    }
}

/** Today and the next days. */
class DailyTileService : WeatherTileService() {
    override fun MaterialScope.weatherLayout(weather: WatchWeather): LayoutElement {
        val unit = weather.settings.temperaturePreference
        val rows = weather.days.take(if (isLargeScreen) 4 else 3).mapIndexed { index, day ->
            row(
                box(
                    text(
                        text = (if (index == 0) getString(DomainR.string.today) else day.dateTime.getDayString()).layoutString,
                        typography = Typography.LABEL_MEDIUM,
                        color = colorScheme.onSurface,
                    ),
                    width = weight(1.4f),
                    horizontalAlignment = HORIZONTAL_ALIGN_START,
                ),
                weatherImage(day.weatherCondition.getStaticIcon(isDaylight = true), 24f),
                temperatureCell(day.maxTemperature.toTemperatureString(unit), isHigh = true),
                temperatureCell(day.minTemperature.toTemperatureString(unit), isHigh = false),
                width = expand(),
                height = weight(1f),
                verticalAlignment = VERTICAL_ALIGN_CENTER,
            )
        }
        return primaryLayout(
            titleSlot = { text(weather.cityName.layoutString) },
            mainSlot = {
                card(
                    onClick = open(WearDetailSection.Daily),
                    width = expand(),
                    height = expand(),
                    modifier = LayoutModifier.background(colorScheme.surfaceContainer).clip(shapes.extraLarge),
                    contentPadding = padding(horizontal = 9f, vertical = 6f),
                ) { column(*rows.toTypedArray(), width = expand(), height = expand()) }
            },
        )
    }

    private fun MaterialScope.temperatureCell(value: String, isHigh: Boolean) = box(
        text(
            text = value.layoutString,
            typography = Typography.LABEL_MEDIUM,
            color = if (isHigh) colorScheme.onSurface else colorScheme.onSurfaceVariant,
        ),
        width = weight(1f),
        horizontalAlignment = HORIZONTAL_ALIGN_END,
    )
}

/** The chance of precipitation over the next twelve hours. */
class PrecipitationTileService : WeatherTileService() {
    override fun MaterialScope.weatherLayout(weather: WatchWeather): LayoutElement {
        val hours = weather.hours.take(12)
        val peak = hours.maxByOrNull { it.precipitationProbability }
        val chartHeight = if (isLargeScreen) 58f else 44f
        val barWidth = dp(if (isLargeScreen) 9f else 7f)
        val bars = hours.map { hour ->
            box(
                // The full height is 100%, so a dry day still reads as a chart.
                box(
                    width = barWidth,
                    height = expand(),
                    modifier = LayoutModifier.background(colorScheme.surfaceContainer).clip(5f),
                ),
                box(
                    width = barWidth,
                    height = dp((chartHeight * hour.precipitationProbability / 100).toFloat().coerceIn(4f, chartHeight)),
                    modifier = LayoutModifier
                        .background(if (hour === peak) colorScheme.primary else colorScheme.secondaryDim)
                        .clip(5f),
                ),
                width = weight(1f),
                height = expand(),
                verticalAlignment = VERTICAL_ALIGN_BOTTOM,
            )
        }
        val labels = listOfNotNull(hours.firstOrNull(), hours.getOrNull(6), hours.lastOrNull()).mapIndexed { index, hour ->
            box(
                text(
                    text = hour.dateTime.shortHour(this@PrecipitationTileService).layoutString,
                    typography = Typography.BODY_EXTRA_SMALL,
                    color = colorScheme.onSurfaceVariant,
                ),
                width = weight(1f),
                horizontalAlignment = when (index) {
                    0 -> HORIZONTAL_ALIGN_START
                    1 -> HORIZONTAL_ALIGN_CENTER
                    else -> HORIZONTAL_ALIGN_END
                },
            )
        }
        val isDry = peak == null || peak.precipitationProbability < DRY_BELOW
        val headline = if (isDry) {
            getString(R.string.tile_precipitation_dry)
        } else {
            getString(
                R.string.tile_precipitation_peak,
                peak.precipitationProbability.percentageString(),
                peak.dateTime.shortHour(this@PrecipitationTileService),
            )
        }
        return primaryLayout(
            titleSlot = { text(getString(DomainR.string.precipitation).layoutString) },
            mainSlot = {
                column(
                    text(
                        text = headline.layoutString,
                        typography = Typography.TITLE_MEDIUM,
                        color = colorScheme.onSurface,
                    ),
                    verticalSpace(8f),
                    row(*bars.toTypedArray(), width = expand(), height = dp(chartHeight)),
                    verticalSpace(4f),
                    row(*labels.toTypedArray(), width = expand()),
                    width = expand(),
                    horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
                    modifier = LayoutModifier.clickable(open(WearDetailSection.Precipitation)),
                )
            },
        )
    }

    private companion object {
        const val DRY_BELOW = 10
    }
}

/** Wind, humidity, UV index and air quality. Each opens its own page. */
class ConditionsTileService : WeatherTileService() {
    override fun MaterialScope.weatherLayout(weather: WatchWeather): LayoutElement {
        val current = weather.current
        val wind = weather.settings.windUnitPreference
        val uv = current.uvIndex.roundToInt()
        val airQuality = weather.location.airQuality?.level
        return primaryLayout(
            titleSlot = { text(weather.cityName.layoutString) },
            mainSlot = {
                column(
                    row(
                        metric(
                            R.drawable.ic_mono_wind, DomainR.string.wind, WearDetailSection.Wind,
                            "${current.windSpeed.convertSpeed(wind)} ${getString(wind.label)}",
                        ),
                        horizontalSpace(4f),
                        metric(
                            R.drawable.ic_mono_humidity, DomainR.string.humidity, WearDetailSection.Humidity,
                            current.humidity.percentageString(),
                        ),
                        width = expand(),
                        height = weight(1f),
                    ),
                    verticalSpace(4f),
                    row(
                        metric(
                            R.drawable.ic_mono_sunny, DomainR.string.uv_index, WearDetailSection.UvIndex,
                            "${getString(R.string.surface_uv)} $uv",
                        ),
                        horizontalSpace(4f),
                        if (airQuality != null) {
                            metric(
                                R.drawable.ic_mono_air_quality, DomainR.string.air_quality, WearDetailSection.AirQuality,
                                getString(airQuality.title),
                            )
                        } else {
                            metric(
                                R.drawable.ic_mono_umbrella, DomainR.string.precipitation, WearDetailSection.Precipitation,
                                current.precipitationProbability.percentageString(),
                            )
                        },
                        width = expand(),
                        height = weight(1f),
                    ),
                    width = expand(),
                    height = expand(),
                )
            },
        )
    }

    private fun MaterialScope.metric(
        @DrawableRes icon: Int,
        name: Int,
        section: WearDetailSection,
        value: String,
    ) = card(
        onClick = open(section),
        width = weight(1f),
        height = expand(),
        modifier = LayoutModifier
            .background(colorScheme.surfaceContainer)
            .clip(shapes.large)
            .contentDescription("${getString(name)}, $value"),
    ) {
        column(
            weatherImage(icon, 22f, colorScheme.primary),
            verticalSpace(3f),
            text(value.layoutString, typography = Typography.LABEL_MEDIUM, color = colorScheme.onSurface),
            horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
        )
    }
}
