@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.rodrigmatrix.weatheryou.presentation.map

import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import com.rodrigmatrix.weatheryou.R
import com.rodrigmatrix.weatheryou.core.extensions.speedUnitString
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val PANEL_ALPHA = 0.95f

/** Solid enough to stay readable over any map colour. */
@Composable
internal fun MapPanel(shape: Shape, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = PANEL_ALPHA),
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = shape,
        shadowElevation = 3.dp,
        modifier = modifier,
        content = content,
    )
}

@Composable
internal fun MapIconButton(icon: ImageVector, @StringRes label: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes()) {
        Icon(icon, contentDescription = stringResource(label))
    }
}

/** Connected buttons for the kind of weather. The chosen one springs wider to show its name. */
@Composable
internal fun LayerPicker(
    selected: MapLayer,
    onSelect: (MapLayer) -> Unit,
    modifier: Modifier = Modifier,
    restingColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        modifier = modifier.fillMaxWidth().selectableGroup(),
    ) {
        MapLayer.entries.forEachIndexed { index, layer ->
            val isSelected = layer == selected
            val weight by animateFloatAsState(
                targetValue = if (isSelected) 2.9f else 1f,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "layerWeight",
            )
            val name = stringResource(layer.label)
            ConnectedToggle(
                index = index,
                count = MapLayer.entries.size,
                checked = isSelected,
                onClick = { onSelect(layer) },
                restingColor = restingColor,
                modifier = Modifier
                    .weight(weight.coerceAtLeast(0.5f))
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = name },
            ) {
                Icon(layer.icon, contentDescription = null, modifier = Modifier.size(20.dp))
                if (isSelected) {
                    Text(
                        name,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }
}

/** How much of the forecast plays: a slow look at the next hours or the whole period. */
@Composable
internal fun RangePicker(hours: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        modifier = modifier.selectableGroup(),
    ) {
        MapRanges.forEachIndexed { index, range ->
            val label = stringResource(R.string.weather_map_range_description, range)
            ConnectedToggle(
                index = index,
                count = MapRanges.size,
                checked = range == hours,
                onClick = { onSelect(range) },
                modifier = Modifier.semantics { contentDescription = label },
            ) {
                Text(stringResource(R.string.weather_map_range, range), maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
private fun ConnectedToggle(
    index: Int,
    count: Int,
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    restingColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    content: @Composable RowScope.() -> Unit,
) {
    ToggleButton(
        checked = checked,
        onCheckedChange = { onClick() },
        shapes = when (index) {
            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
            count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
        },
        colors = ToggleButtonDefaults.toggleButtonColors(
            containerColor = restingColor,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp),
        modifier = modifier.semantics { role = Role.RadioButton },
        content = content,
    )
}

internal val MapRanges = listOf(3, FORECAST_HOURS)

/** Play button, moment, range filter and a timeline that ripples while the forecast plays. */
@Composable
internal fun ForecastPlayer(
    times: MapTimes,
    position: () -> Float,
    rangeHours: Int,
    playing: Boolean,
    onPlayingChange: (Boolean) -> Unit,
    onPositionChange: (Float) -> Unit,
    onRangeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Steps of ten minutes, so the text does not change on every frame.
    val shownTime by remember { derivedStateOf { (position() * 6).toInt() / 6f } }
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledIconToggleButton(
                checked = playing,
                onCheckedChange = onPlayingChange,
                shapes = IconButtonDefaults.toggleableShapes(),
                colors = IconButtonDefaults.filledIconToggleButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    checkedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    checkedContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                ),
                modifier = Modifier.size(56.dp),
            ) {
                Icon(
                    if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(
                        if (playing) R.string.weather_map_pause else R.string.weather_map_play,
                    ),
                    modifier = Modifier.size(28.dp),
                )
            }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(
                    times.time(shownTime),
                    style = MaterialTheme.typography.headlineSmallEmphasized.copy(fontFeatureSettings = "tnum"),
                    maxLines = 1,
                    softWrap = false,
                )
                Text(
                    times.day(shownTime),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            RangePicker(rangeHours, onRangeChange)
        }
        Spacer(Modifier.height(4.dp))
        Timeline(position, rangeHours, playing, onPositionChange, times)
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            for (hour in 0..rangeHours step if (rangeHours > 6) 3 else 1) {
                Text(
                    if (hour == 0) stringResource(R.string.weather_map_now) else times.hour(hour.toFloat()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Separate from the player because it is the only part that changes on every frame. */
@Composable
private fun Timeline(
    position: () -> Float,
    rangeHours: Int,
    playing: Boolean,
    onPositionChange: (Float) -> Unit,
    times: MapTimes,
) {
    val label = stringResource(R.string.weather_map_time)
    Slider(
        value = position(),
        onValueChange = onPositionChange,
        valueRange = 0f..rangeHours.toFloat(),
        track = { state ->
            LinearWavyProgressIndicator(
                progress = { (state.value / rangeHours).coerceIn(0f, 1f) },
                color = SliderDefaults.colors().activeTrackColor,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                amplitude = { if (playing) 1f else 0f },
                gapSize = 8.dp,
                stopSize = 0.dp,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        modifier = Modifier.semantics {
            contentDescription = label
            stateDescription = times.time((position() * 6).toInt() / 6f)
        },
    )
}

/** Vertical colour scale of the chosen layer, in the units picked in Settings. */
@Composable
internal fun MapLegend(layer: MapLayer, units: MapUnits, modifier: Modifier = Modifier) {
    MapPanel(RoundedCornerShape(24.dp), modifier) {
        AnimatedContent(
            targetState = layer,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "legend",
        ) { shown ->
            val scale = legendScale(shown, units)
            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Text(legendTitle(shown), style = MaterialTheme.typography.labelLargeEmphasized)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.height(104.dp)) {
                    Box(
                        Modifier
                            .width(8.dp)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(shown.palette.gradient(scale.to, scale.from)),
                            ),
                    )
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(start = 10.dp).fillMaxHeight(),
                    ) {
                        scale.labels.forEach { Text(it, style = MaterialTheme.typography.labelMedium) }
                    }
                }
            }
        }
    }
}

/** [labels] go from the highest value to the lowest and are evenly spread between [to] and [from]. */
private class LegendScale(val from: Float, val to: Float, val labels: List<String>)

@Composable
private fun legendTitle(layer: MapLayer): String = when (layer) {
    MapLayer.Wind -> stringResource(R.string.weather_map_wind) + " (" + speedUnitString() + ")"
    MapLayer.AirQuality -> stringResource(R.string.weather_map_air_quality_index)
    else -> stringResource(layer.label)
}

@Composable
private fun legendScale(layer: MapLayer, units: MapUnits): LegendScale = when (layer) {
    MapLayer.Precipitation -> LegendScale(
        from = MapValues.fromRain(0.35),
        to = 255f,
        labels = listOf(
            stringResource(R.string.weather_map_extreme),
            stringResource(R.string.weather_map_heavy),
            stringResource(R.string.weather_map_moderate),
            stringResource(R.string.weather_map_light),
        ),
    )
    MapLayer.Temperature -> LegendScale(
        from = MapValues.fromCelsius(-40.0),
        to = MapValues.fromCelsius(50.0),
        labels = listOf(50, 32, 14, -4, -22, -40).map { MapValues.degrees(it.toDouble(), units.temperature) },
    )
    MapLayer.Wind -> LegendScale(
        from = 0f,
        to = MapValues.fromKmh(120.0),
        labels = listOf(120, 90, 60, 30, 0).map { MapValues.kmhIn(it.toDouble(), units.wind).toString() },
    )
    MapLayer.AirQuality -> LegendScale(
        from = 0f,
        to = MapValues.fromAqi(300.0),
        labels = listOf(300, 200, 100, 0).map(Int::toString),
    )
}

/** Formats moments of the forecast in the time zone and clock style of the phone. */
internal class MapTimes(locale: Locale, is24Hour: Boolean, private val startEpochHour: Long) {
    private val dayFormat = format(locale, "EEEdMMM")
    private val timeFormat = format(locale, if (is24Hour) "Hmm" else "hmma")
    private val hourFormat = format(locale, if (is24Hour) "Hmm" else "ha")

    fun day(position: Float): String = dayFormat.format(date(position))

    fun time(position: Float): String = timeFormat.format(date(position))

    fun hour(position: Float): String = hourFormat.format(date(position))

    /** When NOAA started calculating the forecast. */
    fun issued(run: ForecastRun): String = hourAndDay(Date(run.epochHour * ForecastRun.MILLIS_PER_HOUR))

    private fun hourAndDay(date: Date) = dayFormat.format(date) + ", " + hourFormat.format(date)

    private fun date(position: Float) =
        Date(startEpochHour * ForecastRun.MILLIS_PER_HOUR + (position * 60).toLong() * 60_000L)

    private fun format(locale: Locale, skeleton: String) =
        SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, skeleton), locale)
}

@Composable
internal fun rememberMapTimes(startEpochHour: Long): MapTimes {
    val context = LocalContext.current
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()
    return remember(locale, startEpochHour) { MapTimes(locale, DateFormat.is24HourFormat(context), startEpochHour) }
}