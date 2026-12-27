package com.rodrigmatrix.weatheryou.home.presentation.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalSharedTransitionApi::class
)
@Composable
fun SharedTransitionScope.HomeNavigationSuite(
    navController: NavController,
    currentDestination: String,
    onSearchClick: () -> Unit,
    homeScreenNavigator: ThreePaneScaffoldNavigator<Int>,
    modifier: Modifier = Modifier,
) {
    ExpressiveHomeNavigationSuite(
        navController = navController,
        currentDestination = currentDestination,
        onSearchClick = onSearchClick,
        homeScreenNavigator = homeScreenNavigator,
        modifier = modifier,
    )
}
