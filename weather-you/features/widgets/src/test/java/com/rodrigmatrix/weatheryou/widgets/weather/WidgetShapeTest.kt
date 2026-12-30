package com.rodrigmatrix.weatheryou.widgets.weather

import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class WidgetShapeTest {

    @Test
    fun `offers 31 different shapes`() {
        assertEquals(31, WidgetShape.entries.distinctBy { it.polygon }.size)
    }

    @Test
    fun `every shape has room for readable content near its middle`() {
        WidgetShape.entries.forEach { shape ->
            listOf(false, true).forEach { showsCity ->
                val fit = shape.fit(showsCity)
                assertTrue("$shape $fit", fit.scale >= 0.8f)
                assertTrue("$shape $fit", abs(fit.x - 0.5f) <= 0.15f && abs(fit.y - 0.5f) <= 0.2f)
            }
        }
    }

    @Test
    fun `widgets saved before the city could be hidden keep their shape`() {
        val saved = mutablePreferencesOf(stringPreferencesKey("shape") to "Flower")
        assertEquals(ShapeStyle(WidgetShape.Flower, showsCity = false), ShapeStyle.from(saved))
    }

    @Test
    fun `widgets with a shape that was removed get the default one`() {
        val saved = mutablePreferencesOf(stringPreferencesKey("shape") to "Heart")
        assertEquals(ShapeStyle(), ShapeStyle.from(saved))
    }

    @Test
    fun `keeps what was chosen`() {
        val saved = mutablePreferencesOf()
        val style = ShapeStyle(WidgetShape.PixelCircle, showsCity = true)
        style.save(saved)
        assertEquals(style, ShapeStyle.from(saved))
    }
}
