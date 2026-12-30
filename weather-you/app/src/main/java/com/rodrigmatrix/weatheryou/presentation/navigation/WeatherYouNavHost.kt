@file:OptIn(ExperimentalMaterial3AdaptiveApi::class)

package com.rodrigmatrix.weatheryou.presentation.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.rodrigmatrix.weatheryou.ads.consent.AdConsent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.rodrigmatrix.weatheryou.addlocation.AddLocationScreen
import com.rodrigmatrix.weatheryou.ads.ui.ExpressiveNativeAdCard
import com.rodrigmatrix.weatheryou.ads.ui.NativeAdPlacement
import com.rodrigmatrix.weatheryou.alerts.AlertChecks
import com.rodrigmatrix.weatheryou.components.expressive.LocalWeatherMapCard
import com.rodrigmatrix.weatheryou.core.extensions.toast
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.analytics.PlusTrigger
import com.rodrigmatrix.weatheryou.domain.model.PLUS_AVAILABLE
import com.rodrigmatrix.weatheryou.presentation.about.AboutScreen
import com.rodrigmatrix.weatheryou.presentation.donation.LocationLimitScreen
import com.rodrigmatrix.weatheryou.presentation.donation.LocationLimitUpgradeScreen
import com.rodrigmatrix.weatheryou.presentation.donation.PlusCard
import com.rodrigmatrix.weatheryou.presentation.donation.PlusScreen
import com.rodrigmatrix.weatheryou.domain.model.PremiumPlanTier
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeScreen
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeUiState
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeViewEffect
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeViewModel
import com.rodrigmatrix.weatheryou.home.presentation.navigation.HomeEntry
import com.rodrigmatrix.weatheryou.home.presentation.navigation.NavigationEntries
import com.rodrigmatrix.weatheryou.presentation.map.weatherMapCard
import com.rodrigmatrix.weatheryou.presentation.onboarding.onboardingTestSection
import com.rodrigmatrix.weatheryou.settings.presentation.settings.SettingsScreen
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@OptIn(ExperimentalPermissionsApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.WeatherHomeNavHost(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    homeViewState: HomeUiState,
    onUpdateWidgets: () -> Unit,
    homeScreenNavigator: ThreePaneScaffoldNavigator<Int>,
    modifier: Modifier = Modifier,
    openColors: Boolean = false,
    onColorsOpened: () -> Unit = { },
    analytics: Analytics = koinInject(),
) {
    val context = LocalContext.current
    NavHost(
        navController = navController,
        startDestination = HomeEntry.Locations.route,
        modifier = modifier,
    ) {
        composable(HomeEntry.Locations.route) {
            CompositionLocalProvider(LocalWeatherMapCard provides weatherMapCard) {
                HomeScreen(
                    navController = navController,
                    homeUiState = homeViewState,
                    homeViewEffect = homeViewModel.viewEffect,
                    navigator = homeScreenNavigator,
                    onAddLocation = {
                        navController.navigate(NavigationEntries.ADD_LOCATION_ROUTE)
                    },
                    onPermissionGranted = homeViewModel::onLocationPermissionGranted,
                    onDialogStateChanged = homeViewModel::onDialogStateChanged,
                    onSwipeRefresh = homeViewModel::loadLocations,
                    onLocationSelected = homeViewModel::selectLocation,
                    onDeleteLocation = homeViewModel::deleteLocation,
                    onOrderChanged = homeViewModel::orderLocations,
                    onUpdateWidgets = onUpdateWidgets,
                    onAddedLocationOpened = homeViewModel::onAddedLocationOpened,
                    animatedVisibilityScope = this@composable,
                    sharedTransitionScope = this@WeatherHomeNavHost,
                    homeNativeAdSlot = {
                        ExpressiveNativeAdCard(
                            placement = NativeAdPlacement.HOME,
                            onRemoveAdsClick = { navController.openPlus(PlusTrigger.HOME_AD) },
                        )
                    },
                    detailsNativeAdSlot = {
                        ExpressiveNativeAdCard(
                            placement = NativeAdPlacement.DETAILS,
                            useGlassStyle = true,
                            onRemoveAdsClick = { navController.openPlus(PlusTrigger.DETAILS_AD) },
                        )
                    },
                )
            }
        }
        composable(HomeEntry.Settings.route) {
            SettingsScreen(
                onFetchLocations = { },
                debugSection = onboardingTestSection,
                openColors = openColors,
                onColorsOpened = onColorsOpened,
                onAlertNotificationsAllowed = { AlertChecks.checkNow(context) },
            )
        }
        composable(HomeEntry.About.route) {
            val activity = LocalActivity.current
            val adConsent: AdConsent = koinInject()
            val hasPrivacyOptions by adConsent.hasPrivacyOptions.collectAsState()
            AboutScreen(
                donationContent = {
                    if (PLUS_AVAILABLE) PlusCard(onClick = { navController.openPlus(PlusTrigger.ABOUT) })
                },
                onAdPrivacyClick = activity?.takeIf { hasPrivacyOptions }?.let { { adConsent.showPrivacyOptions(it) } },
            )
        }
        if (PLUS_AVAILABLE) {
            composable(NavigationEntries.PLUS_ROUTE) { backStackEntry ->
                PlusScreen(
                    onDismiss = { navController.popBackStack() },
                    trigger = backStackEntry.arguments?.getString(NavigationEntries.PLUS_TRIGGER_ARG)
                        ?: PlusTrigger.ABOUT,
                )
            }
        }
        composable(NavigationEntries.ADD_LOCATION_ROUTE) {
            AddLocationScreen(
                navController = navController,
                onLocationLimitReached = { limit ->
                    navController.navigate(NavigationEntries.locationLimitUpgradeRoute(limit))
                },
                onLocationAdded = { latitude, longitude ->
                    homeViewModel.openAddedLocation(latitude, longitude)
                    navController.popBackStack(HomeEntry.Locations.route, inclusive = false)
                },
            )
        }
        composable(
            route = NavigationEntries.LOCATION_LIMIT_UPGRADE_ROUTE,
            arguments = listOf(
                navArgument(NavigationEntries.LOCATION_LIMIT_ARG) {
                    type = NavType.IntType
                    defaultValue = PremiumPlanTier.FREE.defaultLocationLimit
                },
            ),
        ) { backStackEntry ->
            val limit = backStackEntry.arguments
                ?.getInt(NavigationEntries.LOCATION_LIMIT_ARG)
                ?: PremiumPlanTier.FREE.defaultLocationLimit
            val onDismiss: () -> Unit = {
                analytics.log(AnalyticsEvent.LOCATION_LIMIT_ACTION, AnalyticsParam.ACTION to "close")
                navController.popBackStack()
            }
            val onManageLocations: () -> Unit = {
                analytics.log(AnalyticsEvent.LOCATION_LIMIT_ACTION, AnalyticsParam.ACTION to "manage")
                navController.popBackStack(HomeEntry.Locations.route, inclusive = false)
            }
            if (PLUS_AVAILABLE) {
                LocationLimitUpgradeScreen(
                    onDismiss = onDismiss,
                    onManageLocations = onManageLocations,
                    initialLimit = limit,
                    onPlusActive = { navController.popBackStack() },
                )
            } else {
                LocationLimitScreen(onDismiss, onManageLocations, limit)
            }
        }
    }
}

private fun NavHostController.openPlus(trigger: String) {
    navigate(NavigationEntries.plusRoute(trigger)) { launchSingleTop = true }
}
