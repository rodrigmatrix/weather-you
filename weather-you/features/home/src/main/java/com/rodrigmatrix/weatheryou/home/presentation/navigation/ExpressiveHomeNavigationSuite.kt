package com.rodrigmatrix.weatheryou.home.presentation.navigation

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.home.R
import kotlin.math.roundToInt
import com.rodrigmatrix.weatheryou.domain.R as DomainR

/**
 * Phone navigation: a floating bar with the locations tab and the app options, next to the search
 * button. The logo at the end of the bar opens the options and the whole bar grows upwards.
 * Wider windows use [HomeNavigationRail] instead.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ExpressiveHomeNavigationSuite(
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
    val isWeatherOpen = homeScreenNavigator.currentDestination?.contentKey != null
    val currentEntry = HomeEntry.entries.firstOrNull { it.route == currentDestination }
    ExpressiveFloatingNavigationBar(
        visible = !isWeatherOpen && currentEntry != null,
        currentEntry = currentEntry,
        onEntrySelected = { screen ->
            if (currentDestination != screen.route) {
                navController.navigate(screen.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        },
        onSearchClick = onSearchClick,
        logo = logo,
        isSkyModeEnabled = isSkyModeEnabled,
        onSkyModeChange = onSkyModeChange,
        onColorsClick = onColorsClick,
        modifier = modifier,
    )
}

@Composable
fun ExpressiveFloatingNavigationBar(
    visible: Boolean,
    currentEntry: HomeEntry?,
    onEntrySelected: (HomeEntry) -> Unit,
    onSearchClick: () -> Unit,
    @DrawableRes logo: Int,
    isSkyModeEnabled: Boolean,
    onSkyModeChange: (Boolean) -> Unit,
    onColorsClick: () -> Unit,
    modifier: Modifier = Modifier,
    initiallyOpen: Boolean = false,
) {
    var isOpen by rememberSaveable { mutableStateOf(initiallyOpen) }
    LaunchedEffect(visible) { if (!visible) isOpen = false }
    BackHandler(isOpen) { isOpen = false }
    // Keep the last tab on screen while the bar leaves.
    var shownEntry by remember { mutableStateOf(currentEntry ?: HomeEntry.Locations) }
    if (currentEntry != null) shownEntry = currentEntry
    val open = animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "optionsPanel",
    )
    val hasSearch = shownEntry == HomeEntry.Locations && !isOpen
    val search by animateFloatAsState(
        targetValue = if (hasSearch) 1f else 0f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "searchSlot",
    )

    Box(modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            val background = WeatherYouTheme.colorScheme.background
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(background.copy(alpha = 0f), background.copy(alpha = 0.9f))))
                    .navigationBarsPadding()
                    .height(104.dp),
            )
        }
        FloatingScrim(isOpen = isOpen, onDismiss = { isOpen = false })
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = FloatingControlEdge)
                .padding(bottom = FloatingControlBottom)
                .fillMaxWidth(),
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(WeatherYouExpressiveTokens.defaultSpatialSpec()) { it * 2 } + fadeIn(),
                exit = slideOutVertically(WeatherYouExpressiveTokens.defaultSpatialSpec()) { it * 2 } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .layout { measurable, constraints ->
                        val slot = (FloatingControlSize + FloatingControlGap).toPx() * search
                        val width = (constraints.maxWidth - slot).roundToInt().coerceIn(0, constraints.maxWidth)
                        val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                    },
            ) {
                Surface(
                    shape = RoundedCornerShape(FloatingControlOpenCorner),
                    color = WeatherYouTheme.colorScheme.surfaceContainerHigh,
                    contentColor = WeatherYouTheme.colorScheme.onSurface,
                    shadowElevation = FloatingControlElevation,
                ) {
                    Column {
                        if (isOpen || open.value > 0.001f) {
                            AppOptions(
                                open = { open.value },
                                currentEntry = shownEntry,
                                isSkyModeEnabled = isSkyModeEnabled,
                                onEntrySelected = {
                                    isOpen = false
                                    onEntrySelected(it)
                                },
                                onColorsClick = {
                                    isOpen = false
                                    onColorsClick()
                                    onEntrySelected(HomeEntry.Settings)
                                },
                                onSkyModeChange = onSkyModeChange,
                                modifier = Modifier.layout { measurable, constraints ->
                                    val placeable = measurable.measure(constraints)
                                    val height = (placeable.height * open.value).roundToInt().coerceAtLeast(0)
                                    layout(placeable.width, height) { placeable.place(0, 0) }
                                },
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(FloatingControlGap),
                            modifier = Modifier
                                .height(FloatingControlSize)
                                .padding(horizontal = 8.dp),
                        ) {
                            FloatingTabs(
                                currentEntry = shownEntry,
                                onEntrySelected = {
                                    isOpen = false
                                    onEntrySelected(it)
                                },
                                modifier = Modifier.weight(1f),
                            )
                            AppOptionsButton(logo = logo, isOpen = isOpen, onClick = { isOpen = !isOpen })
                        }
                    }
                }
            }
            // Fades in place: the city button of the weather screen waits right behind it.
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(200)),
                modifier = Modifier.align(Alignment.BottomEnd),
            ) {
                if (search > 0.01f) {
                    FloatingSearchButton(
                        onClick = onSearchClick,
                        enabled = hasSearch,
                        modifier = Modifier.graphicsLayer {
                            scaleX = search.coerceAtLeast(0f)
                            scaleY = scaleX
                            alpha = search.coerceIn(0f, 1f)
                        },
                    )
                }
            }
        }
    }
}

/** Locations is always here. Settings or About joins it as the wide pill while it is open. */
@Composable
private fun FloatingTabs(
    currentEntry: HomeEntry,
    onEntrySelected: (HomeEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isHome = currentEntry == HomeEntry.Locations
    var page by remember { mutableStateOf(if (isHome) HomeEntry.Settings else currentEntry) }
    if (!isHome) page = currentEntry
    val home = animateFloatAsState(
        targetValue = if (isHome) 1f else 0f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "homeTab",
    )
    Layout(
        content = {
            FloatingTab(
                entry = HomeEntry.Locations,
                isSelected = isHome,
                expansion = { home.value },
                onClick = { onEntrySelected(HomeEntry.Locations) },
            )
            if (!isHome || home.value < 0.99f) {
                FloatingTab(
                    entry = page,
                    isSelected = !isHome,
                    expansion = { 1f - home.value },
                    onClick = { onEntrySelected(page) },
                    modifier = Modifier.graphicsLayer { alpha = (1f - home.value).coerceIn(0f, 1f) },
                )
            }
        },
        modifier = modifier
            .height(FloatingItemSize)
            .selectableGroup(),
    ) { measurables, constraints ->
        val height = constraints.maxHeight
        val gap = 4.dp.roundToPx()
        val homeWidth = lerp(FloatingItemSize.toPx(), constraints.maxWidth.toFloat(), home.value)
            .roundToInt().coerceIn(0, constraints.maxWidth)
        val pageWidth = (constraints.maxWidth - homeWidth - gap).coerceAtLeast(0)
        val homeTab = measurables[0].measure(Constraints.fixed(homeWidth, height))
        val pageTab = measurables.getOrNull(1)?.measure(Constraints.fixed(pageWidth, height))
        layout(constraints.maxWidth, height) {
            homeTab.placeRelative(0, 0)
            pageTab?.placeRelative(homeWidth + gap, 0)
        }
    }
}

@Composable
private fun FloatingTab(
    entry: HomeEntry,
    isSelected: Boolean,
    expansion: () -> Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val colors = WeatherYouTheme.colorScheme
    val container by animateColorAsState(
        targetValue = if (isSelected) colors.secondaryContainer else colors.secondaryContainer.copy(alpha = 0f),
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "tabContainer",
    )
    val content by animateColorAsState(
        targetValue = if (isSelected) colors.onSecondaryContainer else colors.onSurfaceVariant,
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "tabContent",
    )
    val corner by animateDpAsState(
        targetValue = if (isPressed) 14.dp else FloatingItemSize / 2,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "tabCorner",
    )
    val label = stringResource(entry.stringRes)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(corner.coerceAtLeast(0.dp)))
            .background(container)
            .selectable(
                selected = isSelected,
                interactionSource = interactionSource,
                indication = ripple(),
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics { contentDescription = label },
    ) {
        Icon(
            imageVector = entry.expressiveIcon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = label,
            color = content,
            style = WeatherYouTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f, fill = false)
                .clearAndSetSemantics { }
                .graphicsLayer { alpha = (expansion() * 2f - 1f).coerceIn(0f, 1f) }
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val width = (placeable.width * expansion().coerceIn(0f, 1f)).roundToInt()
                    layout(width, placeable.height) { placeable.placeRelative(0, 0) }
                }
                .padding(start = 10.dp),
        )
    }
}

@Composable
private fun AppOptions(
    open: () -> Float,
    currentEntry: HomeEntry,
    isSkyModeEnabled: Boolean,
    onEntrySelected: (HomeEntry) -> Unit,
    onColorsClick: () -> Unit,
    onSkyModeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.padding(start = 12.dp, top = 12.dp, end = 12.dp, bottom = 4.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OptionTile(
                icon = Icons.Rounded.Settings,
                label = stringResource(DomainR.string.settings),
                isActive = currentEntry == HomeEntry.Settings,
                onClick = { onEntrySelected(HomeEntry.Settings) },
                modifier = Modifier.weight(1f).growIn(1, open),
            )
            OptionTile(
                icon = Icons.Rounded.Palette,
                label = stringResource(DomainR.string.nav_colors),
                onClick = onColorsClick,
                modifier = Modifier.weight(1f).growIn(0, open),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OptionTile(
                icon = Icons.Rounded.Cloud,
                label = stringResource(DomainR.string.sky_mode),
                isActive = isSkyModeEnabled,
                onClick = { onSkyModeChange(!isSkyModeEnabled) },
                modifier = Modifier
                    .weight(1f)
                    .growIn(3, open)
                    .semantics {
                        role = Role.Switch
                        toggleableState = ToggleableState(isSkyModeEnabled)
                    },
            )
            OptionTile(
                icon = Icons.Rounded.Info,
                label = stringResource(DomainR.string.about),
                isActive = currentEntry == HomeEntry.About,
                onClick = { onEntrySelected(HomeEntry.About) },
                modifier = Modifier.weight(1f).growIn(2, open),
            )
        }
    }
}

@Composable
private fun OptionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val colors = WeatherYouTheme.colorScheme
    val container by animateColorAsState(
        targetValue = if (isActive) colors.primary else colors.surfaceContainerHighest,
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "tileContainer",
    )
    val content by animateColorAsState(
        targetValue = if (isActive) colors.onPrimary else colors.onSurface,
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "tileContent",
    )
    val corner by animateDpAsState(
        targetValue = when {
            isPressed -> 12.dp
            isActive -> 30.dp
            else -> 20.dp
        },
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "tileCorner",
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
        color = container,
        contentColor = content,
        modifier = modifier,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            modifier = Modifier
                .heightIn(min = 80.dp)
                .padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(24.dp))
            Text(
                text = label,
                style = WeatherYouTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private val HomeEntry.expressiveIcon: ImageVector
    get() = when (this) {
        HomeEntry.Locations -> Icons.Rounded.LocationOn
        HomeEntry.Settings -> Icons.Rounded.Settings
        HomeEntry.About -> Icons.Rounded.Info
    }

@Preview(name = "Home bar", heightDp = 160, widthDp = 380)
@Preview(name = "Home bar, dark", heightDp = 160, widthDp = 380, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FloatingNavigationBarPreview() = NavigationBarPreview(HomeEntry.Locations, isOpen = false)

@Preview(name = "Home bar open", heightDp = 340, widthDp = 380)
@Preview(name = "Home bar open, dark", heightDp = 340, widthDp = 380, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FloatingNavigationBarOpenPreview() = NavigationBarPreview(HomeEntry.Settings, isOpen = true)

@Composable
private fun NavigationBarPreview(entry: HomeEntry, isOpen: Boolean) {
    WeatherYouTheme(colorMode = ColorMode.Default, themeSettings = ThemeSettings()) {
        ExpressiveFloatingNavigationBar(
            visible = true,
            currentEntry = entry,
            onEntrySelected = { },
            onSearchClick = { },
            logo = R.drawable.ic_light_mode,
            isSkyModeEnabled = true,
            onSkyModeChange = { },
            onColorsClick = { },
            initiallyOpen = isOpen,
            modifier = Modifier.background(WeatherYouTheme.colorScheme.background),
        )
    }
}
