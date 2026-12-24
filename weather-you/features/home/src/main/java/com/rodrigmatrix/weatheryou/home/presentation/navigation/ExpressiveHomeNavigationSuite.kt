package com.rodrigmatrix.weatheryou.home.presentation.navigation

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.window.core.layout.WindowWidthSizeClass
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R as DomainR

/**
 * Material 3 Expressive adaptive navigation chrome:
 * - Compact windows: detached frosted floating pill dock + separate spring-morphing Search squircle FAB.
 * - Medium / Expanded windows: detached floating vertical rail + spring-morphing Search squircle FAB.
 * - Smooth spring slide-down and fade-out when [showNavigationBar] becomes false.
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
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
            initialOffsetY = { it },
        ) + fadeIn(
            animationSpec = spring(stiffness = 380f),
        ),
        exit = slideOutVertically(
            animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
            targetOffsetY = { it },
        ) + fadeOut(
            animationSpec = spring(stiffness = 440f),
        ),
        modifier = modifier,
    ) {
        if (isCompact) {
            ExpressiveFloatingPillDock(
                currentDestination = currentDestination,
                onEntrySelected = onEntrySelected,
                onSearchClick = onSearchClick,
            )
        } else {
            ExpressiveFloatingNavigationRail(
                currentDestination = currentDestination,
                onEntrySelected = onEntrySelected,
                onSearchClick = onSearchClick,
            )
        }
    }
}

/**
 * Detached Material 3 Expressive Floating Pill Dock for Compact screens,
 * paired with a spring-morphing Search squircle FAB when on the Locations tab.
 */
@Composable
fun ExpressiveFloatingPillDock(
    currentDestination: String,
    onEntrySelected: (HomeEntry) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dockContainerColor = if (WeatherYouTheme.isDarkTheme) {
        Color(0xEB151D2B)
    } else {
        WeatherYouTheme.colorScheme.surface.copy(alpha = 0.94f)
    }
    val dockBorderColor = if (WeatherYouTheme.isDarkTheme) {
        Color.White.copy(alpha = 0.14f)
    } else {
        WeatherYouTheme.colorScheme.outline.copy(alpha = 0.24f)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = dockContainerColor,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, dockBorderColor),
            modifier = Modifier.weight(1f),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .selectableGroup()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                HomeEntry.entries.forEach { screen ->
                    val isSelected = currentDestination == screen.route
                    ExpressiveDockItem(
                        screen = screen,
                        isSelected = isSelected,
                        onClick = { onEntrySelected(screen) },
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = currentDestination == HomeEntry.Locations.route,
            enter = scaleIn(
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 400f),
                initialScale = 0.72f,
            ) + fadeIn(animationSpec = spring(stiffness = 420f)),
            exit = scaleOut(
                animationSpec = spring(dampingRatio = 0.80f, stiffness = 460f),
                targetScale = 0.72f,
            ) + fadeOut(animationSpec = spring(stiffness = 460f)),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.width(12.dp))
                ExpressiveSearchFab(onClick = onSearchClick)
            }
        }
    }
}

@Composable
private fun RowScope.ExpressiveDockItem(
    screen: HomeEntry,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val indicatorColor by animateColorAsState(
        targetValue = when {
            isSelected -> WeatherYouTheme.colorScheme.primaryContainer
            isPressed -> WeatherYouTheme.colorScheme.onSurface.copy(alpha = 0.08f)
            else -> Color.Transparent
        },
        animationSpec = spring(stiffness = 420f),
        label = "dockIndicatorColor",
    )

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            WeatherYouTheme.colorScheme.onPrimaryContainer
        } else {
            WeatherYouTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = spring(stiffness = 420f),
        label = "dockContentColor",
    )

    val indicatorCorner by animateDpAsState(
        targetValue = when {
            isPressed -> 16.dp
            isSelected -> 24.dp
            else -> 18.dp
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "dockIndicatorCorner",
    )

    val indicatorHorizontalInset by animateDpAsState(
        targetValue = if (isSelected) 2.dp else 10.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "dockIndicatorInset",
    )

    val iconScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.90f
            isSelected -> 1.12f
            else -> 1.0f
        },
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 420f),
        label = "dockIconScale",
    )

    val labelText = stringResource(screen.stringRes)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .weight(1f)
            .height(58.dp)
            .clip(RoundedCornerShape(26.dp))
            .selectable(
                selected = isSelected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = indicatorHorizontalInset)
                .background(
                    color = indicatorColor,
                    shape = RoundedCornerShape(indicatorCorner),
                ),
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            Icon(
                imageVector = screen.expressiveIcon(),
                contentDescription = labelText,
                tint = contentColor,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = labelText,
                color = contentColor,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Detached Material 3 Expressive Floating Vertical Rail for Medium & Expanded screens.
 */
@Composable
fun ExpressiveFloatingNavigationRail(
    currentDestination: String,
    onEntrySelected: (HomeEntry) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val railContainerColor = if (WeatherYouTheme.isDarkTheme) {
        Color(0xEB151D2B)
    } else {
        WeatherYouTheme.colorScheme.surface.copy(alpha = 0.94f)
    }
    val railBorderColor = if (WeatherYouTheme.isDarkTheme) {
        Color.White.copy(alpha = 0.14f)
    } else {
        WeatherYouTheme.colorScheme.outline.copy(alpha = 0.24f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.padding(12.dp),
    ) {
        AnimatedVisibility(
            visible = currentDestination == HomeEntry.Locations.route,
            enter = scaleIn(spring(dampingRatio = 0.62f, stiffness = 400f)) + fadeIn(),
            exit = scaleOut(spring(dampingRatio = 0.80f, stiffness = 460f)) + fadeOut(),
        ) {
            ExpressiveSearchFab(onClick = onSearchClick)
        }

        Surface(
            shape = RoundedCornerShape(32.dp),
            color = railContainerColor,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, railBorderColor),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .selectableGroup()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
            ) {
                HomeEntry.entries.forEach { screen ->
                    val isSelected = currentDestination == screen.route
                    ExpressiveRailItem(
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
private fun ExpressiveRailItem(
    screen: HomeEntry,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val indicatorColor by animateColorAsState(
        targetValue = when {
            isSelected -> WeatherYouTheme.colorScheme.primaryContainer
            isPressed -> WeatherYouTheme.colorScheme.onSurface.copy(alpha = 0.08f)
            else -> Color.Transparent
        },
        animationSpec = spring(stiffness = 420f),
        label = "railIndicatorColor",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            WeatherYouTheme.colorScheme.onPrimaryContainer
        } else {
            WeatherYouTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = spring(stiffness = 420f),
        label = "railContentColor",
    )
    val indicatorCorner by animateDpAsState(
        targetValue = when {
            isPressed -> 16.dp
            isSelected -> 22.dp
            else -> 18.dp
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "railIndicatorCorner",
    )
    val iconScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.90f
            isSelected -> 1.12f
            else -> 1.0f
        },
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 420f),
        label = "railIconScale",
    )
    val labelText = stringResource(screen.stringRes)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(68.dp)
            .height(58.dp)
            .clip(RoundedCornerShape(indicatorCorner))
            .background(indicatorColor)
            .selectable(
                selected = isSelected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            Icon(
                imageVector = screen.expressiveIcon(),
                contentDescription = labelText,
                tint = contentColor,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = labelText,
                color = contentColor,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Spring-morphing Material 3 Expressive Search squircle FAB (24.dp -> 16.dp on press).
 */
@Composable
fun ExpressiveSearchFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val cornerRadius by animateDpAsState(
        targetValue = if (isPressed) 16.dp else 24.dp,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 480f),
        label = "expressiveFabCorner",
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.60f, stiffness = 480f),
        label = "expressiveFabScale",
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(cornerRadius),
        color = if (WeatherYouTheme.isDarkTheme) {
            WeatherYouExpressiveTokens.SolarAmber
        } else {
            WeatherYouTheme.colorScheme.primaryContainer
        },
        contentColor = if (WeatherYouTheme.isDarkTheme) {
            Color(0xFF261600)
        } else {
            WeatherYouTheme.colorScheme.onPrimaryContainer
        },
        shadowElevation = 10.dp,
        modifier = modifier
            .size(62.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(DomainR.string.search_location),
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

private fun HomeEntry.expressiveIcon(): ImageVector = when (this) {
    HomeEntry.Locations -> Icons.Rounded.LocationOn
    HomeEntry.Settings -> Icons.Rounded.Settings
    HomeEntry.About -> Icons.Rounded.Info
}

@Preview(name = "Expressive Dock · Locations (Dark)", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Expressive Dock · Locations (Light)", showBackground = true)
@Composable
private fun ExpressiveFloatingPillDockLocationsPreview() {
    WeatherYouTheme(
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(WeatherYouTheme.colorScheme.background)
                .padding(vertical = 12.dp),
        ) {
            ExpressiveFloatingPillDock(
                currentDestination = HomeEntry.Locations.route,
                onEntrySelected = { },
                onSearchClick = { },
            )
        }
    }
}

@Preview(name = "Expressive Dock · Settings (Light)", showBackground = true)
@Composable
private fun ExpressiveFloatingPillDockSettingsPreview() {
    WeatherYouTheme(
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(WeatherYouTheme.colorScheme.background)
                .padding(vertical = 12.dp),
        ) {
            ExpressiveFloatingPillDock(
                currentDestination = HomeEntry.Settings.route,
                onEntrySelected = { },
                onSearchClick = { },
            )
        }
    }
}

@Preview(name = "Expressive Floating Rail · Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ExpressiveFloatingRailPreview() {
    WeatherYouTheme(
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        Box(
            modifier = Modifier
                .background(WeatherYouTheme.colorScheme.background)
                .padding(8.dp),
        ) {
            ExpressiveFloatingNavigationRail(
                currentDestination = HomeEntry.Locations.route,
                onEntrySelected = { },
                onSearchClick = { },
            )
        }
    }
}
