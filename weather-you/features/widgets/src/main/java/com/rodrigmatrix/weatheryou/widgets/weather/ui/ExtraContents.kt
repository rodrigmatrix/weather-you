package com.rodrigmatrix.weatheryou.widgets.weather.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.absolutePadding
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.unit.ColorProvider
import com.rodrigmatrix.weatheryou.components.extensions.getGradientList
import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.R
import com.rodrigmatrix.weatheryou.widgets.weather.ShapeStyle
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetLook
import com.rodrigmatrix.weatheryou.widgets.weather.utils.Headline
import com.rodrigmatrix.weatheryou.widgets.weather.utils.TomorrowTrend
import com.rodrigmatrix.weatheryou.widgets.weather.utils.Trend
import com.rodrigmatrix.weatheryou.widgets.weather.utils.headline
import com.rodrigmatrix.weatheryou.widgets.weather.utils.localNow
import com.rodrigmatrix.weatheryou.widgets.weather.utils.nextHours
import com.rodrigmatrix.weatheryou.widgets.weather.utils.tomorrowTrend
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.weathericons.R as IconsR

private const val HOURS_PER_LABEL = 4
private const val HIGH_CHANCE = 50.0

/** The chance of rain for the next twelve hours. */
@Composable
internal fun RainContent(weather: WeatherLocation) {
    val context = LocalContext.current
    val colors = LocalWidgetColors.current
    val size = LocalSize.current
    val now = weather.localNow()
    val hours = weather.nextHours(now)
    val headline = weather.headline(now)
    val isNarrow = size.width < Narrow
    val title = when {
        headline !is Headline.Condition -> headlineText(headline, weather)
        hours.isNotEmpty() && hours.all { it.precipitationProbability >= HIGH_CHANCE } ->
            context.getString(R.string.widget_rain_all_day)
        else -> context.getString(R.string.widget_no_rain)
    }
    Column(
        verticalAlignment = Alignment.CenterVertically,
        modifier = GlanceModifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = GlanceModifier.fillMaxWidth()) {
            Column(GlanceModifier.defaultWeight()) {
                WidgetText(title, if (isNarrow) 15f else 18f)
                val peak = hours.maxByOrNull { it.precipitationProbability }
                val chance = peak?.takeIf { it.precipitationProbability >= 1 }?.let {
                    context.getString(
                        R.string.widget_chance_at,
                        it.precipitationProbability.percentageString(),
                        it.dateTime.shortTime(context),
                    )
                }
                val detail = listOfNotNull(chance, weather.shortName.takeUnless { isNarrow && chance != null })
                WidgetText(detail.joinToString(), 13f, color = colors.muted, weight = FontWeight.Medium)
            }
            if (!isNarrow) {
                Image(ImageProvider(IconsR.drawable.ic_weather_rainyday), null, GlanceModifier.size(40.dp))
            }
        }
        if (size.height >= OneRow) {
            Spacer(GlanceModifier.height(8.dp))
            val barSpace = (size.height - 24.dp - 44.dp - 8.dp - 20.dp).coerceIn(24.dp, 160.dp)
            Row(GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.Bottom) {
                hours.take(if (isNarrow) HOURS_PER_LABEL * 2 else hours.size).chunked(HOURS_PER_LABEL).forEach { group ->
                    Column(GlanceModifier.defaultWeight(), verticalAlignment = Alignment.Bottom) {
                        Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                            group.forEach { hour ->
                                val chance = hour.precipitationProbability.coerceIn(0.0, 100.0)
                                val height = (barSpace * (chance / 100).toFloat()).coerceAtLeast(9.dp)
                                Box(GlanceModifier.defaultWeight().padding(horizontal = 2.dp)) {
                                    Box(
                                        GlanceModifier.fillMaxWidth().height(height).bar(
                                            color = colors.accent.takeIf { chance >= HIGH_CHANCE },
                                        ),
                                    ) {}
                                }
                            }
                            // Keeps the bars the same width when the last group is short.
                            repeat(HOURS_PER_LABEL - group.size) { Spacer(GlanceModifier.defaultWeight()) }
                        }
                        WidgetText(
                            group.first().dateTime.shortTime(context),
                            12f,
                            GlanceModifier.padding(start = 2.dp),
                            color = colors.muted,
                            weight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

/** Icon and temperature in the chosen shape, with the city for people who want it. */
@Composable
internal fun ShapeContent(
    weather: WeatherLocation,
    look: WidgetLook,
    style: ShapeStyle,
    onClick: Action,
    /** False in the widget settings, which draw the outline themselves to animate it. */
    drawsShape: Boolean = true,
) {
    val context = LocalContext.current
    val size = LocalSize.current
    val side = min(size.width, size.height)
    val pixels = side.value.toPx(context.resources.displayMetrics.density).coerceAtMost(600)
    val colors = LocalWidgetColors.current
    val shape = style.shape
    val showsCity = style.showsCity && side >= 110.dp
    val fit = shape.fit(showsCity)
    val scale = side / 153.dp * fit.scale
    val temperature = weather.currentWeather.temperatureString()
    val temperatureSize = 40f * scale * if (temperature.length > SHORT_TEMPERATURE) 0.82f else 1f
    val citySize = (12f * scale).coerceIn(10f, 18f)

    // Icons and letters have uneven empty space around them. What people see goes in the middle, not the boxes.
    val icon = iconInk(context, weather.currentCondition.getStaticIcon(weather.isDaylight))
    val iconSize = min(44.dp * scale, side * (IconLine.bottom * fit.scale / (icon.bottom - icon.top)))
    val temperatureLetters = textLine(context, textSize(temperatureSize))
    val cityLetters = textLine(context, textSize(citySize))
    val iconGap = side * (IconLine.bottom * fit.scale) - iconSize * (icon.bottom - icon.top)
    val lastLine = if (showsCity) CityLine else TemperatureLine
    // How far something [share] below the top of the content is from the middle of the shape.
    fun down(share: Float) = side * (fit.y - 0.5f + (share - lastLine.bottom / 2) * fit.scale) - iconGap / 2
    val right = side * (fit.x - 0.5f)
    Box(GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(GlanceModifier.size(side).clickable(onClick), contentAlignment = Alignment.Center) {
            if (!drawsShape) {
                Spacer(GlanceModifier.fillMaxSize())
            } else if (look == WidgetLook.Sky) {
                Image(ImageProvider(shapeBitmap(shape, pixels, weather.getGradientList())), null, GlanceModifier.fillMaxSize())
            } else {
                Image(
                    provider = ImageProvider(shapeBitmap(shape, pixels)),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(shapeColor),
                    modifier = GlanceModifier.fillMaxSize(),
                )
            }
            Box(
                GlanceModifier.moved(
                    right = right + iconSize * (0.5f - (icon.left + icon.right) / 2),
                    down = down(IconLine.bottom) + iconSize * (0.5f - icon.bottom),
                ),
            ) {
                ConditionIcon(weather, iconSize)
            }
            WidgetText(
                temperature,
                temperatureSize,
                GlanceModifier.moved(
                    right = right + temperatureLetters.degreeWidth * DEGREE_OUTSIDE,
                    down = down(TemperatureLine.bottom) + temperatureLetters.height / 2 - temperatureLetters.baseline,
                ),
            )
            if (showsCity) {
                Box(GlanceModifier.moved(right, down(CityLine.bottom) + cityLetters.height / 2 - cityLetters.baseline)) {
                    Box(GlanceModifier.width(side * (CityLine.width * fit.scale + 0.04f).coerceAtLeast(SHORTEST_CITY)), contentAlignment = Alignment.Center) {
                        WidgetText(weather.shortName, citySize, color = colors.muted)
                    }
                }
            }
        }
    }
}

/** Keeps short names whole in shapes with little room, where the text cannot get any smaller. */
private const val SHORTEST_CITY = 0.42f

/** The degree sign is light, so the number looks centered when the sign hangs out a little. */
private const val DEGREE_OUTSIDE = 0.2f

/** "21°" and "-5°". Longer ones are drawn smaller. */
private const val SHORT_TEMPERATURE = 3

/** Moves something that is centered in its parent. Shapes do not flip in Arabic, so this does not either. */
private fun GlanceModifier.moved(right: Dp, down: Dp) = absolutePadding(
    left = (right * 2).coerceAtLeast(0.dp),
    right = (right * -2).coerceAtLeast(0.dp),
    top = (down * 2).coerceAtLeast(0.dp),
    bottom = (down * -2).coerceAtLeast(0.dp),
)

/** Today's high next to tomorrow's. */
@Composable
internal fun TomorrowContent(weather: WeatherLocation) {
    val context = LocalContext.current
    val colors = LocalWidgetColors.current
    val size = LocalSize.current
    val trend = weather.tomorrowTrend(weather.localNow())
    if (trend == null) {
        Message(context.getString(R.string.widget_no_data))
        return
    }
    val isNarrow = size.width < Narrow
    Column(
        verticalAlignment = Alignment.CenterVertically,
        modifier = GlanceModifier.fillMaxSize().padding(horizontal = if (isNarrow) 12.dp else 16.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = GlanceModifier.fillMaxWidth()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = GlanceModifier
                    .size(if (isNarrow) 34.dp else 44.dp)
                    .tinted(
                        shape = if (trend.trend == Trend.Similar && colors.seeThrough) R.drawable.widget_circle_soft else R.drawable.widget_circle,
                        color = trend.trend.container,
                    ),
            ) {
                Image(
                    provider = ImageProvider(trend.trend.icon),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(trend.trend.onContainer),
                    modifier = GlanceModifier.size(if (isNarrow) 22.dp else 27.dp),
                )
            }
            Spacer(GlanceModifier.width(if (isNarrow) 6.dp else 10.dp))
            Column(GlanceModifier.defaultWeight()) {
                if (isNarrow) {
                    WidgetText(
                        context.getString(
                            when (trend.trend) {
                                Trend.Warmer -> R.string.widget_warmer
                                Trend.Cooler -> R.string.widget_cooler
                                Trend.Similar -> R.string.widget_similar
                            },
                        ),
                        15f,
                    )
                } else {
                    WidgetText(trend.trend.title(), 18f)
                    WidgetText(difference(trend), 13f, color = colors.muted, weight = FontWeight.Medium)
                }
            }
        }
        if (size.height >= OneRow) {
            Spacer(GlanceModifier.defaultWeight())
            val space = size.width - if (isNarrow) 24.dp else 32.dp
            HighBar(context.getString(DomainR.string.today), trend.today, trend, space, isNarrow, isTomorrow = false)
            Spacer(GlanceModifier.height(6.dp))
            HighBar(context.getString(DomainR.string.tomorrow), trend.tomorrow, trend, space, isNarrow, isTomorrow = true)
            Spacer(GlanceModifier.defaultWeight())
        }
    }
}

@Composable
private fun difference(trend: TomorrowTrend): String {
    val preference = WeatherYouAppState.appSettings.temperaturePreference
    // The difference between the rounded numbers on screen, so the sentence always adds up.
    val degrees = trend.tomorrow.shown(preference) - trend.today.shown(preference)
    val text = when {
        degrees > 0 -> R.string.widget_high_more
        degrees < 0 -> R.string.widget_high_less
        else -> R.string.widget_high_same
    }
    return LocalContext.current.getString(text, "${abs(degrees)}°")
}

private fun Double.shown(preference: TemperaturePreference): Int = when (preference) {
    TemperaturePreference.METRIC -> roundToInt()
    TemperaturePreference.IMPERIAL -> (this * 1.8 + 32).roundToInt()
    TemperaturePreference.KELVIN -> (this + 273.15).roundToInt()
}

/** A bar in [color], or a quiet one without. */
@Composable
private fun GlanceModifier.bar(color: ColorProvider?): GlanceModifier {
    val colors = LocalWidgetColors.current
    val isQuiet = color == null && colors.seeThrough
    return tinted(if (isQuiet) R.drawable.widget_tile_medium else R.drawable.widget_tile, color ?: colors.bar)
}

@Composable
private fun HighBar(label: String, high: Double, trend: TomorrowTrend, space: Dp, isNarrow: Boolean, isTomorrow: Boolean) {
    val colors = LocalWidgetColors.current
    val labelWidth = if (isNarrow) 0.dp else 84.dp
    val longest = (space - labelWidth - 44.dp).coerceAtLeast(30.dp)
    // Starts ten degrees under the cooler day, so a few degrees are easy to see.
    val start = min(trend.today, trend.tomorrow) - 10
    val share = ((high - start) / (max(trend.today, trend.tomorrow) - start)).toFloat()
    val color = if (isTomorrow && trend.trend != Trend.Similar) trend.trend.container else null
    Row(verticalAlignment = Alignment.CenterVertically, modifier = GlanceModifier.fillMaxWidth()) {
        if (!isNarrow) WidgetText(label, 14f, GlanceModifier.width(labelWidth))
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = GlanceModifier.width(longest * share).height(24.dp).bar(color),
        ) {
            if (isNarrow) {
                WidgetText(
                    label,
                    12f,
                    GlanceModifier.padding(start = 8.dp),
                    color = if (isTomorrow) trend.trend.onContainer else colors.content,
                )
            }
        }
        Spacer(GlanceModifier.defaultWeight())
        WidgetText(high.temperatureString(), 16f)
    }
}

@Composable
internal fun Message(text: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically,
        modifier = GlanceModifier.fillMaxSize().padding(12.dp),
    ) {
        if (LocalSize.current.height >= OneRow) {
            Image(ImageProvider(IconsR.drawable.ic_weather_partly_cloudy), null, GlanceModifier.size(44.dp))
        }
        WidgetText(text, 14f)
    }
}
