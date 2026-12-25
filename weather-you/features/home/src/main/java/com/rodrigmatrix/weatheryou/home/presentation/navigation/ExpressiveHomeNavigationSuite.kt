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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
 * Standard Material 3 Navigation Bar content height (excluding system navigation bar insets).
 */
val ExpressiveNavigationBarHeight: Dp = 80.dp

private val BarIndicatorWidth = 64.dp
private val RailIndicatorWidth = 56.dp
private val IndicatorHeight = 32.dp
private val RailWidth = 80.dp
private val IconSize = 24.dp

/**
 * Material 3 & Material 3 Expressive adaptive navigation chrome:
 * - Compact windows: full-width docked M3 Navigation Bar (`surfaceContainer`, `80.dp` height,
 *   `64.dp × 32.dp` stadium active indicator pill) with a Search FAB placed at `Alignment.BottomEnd`
 *   `16.dp` above the bar when on the Locations destination.
 * - Medium / Expanded windows: `80.dp` docked M3 Navigation Rail (`surfaceContainer`) with the
 *   Search FAB in the header slot and `56.dp × 32.dp` active indicator pills.
 * - Uses M3 Expressive `MotionScheme.expressive()` spring physics (`fastSpatialSpec`,
 *   `defaultSpatialSpec`, `defaultEffectsSpec`) for bar entrance/exit, active pill expansion,
 *   tactile icon pop, and FAB press corner morph.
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
 * Compact M3 bottom navigation chrome: Search FAB positioned `16.dp` above and `16.dp` from the end
 * of a full-width docked Material 3 Navigation Bar.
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
 * Full-width docked Material 3 Navigation Bar (`surfaceContainer`, `80.dp` height,
 * `WindowInsets.navigationBars`, equal-width destinations, `64.dp × 32.dp` active indicator pill).
 */
@Composable
fun ExpressiveNavigationBar(
    currentDestination: String,
    onEntrySelected: (HomeEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = WeatherYouTheme.colorScheme.surfaceContainer,
        contentColor = WeatherYouTheme.colorScheme.onSurfaceVariant,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = WeatherYouTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(ExpressiveNavigationBarHeight)
                    .padding(horizontal = 8.dp)
                    .selectableGroup(),
            ) {
                HomeEntry.entries.forEach { screen ->
                    val isSelected = currentDestination == screen.route
                    ExpressiveNavigationBarItem(
                        screen = screen,
                        isSelected = isSelected,
                        onClick = { onEntrySelected(screen) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.ExpressiveNavigationBarItem(
    screen: HomeEntry,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val indicatorWidth by animateDpAsState(
        targetValue = if (isSelected) BarIndicatorWidth else 0.dp,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Dp>(),
        label = "navBarIndicatorWidth",
    )
    val indicatorAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>(),
        label = "navBarIndicatorAlpha",
    )
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) {
            WeatherYouTheme.colorScheme.onSecondaryContainer
        } else {
            WeatherYouTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Color>(),
        label = "navBarIconColor",
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) {
            WeatherYouTheme.colorScheme.onSurface
        } else {
            WeatherYouTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Color>(),
        label = "navBarLabelColor",
    )
    val iconScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.90f
            isSelected -> 1.12f
            else -> 1.0f
        },
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Float>(),
        label = "navBarIconScale",
    )

    val labelText = stringResource(screen.stringRes)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .selectable(
                selected = isSelected,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 40.dp),
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(top = 12.dp, bottom = 16.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(BarIndicatorWidth)
                .height(IndicatorHeight),
        ) {
            Box(
                modifier = Modifier
                    .width(indicatorWidth.coerceAtLeast(0.dp))
                    .height(IndicatorHeight)
                    .graphicsLayer { alpha = indicatorAlpha.coerceIn(0f, 1f) }
                    .clip(CircleShape)
                    .background(WeatherYouTheme.colorScheme.secondaryContainer),
            )
            Icon(
                imageVector = screen.expressiveIcon(selected = isSelected),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier
                    .size(IconSize)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = labelText,
            style = WeatherYouTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = labelColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Docked Material 3 Navigation Rail for Medium & Expanded screens (`80.dp` width,
 * `surfaceContainer` fill, Search FAB in header slot, `56.dp × 32.dp` active indicator pill).
 */
@Composable
fun ExpressiveNavigationRail(
    currentDestination: String,
    onEntrySelected: (HomeEntry) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = WeatherYouTheme.colorScheme.surfaceContainer,
        contentColor = WeatherYouTheme.colorScheme.onSurfaceVariant,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxHeight(),
    ) {
        Row(modifier = Modifier.fillMaxHeight()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(RailWidth)
                    .fillMaxHeight()
                    .windowInsetsPadding(
                        WindowInsets.systemBars.only(
                            WindowInsetsSides.Vertical + WindowInsetsSides.Start,
                        ),
                    )
                    .padding(vertical = 12.dp),
            ) {
                AnimatedVisibility(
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
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ExpressiveSearchFab(onClick = onSearchClick)
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.selectableGroup(),
                ) {
                    HomeEntry.entries.forEach { screen ->
                        val isSelected = currentDestination == screen.route
                        ExpressiveNavigationRailItem(
                            screen = screen,
                            isSelected = isSelected,
                            onClick = { onEntrySelected(screen) },
                        )
                    }
                }
            }

            VerticalDivider(
                thickness = 0.5.dp,
                color = WeatherYouTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            )
        }
    }
}

@Composable
private fun ExpressiveNavigationRailItem(
    screen: HomeEntry,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val indicatorWidth by animateDpAsState(
        targetValue = if (isSelected) RailIndicatorWidth else 0.dp,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Dp>(),
        label = "navRailIndicatorWidth",
    )
    val indicatorAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>(),
        label = "navRailIndicatorAlpha",
    )
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) {
            WeatherYouTheme.colorScheme.onSecondaryContainer
        } else {
            WeatherYouTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Color>(),
        label = "navRailIconColor",
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) {
            WeatherYouTheme.colorScheme.onSurface
        } else {
            WeatherYouTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Color>(),
        label = "navRailLabelColor",
    )
    val iconScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.90f
            isSelected -> 1.12f
            else -> 1.0f
        },
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Float>(),
        label = "navRailIconScale",
    )

    val labelText = stringResource(screen.stringRes)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .width(RailWidth)
            .heightIn(min = 56.dp)
            .selectable(
                selected = isSelected,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 36.dp),
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(vertical = 4.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(RailIndicatorWidth)
                .height(IndicatorHeight),
        ) {
            Box(
                modifier = Modifier
                    .width(indicatorWidth.coerceAtLeast(0.dp))
                    .height(IndicatorHeight)
                    .graphicsLayer { alpha = indicatorAlpha.coerceIn(0f, 1f) }
                    .clip(CircleShape)
                    .background(WeatherYouTheme.colorScheme.secondaryContainer),
            )
            Icon(
                imageVector = screen.expressiveIcon(selected = isSelected),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier
                    .size(IconSize)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = labelText,
            style = WeatherYouTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = labelColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Material 3 Expressive Search FAB (`primaryContainer` / `onPrimaryContainer`) with spring
 * corner-radius press morph (`16.dp` -> `12.dp`) and tactile scale compression.
 */
@Composable
fun ExpressiveSearchFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val cornerRadius by animateDpAsState(
        targetValue = if (isPressed) 12.dp else 16.dp,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Dp>(),
        label = "expressiveFabCorner",
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Float>(),
        label = "expressiveFabScale",
    )

    FloatingActionButton(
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
            modifier = Modifier.size(IconSize),
        )
    }
}

private fun HomeEntry.expressiveIcon(selected: Boolean): ImageVector = when (this) {
    HomeEntry.Locations -> if (selected) Icons.Rounded.LocationOn else Icons.Outlined.LocationOn
    HomeEntry.Settings -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
    HomeEntry.About -> if (selected) Icons.Rounded.Info else Icons.Outlined.Info
}

@Preview(
    name = "M3 Navigation Bar + FAB · Locations (Light)",
    showBackground = true,
)
@Preview(
    name = "M3 Navigation Bar + FAB · Locations (Dark)",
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
                .height(180.dp)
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
    name = "M3 Navigation Bar · Settings (Light)",
    showBackground = true,
)
@Preview(
    name = "M3 Navigation Bar · Settings (Dark)",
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
    name = "M3 Navigation Rail · Locations (Light)",
    showBackground = true,
)
@Preview(
    name = "M3 Navigation Rail · Locations (Dark)",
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
