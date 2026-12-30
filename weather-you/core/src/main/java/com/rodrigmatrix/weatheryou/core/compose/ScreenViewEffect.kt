package com.rodrigmatrix.weatheryou.core.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.logScreen

/** Logs each screen once when it opens, and not again after a rotation or theme change. */
@Composable
fun ScreenViewEffect(analytics: Analytics, screen: String?) {
    var lastScreen by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(screen) {
        if (screen == null || screen == lastScreen) return@LaunchedEffect
        lastScreen = screen
        analytics.logScreen(screen)
    }
}
