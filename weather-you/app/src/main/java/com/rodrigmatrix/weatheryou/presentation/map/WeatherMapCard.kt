@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.rodrigmatrix.weatheryou.presentation.map

import android.app.ActivityOptions
import android.content.Context
import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.rodrigmatrix.weatheryou.R
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveSectionHeader
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveWeatherCard
import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.snapshotter.MapSnapshotter
import java.io.IOException
import kotlin.coroutines.resume

private const val CARD_ZOOM = 4.2
private const val FRAME_MILLIS = 50L
private const val HOURS_PER_SECOND = 1f
private const val REFRESH_CHECK_MILLIS = 60_000L
private const val RETRY_MILLIS = 5_000L
private const val LIKELY_RAIN = 30.0

/** Small live map of one city. Tapping it opens the full map on the same kind of weather. */
@Composable
internal fun WeatherMapCard(location: WeatherLocation, analytics: Analytics = koinInject()) {
    val context = LocalContext.current
    val view = LocalView.current
    val settings = WeatherYouAppState.appSettings
    val units = MapUnits(settings.temperaturePreference, settings.windUnitPreference)
    val dark = WeatherYouTheme.colorScheme.background.luminance() < 0.5f
    val colorMode = WeatherYouTheme.colorMode
    val place = remember(location) { location.toMapPlace(isMain = true) }
    var chosenLayer by rememberSaveable(location.id) { mutableStateOf<MapLayer?>(null) }
    // Rain on the way matters most. Otherwise wind always has something to show.
    val willRain = location.hours.take(FORECAST_HOURS).any { it.precipitationProbability >= LIKELY_RAIN }
    val layer = chosenLayer ?: if (willRain) MapLayer.Precipitation else MapLayer.Wind
    var bounds by remember { mutableStateOf(Rect.Zero) }

    ExpressiveWeatherCard(
        onClick = {
            val intent = WeatherMapActivity.intent(context, layer, location.id, colorMode)
            val options = ActivityOptions.makeScaleUpAnimation(
                view.rootView,
                bounds.left.toInt(),
                bounds.top.toInt(),
                bounds.width.toInt(),
                bounds.height.toInt(),
            )
            context.startActivity(intent, options.toBundle())
        },
        modifier = Modifier.onGloballyPositioned { bounds = it.boundsInRoot() },
    ) {
        ExpressiveSectionHeader(
            title = stringResource(layer.cardTitle),
            leadingIcon = {
                Icon(
                    layer.icon,
                    contentDescription = null,
                    tint = WeatherYouExpressiveTokens.headerIconColor(),
                    modifier = Modifier.size(15.dp),
                )
            },
            trailingAction = {
                Icon(
                    Icons.Rounded.OpenInFull,
                    contentDescription = stringResource(R.string.weather_map_open),
                    tint = WeatherYouExpressiveTokens.mutedContentColor(),
                    modifier = Modifier.size(16.dp),
                )
            },
        )
        Spacer(Modifier.height(12.dp))
        MapPreview(place, layer, units, dark)

        Spacer(Modifier.height(12.dp))
        LayerPicker(
            selected = layer,
            onSelect = {
                chosenLayer = it
                if (it != layer) analytics.log(AnalyticsEvent.WEATHER_MAP_LAYER_CHANGED, AnalyticsParam.LAYER to it)
            },
            restingColor = WeatherYouExpressiveTokens.trackColor(),
        )
        Text(
            stringResource(R.string.weather_map_card_credits),
            style = MaterialTheme.typography.labelSmall,
            color = WeatherYouExpressiveTokens.mutedContentColor(),
            modifier = Modifier.padding(top = 10.dp),
        )
    }
}

private val PreviewHeight = 220.dp

@Composable
private fun MapPreview(place: MapPlace, layer: MapLayer, units: MapUnits, dark: Boolean) {
    val context = LocalContext.current
    val animationsOn = rememberAnimationsOn()
    var field by remember { mutableStateOf<WeatherField?>(null) }
    var failed by remember { mutableStateOf(false) }
    LaunchedEffect(layer) {
        failed = false
        while (true) {
            try {
                field = WeatherMapData.field(context, layer)
                failed = false
            } catch (_: IOException) {
                failed = field?.layer != layer
            }
            delay(if (failed) RETRY_MILLIS else REFRESH_CHECK_MILLIS)
        }
    }
    val current = field?.takeIf { it.layer == layer }
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(PreviewHeight)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(if (dark) 0xFF4A4D50 else 0xFFEDEFEC)),
    ) {
        val widthDp = maxWidth.value.toInt()
        val heightDp = PreviewHeight.value.toInt()
        val area = remember(place.latitude, place.longitude, widthDp) {
            MapArea.around(place.latitude, place.longitude, CARD_ZOOM, widthDp.toDouble(), heightDp.toDouble())
        }
        val background by produceState<MapBackground?>(null, place.latitude, place.longitude, widthDp, dark) {
            value = MapBackground.get(context, place, widthDp, heightDp, dark)
            while (value == null) {
                delay(RETRY_MILLIS)
                value = MapBackground.get(context, place, widthDp, heightDp, dark)
            }
        }
        var position by remember { mutableFloatStateOf(0f) }

        background?.let { Image(it.ground.asImageBitmap(), null, Modifier.fillMaxSize()) }
        Crossfade(field, label = "previewLayer") { shown ->
            if (shown != null) {
                WeatherPicture(
                    place = place,
                    area = area,
                    field = shown,
                    animate = animationsOn,
                    position = { position },
                    onPositionChange = { if (shown === field) position = it },
                )
            }
        }
        background?.let { Image(it.labels.asImageBitmap(), null, Modifier.fillMaxSize()) }
        if (current != null) {
            val shownTime = (position * 2).toInt() / 2f
            val times = rememberMapTimes(current.startEpochHour)
            CityBubble(place, current, units, shownTime)
            MapPanel(CircleShape, Modifier.align(Alignment.TopStart).padding(8.dp)) {
                Text(
                    times.time(shownTime),
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        } else if (failed) {
            MapPanel(RoundedCornerShape(16.dp), Modifier.align(Alignment.Center).padding(16.dp)) {
                Text(
                    stringResource(R.string.weather_map_error),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp),
                )
            }
        } else {
            ContainedLoadingIndicator(Modifier.align(Alignment.Center))
        }
    }
}
/** The weather of [field] over [area], playing through the forecast while the card is on screen. */
@Composable
private fun WeatherPicture(
    place: MapPlace,
    area: MapArea,
    field: WeatherField,
    animate: Boolean,
    position: () -> Float,
    onPositionChange: (Float) -> Unit,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var picture by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(area, field) {
        val window = withContext(Dispatchers.Default) {
            WeatherWindow.create(field, area, longSide = 360)
        }
        var next = 0
        val bitmaps = List(2) { createBitmap(window.width, window.height) }
        suspend fun draw() {
            val bitmap = bitmaps[next]
            next = 1 - next
            withContext(Dispatchers.Default) { window.draw(position(), bitmap) }
            picture = bitmap
        }
        draw()
        if (!animate) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                delay(FRAME_MILLIS)
                val moved = position() + HOURS_PER_SECOND * FRAME_MILLIS / 1000f
                onPositionChange(if (moved >= FORECAST_HOURS) 0f else moved)
                draw()
            }
        }
    }
    Box(Modifier.fillMaxSize()) {
        picture?.let {
            Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
        }
        if (field.layer == MapLayer.Wind) {
            WindStreaks(field, { area }, position, animate, Modifier.fillMaxSize(), listOf(place), 330)
        }
    }
}

@Composable
private fun CityBubble(place: MapPlace, field: WeatherField, units: MapUnits, position: Float) {
    val context = LocalContext.current
    val bubble = PlaceBubble.of(place, field, position, units)
    val image = remember(bubble) { bubble.draw(context, isMain = true) }
    val height = with(LocalDensity.current) { image.height.toDp() }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // The tip of the bubble marks the city, which is in the middle of the picture.
        Image(image.asImageBitmap(), contentDescription = bubble.value, Modifier.offset(y = -height / 2))
    }
}

/** Map pictures drawn once: the ground goes under the weather and the labels go over it. */
private class MapBackground(val ground: Bitmap, val labels: Bitmap) {
    companion object {
        private val cache = LruCache<String, MapBackground>(6)

        suspend fun get(context: Context, place: MapPlace, width: Int, height: Int, dark: Boolean): MapBackground? {
            val key = "${place.latitude},${place.longitude},$width,$height,$dark"
            cache.get(key)?.let { return it }
            MapLibre.getInstance(context.applicationContext)
            return try {
                val ground = snapshot(context, MapStyle.json(dark, MapStyle.Part.Ground), place, width, height)
                val labels = snapshot(context, MapStyle.json(dark, MapStyle.Part.Labels), place, width, height)
                if (ground == null || labels == null) {
                    null
                } else {
                    MapBackground(ground, labels).also { cache.put(key, it) }
                }
            } catch (_: IOException) {
                null
            }
        }

        private suspend fun snapshot(
            context: Context,
            style: String,
            place: MapPlace,
            width: Int,
            height: Int,
        ): Bitmap? = suspendCancellableCoroutine { continuation ->
            val options = MapSnapshotter.Options(width, height)
                .withPixelRatio(context.resources.displayMetrics.density)
                .withStyleJson(style)
                .withLogo(false)
                .withAttribution(false)
                .withCameraPosition(
                    CameraPosition.Builder()
                        .target(LatLng(place.latitude, place.longitude))
                        .zoom(CARD_ZOOM)
                        .build(),
                )
            val snapshotter = MapSnapshotter(context.applicationContext, options)
            snapshotter.start(
                { if (continuation.isActive) continuation.resume(it.bitmap) },
                { if (continuation.isActive) continuation.resume(null) },
            )
            continuation.invokeOnCancellation { snapshotter.cancel() }
        }
    }
}

internal fun WeatherLocation.toMapPlace(isMain: Boolean) = MapPlace(
    id = id,
    name = name,
    latitude = latitude,
    longitude = longitude,
    celsius = currentWeather,
    icon = currentCondition.getStaticIcon(isDaylight),
    isMain = isMain,
)