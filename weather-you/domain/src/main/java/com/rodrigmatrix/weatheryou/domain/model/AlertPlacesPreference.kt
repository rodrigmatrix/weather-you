package com.rodrigmatrix.weatheryou.domain.model

import com.rodrigmatrix.weatheryou.domain.R

enum class AlertPlacesPreference(
    val title: Int,
) {
    ALL(R.string.alert_places_all),
    CURRENT_LOCATION(R.string.alert_places_current),
}
