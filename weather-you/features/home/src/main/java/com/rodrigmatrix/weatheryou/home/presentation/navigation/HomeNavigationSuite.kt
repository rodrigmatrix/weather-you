package com.rodrigmatrix.weatheryou.home.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController

/** Fills the window: the bar sits at the bottom and dims the rest while its options are open. */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun HomeNavigationSuite(
    navController: NavController,
    currentDestination: String,
    onSearchClick: () -> Unit,
    homeScreenNavigator: ThreePaneScaffoldNavigator<Int>,
    @DrawableRes logo: Int,
    isSkyModeEnabled: Boolean,
    onSkyModeChange: (Boolean) -> Unit,
    onColorsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpressiveHomeNavigationSuite(
        navController = navController,
        currentDestination = currentDestination,
        onSearchClick = onSearchClick,
        homeScreenNavigator = homeScreenNavigator,
        logo = logo,
        isSkyModeEnabled = isSkyModeEnabled,
        onSkyModeChange = onSkyModeChange,
        onColorsClick = onColorsClick,
        modifier = modifier,
    )
}
