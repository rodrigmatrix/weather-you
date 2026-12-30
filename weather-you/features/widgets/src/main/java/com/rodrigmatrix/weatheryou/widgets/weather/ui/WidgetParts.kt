package com.rodrigmatrix.weatheryou.widgets.weather.ui

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.text.format.DateFormat
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.ConfigurationCompat
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.action.actionSendBroadcast
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.rodrigmatrix.weatheryou.components.extensions.getGradientList
import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.R
import com.rodrigmatrix.weatheryou.widgets.weather.HourTap
import com.rodrigmatrix.weatheryou.widgets.weather.LocalAppWidgetId
import com.rodrigmatrix.weatheryou.widgets.weather.LocalPreviewHour
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetLook
import com.rodrigmatrix.weatheryou.widgets.weather.utils.Headline
import com.rodrigmatrix.weatheryou.widgets.weather.utils.TomorrowTrend
import com.rodrigmatrix.weatheryou.widgets.weather.utils.Trend
import org.joda.time.DateTime
import java.util.Locale
import com.rodrigmatrix.weatheryou.components.R as ComponentsR
import com.rodrigmatrix.weatheryou.domain.R as DomainR

private const val MAX_FONT_SCALE = 1.15f
private const val LONG_LABEL = 7
private val TileWithTemperature = 58.dp
private const val LONG_SENTENCE = 38

/** Arabic lines are taller, so the same height holds slightly smaller text. */
private const val ARABIC_SCALE = 0.88f

/** The list of languages itself needs Android 7. */
internal fun Configuration.locale(): Locale = ConfigurationCompat.getLocales(this)[0] ?: Locale.getDefault()

/** Widgets cannot scroll or grow, so very large system text is capped to what still fits. */
@Composable
internal fun textSize(size: Float): TextUnit {
    val configuration = LocalContext.current.resources.configuration
    val scale = configuration.fontScale
    val script = if (configuration.locale().language == "ar") ARABIC_SCALE else 1f
    return (size * script * scale.coerceAtMost(MAX_FONT_SCALE) / scale).sp
}

@Composable
internal fun WidgetText(
    text: String,
    size: Float,
    modifier: GlanceModifier = GlanceModifier,
    color: ColorProvider = LocalWidgetColors.current.content,
    weight: FontWeight = FontWeight.Bold,
) {
    Text(
        text = text,
        maxLines = 1,
        style = TextStyle(color = color, fontSize = textSize(size), fontWeight = weight),
        modifier = modifier,
    )
}

@Composable
internal fun WidgetBackground(
    look: WidgetLook,
    weather: WeatherLocation?,
    onClick: Action,
    content: @Composable () -> Unit,
) {
    val size = LocalSize.current
    val density = LocalContext.current.resources.displayMetrics.density
    val roundsCorners = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val base = GlanceModifier.fillMaxSize().appWidgetBackground().clickable(onClick)
    val shaped = if (roundsCorners) {
        base.cornerRadius(android.R.dimen.system_app_widget_background_radius)
    } else {
        base
    }
    val modifier = if (look == WidgetLook.Sky && weather != null) {
        val sky = if (roundsCorners) {
            skyBitmap(weather.getGradientList(), 2, size.height.value.toPx(1f), radius = 0f)
        } else {
            skyBitmap(
                weather.getGradientList(),
                size.width.value.toPx(density),
                size.height.value.toPx(density),
                radius = 28 * density,
            )
        }
        shaped.background(ImageProvider(sky), ContentScale.FillBounds)
    } else {
        shaped.background(ImageProvider(R.drawable.widget_background))
    }
    Box(modifier = modifier, contentAlignment = Alignment.Center) { content() }
}

@Composable
internal fun ConditionIcon(weather: WeatherLocation, size: Dp) {
    Image(
        provider = ImageProvider(weather.currentCondition.getStaticIcon(weather.isDaylight)),
        contentDescription = LocalContext.current.getString(weather.currentCondition.getString(weather.isDaylight)),
        modifier = GlanceModifier.size(size),
    )
}

@Composable
internal fun PlaceName(weather: WeatherLocation, size: Float, color: ColorProvider, weight: FontWeight) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (weather.isCurrentLocation) {
            Image(
                provider = ImageProvider(ComponentsR.drawable.ic_my_location),
                contentDescription = LocalContext.current.getString(DomainR.string.current_location),
                colorFilter = ColorFilter.tint(color),
                modifier = GlanceModifier.size(size.dp),
            )
            Spacer(GlanceModifier.width(4.dp))
        }
        WidgetText(weather.shortName, size, color = color, weight = weight)
    }
}

internal val WeatherLocation.shortName get() = name.substringBefore(",")

@Composable
internal fun headlineText(headline: Headline, weather: WeatherLocation): String {
    val context = LocalContext.current
    return when (headline) {
        is Headline.WetFrom -> context.getString(
            if (headline.snow) R.string.widget_snow_from else R.string.widget_rain_from,
            headline.time.shortTime(context),
        )
        is Headline.WetUntil -> context.getString(
            if (headline.snow) R.string.widget_snow_until else R.string.widget_rain_until,
            headline.time.shortTime(context),
        )
        is Headline.Condition -> {
            val condition = context.getString(weather.currentCondition.getString(weather.isDaylight))
            headline.until?.let { context.getString(R.string.widget_until, condition, it.shortTime(context)) } ?: condition
        }
    }
}

internal fun DateTime.shortTime(context: Context): String {
    val locale = context.resources.configuration.locale()
    return toString(if (DateFormat.is24HourFormat(context)) "HH:mm" else "h a", locale)
}

/**
 * The next hours as one joined group with rounder outer corners. Tapping one shows its weather on the widget,
 * and tapping the picked one or the first one goes back to now.
 */
@Composable
internal fun HourTiles(hours: List<WeatherHour>, height: Dp, compact: Boolean, modifier: GlanceModifier = GlanceModifier) {
    val context = LocalContext.current
    val colors = LocalWidgetColors.current
    val preview = LocalPreviewHour.current
    val appWidgetId = LocalAppWidgetId.current
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val views = hourButtons(
            context = context,
            appWidgetId = appWidgetId,
            hours = hours.mapIndexed { index, hour -> HourButton(hour, hourLabel(context, hour, isFirst = index == 0), hour.temperature.temperatureString()) },
            picked = hours.indexOfFirst { preview != null && it.dateTime.isEqual(preview.dateTime) }.coerceAtLeast(0),
            sizes = HourButtonSizes(
                time = textSize(if (compact) 10f else 12f).value,
                temperature = textSize(if (compact) 12f else 14f).value,
                icon = if (compact) 22f else 30f,
                showsTemperature = height >= TileWithTemperature,
            ),
            colors = when {
                !colors.seeThrough -> HourButtonColors.Wallpaper
                colors.isDaylight -> HourButtonColors.Day
                else -> HourButtonColors.Night
            },
        )
        AndroidRemoteViews(views, modifier.height(height))
        return
    }
    Row(modifier.height(height)) {
        hours.forEachIndexed { index, hour ->
            val isPicked = if (preview == null) index == 0 else hour.dateTime.isEqual(preview.dateTime)
            val shape = when {
                isPicked && index > 0 -> R.drawable.widget_tile_round
                isPicked -> R.drawable.widget_tile_first
                index == 0 -> if (colors.seeThrough) R.drawable.widget_tile_first_soft else R.drawable.widget_tile_first
                index == hours.lastIndex -> if (colors.seeThrough) R.drawable.widget_tile_last_soft else R.drawable.widget_tile_last
                else -> if (colors.seeThrough) R.drawable.widget_tile_soft else R.drawable.widget_tile
            }
            val content = if (isPicked) colors.onCurrent else colors.content
            val time = hourLabel(context, hour, isFirst = index == 0)
            Box(
                GlanceModifier
                    .defaultWeight()
                    .fillMaxHeight()
                    .padding(horizontal = 1.5.dp)
                    .clickable(
                        actionSendBroadcast(
                            if (isPicked && index > 0) {
                                HourTap.undoIntent(context, appWidgetId)
                            } else {
                                HourTap.pickIntent(context, appWidgetId, index, hour.takeUnless { index == 0 })
                            },
                        ),
                    ),
            ) {
                Column(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .tinted(shape, if (isPicked) colors.current else colors.tile),
                ) {
                    WidgetText(time, if (compact) 10f else 12f, color = content)
                    Image(
                        provider = ImageProvider(hour.weatherCondition.getStaticIcon(hour.isDaylight)),
                        contentDescription = context.getString(hour.weatherCondition.getString(hour.isDaylight)),
                        modifier = GlanceModifier.size(if (compact) 22.dp else 30.dp),
                    )
                    WidgetText(hour.temperature.temperatureString(), if (compact) 12f else 14f, color = content)
                }
            }
        }
    }
}

private fun hourLabel(context: Context, hour: WeatherHour, isFirst: Boolean): String {
    val now = context.getString(DomainR.string.now)
    return if (isFirst && now.length < LONG_LABEL) now else hour.dateTime.shortTime(context)
}

internal fun GlanceModifier.tinted(@DrawableRes shape: Int, color: ColorProvider) =
    background(ImageProvider(shape), ContentScale.FillBounds, ColorFilter.tint(color))

internal val Trend.container
    @Composable get() = when (this) {
        Trend.Warmer -> LocalWidgetColors.current.warmer
        Trend.Cooler -> LocalWidgetColors.current.cooler
        Trend.Similar -> LocalWidgetColors.current.tile
    }

internal val Trend.onContainer
    @Composable get() = when (this) {
        Trend.Warmer -> LocalWidgetColors.current.onWarmer
        Trend.Cooler -> LocalWidgetColors.current.onCooler
        Trend.Similar -> LocalWidgetColors.current.content
    }

@get:DrawableRes
internal val Trend.icon
    get() = when (this) {
        Trend.Warmer -> ComponentsR.drawable.ic_thermostat_arrow_up
        Trend.Cooler -> ComponentsR.drawable.ic_thermostat_arrow_down
        Trend.Similar -> ComponentsR.drawable.ic_thermostat
    }

@Composable
internal fun Trend.title() = LocalContext.current.getString(
    when (this) {
        Trend.Warmer -> R.string.widget_warmer_tomorrow
        Trend.Cooler -> R.string.widget_cooler_tomorrow
        Trend.Similar -> R.string.widget_similar_tomorrow
    },
)

/** "Warmer tomorrow, high of 21°" on an amber or blue tile. */
@Composable
internal fun TrendTile(trend: TomorrowTrend, height: Dp, size: TrendTileSize, modifier: GlanceModifier = GlanceModifier) {
    val context = LocalContext.current
    val high = trend.tomorrow.temperatureString()
    val content = trend.trend.onContainer
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(height)
            .tinted(R.drawable.widget_tile_round, trend.trend.container)
            .padding(start = if (size == TrendTileSize.Small) 6.dp else 10.dp, end = 12.dp),
    ) {
        Image(
            provider = ImageProvider(trend.trend.icon),
            contentDescription = null,
            colorFilter = ColorFilter.tint(content),
            modifier = GlanceModifier.size(if (size == TrendTileSize.Small) 24.dp else 28.dp),
        )
        Spacer(GlanceModifier.width(if (size == TrendTileSize.Small) 4.dp else 10.dp))
        if (size == TrendTileSize.Line) {
            val sentence = if (trend.trend == Trend.Warmer) DomainR.string.weather_trend_up else DomainR.string.weather_trend_down
            val text = context.getString(sentence, high).takeIf { it.length <= LONG_SENTENCE }
                ?: "${trend.trend.title()}, ${context.getString(R.string.widget_high_of, high)}"
            WidgetText(text, 14f, color = content)
        } else {
            Column {
                val isSmall = size == TrendTileSize.Small
                val title = when {
                    !isSmall -> trend.trend.title()
                    trend.trend == Trend.Warmer -> context.getString(R.string.widget_warmer)
                    else -> context.getString(R.string.widget_cooler)
                }
                WidgetText(title, if (isSmall) 14f else 15f, color = content)
                WidgetText(
                    context.getString(if (isSmall) R.string.widget_high_tomorrow else R.string.widget_high_of, high),
                    12f,
                    color = content,
                    weight = FontWeight.Medium,
                )
            }
        }
    }
}

internal enum class TrendTileSize { Small, Medium, Line }
