@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.rodrigmatrix.weatheryou.presentation.map

import android.os.Bundle
import android.provider.Settings
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.rodrigmatrix.weatheryou.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val STYLE_URL = "https://tiles.openfreemap.org/styles/dark"
private const val LOOP_SECONDS = 12f
private const val END_HOLD_SECONDS = 0.8f
private val PanelColor = Color(0xD9262A33)

@Composable
internal fun WeatherMapScreen(places: List<MapPlace>, onClose: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val mainPlace = places.firstOrNull { it.isMain }
    val animationsOn = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    val savedCamera = rememberSaveable { mutableStateOf<CameraPosition?>(null) }
    var position by rememberSaveable { mutableFloatStateOf(0f) }
    var playing by rememberSaveable { mutableStateOf(animationsOn) }
    var controller by remember { mutableStateOf<RainMapController?>(null) }
    var forecast by remember { mutableStateOf<RainForecast?>(null) }
    var failed by remember { mutableStateOf(false) }
    var attempt by remember { mutableStateOf(0) }

    val mapView = remember {
        val start = savedCamera.value ?: CameraPosition.Builder()
            .target(LatLng(mainPlace?.latitude ?: 0.0, mainPlace?.longitude ?: 0.0))
            .zoom(if (mainPlace == null) 2.0 else RainMapController.PLACE_ZOOM)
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
                .foregroundLoadColor(0xFF494C4E.toInt()),
        ).apply { onCreate(null as Bundle?) }
    }
    MapLifecycle(mapView)
    LaunchedEffect(Unit) {
        forecast = withContext(Dispatchers.IO) { RainForecast.load(context.assets) }
    }
    DisposableEffect(mapView, attempt) {
        var active = true
        val onFail = MapView.OnDidFailLoadingMapListener { failed = true }
        mapView.addOnDidFailLoadingMapListener(onFail)
        var loadedMap: MapLibreMap? = null
        val onIdle = MapLibreMap.OnCameraIdleListener { savedCamera.value = loadedMap?.cameraPosition }
        mapView.getMapAsync { map ->
            if (!active) return@getMapAsync
            loadedMap = map
            map.addOnCameraIdleListener(onIdle)
            map.setStyle(STYLE_URL) { style ->
                if (active) {
                    failed = false
                    controller = RainMapController(context, mapView, map, style).also { it.prepareStyle() }
                }
            }
        }
        onDispose {
            active = false
            loadedMap?.removeOnCameraIdleListener(onIdle)
            mapView.removeOnDidFailLoadingMapListener(onFail)
        }
    }
    LaunchedEffect(controller, forecast) {
        controller?.followCamera(forecast ?: return@LaunchedEffect)
    }
    LaunchedEffect(controller, places) { controller?.showPlaces(places) }

    val currentPlaying by rememberUpdatedState(playing)
    LaunchedEffect(controller, forecast) {
        val activeController = controller ?: return@LaunchedEffect
        if (forecast == null) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var last = withFrameNanos { it }
            var held = 0f
            while (true) {
                val now = withFrameNanos { it }
                val seconds = ((now - last) / 1_000_000_000f).coerceAtMost(0.1f)
                last = now
                if (currentPlaying) {
                    if (position >= SAMPLE_HOURS) {
                        held += seconds
                        if (held >= END_HOLD_SECONDS) {
                            held = 0f
                            position = 0f
                        }
                    } else {
                        position = (position + seconds * SAMPLE_HOURS / LOOP_SECONDS)
                            .coerceAtMost(SAMPLE_HOURS.toFloat())
                    }
                }
                activeController.drawRain(position)
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF494C4E))) {
        val isShort = maxHeight < 480.dp
        AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp)) {
            MapButton(Icons.Rounded.Close, R.string.weather_map_close, onClose, Modifier.align(Alignment.TopStart))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.align(Alignment.TopEnd),
            ) {
                MapButton(Icons.Rounded.Remove, R.string.weather_map_zoom_out, { controller?.zoomBy(-1.0) })
                MapButton(Icons.Rounded.Add, R.string.weather_map_zoom_in, { controller?.zoomBy(1.0) })
                if (mainPlace != null) {
                    MapButton(Icons.Rounded.MyLocation, R.string.weather_map_locate, { controller?.goTo(mainPlace) })
                }
            }
            Legend(Modifier.align(Alignment.TopStart).padding(top = 60.dp))
            if (failed && controller == null) {
                LoadError(
                    onRetry = {
                        failed = false
                        attempt++
                    },
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            TimelinePanel(
                position = { position },
                playing = playing,
                onPlayingChange = { playing = it },
                onPositionChange = {
                    playing = false
                    position = it
                },
                modifier = Modifier
                    .align(if (isShort) Alignment.BottomEnd else Alignment.BottomCenter)
                    .widthIn(max = 520.dp),
            )
        }
    }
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
private fun MapButton(icon: ImageVector, label: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        shapes = IconButtonDefaults.shapes(),
        colors = IconButtonDefaults.iconButtonColors(containerColor = PanelColor, contentColor = Color.White),
        modifier = modifier,
    ) {
        Icon(icon, contentDescription = stringResource(label))
    }
}

@Composable
private fun Panel(shape: Shape, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(color = PanelColor, contentColor = Color.White, shape = shape, modifier = modifier, content = content)
}

@Composable
private fun Legend(modifier: Modifier = Modifier) {
    Panel(RoundedCornerShape(20.dp), modifier) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(stringResource(R.string.weather_map_precipitation), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.height(96.dp)) {
                Box(
                    Modifier
                        .width(5.dp)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(RainColors.legend.reversed())),
                )
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(start = 10.dp).fillMaxHeight(),
                ) {
                    listOf(
                        R.string.weather_map_extreme,
                        R.string.weather_map_heavy,
                        R.string.weather_map_moderate,
                        R.string.weather_map_light,
                    ).forEach { Text(stringResource(it), style = MaterialTheme.typography.labelMedium) }
                }
            }
        }
    }
}

@Composable
private fun TimelinePanel(
    position: () -> Float,
    playing: Boolean,
    onPlayingChange: (Boolean) -> Unit,
    onPositionChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val is24Hour = remember { DateFormat.is24HourFormat(context) }
    fun format(skeleton: String) = SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, skeleton), locale)
    val dayFormat = remember(locale) { format("EEEEdMMMM") }
    val timeFormat = remember(locale) { format(if (is24Hour) "Hmm" else "hmma") }
    val hourFormat = remember(locale) { format(if (is24Hour) "Hmm" else "ha") }
    // Steps of ten minutes, so the text does not change on every frame.
    val shownTime by remember {
        derivedStateOf { Date(SAMPLE_START_EPOCH_SECONDS * 1000 + (position() * 6).toInt() * 600_000L) }
    }
    val timeLabel = stringResource(R.string.weather_map_time)
    Panel(RoundedCornerShape(28.dp), modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledIconButton(
                    onClick = { onPlayingChange(!playing) },
                    shapes = IconButtonDefaults.shapes(),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF1B1E24),
                    ),
                ) {
                    Icon(
                        if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(
                            if (playing) R.string.weather_map_pause else R.string.weather_map_play,
                        ),
                    )
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(
                        dayFormat.format(shownTime),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        stringResource(R.string.weather_map_sample),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFD98A),
                    )
                }
                Text(
                    timeFormat.format(shownTime),
                    style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                )
            }
            Slider(
                value = position(),
                onValueChange = onPositionChange,
                valueRange = 0f..SAMPLE_HOURS.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = Color(0x40FFFFFF),
                ),
                track = { state ->
                    SliderDefaults.Track(
                        sliderState = state,
                        drawStopIndicator = null,
                        colors = SliderDefaults.colors(
                            activeTrackColor = Color.White,
                            inactiveTrackColor = Color(0x40FFFFFF),
                        ),
                        modifier = Modifier.height(8.dp),
                    )
                },
                modifier = Modifier.semantics {
                    contentDescription = timeLabel
                    stateDescription = timeFormat.format(shownTime)
                },
            )
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                for (hour in 0..SAMPLE_HOURS step 3) {
                    Text(
                        hourFormat.format(Date((SAMPLE_START_EPOCH_SECONDS + hour * 3600L) * 1000)),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xCCFFFFFF),
                    )
                }
            }
            Text(
                stringResource(R.string.weather_map_credits),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xB3FFFFFF),
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun LoadError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Panel(RoundedCornerShape(24.dp), modifier.widthIn(max = 320.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
            Text(stringResource(R.string.weather_map_error), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRetry) { Text(stringResource(R.string.weather_map_retry)) }
        }
    }
}