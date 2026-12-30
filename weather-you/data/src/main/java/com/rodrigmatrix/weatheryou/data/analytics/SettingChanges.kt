package com.rodrigmatrix.weatheryou.data.analytics

import com.rodrigmatrix.weatheryou.domain.model.AppSettings

internal const val CARD_ORDER = "card_order"

/** The settings that differ between two versions, with their new value. */
internal fun settingChanges(old: AppSettings, new: AppSettings): List<Pair<String, Any>> {
    // The order of the cards is a long list, so only that it changed is sent.
    val cards = CARD_ORDER to "changed"
    return old.values().zip(new.values())
        .mapNotNull { (before, after) -> after.takeIf { before != after } } +
        listOfNotNull(cards.takeIf { old.weatherCardList != new.weatherCardList })
}

private fun AppSettings.values(): List<Pair<String, Any>> = listOf(
    "temperature_unit" to temperaturePreference,
    "wind_unit" to windUnitPreference,
    "precipitation_unit" to precipitationUnitPreference,
    "distance_unit" to distanceUnitPreference,
    "pressure_unit" to pressureUnitPreference,
    "app_theme" to appThemePreference,
    "color_theme" to appColorPreference,
    "sky_mode" to enableWeatherAnimations,
    "sky_theme_color" to enableThemeColorWithWeatherAnimations,
    "weather_alerts" to enableAlertNotifications,
    "alert_level" to alertLevelPreference,
    "alert_places" to alertPlacesPreference,
)
