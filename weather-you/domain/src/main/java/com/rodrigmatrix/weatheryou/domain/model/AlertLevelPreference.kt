package com.rodrigmatrix.weatheryou.domain.model

import com.rodrigmatrix.weatheryou.domain.R

enum class AlertLevelPreference(
    val title: Int,
    val minimumSeverity: AlertSeverity,
) {
    ALL(R.string.alert_level_all, AlertSeverity.UNKNOWN),
    SEVERE(R.string.alert_level_severe, AlertSeverity.SEVERE),
}
