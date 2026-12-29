package com.rodrigmatrix.weatheryou.home.presentation.navigation

import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.window.core.layout.WindowHeightSizeClass
import androidx.window.core.layout.WindowWidthSizeClass

/**
 * Bottom bar on narrow windows, side rail on everything wider. The Material default also picks the
 * bottom bar for short windows, which takes too much of a phone's height in landscape.
 */
fun homeNavigationSuiteType(adaptiveInfo: WindowAdaptiveInfo): NavigationSuiteType =
    if (adaptiveInfo.windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.COMPACT) {
        NavigationSuiteType.NavigationBar
    } else {
        NavigationSuiteType.NavigationRail
    }

/** True for a phone in landscape: wide enough for a rail, too short for tall chrome. */
fun WindowAdaptiveInfo.isShortWindow(): Boolean =
    windowSizeClass.windowHeightSizeClass == WindowHeightSizeClass.COMPACT