package com.rodrigmatrix.weatheryou.alerts

import android.content.Context
import androidx.core.content.edit
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val FILE = "alert_notifications"
private const val NOTIFIED = "notified"

class NotifiedAlertsStore(context: Context) {

    private val preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    fun read(): List<NotifiedAlert> = preferences.getString(NOTIFIED, null)
        ?.let { runCatching { json.decodeFromString<List<NotifiedAlert>>(it) }.getOrNull() }
        .orEmpty()

    fun write(alerts: List<NotifiedAlert>) {
        preferences.edit(commit = true) { putString(NOTIFIED, json.encodeToString(alerts)) }
    }
}
