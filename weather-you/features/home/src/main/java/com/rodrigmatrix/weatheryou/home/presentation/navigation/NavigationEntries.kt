package com.rodrigmatrix.weatheryou.home.presentation.navigation

object NavigationEntries {
    const val DETAILS_ROUTE = "details"
    const val ADD_LOCATION_ROUTE = "add_location"
    const val PLUS_ROUTE = "plus?trigger={trigger}"
    const val PLUS_TRIGGER_ARG = "trigger"
    const val LOCATION_LIMIT_UPGRADE_ROUTE = "location_limit_upgrade?limit={limit}"
    const val LOCATION_LIMIT_ARG = "limit"

    /** [trigger] is what led there, one of `PlusTrigger`. */
    fun plusRoute(trigger: String): String = "plus?trigger=$trigger"

    fun locationLimitUpgradeRoute(limit: Int): String = "location_limit_upgrade?limit=$limit"
}
