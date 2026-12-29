package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateMapOf
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition

/**
 * One sky drawn behind the whole window on large screens, shared by the list and details panes.
 *
 * Panes stay transparent over it, so there is no seam between them. The details pane reports the
 * conditions it is showing (for example, a tapped hour) so the shared sky can follow.
 */
@Stable
class SharedSkyState {

    private val skies = mutableStateMapOf<Int, Pair<WeatherCondition, Boolean>>()

    /** The condition and daylight shown for this location, or null before details report one. */
    fun skyFor(locationId: Int): Pair<WeatherCondition, Boolean>? = skies[locationId]

    fun report(locationId: Int, condition: WeatherCondition, isDaylight: Boolean) {
        skies[locationId] = condition to isDaylight
    }
}

/** Non-null when content is drawn directly over the window-wide sky. */
val LocalSharedSky = compositionLocalOf<SharedSkyState?> { null }
