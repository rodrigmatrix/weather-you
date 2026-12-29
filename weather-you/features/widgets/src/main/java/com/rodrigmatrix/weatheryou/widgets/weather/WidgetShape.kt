@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.rodrigmatrix.weatheryou.widgets.weather

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.graphics.shapes.RoundedPolygon
import com.rodrigmatrix.weatheryou.widgets.weather.ui.ShapeFit
import com.rodrigmatrix.weatheryou.widgets.weather.ui.shapeFit

/**
 * The outline of the shape widget: every shape of the Material 3 Expressive library, in its order.
 * The names are saved, so they must not change.
 */
enum class WidgetShape(internal val polygon: RoundedPolygon) {
    Circle(MaterialShapes.Circle),
    Square(MaterialShapes.Square),
    Slanted(MaterialShapes.Slanted),
    Arch(MaterialShapes.Arch),
    SemiCircle(MaterialShapes.SemiCircle),
    Oval(MaterialShapes.Oval),
    Pill(MaterialShapes.Pill),
    Triangle(MaterialShapes.Triangle),
    Arrow(MaterialShapes.Arrow),
    Fan(MaterialShapes.Fan),
    Diamond(MaterialShapes.Diamond),
    ClamShell(MaterialShapes.ClamShell),
    Pentagon(MaterialShapes.Pentagon),
    Gem(MaterialShapes.Gem),
    VerySunny(MaterialShapes.VerySunny),
    Sunny(MaterialShapes.Sunny),
    Cookie4(MaterialShapes.Cookie4Sided),
    Cookie6(MaterialShapes.Cookie6Sided),
    Cookie7(MaterialShapes.Cookie7Sided),

    /** The shape of the app logo. */
    Cookie(MaterialShapes.Cookie9Sided),
    Cookie12(MaterialShapes.Cookie12Sided),
    Clover4(MaterialShapes.Clover4Leaf),
    Clover8(MaterialShapes.Clover8Leaf),
    Burst(MaterialShapes.Burst),
    SoftBurst(MaterialShapes.SoftBurst),
    Boom(MaterialShapes.Boom),
    SoftBoom(MaterialShapes.SoftBoom),
    Flower(MaterialShapes.Flower),
    Puffy(MaterialShapes.Puffy),
    PuffyDiamond(MaterialShapes.PuffyDiamond),
    Ghostish(MaterialShapes.Ghostish),
    PixelCircle(MaterialShapes.PixelCircle),
    PixelTriangle(MaterialShapes.PixelTriangle),
    Bun(MaterialShapes.Bun),
    Heart(MaterialShapes.Heart);

    private val plainFit by lazy { shapeFit(polygon, showsCity = false) }
    private val cityFit by lazy { shapeFit(polygon, showsCity = true) }

    internal fun fit(showsCity: Boolean): ShapeFit = if (showsCity) cityFit else plainFit
}

/** What the shape widget lets people choose. Each widget on the home screen keeps its own choice. */
data class ShapeStyle(
    val shape: WidgetShape = WidgetShape.Cookie,
    val showsCity: Boolean = false,
) {
    internal fun save(preferences: MutablePreferences) {
        preferences[ShapeKey] = shape.name
        preferences[CityKey] = showsCity
    }

    companion object {
        private val ShapeKey = stringPreferencesKey("shape")
        private val CityKey = booleanPreferencesKey("shape_city")

        internal fun from(preferences: Preferences): ShapeStyle {
            val default = ShapeStyle()
            return ShapeStyle(
                shape = WidgetShape.entries.find { it.name == preferences[ShapeKey] } ?: default.shape,
                showsCity = preferences[CityKey] ?: default.showsCity,
            )
        }
    }
}
