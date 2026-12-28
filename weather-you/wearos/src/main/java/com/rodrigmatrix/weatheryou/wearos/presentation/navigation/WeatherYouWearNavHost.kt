package com.rodrigmatrix.weatheryou.wearos.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.rodrigmatrix.weatheryou.wearos.presentation.editlocations.EditLocationsScreen
import com.rodrigmatrix.weatheryou.wearos.presentation.details.WearDetailSection
import com.rodrigmatrix.weatheryou.wearos.presentation.details.WearDetailsScreen
import com.rodrigmatrix.weatheryou.wearos.presentation.home.HomeScreen
import com.rodrigmatrix.weatheryou.wearos.presentation.home.viewmodel.HomeViewModel
import com.rodrigmatrix.weatheryou.wearos.presentation.location.AddLocationScreen
import com.rodrigmatrix.weatheryou.wearos.presentation.location.AddLocationViewModel
import com.rodrigmatrix.weatheryou.wearos.presentation.location.SearchLocationScreen
import com.rodrigmatrix.weatheryou.wearos.presentation.settings.SettingsScreen
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun WeatherYouWearNavHost(
    modifier: Modifier = Modifier,
    particleTick: Long,
    navController: NavHostController = rememberSwipeDismissableNavController(),
    addLocationViewModel: AddLocationViewModel = koinViewModel<AddLocationViewModel>(),
) {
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
        }
        composable(WeatherYouNavigation.AddLocation.route) {
            AddLocationScreen(
                viewModel = addLocationViewModel,
                navController = navController,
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
                WearDetailsScreen(section = section, location = location)
            }
        }
    }
}
