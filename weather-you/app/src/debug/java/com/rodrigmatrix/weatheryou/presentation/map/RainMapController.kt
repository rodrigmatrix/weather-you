package com.rodrigmatrix.weatheryou.presentation.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngQuad
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.style.sources.ImageSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import kotlin.math.pow

internal data class MapPlace(
    val id: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val temperature: String,
    val icon: Int,
    val isMain: Boolean,
)

private const val RAIN_ID = "weatheryou_rain"
private const val PLACES_ID = "weatheryou_places"
private const val WORLD_DP = 512.0

/** Keeps the rain picture, the city bubbles and the camera of one map in sync. */
internal class RainMapController(
    private val context: Context,
    private val mapView: MapView,
    private val map: MapLibreMap,
    private val style: Style,
) {
    private val visibleArea = MutableStateFlow<MapArea?>(null)
    private val density = context.resources.displayMetrics.density
    private var window: RainWindow? = null
    private var bitmaps: List<Bitmap> = emptyList()
    private var drawnPosition = -1f

    fun prepareStyle() {
        style.getLayer("background")?.setProperties(PropertyFactory.backgroundColor("#494C4E"))
        style.getLayer("water")?.setProperties(PropertyFactory.fillColor("#3E4245"))
        // Roads and state names only add clutter until the map is close to one city.
        style.layers.filter { layer -> ROAD_LAYERS.any(layer.id::startsWith) }.forEach { it.minZoom = ROADS_ZOOM }
        style.getLayer("place_state")?.minZoom = STATES_ZOOM
        style.layers.filterIsInstance<SymbolLayer>().filter { it.id.startsWith("place_") }.forEach {
            it.setProperties(
                PropertyFactory.textColor("#F1F3F4"),
                PropertyFactory.textHaloColor("#99303335"),
                PropertyFactory.textHaloWidth(1f),
            )
        }
    }

    /** Resamples the forecast whenever the map shows an area that is not covered well enough. */
    suspend fun followCamera(forecast: RainForecast): Unit = coroutineScope {
        val onMove = MapLibreMap.OnCameraMoveListener { visibleArea.value = currentArea() }
        map.addOnCameraMoveListener(onMove)
        val onLayout = android.view.View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            visibleArea.value = currentArea()
        }
        mapView.addOnLayoutChangeListener(onLayout)
        visibleArea.value = currentArea()
        val job = launch {
            visibleArea.filterNotNull().collectLatest { visible ->
                val covered = window?.area
                val isSharp = covered != null && covered.height < visible.height * MAX_COVER &&
                    covered.width < visible.width * MAX_COVER
                if (covered == null || !isSharp || !covered.contains(visible.inWorld())) {
                    window = withContext(Dispatchers.Default) {
                        RainWindow.create(forecast, visible.expanded(COVER_MARGIN))
                    }
                }
            }
        }
        try {
            awaitCancellation()
        } finally {
            job.cancel()
            map.removeOnCameraMoveListener(onMove)
            mapView.removeOnLayoutChangeListener(onLayout)
        }
    }

    private var drawnWindow: RainWindow? = null
    private var nextBitmap = 0

    suspend fun drawRain(position: Float) {
        val current = window ?: return
        val isNewWindow = current !== drawnWindow
        if (!isNewWindow && position == drawnPosition) return
        if (isNewWindow) bitmaps = List(2) { createBitmap(current.width, current.height) }
        val bitmap = bitmaps[nextBitmap]
        nextBitmap = 1 - nextBitmap
        withContext(Dispatchers.Default) { current.draw(position, bitmap) }
        if (!style.isFullyLoaded) return
        val source = style.getSourceAs<ImageSource>(RAIN_ID)
        if (source == null) {
            style.addSource(ImageSource(RAIN_ID, current.area.toQuad(), bitmap))
            val layer = RasterLayer(RAIN_ID, RAIN_ID)
                .withProperties(PropertyFactory.rasterFadeDuration(0f))
            val below = listOf("boundary_state", "boundary_country_z0-4").firstOrNull { style.getLayer(it) != null }
            if (below != null) style.addLayerBelow(layer, below) else style.addLayer(layer)
        } else {
            if (isNewWindow) source.setCoordinates(current.area.toQuad())
            source.setImage(bitmap)
        }
        drawnWindow = current
        drawnPosition = position
    }

    fun showPlaces(places: List<MapPlace>) {
        val features = places.map { place ->
            val image = "place_bubble_${place.id}"
            style.addImage(image, bubble(place))
            Feature.fromGeometry(Point.fromLngLat(place.longitude, place.latitude)).apply {
                addStringProperty("name", place.name)
                addStringProperty("image", image)
                addNumberProperty("order", if (place.isMain) 0 else 1)
            }
        }
        val collection = FeatureCollection.fromFeatures(features)
        val source = style.getSourceAs<GeoJsonSource>(PLACES_ID)
        if (source != null) {
            source.setGeoJson(collection)
            return
        }
        style.addSource(GeoJsonSource(PLACES_ID, collection))
        style.addLayer(
            SymbolLayer(PLACES_ID, PLACES_ID).withProperties(
                PropertyFactory.iconImage(Expression.get("image")),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                PropertyFactory.symbolSortKey(Expression.get("order")),
                PropertyFactory.textField(Expression.get("name")),
                PropertyFactory.textFont(arrayOf("Noto Sans Bold")),
                PropertyFactory.textSize(12f),
                PropertyFactory.textAnchor(Property.TEXT_ANCHOR_TOP),
                PropertyFactory.textOffset(arrayOf(0f, 0.2f)),
                PropertyFactory.textOptional(true),
                PropertyFactory.textColor("#FFFFFF"),
                PropertyFactory.textHaloColor("#CC202224"),
                PropertyFactory.textHaloWidth(1.2f),
            ),
        )
    }

    fun zoomBy(amount: Double) = map.animateCamera(CameraUpdateFactory.zoomBy(amount), CAMERA_MILLIS)

    fun goTo(place: MapPlace) = map.animateCamera(
        CameraUpdateFactory.newLatLngZoom(LatLng(place.latitude, place.longitude), PLACE_ZOOM),
        CAMERA_MILLIS * 2,
    )

    private fun currentArea(): MapArea? {
        val target = map.cameraPosition.target ?: return null
        if (mapView.width == 0 || mapView.height == 0) return null
        val worldPixels = WORLD_DP * density * 2.0.pow(map.cameraPosition.zoom)
        val width = mapView.width / worldPixels
        val height = mapView.height / worldPixels
        return MapArea(
            left = MapArea.x(target.longitude) - width / 2,
            top = MapArea.y(target.latitude) - height / 2,
            width = width,
            height = height,
        )
    }

    private fun MapArea.inWorld(): MapArea {
        val newTop = top.coerceIn(0.0, 1.0)
        return copy(top = newTop, height = (top + height).coerceIn(0.0, 1.0) - newTop)
    }

    private fun MapArea.toQuad(): LatLngQuad {
        val west = MapArea.longitude(left)
        val east = MapArea.longitude(left + width)
        val north = MapArea.latitude(top)
        val south = MapArea.latitude(top + height)
        return LatLngQuad(LatLng(north, west), LatLng(north, east), LatLng(south, east), LatLng(south, west))
    }

    private fun bubble(place: MapPlace): Bitmap {
        val size = (if (place.isMain) 60 else 46) * density
        val pointer = 6 * density
        val bitmap = createBitmap(size.toInt(), (size + pointer).toInt())
        bitmap.density = context.resources.displayMetrics.densityDpi
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val center = size / 2
        paint.color = 0xFF161B33.toInt()
        val tip = android.graphics.Path().apply {
            moveTo(center - pointer, size - pointer / 2)
            lineTo(center + pointer, size - pointer / 2)
            lineTo(center, size + pointer)
            close()
        }
        canvas.drawPath(tip, paint)
        canvas.drawCircle(center, center, center - density, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = density
        paint.color = 0x40FFFFFF
        canvas.drawCircle(center, center, center - density, paint)

        paint.style = Paint.Style.FILL
        paint.color = 0xFFFFFFFF.toInt()
        paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = size * 0.32f
        canvas.drawText(place.temperature, center + size * 0.03f, size * 0.47f, paint)
        ContextCompat.getDrawable(context, place.icon)?.run {
            val iconSize = size * 0.32f
            setBounds(
                (center - iconSize / 2).toInt(),
                (size * 0.53f).toInt(),
                (center + iconSize / 2).toInt(),
                (size * 0.53f + iconSize).toInt(),
            )
            draw(canvas)
        }
        return bitmap
    }

    companion object {
        const val PLACE_ZOOM = 3.3
        private const val ROADS_ZOOM = 7f
        private const val STATES_ZOOM = 5f
        private val ROAD_LAYERS = listOf("highway", "road", "railway", "aeroway")
        private const val COVER_MARGIN = 0.35
        private const val MAX_COVER = 3.0
        private const val CAMERA_MILLIS = 350
    }
}