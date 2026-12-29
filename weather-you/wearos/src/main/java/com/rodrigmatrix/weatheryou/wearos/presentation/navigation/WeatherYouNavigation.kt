package com.rodrigmatrix.weatheryou.wearos.presentation.navigation

import com.rodrigmatrix.weatheryou.wearos.presentation.details.WearDetailSection

enum class WeatherYouNavigation(val route: String) {
    Home("home"),
    AddLocation("add_location"),
    SearchLocation("search_location"),
    EditLocations("edit_locations"),
    Settings("settings"),
    Details("details/{locationId}/{section}");

    companion object {
        const val LOCATION_ID = "locationId"
        const val SECTION = "section"

        fun detailsRoute(locationId: Int, section: WearDetailSection) = "details/$locationId/${section.name}"
    }
}