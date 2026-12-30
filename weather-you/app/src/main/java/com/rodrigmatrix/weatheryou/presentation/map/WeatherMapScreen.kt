@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.rodrigmatrix.weatheryou.presentation.map

import android.os.Bundle
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.rodrigmatrix.weatheryou.R
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import kotlinx.coroutines.delay
import org.koin.compose.koinInject
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import java.io.IOException

private const val LOOP_SECONDS = 12f
private const val SHORT_LOOP_SECONDS = 7f
private const val END_HOLD_SECONDS = 0.8f
private const val REFRESH_CHECK_MILLIS = 60_000L

@Composable
internal fun WeatherMapScreen(
    places: List<MapPlace>,
    units: MapUnits,
    dark: Boolean,
    initialLayer: MapLayer,
    onClose: () -> Unit,
    analytics: Analytics = koinInject(),
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val mainPlace = places.firstOrNull { it.isMain }
    val animationsOn = rememberAnimationsOn()
    val savedCamera = rememberSaveable { mutableStateOf<CameraPosition?>(null) }
    var layer by rememberSaveable { mutableStateOf(initialLayer) }
    var rangeHours by rememberSaveable { mutableIntStateOf(FORECAST_HOURS) }
    var position by rememberSaveable { mutableFloatStateOf(0f) }
    var playing by rememberSaveable { mutableStateOf(animationsOn) }
    var controller by remember { mutableStateOf<WeatherMapController?>(null) }
    var field by remember { mutableStateOf<WeatherField?>(null) }
    var failed by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }
    val times = rememberMapTimes(
        field?.startEpochHour ?: (System.currentTimeMillis() / ForecastRun.MILLIS_PER_HOUR),
    )
    val background = Color(if (dark) 0xFF4A4D50 else 0xFFEDEFEC)

    val mapView = remember {
        val start = savedCamera.value ?: CameraPosition.Builder()
            .target(LatLng(mainPlace?.latitude ?: 0.0, mainPlace?.longitude ?: 0.0))
            .zoom(if (mainPlace == null) 2.0 else WeatherMapController.PLACE_ZOOM)
            .build()
        MapView(
            context,
            MapLibreMapOptions.createFromAttributes(context)
                .camera(start)
                .minZoomPreference(1.5)
                .maxZoomPreference(9.0)
                .rotateGesturesEnabled(false)
                .tiltGesturesEnabled(false)
                .compassEnabled(false)
                .logoEnabled(false)
                .attributionEnabled(false)
                .foregroundLoadColor(background.toArgb()),
        ).apply { onCreate(null as Bundle?) }
    }
    MapLifecycle(mapView)
    LaunchedEffect(layer, attempt) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                try {
                    field = WeatherMapData.field(context, layer)
                } catch (_: IOException) {
                    if (field?.layer != layer) failed = true
                }
                // Moves on with the clock, and picks up a new forecast when there is one.
                delay(REFRESH_CHECK_MILLIS)
            }
        }
    }
    LaunchedEffect(attempt) {
        if (controller != null) return@LaunchedEffect
        val style = try {
            MapStyle.json(dark)
        } catch (_: IOException) {
            failed = true
            return@LaunchedEffect
        }
        mapView.getMapAsync { map ->
            map.addOnCameraIdleListener { savedCamera.value = map.cameraPosition }
            map.setStyle(Style.Builder().fromJson(style)) {
                controller = WeatherMapController(context, mapView, map, it, dark)
            }
        }
    }
    LaunchedEffect(controller, field) {
        controller?.follow(field ?: return@LaunchedEffect)
    }
    LaunchedEffect(controller, field, places, units) {
        val shownField = field ?: return@LaunchedEffect
        // Every half hour is enough for the numbers to follow the colours.
        snapshotFlow { (position * 2).toInt() / 2f }.collect {
            controller?.showPlaces(places, shownField, it, units)
        }
    }
    val currentPlaying by rememberUpdatedState(playing)
    val currentLayer by rememberUpdatedState(layer)
    LaunchedEffect(controller) {
        val activeController = controller ?: return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var last = withFrameNanos { it }
            var held = 0f
            while (true) {
                val now = withFrameNanos { it }
                val seconds = ((now - last) / 1_000_000_000f).coerceAtMost(0.1f)
                last = now
                if (currentPlaying && activeController.shownLayer == currentLayer) {
                    if (position >= rangeHours) {
                        held += seconds
                        if (held >= END_HOLD_SECONDS) {
                            held = 0f
                            position = 0f
                        }
                    } else {
                        val loop = if (rangeHours == FORECAST_HOURS) LOOP_SECONDS else SHORT_LOOP_SECONDS
                        position = (position + seconds * rangeHours / loop).coerceAtMost(rangeHours.toFloat())
                    }
                }
                activeController.draw(position)
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(background)) {
        val isWide = maxWidth >= 600.dp
        val onLayerChange = { chosen: MapLayer ->
            if (controller != null) failed = false
            if (chosen != layer) {
                analytics.log(AnalyticsEvent.WEATHER_MAP_LAYER_CHANGED, AnalyticsParam.LAYER to chosen)
            }
            layer = chosen
        }
        // Narrow enough to leave the city in the middle of a short window uncovered.
        val panelWidth = if (isWide && maxHeight < 480.dp) 380.dp else 480.dp
        AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
        val windField = field?.takeIf { it.layer == MapLayer.Wind }
        AnimatedVisibility(
            visible = windField != null && controller?.shownLayer == MapLayer.Wind,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            // Kept while fading out, after another layer was picked.
            val lastField = remember { windField }
            if (lastField != null) {
                WindStreaks(
                    field = lastField,
                    area = { controller?.area() },
                    position = { position },
                    animate = animationsOn,
                    modifier = Modifier.fillMaxSize(),
                    places = places,
                )
            }
        }
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.align(Alignment.TopStart),
            ) {
                MapPanel(CircleShape) {
                    MapIconButton(Icons.Rounded.Close, R.string.weather_map_close, onClose)
                }
                MapLegend(layer, units)
            }
            MapPanel(CircleShape, Modifier.align(Alignment.TopEnd)) {
                Row {
                    MapIconButton(Icons.Rounded.Remove, R.string.weather_map_zoom_out) { controller?.zoomBy(-1.0) }
                    MapIconButton(Icons.Rounded.Add, R.string.weather_map_zoom_in) { controller?.zoomBy(1.0) }
                    if (mainPlace != null) {
                        MapIconButton(Icons.Rounded.MyLocation, R.string.weather_map_locate) {
                            controller?.goTo(mainPlace)
                        }
                    }
                }
            }
            if (failed) {
                LoadError(
                    onRetry = {
                        failed = false
                        attempt++
                    },
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            AnimatedVisibility(
                visible = !failed && controller?.shownLayer != layer,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier.align(Alignment.Center),
            ) {
                ContainedLoadingIndicator()
            }
            if (isWide) {
                // Room beside the buttons, so the map keeps its height on short windows.
                MapPanel(CircleShape, Modifier.align(Alignment.TopCenter).widthIn(max = 380.dp)) {
                    LayerPicker(layer, onLayerChange, Modifier.padding(6.dp))
                }
            }
            MapPanel(
                shape = MaterialTheme.shapes.extraLargeIncreased,
                modifier = Modifier
                    .align(if (isWide) Alignment.BottomEnd else Alignment.BottomCenter)
                    .widthIn(max = panelWidth)
                    .fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp)) {
                    if (!isWide) {
                        LayerPicker(layer, onLayerChange)
                        Spacer(Modifier.height(14.dp))
                    }
                    ForecastPlayer(
                        times = times,
                        position = { position },
                        rangeHours = rangeHours,
                        playing = playing,
                        onPlayingChange = { playing = it },
                        onPositionChange = {
                            playing = false
                            position = it
                        },
                        onRangeChange = {
                            rangeHours = it
                            if (position > it) position = 0f
                        },
                    )
                    Text(
                        stringResource(
                            if (layer == MapLayer.AirQuality) {
                                R.string.weather_map_credits_air
                            } else {
                                R.string.weather_map_credits
                            },
                            field?.takeIf { it.layer == layer }?.let { times.issued(it.run) } ?: "\u2026",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun rememberAnimationsOn(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember { Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f }
}

@Composable
private fun MapLifecycle(mapView: MapView) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) mapView.onPause()
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) mapView.onStop()
            mapView.onDestroy()
        }
    }
}

@Composable
private fun LoadError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    MapPanel(MaterialTheme.shapes.extraLarge, modifier.widthIn(max = 320.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
            Text(stringResource(R.string.weather_map_error), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRetry) { Text(stringResource(R.string.weather_map_retry)) }
        }
    }
}