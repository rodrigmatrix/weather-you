package com.rodrigmatrix.weatheryou.tv.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.rodrigmatrix.weatheryou.domain.R
import kotlinx.serialization.Serializable

enum class TvScreenEntry(
    val route: TvRoutes,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    @StringRes val stringRes: Int,
) {
    Locations(
        route = TvRoutes.Home,
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Rounded.Home,
        stringRes = R.string.locations,
    ),
    SEARCH(
        route = TvRoutes.Search,
        icon = Icons.Outlined.Search,
        selectedIcon = Icons.Rounded.Search,
        stringRes = R.string.search_location,
    ),
    Settings(
        route = TvRoutes.Settings,
        icon = Icons.Outlined.Settings,
        selectedIcon = Icons.Rounded.Settings,
        stringRes = R.string.settings,
    ),
    About(
        route = TvRoutes.About,
        icon = Icons.Outlined.Info,
        selectedIcon = Icons.Rounded.Info,
        stringRes = R.string.about,
    ),
}

interface TvRoutes {

    @Serializable
    object Search : TvRoutes

    @Serializable
    object Home : TvRoutes

    @Serializable
    object Settings : TvRoutes

    @Serializable
    object About : TvRoutes
}

val Array<TvScreenEntry>.routes
    get() = this.map { it.route }