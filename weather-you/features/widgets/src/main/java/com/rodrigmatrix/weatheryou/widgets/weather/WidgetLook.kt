package com.rodrigmatrix.weatheryou.widgets.weather

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey

/** How a widget is coloured. Each widget on the home screen keeps its own choice. */
enum class WidgetLook {
    /** Follows the weather and the time of day. */
    Sky,

    /** Follows the colours of the phone, in light and dark. */
    Wallpaper;

    companion object {
        val Key = stringPreferencesKey("look")

        fun from(preferences: Preferences): WidgetLook? = entries.find { it.name == preferences[Key] }
    }
}
