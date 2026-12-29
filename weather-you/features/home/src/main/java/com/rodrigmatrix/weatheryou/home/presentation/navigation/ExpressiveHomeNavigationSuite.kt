package com.rodrigmatrix.weatheryou.home.presentation.navigation

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.home.R
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/**
 * Phone navigation: a floating search bar. The logo at its end opens the app options and the whole
 * bar grows upwards, while search stays where it is.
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
    // 1 is the full bar. 0 is the size of the city pill, which takes its place on the weather screen,
    // so one shrinks or grows into the other.
    val dock = remember { Animatable(if (visible) 1f else 0f) }
    val dockSpec = WeatherYouExpressiveTokens.defaultSpatialSpec<Float>()
    var isSettled by remember { mutableStateOf(false) }
    LaunchedEffect(visible) {
        if (visible) {
            dock.animateTo(1f, dockSpec)
            delay(400)
            isSettled = true
        } else if (isSettled) {
            // Building the weather screen takes a few frames. Wait, or the change is over unseen.
            repeat(3) { withFrameNanos { } }
            dock.animateTo(0f, dockSpec)
        } else {
            // The app opens straight into the weather, so there is no bar to shrink.
            dock.snapTo(0f)
        }
    }
    val pill = LocalCityPillSize.current
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1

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
        if (visible || dock.value > 0.02f) {
            Surface(
                shape = RoundedCornerShape(FloatingControlOpenCorner),
                color = WeatherYouTheme.colorScheme.surfaceContainerHigh,
                contentColor = WeatherYouTheme.colorScheme.onSurface,
                shadowElevation = FloatingControlElevation,
                border = floatingBorder(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = FloatingControlEdge)
                    .padding(bottom = FloatingControlBottom)
                    .graphicsLayer {
                        translationX = direction * CityPillShift.toPx() * (1f - dock.value)
                        alpha = (dock.value * 3f).coerceIn(0f, 1f)
                    },
            ) {
                Column(
                    // Measured once at full width and kept centered while the bar changes size.
                    Modifier
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints.copy(minWidth = constraints.maxWidth))
                            val pillWidth = if (pill.width > 0) pill.width.toFloat() else 200.dp.toPx()
                            val width = lerp(pillWidth, placeable.width.toFloat(), dock.value)
                                .roundToInt().coerceIn(0, placeable.width)
                            val cut = (FloatingControlSize - CityPillHeight).toPx() * (1f - dock.value)
                            val height = (placeable.height - cut).roundToInt().coerceIn(0, placeable.height)
                            layout(width, height) {
                                placeable.place((width - placeable.width) / 2, (height - placeable.height) / 2)
                            }
                        }
                        .graphicsLayer { alpha = (dock.value * 2f - 1f).coerceIn(0f, 1f) },
                ) {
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
                        AnimatedContent(
                            targetState = shownEntry == HomeEntry.Locations,
                            transitionSpec = {
                                (fadeIn() + scaleIn(initialScale = 0.9f)) togetherWith
                                    (fadeOut() + scaleOut(targetScale = 0.9f))
                            },
                            label = "barAction",
                            modifier = Modifier.weight(1f),
                        ) { isHome ->
                            if (isHome) {
                                BarAction(
                                    icon = Icons.Rounded.Search,
                                    label = stringResource(DomainR.string.nav_search_city),
                                    iconTint = WeatherYouTheme.colorScheme.primary,
                                    contentColor = WeatherYouTheme.colorScheme.onSurfaceVariant,
                                    onClick = {
                                        isOpen = false
                                        onSearchClick()
                                    },
                                )
                            } else {
                                BarAction(
                                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                    label = stringResource(HomeEntry.Locations.stringRes),
                                    container = WeatherYouTheme.colorScheme.secondaryContainer,
                                    contentColor = WeatherYouTheme.colorScheme.onSecondaryContainer,
                                    onClick = {
                                        isOpen = false
                                        onEntrySelected(HomeEntry.Locations)
                                    },
                                )
                            }
                        }
                        AppOptionsButton(logo = logo, isOpen = isOpen, onClick = { isOpen = !isOpen })
                    }
                }
            }
        }
    }
}

/** The wide part of the bar: search on the list of locations, the way back to it elsewhere. */
@Composable
private fun BarAction(
    icon: ImageVector,
    label: String,
    contentColor: Color,
    onClick: () -> Unit,
    iconTint: Color = contentColor,
    container: Color = Color.Transparent,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (isPressed) 14.dp else FloatingItemSize / 2,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "barActionCorner",
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
        color = container,
        contentColor = contentColor,
        modifier = Modifier
            .fillMaxWidth()
            .height(FloatingItemSize)
            .semantics { role = Role.Button },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(horizontal = 14.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
            Text(
                text = label,
                style = WeatherYouTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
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
