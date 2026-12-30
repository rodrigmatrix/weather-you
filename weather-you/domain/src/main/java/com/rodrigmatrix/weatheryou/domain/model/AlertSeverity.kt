package com.rodrigmatrix.weatheryou.domain.model

import java.util.Locale

/** From least to most serious. */
enum class AlertSeverity {
    UNKNOWN,
    MINOR,
    MODERATE,
    SEVERE,
    EXTREME,
}

/** Apple Weather sends English codes. INMET alerts keep their own Portuguese levels on Portuguese devices. */
val WeatherAlert.severityLevel: AlertSeverity
    get() {
        val text = severity.lowercase(Locale.ROOT)
        return when {
            text == "extreme" || "grande perigo" in text -> AlertSeverity.EXTREME
            text == "moderate" || "perigo potencial" in text -> AlertSeverity.MODERATE
            text == "severe" || "perigo" in text -> AlertSeverity.SEVERE
            text == "minor" -> AlertSeverity.MINOR
            else -> AlertSeverity.UNKNOWN
        }
    }
