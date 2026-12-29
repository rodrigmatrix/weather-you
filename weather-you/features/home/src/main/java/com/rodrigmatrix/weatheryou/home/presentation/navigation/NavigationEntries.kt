package com.rodrigmatrix.weatheryou.home.presentation.navigation

object NavigationEntries {
    const val DETAILS_ROUTE = "details"
    const val ADD_LOCATION_ROUTE = "add_location"
    const val PLUS_ROUTE = "plus"
    const val LOCATION_LIMIT_UPGRADE_ROUTE = "location_limit_upgrade?limit={limit}"
    const val LOCATION_LIMIT_ARG = "limit"

    fun locationLimitUpgradeRoute(limit: Int): String = "location_limit_upgrade?limit=$limit"
}
