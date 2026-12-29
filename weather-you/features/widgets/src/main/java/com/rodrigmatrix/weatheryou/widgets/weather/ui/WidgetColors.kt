@file:Suppress("RestrictedApi")

package com.rodrigmatrix.weatheryou.widgets.weather.ui

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.glance.unit.ColorProvider
import com.rodrigmatrix.weatheryou.widgets.R
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetLook

internal data class WidgetColors(
    val content: ColorProvider,
    val muted: ColorProvider,
    val tile: ColorProvider,
    /** The "now" tile. */
    val current: ColorProvider,
    val onCurrent: ColorProvider,
    val accent: ColorProvider,
    val bar: ColorProvider,
    /** Tiles and bars let the sky through. */
    val seeThrough: Boolean,
    val isDaylight: Boolean,
) {
    companion object {
        private val white = ColorProvider(Color.White)

        fun of(look: WidgetLook, isDaylight: Boolean) = when (look) {
            WidgetLook.Sky -> WidgetColors(
                content = white,
                muted = ColorProvider(Color(0xE6FFFFFF)),
                tile = white,
                current = ColorProvider(if (isDaylight) Color(0xFF123F6D) else Color(0xFF56689A)),
                onCurrent = white,
                accent = white,
                bar = white,
                seeThrough = true,
                isDaylight = isDaylight,
            )
            WidgetLook.Wallpaper -> WidgetColors(
                content = ColorProvider(R.color.widget_content),
                muted = ColorProvider(R.color.widget_muted),
                tile = ColorProvider(R.color.widget_tile),
                current = ColorProvider(R.color.widget_current),
                onCurrent = white,
                accent = ColorProvider(R.color.widget_accent),
                bar = ColorProvider(R.color.widget_bar),
                seeThrough = false,
                isDaylight = isDaylight,
            )
        }
    }
}

/** Warmer is always amber and cooler always blue, whatever the look. */
internal val WarmerContainer = ColorProvider(Color(0xFFFFD08A))
internal val OnWarmer = ColorProvider(Color(0xFF452B00))
internal val CoolerContainer = ColorProvider(Color(0xFFB5DCFF))
internal val OnCooler = ColorProvider(Color(0xFF00325A))

internal val LocalWidgetColors = staticCompositionLocalOf { WidgetColors.of(WidgetLook.Sky, isDaylight = true) }

internal val shapeColor = ColorProvider(R.color.widget_background)
