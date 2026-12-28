package com.rodrigmatrix.weatheryou.presentation.map

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** The free OpenFreeMap background, recoloured so the weather on top stays easy to read. */
internal object MapStyle {
    const val COASTLINE_ID = "weatheryou_coastline"
    private const val STYLE_URL = "https://tiles.openfreemap.org/styles/dark"
    private val roads = listOf("highway", "road", "railway", "aeroway")
    private val removed = listOf("landcover", "landuse", "building", "place_suburb", "place_village")
    private val mutex = Mutex()
    private var original: String? = null

    /** Which half of the background to build: weather goes between the ground and the labels. */
    enum class Part { All, Ground, Labels }

    suspend fun json(dark: Boolean, part: Part = Part.All): String {
        val source = mutex.withLock { original ?: withContext(Dispatchers.IO) { download() }.also { original = it } }
        return withContext(Dispatchers.Default) { restyle(JSONObject(source), dark, part).toString() }
    }

    private fun download(): String {
        val connection = URL(STYLE_URL).openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        return try {
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun restyle(style: JSONObject, dark: Boolean, part: Part): JSONObject {
        val ground = if (dark) "#4A4D50" else "#EDEFEC"
        val water = if (dark) "#3B3F43" else "#CDD9DF"
        val line = if (dark) "#B3FFFFFF".toRgba() else "#8C30383D".toRgba()
        val text = if (dark) "#F4F6F7" else "#22282C"
        val halo = if (dark) "#A6202326".toRgba() else "#CCFFFFFF".toRgba()
        val source = style.getJSONArray("layers")
        val layers = JSONArray()
        var hasCoastline = false
        for (index in 0 until source.length()) {
            val layer = source.getJSONObject(index)
            val id = layer.getString("id")
            if (removed.any(id::startsWith)) continue
            val isSymbol = layer.getString("type") == "symbol"
            val isTop = isSymbol || id.startsWith("boundary")
            if (part == Part.Ground && isTop || part == Part.Labels && !isTop) continue
            val paint = layer.optJSONObject("paint") ?: JSONObject().also { layer.put("paint", it) }
            when {
                id == "background" -> paint.put("background-color", ground)
                id == "water" -> paint.put("fill-color", water)
                id.startsWith("waterway") -> paint.put("line-color", water)
                roads.any(id::startsWith) -> layer.put("minzoom", 7)
                id.startsWith("boundary") -> {
                    if (!hasCoastline) {
                        layers.put(coastline(line))
                        hasCoastline = true
                    }
                    paint.put("line-color", line).put("line-opacity", 0.55)
                }
                id == "place_state" -> layer.put("minzoom", 5)
            }
            if (isSymbol) {
                paint.put("text-color", text).put("text-halo-color", halo).put("text-halo-width", 1.1)
                if (id.startsWith("place_city") || id.startsWith("place_town")) {
                    (layer.optJSONObject("layout") ?: JSONObject().also { layer.put("layout", it) })
                        .put("text-transform", "none")
                }
            }
            layers.put(layer)
        }
        return style.put("layers", layers)
    }

    /** Seas stand out, small lakes stay quiet. */
    private val coastOpacity = JSONArray("[\"match\",[\"get\",\"class\"],\"ocean\",0.7,0.18]")

    private fun coastline(color: String) = JSONObject()
        .put("id", COASTLINE_ID)
        .put("type", "line")
        .put("source", "openmaptiles")
        .put("source-layer", "water")
        .put("paint", JSONObject().put("line-color", color).put("line-width", 0.9).put("line-opacity", coastOpacity))

    private fun String.toRgba(): String {
        val value = removePrefix("#").toLong(16)
        val alpha = (value shr 24 and 0xFF) / 255f
        return "rgba(${value shr 16 and 0xFF},${value shr 8 and 0xFF},${value and 0xFF},$alpha)"
    }
}