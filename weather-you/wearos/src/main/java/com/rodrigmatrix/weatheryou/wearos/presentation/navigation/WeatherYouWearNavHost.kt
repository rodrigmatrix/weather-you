package com.rodrigmatrix.weatheryou.wearos.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.wear.compose.navigation.currentBackStackEntryAsState
import androidx.navigation.navArgument
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.rodrigmatrix.weatheryou.core.compose.ScreenViewEffect
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.model.severityLevel
import com.rodrigmatrix.weatheryou.wearos.presentation.editlocations.EditLocationsScreen
import com.rodrigmatrix.weatheryou.wearos.presentation.details.WearDetailSection
import com.rodrigmatrix.weatheryou.wearos.presentation.details.WearDetailsScreen
import com.rodrigmatrix.weatheryou.wearos.presentation.home.HomeScreen
import com.rodrigmatrix.weatheryou.wearos.presentation.home.viewmodel.HomeViewModel
import com.rodrigmatrix.weatheryou.wearos.presentation.location.AddLocationScreen
import com.rodrigmatrix.weatheryou.wearos.presentation.location.AddLocationViewModel
import com.rodrigmatrix.weatheryou.wearos.presentation.location.SearchLocationScreen
import com.rodrigmatrix.weatheryou.wearos.surfaces.PageRequest
import com.rodrigmatrix.weatheryou.wearos.presentation.settings.SettingsScreen
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun WeatherYouWearNavHost(
    modifier: Modifier = Modifier,
    particleTick: Long,
    requestedPage: PageRequest? = null,
    onPageOpened: () -> Unit = {},
    navController: NavHostController = rememberSwipeDismissableNavController(),
    addLocationViewModel: AddLocationViewModel = koinViewModel<AddLocationViewModel>(),
    analytics: Analytics = koinInject(),
) {
    val currentEntry by navController.currentBackStackEntryAsState()
    ScreenViewEffect(
        analytics = analytics,
        screen = when (val route = currentEntry?.destination?.route?.substringBefore('/')) {
            WeatherYouNavigation.Home.route -> "locations"
            else -> route
        },
    )
    // The navigation graph keeps the first value it was built with, a state stays current.
    val currentRequest by rememberUpdatedState(requestedPage)
    LaunchedEffect(requestedPage) {
        if (requestedPage != null) {
            // Home opens the other pages, so go back there first when the app was left on one of them.
            if (navController.currentDestination != null) {
                navController.popBackStack(WeatherYouNavigation.Home.route, inclusive = false)
            }
            if (requestedPage.section == null) onPageOpened()
        }
    }
    SwipeDismissableNavHost(
        navController = navController,
        startDestination = WeatherYouNavigation.Home.route,
        modifier = modifier,
    ) {
        composable(WeatherYouNavigation.Home.route) {
            HomeScreen(
                navController = navController,
                particleTick = particleTick,
            )
            val homeState by koinViewModel<HomeViewModel>().viewState.collectAsStateWithLifecycle()
            // A tile or complication asked for a page of the city it shows.
            val shownCity = homeState.weatherLocations.run { firstOrNull { it.isCurrentLocation } ?: firstOrNull() }
            val section = currentRequest?.section
            LaunchedEffect(section, shownCity?.id) {
                if (section != null && shownCity != null) {
                    navController.navigate(WeatherYouNavigation.detailsRoute(shownCity.id, section))
                    onPageOpened()
                }
            }
        }
        composable(WeatherYouNavigation.AddLocation.route) { entry ->
            val homeEntry = remember(entry) { navController.getBackStackEntry(WeatherYouNavigation.Home.route) }
            val homeViewModel = koinViewModel<HomeViewModel>(viewModelStoreOwner = homeEntry)
            AddLocationScreen(
                viewModel = addLocationViewModel,
                navController = navController,
                onLocationAdded = { latitude, longitude ->
                    homeViewModel.openAddedLocation(latitude, longitude)
                    navController.popBackStack(WeatherYouNavigation.Home.route, inclusive = false)
                },
            )
        }
        composable(WeatherYouNavigation.SearchLocation.route) {
            SearchLocationScreen(
                viewModel = addLocationViewModel,
                navController = navController,
            )
        }
        composable(WeatherYouNavigation.EditLocations.route) {
            EditLocationsScreen(
                particleTick = particleTick,
            )
        }
        composable(WeatherYouNavigation.Settings.route) {
            SettingsScreen()
        }
        composable(
            route = WeatherYouNavigation.Details.route,
            arguments = listOf(navArgument(WeatherYouNavigation.LOCATION_ID) { type = NavType.IntType }),
        ) { entry ->
            // Shares the home screen's data, so the page opens at once and stays up to date.
            val homeEntry = remember(entry) { navController.getBackStackEntry(WeatherYouNavigation.Home.route) }
            val homeState by koinViewModel<HomeViewModel>(viewModelStoreOwner = homeEntry)
                .viewState.collectAsStateWithLifecycle()
            val locationId = entry.arguments?.getInt(WeatherYouNavigation.LOCATION_ID)
            val section = WearDetailSection.valueOf(entry.arguments?.getString(WeatherYouNavigation.SECTION).orEmpty())
            homeState.weatherLocations.firstOrNull { it.id == locationId }?.let { location ->
                LaunchedEffect(section) { analytics.logSectionViewed(section, location) }
                WearDetailsScreen(section = section, location = location)
            }
        }
    }
}

private fun Analytics.logSectionViewed(section: WearDetailSection, location: WeatherLocation) {
    if (section == WearDetailSection.Alerts) {
        val worst = location.alerts.maxOfOrNull { it.severityLevel } ?: return
        log(AnalyticsEvent.WEATHER_ALERT_VIEWED, AnalyticsParam.SEVERITY to worst)
        return
    }
    // The phone calls this page by another name.
    val metric = if (section == WearDetailSection.Sun) "sunrise_sunset" else section
    log(AnalyticsEvent.WEATHER_METRIC_VIEWED, AnalyticsParam.METRIC to metric)
}
