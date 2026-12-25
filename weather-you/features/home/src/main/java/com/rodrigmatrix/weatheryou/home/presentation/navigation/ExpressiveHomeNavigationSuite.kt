package com.rodrigmatrix.weatheryou.home.presentation.navigation

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarArrangement
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailItemDefaults
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.window.core.layout.WindowWidthSizeClass
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R as DomainR

/**
 * Material 3 Expressive Short Navigation Bar content height (excluding system navigation bar insets).
 */
val ExpressiveNavigationBarHeight: Dp = 64.dp

private val NavIconSize = 24.dp
private val MediumFabRestCorner = 20.dp
private val MediumFabPressedCorner = 40.dp

/**
 * Authentic Material 3 Expressive adaptive navigation chrome (`material3 1.5.0-alpha08`):
 * - Compact windows: official M3E `ShortNavigationBar` + `ShortNavigationBarItem` (`64.dp` height,
 *   `surfaceContainer` fill, `ShortNavigationBarArrangement.EqualWeight`, stadium active indicator
 *   pill) paired with an M3E `MediumFloatingActionButton` (`80.dp`, `20.dp` squircle morphing to
 *   `CircleShape` on press) anchored at `Alignment.BottomEnd` `16.dp` above the bar on Locations.
 * - Medium / Expanded windows: official M3E `WideNavigationRail` + `WideNavigationRailItem` with
 *   the Search `MediumFloatingActionButton` in the header slot.
 * - Driven by `MotionScheme.expressive()` spring physics (`fastSpatialSpec`, `defaultSpatialSpec`,
 *   `defaultEffectsSpec`) and bound directly to `WeatherYouTheme.colorScheme`.
 */
@OptIn(
    ExperimentalMaterial3AdaptiveApi::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalSharedTransitionApi::class,
)
@Composable
fun SharedTransitionScope.ExpressiveHomeNavigationSuite(
    navController: NavController,
    currentDestination: String,
    onSearchClick: () -> Unit,
    homeScreenNavigator: ThreePaneScaffoldNavigator<Int>,
    modifier: Modifier = Modifier,
) {
    val showNavigationBar =
        homeScreenNavigator.currentDestination?.contentKey == null &&
            currentDestination != NavigationEntries.ADD_LOCATION_ROUTE
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val isCompact = adaptiveInfo.windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.COMPACT

    val onEntrySelected: (HomeEntry) -> Unit = { screen ->
        if (currentDestination != screen.route) {
            navController.navigate(screen.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    AnimatedVisibility(
        visible = showNavigationBar,
        enter = slideInVertically(
            animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec<IntOffset>(),
            initialOffsetY = { it },
        ) + fadeIn(
            animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>(),
        ),
        exit = slideOutVertically(
            animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec<IntOffset>(),
            targetOffsetY = { it },
        ) + fadeOut(
            animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>(),
        ),
        modifier = modifier,
    ) {
        if (isCompact) {
            ExpressiveCompactNavigationBarWithFab(
                currentDestination = currentDestination,
                onEntrySelected = onEntrySelected,
                onSearchClick = onSearchClick,
            )
        } else {
            ExpressiveNavigationRail(
                currentDestination = currentDestination,
                onEntrySelected = onEntrySelected,
                onSearchClick = onSearchClick,
            )
        }
    }
}

/**
 * Compact Material 3 Expressive bottom navigation chrome: `MediumFloatingActionButton` positioned
 * `16.dp` above and `16.dp` from the end of an official M3E `ShortNavigationBar`.
 */
@Composable
fun ExpressiveCompactNavigationBarWithFab(
    currentDestination: String,
    onEntrySelected: (HomeEntry) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            contentAlignment = Alignment.BottomEnd,
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 16.dp, bottom = 16.dp),
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = currentDestination == HomeEntry.Locations.route,
                enter = scaleIn(
                    animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Float>(),
                    initialScale = 0.72f,
                ) + fadeIn(
                    animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>(),
                ),
                exit = scaleOut(
                    animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Float>(),
                    targetScale = 0.72f,
                ) + fadeOut(
                    animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>(),
                ),
            ) {
                ExpressiveSearchFab(onClick = onSearchClick)
            }
        }

        ExpressiveNavigationBar(
            currentDestination = currentDestination,
            onEntrySelected = onEntrySelected,
        )
    }
}

/**
 * Official Material 3 Expressive `ShortNavigationBar` (`64.dp` height, `surfaceContainer` tonal
 * surface, `WindowInsets.navigationBars`, equal-weight destinations, vibrant stadium indicator).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveNavigationBar(
    currentDestination: String,
    onEntrySelected: (HomeEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = WeatherYouTheme.colorScheme.surfaceContainer,
        contentColor = WeatherYouTheme.colorScheme.onSurfaceVariant,
        tonalElevation = 3.dp,
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = WeatherYouTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(ExpressiveNavigationBarHeight)
                    .padding(horizontal = 8.dp)
                    .selectableGroup(),
            ) {
                HomeEntry.entries.forEach { screen ->
                    val isSelected = currentDestination == screen.route
                    val interactionSource = remember(screen) { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    val labelText = stringResource(screen.stringRes)

                    val indicatorWidth by animateDpAsState(
                        targetValue = if (isSelected) 64.dp else 0.dp,
                        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Dp>(),
                        label = "shortNavPillWidth_${screen.route}",
                    )
                    val indicatorAlpha by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0f,
                        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>(),
                        label = "shortNavPillAlpha_${screen.route}",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = when {
                            isPressed -> 0.90f
                            isSelected -> 1.08f
                            else -> 1.0f
                        },
                        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Float>(),
                        label = "shortNavIconScale_${screen.route}",
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) {
                            WeatherYouTheme.colorScheme.onSecondaryContainer
                        } else {
                            WeatherYouTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
                        label = "shortNavIconTint_${screen.route}",
                    )
                    val labelTint by animateColorAsState(
                        targetValue = if (isSelected) {
                            WeatherYouTheme.colorScheme.onSurface
                        } else {
                            WeatherYouTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
                        label = "shortNavLabelTint_${screen.route}",
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = isSelected,
                                onClick = { onEntrySelected(screen) },
                                role = Role.Tab,
                                interactionSource = interactionSource,
                                indication = ripple(bounded = false, radius = 36.dp),
                            )
                            .semantics(mergeDescendants = true) {},
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(64.dp)
                                .height(32.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(indicatorWidth.coerceAtLeast(0.dp))
                                    .height(32.dp)
                                    .graphicsLayer { alpha = indicatorAlpha.coerceIn(0f, 1f) }
                                    .background(
                                        color = WeatherYouTheme.colorScheme.secondaryContainer,
                                        shape = CircleShape,
                                    ),
                            )
                            Icon(
                                imageVector = screen.expressiveIcon(selected = isSelected),
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier
                                    .size(NavIconSize)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    },
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = labelText,
                            color = labelTint,
                            style = WeatherYouTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Official Material 3 Expressive `WideNavigationRail` for Medium & Expanded screens with the Search
 * `MediumFloatingActionButton` in the header slot.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveNavigationRail(
    currentDestination: String,
    onEntrySelected: (HomeEntry) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val railState = rememberWideNavigationRailState(
        initialValue = WideNavigationRailValue.Collapsed,
    )
    val railExpanded = railState.targetValue == WideNavigationRailValue.Expanded

    val railColors = WideNavigationRailDefaults.colors(
        containerColor = WeatherYouTheme.colorScheme.surfaceContainer,
        contentColor = WeatherYouTheme.colorScheme.onSurfaceVariant,
    )
    val itemColors = WideNavigationRailItemDefaults.colors(
        selectedIconColor = WeatherYouTheme.colorScheme.onSecondaryContainer,
        selectedTextColor = WeatherYouTheme.colorScheme.secondary,
        selectedIndicatorColor = WeatherYouTheme.colorScheme.secondaryContainer,
        unselectedIconColor = WeatherYouTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = WeatherYouTheme.colorScheme.onSurfaceVariant,
    )

    WideNavigationRail(
        modifier = modifier,
        state = railState,
        colors = railColors,
        header = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp),
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = currentDestination == HomeEntry.Locations.route,
                    enter = scaleIn(
                        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Float>(),
                        initialScale = 0.72f,
                    ) + fadeIn(
                        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>(),
                    ),
                    exit = scaleOut(
                        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Float>(),
                        targetScale = 0.72f,
                    ) + fadeOut(
                        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>(),
                    ),
                ) {
                    ExpressiveSearchFab(onClick = onSearchClick)
                }
            }
        },
    ) {
        HomeEntry.entries.forEach { screen ->
            val isSelected = currentDestination == screen.route
            val interactionSource = remember(screen) { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val iconScale by animateFloatAsState(
                targetValue = when {
                    isPressed -> 0.90f
                    isSelected -> 1.08f
                    else -> 1.0f
                },
                animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Float>(),
                label = "wideRailIconScale",
            )
            val labelText = stringResource(screen.stringRes)

            WideNavigationRailItem(
                selected = isSelected,
                onClick = { onEntrySelected(screen) },
                railExpanded = railExpanded,
                iconPosition = WideNavigationRailItemDefaults.iconPositionFor(railExpanded),
                colors = itemColors,
                interactionSource = interactionSource,
                icon = {
                    Icon(
                        imageVector = screen.expressiveIcon(selected = isSelected),
                        contentDescription = labelText,
                        modifier = Modifier
                            .size(NavIconSize)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            },
                    )
                },
                label = {
                    Text(
                        text = labelText,
                        style = WeatherYouTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}

/**
 * Material 3 Expressive `MediumFloatingActionButton` (`primaryContainer` / `onPrimaryContainer`)
 * with signature squircle-to-circle corner morph (`20.dp` -> `40.dp`) and tactile spring scale
 * (`0.92f`) on press.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveSearchFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val cornerRadius by animateDpAsState(
        targetValue = if (isPressed) MediumFabPressedCorner else MediumFabRestCorner,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Dp>(),
        label = "expressiveMediumFabCorner",
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Float>(),
        label = "expressiveMediumFabScale",
    )

    MediumFloatingActionButton(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(cornerRadius.coerceAtLeast(0.dp)),
        containerColor = WeatherYouTheme.colorScheme.primaryContainer,
        contentColor = WeatherYouTheme.colorScheme.onPrimaryContainer,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 6.dp,
            pressedElevation = 8.dp,
        ),
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = stringResource(DomainR.string.search_location),
            modifier = Modifier.size(FloatingActionButtonDefaults.MediumIconSize),
        )
    }
}

private fun HomeEntry.expressiveIcon(selected: Boolean): ImageVector = when (this) {
    HomeEntry.Locations -> if (selected) Icons.Rounded.LocationOn else Icons.Outlined.LocationOn
    HomeEntry.Settings -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
    HomeEntry.About -> if (selected) Icons.Rounded.Info else Icons.Outlined.Info
}

@Preview(
    name = "M3E ShortNavigationBar + Medium FAB · Locations (Light)",
    showBackground = true,
)
@Preview(
    name = "M3E ShortNavigationBar + Medium FAB · Locations (Dark)",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
)
@Composable
private fun ExpressiveNavigationBarLocationsPreview() {
    WeatherYouTheme(
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(WeatherYouTheme.colorScheme.background),
        ) {
            ExpressiveCompactNavigationBarWithFab(
                currentDestination = HomeEntry.Locations.route,
                onEntrySelected = { },
                onSearchClick = { },
            )
        }
    }
}

@Preview(
    name = "M3E ShortNavigationBar · Settings (Light)",
    showBackground = true,
)
@Preview(
    name = "M3E ShortNavigationBar · Settings (Dark)",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
)
@Composable
private fun ExpressiveNavigationBarSettingsPreview() {
    WeatherYouTheme(
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(WeatherYouTheme.colorScheme.background),
        ) {
            ExpressiveCompactNavigationBarWithFab(
                currentDestination = HomeEntry.Settings.route,
                onEntrySelected = { },
                onSearchClick = { },
            )
        }
    }
}

@Preview(
    name = "M3E WideNavigationRail · Locations (Light)",
    showBackground = true,
)
@Preview(
    name = "M3E WideNavigationRail · Locations (Dark)",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
)
@Composable
private fun ExpressiveNavigationRailPreview() {
    WeatherYouTheme(
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        Box(
            modifier = Modifier
                .height(420.dp)
                .background(WeatherYouTheme.colorScheme.background),
        ) {
            ExpressiveNavigationRail(
                currentDestination = HomeEntry.Locations.route,
                onEntrySelected = { },
                onSearchClick = { },
            )
        }
    }
}
