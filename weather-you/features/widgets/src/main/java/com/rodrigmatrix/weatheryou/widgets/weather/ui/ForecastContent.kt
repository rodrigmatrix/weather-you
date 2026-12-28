@file:Suppress("RestrictedApi")

package com.rodrigmatrix.weatheryou.widgets.weather.ui

import android.view.View
import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.layout.wrapContentWidth
import androidx.glance.text.FontWeight
import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.core.extensions.convertSpeed
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.R
import com.rodrigmatrix.weatheryou.widgets.weather.LocalPreviewHour
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetLook
import com.rodrigmatrix.weatheryou.widgets.weather.at
import com.rodrigmatrix.weatheryou.widgets.weather.utils.TomorrowTrend
import com.rodrigmatrix.weatheryou.widgets.weather.utils.Trend
import com.rodrigmatrix.weatheryou.widgets.weather.utils.eveningTrend
import com.rodrigmatrix.weatheryou.widgets.weather.utils.headline
import com.rodrigmatrix.weatheryou.widgets.weather.utils.isWetSoon
import com.rodrigmatrix.weatheryou.widgets.weather.utils.localNow
import com.rodrigmatrix.weatheryou.widgets.weather.utils.nextHours
import com.rodrigmatrix.weatheryou.widgets.weather.utils.todayHigh
import com.rodrigmatrix.weatheryou.widgets.weather.utils.todayLow
import com.rodrigmatrix.weatheryou.widgets.weather.utils.upcomingDays
import org.joda.time.DateTime

internal val OneRow = 110.dp
internal val Narrow = 200.dp

private val Padding = 12.dp
private val Short = 160.dp
private val Tall = 200.dp
private val ShortHeaderHeight = 44.dp
private val HeaderHeight = 56.dp
private val TilesHeight = 78.dp
private val TrendHeight = 46.dp
private val Gap = 8.dp
private val DayHeight = 28.dp
private val TileWidth = 58.dp

/** Glance rows and columns hold ten items at most. */
private const val MAX_TILES = 9
private const val MAX_DAYS = 9

/** One forecast that shows more as the widget grows. */
@Composable
internal fun ForecastContent(weather: WeatherLocation, look: WidgetLook) {
    val size = LocalSize.current
    val now = weather.localNow()
    when {
        size.height < OneRow && size.width < Narrow -> Pill(weather)
        size.height < OneRow -> Strip(weather, now)
        size.width < Narrow -> Square(weather, now)
        else -> Full(weather, now, look)
    }
}

/** The message about tomorrow, unless rain is close and there is room for only one of them. */
private fun WeatherLocation.singleTrend(now: DateTime) = eveningTrend(now)?.takeUnless { headline(now).isWetSoon(now) }

@Composable
private fun trendTileSize() = if (LocalSize.current.width < 320.dp) TrendTileSize.Small else TrendTileSize.Medium

@Composable
private fun Pill(weather: WeatherLocation) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = GlanceModifier.fillMaxSize(),
    ) {
        ConditionIcon(weather, 44.dp)
        Spacer(GlanceModifier.width(6.dp))
        WidgetText(weather.currentWeather.temperatureString(), 34f)
    }
}

@Composable
private fun Strip(weather: WeatherLocation, now: DateTime) {
    val size = LocalSize.current
    val height = (size.height - 12.dp).coerceAtMost(72.dp)
    val preview = LocalPreviewHour.current
    val trend = weather.singleTrend(now)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = GlanceModifier.fillMaxSize().padding(start = 14.dp, end = 8.dp),
    ) {
        if (trend != null) {
            if (size.width >= 320.dp) {
                ConditionIcon(weather, 38.dp)
                Spacer(GlanceModifier.width(8.dp))
            }
            WidgetText(weather.currentWeather.temperatureString(), 36f)
            Spacer(GlanceModifier.defaultWeight())
            TrendTile(trend, height, trendTileSize())
        } else {
            val count = ((size.width - 104.dp) / 46.dp).toInt().coerceIn(2, MAX_TILES)
            val hours = weather.nextHours(now).take(count)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                HourPages(
                    hours = hours,
                    now = NowPage(weather, title = "", detail = ""),
                    style = HourPageStyle(36f, showsDetails = false, showsIcon = false),
                    modifier = GlanceModifier.wrapContentWidth().fillMaxHeight(),
                )
            } else {
                WidgetText(weather.at(preview).currentWeather.temperatureString(), 36f)
            }
            Spacer(GlanceModifier.width(12.dp))
            HourTiles(hours, height, compact = true, GlanceModifier.defaultWeight())
        }
    }
}

@Composable
private fun nowTrend(trend: TomorrowTrend, height: Dp): NowTrend {
    val context = LocalContext.current
    val high = trend.tomorrow.temperatureString()
    val isSmall = trendTileSize() == TrendTileSize.Small
    val title = when {
        !isSmall -> trend.trend.title()
        trend.trend == Trend.Warmer -> context.getString(R.string.widget_warmer)
        else -> context.getString(R.string.widget_cooler)
    }
    return NowTrend(
        title = title,
        detail = context.getString(if (isSmall) R.string.widget_high_tomorrow else R.string.widget_high_of, high),
        icon = trend.trend.icon,
        container = trend.trend.container.getColor(context).toArgb(),
        content = trend.trend.onContainer.getColor(context).toArgb(),
        titleSize = textSize(if (isSmall) 14f else 15f).value,
        detailSize = textSize(12f).value,
        height = height.coerceAtMost(50.dp).value,
    )
}

@Composable
private fun Square(weather: WeatherLocation, now: DateTime) {
    val colors = LocalWidgetColors.current
    val trend = weather.singleTrend(now)
    // Too short for the city, the temperature and a message under each other.
    val isShort = LocalSize.current.height < Short
    val temperature = weather.currentWeather.temperatureString()
    Column(GlanceModifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = GlanceModifier.fillMaxWidth().padding(horizontal = 6.dp),
        ) {
            Box(GlanceModifier.defaultWeight()) {
                if (isShort) WidgetText(temperature, 38f) else PlaceName(weather, 14f, colors.content, FontWeight.Bold)
            }
            ConditionIcon(weather, 36.dp)
        }
        if (!isShort) WidgetText(temperature, if (LocalSize.current.height < Tall) 44f else 56f, GlanceModifier.padding(horizontal = 6.dp))
        Spacer(GlanceModifier.defaultWeight())
        if (trend != null) {
            TrendTile(trend, TrendHeight, TrendTileSize.Small, GlanceModifier.fillMaxWidth())
        } else {
            Column(GlanceModifier.padding(horizontal = 6.dp)) {
                WidgetText(headlineText(weather.headline(now), weather), 13f)
                WidgetText(highAndLow(weather, now), 12f, color = colors.muted, weight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun highAndLow(weather: WeatherLocation, now: DateTime) =
    "${weather.todayHigh(now).temperatureString()} / ${weather.todayLow(now).temperatureString()}"

@Composable
private fun Full(weather: WeatherLocation, now: DateTime, look: WidgetLook) {
    val size = LocalSize.current
    val tiles = ((size.width - Padding * 2) / TileWidth).toInt().coerceIn(4, MAX_TILES)
    val isShort = size.height < Short
    val headerHeight = if (isShort) ShortHeaderHeight else HeaderHeight
    val tilesHeight = (size.height - Padding * 2 - headerHeight - 4.dp).coerceAtMost(TilesHeight)
    val left = size.height - Padding * 2 - headerHeight - tilesHeight - Gap
    // Tall enough for the message on its own line, with at least two days under it.
    val ownLine = weather.eveningTrend(now)?.takeIf { left >= TrendHeight + Gap * 2 + DayHeight * 2 }
    val forDays = left - Gap - if (ownLine != null) TrendHeight + Gap else 0.dp
    val days = weather.days.upcomingDays(now).take((forDays / DayHeight).toInt().coerceIn(0, MAX_DAYS))

    Column(GlanceModifier.fillMaxSize().padding(Padding)) {
        val hours = weather.nextHours(now).take(tiles)
        val trend = if (ownLine == null) weather.singleTrend(now) else null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val style = HourPageStyle(headerTemperature(headerHeight), showsDetails = true, showsIcon = size.width >= 320.dp)
            val page = NowPage(
                weather = weather,
                title = headlineText(weather.headline(now), weather),
                detail = "${weather.shortName}\u2003${highAndLow(weather, now)}",
                trend = trend?.let { nowTrend(it, headerHeight) },
            )
            HourPages(hours, page, style, GlanceModifier.fillMaxWidth().height(headerHeight).padding(horizontal = 4.dp))
        } else {
            val preview = LocalPreviewHour.current
            Header(weather, now, headerHeight, trend.takeIf { preview == null }, preview, GlanceModifier.fillMaxWidth().padding(horizontal = 4.dp))
        }
        if (days.isEmpty()) Spacer(GlanceModifier.defaultWeight()) else Spacer(GlanceModifier.height(Gap))
        HourTiles(hours, tilesHeight, compact = tilesHeight < 72.dp, GlanceModifier.fillMaxWidth())
        if (ownLine != null) {
            Spacer(GlanceModifier.height(Gap))
            TrendTile(ownLine, TrendHeight, TrendTileSize.Line, GlanceModifier.fillMaxWidth())
        }
        if (days.isNotEmpty()) {
            Spacer(GlanceModifier.height(Gap))
            Days(days, look, size.width - Padding * 2, GlanceModifier.fillMaxWidth().defaultWeight())
        }
    }
}

private fun headerTemperature(height: Dp) = if (height < HeaderHeight) 34f else 44f

@Composable
private fun Header(
    weather: WeatherLocation,
    now: DateTime,
    height: Dp,
    trend: TomorrowTrend?,
    preview: WeatherHour?,
    modifier: GlanceModifier,
) {
    val colors = LocalWidgetColors.current
    val shown = weather.at(preview)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.height(height),
    ) {
        WidgetText(shown.currentWeather.temperatureString(), headerTemperature(height))
        Spacer(GlanceModifier.width(12.dp))
        if (trend != null) {
            Spacer(GlanceModifier.defaultWeight())
            TrendTile(trend, height.coerceAtMost(50.dp), trendTileSize())
        } else if (preview != null) {
            val context = LocalContext.current
            Column(GlanceModifier.defaultWeight()) {
                WidgetText(preview.title(context), 16f)
                WidgetText(preview.details(context), 13f, color = colors.muted, weight = FontWeight.Medium)
            }
            if (LocalSize.current.width >= 320.dp) ConditionIcon(shown, 48.dp)
        } else {
            Column(GlanceModifier.defaultWeight()) {
                WidgetText(headlineText(weather.headline(now), weather), 16f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PlaceName(weather, 13f, colors.muted, FontWeight.Medium)
                    WidgetText("\u2003" + highAndLow(weather, now), 13f, color = colors.muted, weight = FontWeight.Medium)
                }
            }
            // The first tile already shows the condition when there is no room for both.
            if (LocalSize.current.width >= 320.dp) ConditionIcon(weather, 48.dp)
        }
    }
}

@Composable
private fun Days(days: List<WeatherDay>, look: WidgetLook, width: Dp, modifier: GlanceModifier) {
    val context = LocalContext.current
    val colors = LocalWidgetColors.current
    val density = context.resources.displayMetrics.density
    val isRtl = context.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL
    val coldest = days.minOf { it.minTemperature }
    val range = (days.maxOf { it.maxTemperature } - coldest).coerceAtLeast(1.0)
    val barWidth = (width - 196.dp).coerceAtLeast(24.dp)
    val barHeight = 8.dp
    val track = rangeBitmap(barWidth.value.toPx(density), barHeight.value.toPx(density), 0f, 1f, colorful = false, alpha = if (colors.seeThrough) 48 else 255)
    Column(modifier) {
        days.forEach { day ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = GlanceModifier.fillMaxWidth().defaultWeight().padding(horizontal = 4.dp),
            ) {
                val name = day.dateTime.toString("EEE", context.resources.configuration.locales[0])
                WidgetText(name, 14f, GlanceModifier.width(48.dp))
                Image(
                    provider = ImageProvider(day.weatherCondition.getStaticIcon(isDaylight = true)),
                    contentDescription = context.getString(day.weatherCondition.getString(isDaylight = true)),
                    modifier = GlanceModifier.size(26.dp),
                )
                Spacer(GlanceModifier.defaultWeight())
                WidgetText(day.minTemperature.temperatureString(), 14f, color = colors.muted)
                Spacer(GlanceModifier.width(8.dp))
                Box {
                    val bar = GlanceModifier.width(barWidth).height(barHeight)
                    Image(ImageProvider(track), null, bar, ContentScale.FillBounds, ColorFilter.tint(colors.tile))
                    val low = ((day.minTemperature - coldest) / range).toFloat()
                    val high = ((day.maxTemperature - coldest) / range).toFloat()
                    val fill = rangeBitmap(
                        width = barWidth.value.toPx(density),
                        height = barHeight.value.toPx(density),
                        start = if (isRtl) 1 - high else low,
                        end = if (isRtl) 1 - low else high,
                        colorful = look == WidgetLook.Sky,
                        reversed = isRtl,
                    )
                    val tint = if (look == WidgetLook.Sky) null else ColorFilter.tint(colors.accent)
                    Image(ImageProvider(fill), null, bar, ContentScale.FillBounds, tint)
                }
                Spacer(GlanceModifier.width(8.dp))
                Box(GlanceModifier.width(38.dp), contentAlignment = Alignment.CenterEnd) {
                    WidgetText(day.maxTemperature.temperatureString(), 14f)
                }
            }
        }
    }
}

/** Widgets can't use the app's version, which reads its unit with stringResource. */
@Composable
internal fun Double.windString(context: Context): String {
    val unit = WeatherYouAppState.appSettings.windUnitPreference
    return "${convertSpeed(unit)} ${context.getString(unit.title)}"
}
