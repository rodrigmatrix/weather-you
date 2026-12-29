package com.rodrigmatrix.weatheryou.wearos.surfaces

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.rodrigmatrix.weatheryou.wearos.presentation.MainActivity
import com.rodrigmatrix.weatheryou.wearos.presentation.details.WearDetailSection

const val EXTRA_SECTION = "open_section"

/** The page a tile or complication asked for. Without a [section] that is the home screen. */
data class PageRequest(val section: WearDetailSection?)

/** Null when the app was opened from somewhere else, so it stays where it was. */
fun Intent.pageRequest(): PageRequest? = getStringExtra(EXTRA_SECTION)?.let { name ->
    PageRequest(WearDetailSection.entries.firstOrNull { it.name == name })
}

fun openAppIntent(context: Context, section: WearDetailSection?): PendingIntent = PendingIntent.getActivity(
    context,
    // Extras alone don't make a pending intent unique, so each page has its own code.
    section?.let { it.ordinal + 1 } ?: 0,
    Intent(context, MainActivity::class.java).putExtra(EXTRA_SECTION, section?.name.orEmpty()),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
)
