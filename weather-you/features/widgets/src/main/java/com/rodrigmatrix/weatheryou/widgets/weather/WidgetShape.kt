@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.rodrigmatrix.weatheryou.widgets.weather

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.graphics.shapes.RoundedPolygon

/**
 * The outline of the shape widget. Each widget on the home screen keeps its own choice.
 *
 * @property polygon the outline, or null for the scallops of the app logo
 * @property contentScale how much of the shape the text may use without touching its edge
 * @property contentShift where the middle of the open space is, as a share of the height
 * @property showsCity whether the shape is wide enough below the temperature for the city name
 */
enum class WidgetShape(
    internal val polygon: RoundedPolygon?,
    internal val contentScale: Float = 1f,
    internal val contentShift: Float = 0f,
    internal val showsCity: Boolean = true,
) {
    Cookie(null),
    Circle(MaterialShapes.Circle),
    Square(MaterialShapes.Square),
    Cookie4(MaterialShapes.Cookie4Sided),
    Cookie6(MaterialShapes.Cookie6Sided),
    Clover4(MaterialShapes.Clover4Leaf, contentScale = 0.92f),
    Clover8(MaterialShapes.Clover8Leaf, contentScale = 0.92f),
    Sunny(MaterialShapes.Sunny, contentScale = 0.86f),
    Flower(MaterialShapes.Flower, contentScale = 0.82f, showsCity = false),
    Puffy(MaterialShapes.Puffy, contentScale = 0.86f, showsCity = false),
    Pentagon(MaterialShapes.Pentagon, contentScale = 0.86f, contentShift = 0.03f),
    Gem(MaterialShapes.Gem, contentScale = 0.88f),
    Arch(MaterialShapes.Arch, contentScale = 0.95f, contentShift = 0.02f),
    Heart(MaterialShapes.Heart, contentScale = 0.76f, contentShift = 0.03f, showsCity = false);

    companion object {
        val Key = stringPreferencesKey("shape")

        fun from(preferences: Preferences): WidgetShape = entries.find { it.name == preferences[Key] } ?: Cookie
    }
}
