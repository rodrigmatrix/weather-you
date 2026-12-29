package com.rodrigmatrix.weatheryou.home.presentation.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.rodrigmatrix.weatheryou.components.expressive.LocalSharedSky
import com.rodrigmatrix.weatheryou.components.extensions.getGradientList
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeNavigationRail(
    navController: NavController,
    currentDestination: String,
    homeViewState: HomeUiState,
    appSettings: AppSettings,
) {
    val state = rememberWideNavigationRailState()
    val scope = rememberCoroutineScope()
    val isOverSky = LocalSharedSky.current != null && currentDestination == HomeEntry.Locations.route
    val contentColor by animateColorAsState(
        targetValue = if (isOverSky) Color.White else WeatherYouTheme.colorScheme.onSurface,
        animationSpec = tween(1200),
        label = "railContentColor",
    )
    Crossfade(
        if (appSettings.enableWeatherAnimations && currentDestination == HomeEntry.Locations.route) {
            Color.Transparent
        } else {
            NavigationRailDefaults.ContainerColor
        },
        animationSpec = tween(1200),
    ) { color ->
        if (currentWindowAdaptiveInfo().isShortWindow()) {
            ShortWindowNavigationRail(
                currentDestination = currentDestination,
                containerColor = color,
                contentColor = contentColor,
                onSearchClick = { navController.navigate(NavigationEntries.ADD_LOCATION_ROUTE) },
                onEntryClick = { navController.navigate(it.route) },
            )
            return@Crossfade
        }
        val expandedLabel = stringResource(DomainR.string.menu_expanded)
        val collapsedLabel = stringResource(DomainR.string.menu_collapsed)
        WideNavigationRail(
            header = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    IconButton(
                        onClick = {
                            scope.launch {
                                if (state.targetValue == WideNavigationRailValue.Expanded)
                                    state.collapse()
                                else state.expand()
                            }
                        },
                        modifier = Modifier
                            .semantics {
                                stateDescription =
                                    if (state.currentValue == WideNavigationRailValue.Expanded) {
                                        expandedLabel
                                    } else {
                                        collapsedLabel
                                    }
                            },
                    ) {
                        if (state.targetValue == WideNavigationRailValue.Expanded) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuOpen,
                                tint = contentColor,
                                contentDescription = stringResource(DomainR.string.menu_collapse),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                tint = contentColor,
                                contentDescription = stringResource(DomainR.string.menu_expand),
                            )
                        }
                    }
                    SmallExtendedFloatingActionButton(
                        text = {
                            Text(
                                text = stringResource(R.string.search_location),
                                color = WeatherYouTheme.colorScheme.onPrimaryContainer,
                                style = WeatherYouTheme.typography.labelLarge,
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                tint = WeatherYouTheme.colorScheme.onPrimaryContainer,
                                contentDescription = stringResource(R.string.search_location),
                            )
                        },
                        containerColor = WeatherYouTheme.colorScheme.primaryContainer,
                        expanded = state.targetValue == WideNavigationRailValue.Expanded,
                        onClick = {
                            navController.navigate(NavigationEntries.ADD_LOCATION_ROUTE)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            },
            colors = WideNavigationRailDefaults.colors(
                containerColor = color,
            ),
            state = state,
            modifier = Modifier.background(SolidColor(Color.Transparent)),
        ) {
            HomeEntry.entries.forEach { screen ->
                val isSelected = currentDestination == screen.route
                val isExpanded = state.targetValue == WideNavigationRailValue.Expanded
                val selectedColor = WeatherYouTheme.colorScheme.onSecondaryContainer
                WideNavigationRailItem(
                    icon = {
                        Icon(
                            painter = painterResource(screen.icon),
                            tint = if (isSelected) selectedColor else contentColor,
                            contentDescription = null
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(screen.stringRes),
                            // The selected label sits inside the indicator only when expanded.
                            color = if (isSelected && isExpanded) selectedColor else contentColor,
                        )
                    },
                    railExpanded = isExpanded,
                    selected = isSelected,
                    onClick = {
                        navController.navigate(screen.route)
                    }
                )
            }
        }
    }
}

/** Fixed rail without the expand button, so every destination fits a phone in landscape. */
@Composable
private fun ShortWindowNavigationRail(
    currentDestination: String,
    containerColor: Color,
    contentColor: Color,
    onSearchClick: () -> Unit,
    onEntryClick: (HomeEntry) -> Unit,
) {
    NavigationRail(
        containerColor = containerColor,
        windowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Start + WindowInsetsSides.Vertical),
        header = {
            FloatingActionButton(
                onClick = onSearchClick,
                containerColor = WeatherYouTheme.colorScheme.primaryContainer,
                contentColor = WeatherYouTheme.colorScheme.onPrimaryContainer,
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.search_location),
                )
            }
        },
    ) {
        HomeEntry.entries.forEach { screen ->
            NavigationRailItem(
                selected = currentDestination == screen.route,
                onClick = { onEntryClick(screen) },
                icon = { Icon(painter = painterResource(screen.icon), contentDescription = null) },
                label = { Text(text = stringResource(screen.stringRes), maxLines = 1) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = WeatherYouTheme.colorScheme.onSecondaryContainer,
                    indicatorColor = WeatherYouTheme.colorScheme.secondaryContainer,
                    selectedTextColor = contentColor,
                    unselectedIconColor = contentColor,
                    unselectedTextColor = contentColor,
                ),
            )
        }
    }
}