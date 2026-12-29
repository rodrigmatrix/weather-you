package com.rodrigmatrix.weatheryou.presentation.map

import android.content.Context
import android.graphics.Bitmap
import android.view.View
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import org.maplibre.android.style.layers.TransitionOptions
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.style.sources.ImageSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

private const val PLACES_ID = "weatheryou_places"

/** Keeps the weather picture, the city bubbles and the camera of one map in sync. */
internal class WeatherMapController(
    private val context: Context,
    private val mapView: MapView,
    private val map: MapLibreMap,
    private val style: Style,
    private val dark: Boolean,
) {
    private val visibleArea = MutableStateFlow<MapArea?>(null)
    private val density = context.resources.displayMetrics.density

    /** Two pictures, so one weather type can fade into the next. */
    private val slots = listOf(Slot("weatheryou_weather_a"), Slot("weatheryou_weather_b"))
    private var activeSlot = 0
    private var window: WeatherWindow? = null
    private val bubbles = mutableMapOf<Int, PlaceBubble>()

    var shownLayer by mutableStateOf<MapLayer?>(null)
        private set

    private class Slot(val id: String) {
        var window: WeatherWindow? = null
        var position = -1f
        var bitmaps: List<Bitmap> = emptyList()
        var nextBitmap = 0
    }

    /** Resamples [field] whenever the map shows an area that is not covered well enough. */
    suspend fun follow(field: WeatherField): Unit = coroutineScope {
        val onMove = MapLibreMap.OnCameraMoveListener { visibleArea.value = area() }
        val onLayout = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> visibleArea.value = area() }
        map.addOnCameraMoveListener(onMove)
        mapView.addOnLayoutChangeListener(onLayout)
        visibleArea.value = area()
        launch {
            visibleArea.filterNotNull().collectLatest { visible ->
                val current = window?.takeIf { it.field === field }?.area
                val isSharp = current != null && current.height < visible.height * MAX_COVER &&
                    current.width < visible.width * MAX_COVER
                if (current == null || !isSharp || !current.contains(visible.inWorld())) {
                    window = withContext(Dispatchers.Default) {
                        WeatherWindow.create(field, visible.expanded(COVER_MARGIN))
                    }
                }
            }
        }
        try {
            awaitCancellation()
        } finally {
            map.removeOnCameraMoveListener(onMove)
            mapView.removeOnLayoutChangeListener(onLayout)
        }
    }

    suspend fun draw(position: Float) {
        val current = window ?: return
        val isNewLayer = shownLayer != current.field.layer
        val slot = slots[if (isNewLayer && shownLayer != null) 1 - activeSlot else activeSlot]
        val isNewWindow = slot.window !== current
        if (!isNewLayer && !isNewWindow && position == slot.position) return
        if (isNewWindow) slot.bitmaps = List(2) { createBitmap(current.width, current.height) }
        val bitmap = slot.bitmaps[slot.nextBitmap]
        slot.nextBitmap = 1 - slot.nextBitmap
        withContext(Dispatchers.Default) { current.draw(position, bitmap) }
        if (!style.isFullyLoaded) return
        val source = style.getSourceAs<ImageSource>(slot.id)
        if (source == null) {
            style.addSource(ImageSource(slot.id, current.area.toQuad(), bitmap))
            val layer = RasterLayer(slot.id, slot.id).withProperties(
                PropertyFactory.rasterFadeDuration(0f),
                PropertyFactory.rasterOpacity(if (shownLayer == null) 1f else 0f),
            )
            layer.rasterOpacityTransition = TransitionOptions(FADE_MILLIS, 0)
            if (style.getLayer(MapStyle.COASTLINE_ID) != null) {
                style.addLayerBelow(layer, MapStyle.COASTLINE_ID)
            } else {
                style.addLayer(layer)
            }
        } else {
            if (isNewWindow) source.setCoordinates(current.area.toQuad())
            source.setImage(bitmap)
        }
        slot.window = current
        slot.position = position
        if (isNewLayer) {
            style.getLayer(slots[1 - slots.indexOf(slot)].id)?.setProperties(PropertyFactory.rasterOpacity(0f))
            style.getLayer(slot.id)?.setProperties(PropertyFactory.rasterOpacity(1f))
            activeSlot = slots.indexOf(slot)
            shownLayer = current.field.layer
            colorLabels()
        }
    }

    /** Puts [places] on the map. Only bubbles whose text or colour changed are drawn again. */
    fun showPlaces(places: List<MapPlace>, field: WeatherField, position: Float, units: MapUnits) {
        if (!style.isFullyLoaded) return
        places.forEach { place ->
            val bubble = PlaceBubble.of(place, field, position, units)
            if (bubbles[place.id] != bubble) {
                style.addImage(place.imageId, bubble.draw(context, place.isMain))
                bubbles[place.id] = bubble
            }
        }
        val collection = FeatureCollection.fromFeatures(
            places.map { place ->
                Feature.fromGeometry(Point.fromLngLat(place.longitude, place.latitude)).apply {
                    addStringProperty("name", place.name)
                    addStringProperty("image", place.imageId)
                    addNumberProperty("order", if (place.isMain) 0 else 1)
                }
            },
        )
        val source = style.getSourceAs<GeoJsonSource>(PLACES_ID)
        if (source != null) {
            if (places != shownPlaces) source.setGeoJson(collection)
        } else {
            style.addSource(GeoJsonSource(PLACES_ID, collection))
            style.addLayer(placesLayer())
            colorLabels()
        }
        shownPlaces = places
    }

    private var shownPlaces: List<MapPlace>? = null

    private val MapPlace.imageId get() = "place_bubble_$id"

    private fun placesLayer() = SymbolLayer(PLACES_ID, PLACES_ID).withProperties(
        PropertyFactory.iconImage(Expression.get("image")),
        PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
        PropertyFactory.symbolSortKey(Expression.get("order")),
        PropertyFactory.textField(Expression.get("name")),
        PropertyFactory.textFont(arrayOf("Noto Sans Bold")),
        PropertyFactory.textSize(13f),
        PropertyFactory.textAnchor(Property.TEXT_ANCHOR_TOP),
        PropertyFactory.textOffset(arrayOf(0f, 0.2f)),
        PropertyFactory.textOptional(true),
        PropertyFactory.textHaloWidth(1.3f),
    )

    /** The wind map is always deep blue, so it needs light labels in both themes. */
    private fun colorLabels() {
        val onDark = dark || shownLayer == MapLayer.Wind
        style.layers.filterIsInstance<SymbolLayer>().forEach {
            it.setProperties(
                PropertyFactory.textColor(if (onDark) "#F4F6F7" else "#22282C"),
                PropertyFactory.textHaloColor(if (onDark) "rgba(32,35,38,0.65)" else "rgba(255,255,255,0.8)"),
            )
        }
    }

    fun zoomBy(amount: Double) = map.animateCamera(CameraUpdateFactory.zoomBy(amount), CAMERA_MILLIS)

    fun goTo(place: MapPlace) = map.animateCamera(
        CameraUpdateFactory.newLatLngZoom(LatLng(place.latitude, place.longitude), PLACE_ZOOM),
        CAMERA_MILLIS * 2,
    )

    /** The part of the world on screen right now. */
    fun area(): MapArea? {
        val camera = map.cameraPosition
        val target = camera.target ?: return null
        if (mapView.width == 0 || mapView.height == 0) return null
        return MapArea.around(
            target.latitude,
            target.longitude,
            camera.zoom,
            mapView.width / density.toDouble(),
            mapView.height / density.toDouble(),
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

    companion object {
        const val PLACE_ZOOM = 3.6
        private const val COVER_MARGIN = 0.35
        private const val MAX_COVER = 3.0
        private const val CAMERA_MILLIS = 350
        private const val FADE_MILLIS = 350L
    }
}