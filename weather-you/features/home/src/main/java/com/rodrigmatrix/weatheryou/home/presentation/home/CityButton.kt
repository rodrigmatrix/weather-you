package com.rodrigmatrix.weatheryou.home.presentation.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.expressiveSkyPalette
import com.rodrigmatrix.weatheryou.components.theme.formatExpressiveLocationName
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.home.presentation.navigation.CloseIcon
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingControlBottom
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingControlCorner
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingControlEdge
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingControlElevation
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingControlGap
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingControlOpenCorner
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingControlSize
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingItemSize
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingScrim
import com.rodrigmatrix.weatheryou.home.presentation.navigation.growIn
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.rodrigmatrix.weatheryou.domain.R as DomainR

private val MaxPanelWidth = 420.dp

/**
 * The open city's weather in a button the size of the search button. It grows into the list of
 * cities, and the button itself becomes the X that closes it.
 */
@Composable
internal fun CityButton(
    locations: List<WeatherLocation>,
    selectedIndex: Int,
    isShown: Boolean,
    onLocationClick: (Int) -> Unit,
    onAllLocationsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val location = locations.getOrNull(selectedIndex) ?: return
    var isOpen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isShown) { if (!isShown) isOpen = false }
    BackHandler(isOpen) { isOpen = false }
    val coroutineScope = rememberCoroutineScope()

    val open = animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "cityPanel",
    )
    val shown by animateFloatAsState(
        targetValue = if (isShown || isOpen) 1f else 0f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "cityShown",
    )
    val container by animateColorAsState(
        targetValue = if (isOpen) {
            WeatherYouTheme.colorScheme.surfaceContainerHigh
        } else {
            WeatherYouTheme.colorScheme.primaryContainer
        },
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "cityContainer",
    )
    val corner by animateDpAsState(
        targetValue = if (isOpen) FloatingControlOpenCorner else FloatingControlCorner,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "cityCorner",
    )
    val maxListHeight = LocalConfiguration.current.screenHeightDp.dp * 0.5f

    Box(modifier.fillMaxSize()) {
        FloatingScrim(isOpen = isOpen, onDismiss = { isOpen = false })
        if (shown > 0.01f) {
            Surface(
                shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
                color = container,
                contentColor = WeatherYouTheme.colorScheme.onSurface,
                shadowElevation = FloatingControlElevation,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(horizontal = FloatingControlEdge)
                    .padding(bottom = FloatingControlBottom)
                    .graphicsLayer {
                        scaleX = shown.coerceAtLeast(0f)
                        scaleY = scaleX
                        alpha = shown.coerceIn(0f, 1f)
                    },
            ) {
                GrowingPanel(
                    open = { open.value },
                    panel = {
                        if (isOpen || open.value > 0.001f) {
                            CityPanel(
                                locations = locations,
                                selectedIndex = selectedIndex,
                                open = { open.value },
                                onLocationClick = {
                                    isOpen = false
                                    onLocationClick(it)
                                },
                                onAllLocationsClick = {
                                    isOpen = false
                                    // Back to a button first, so it can turn into the search button.
                                    coroutineScope.launch {
                                        snapshotFlow { open.value }.first { it < 0.12f }
                                        onAllLocationsClick()
                                    }
                                },
                                modifier = Modifier.heightIn(max = maxListHeight + FloatingControlSize),
                            )
                        }
                    },
                    button = {
                        CityFace(
                            location = location,
                            isOpen = isOpen,
                            open = { open.value },
                            onClick = { isOpen = !isOpen },
                        )
                    },
                )
            }
        }
    }
}

/** Grows from the button in the bottom end corner. The panel is measured once, at its full size. */
@Composable
private fun GrowingPanel(
    open: () -> Float,
    panel: @Composable () -> Unit,
    button: @Composable () -> Unit,
) {
    Layout(contents = listOf(panel, button)) { (panels, buttons), constraints ->
        val size = FloatingControlSize.roundToPx()
        val panelWidth = minOf(constraints.maxWidth, MaxPanelWidth.roundToPx())
        val content = panels.firstOrNull()?.measure(
            Constraints(minWidth = panelWidth, maxWidth = panelWidth, maxHeight = constraints.maxHeight),
        )
        val face = buttons.first().measure(Constraints.fixed(size, size))
        val progress = open()
        val smallest = size * 0.94f
        val width = lerp(size.toFloat(), panelWidth.toFloat(), if (content == null) 0f else progress)
            .coerceIn(smallest, constraints.maxWidth.toFloat()).roundToInt()
        val height = lerp(size.toFloat(), (content?.height ?: size).toFloat(), progress)
            .coerceIn(smallest, constraints.maxHeight.toFloat()).roundToInt()
        layout(width, height) {
            content?.placeRelative(width - content.width, height - content.height)
            face.placeRelative(width - size, height - size)
        }
    }
}

@Composable
private fun CityFace(
    location: WeatherLocation,
    isOpen: Boolean,
    open: () -> Float,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "cityPress",
    )
    val name = formatExpressiveLocationName(location.name).first
    val condition = stringResource(location.currentCondition.getString(location.isDaylight))
    val temperature = location.currentWeather.temperatureString()
    val label = if (isOpen) {
        stringResource(DomainR.string.nav_close)
    } else {
        "${stringResource(DomainR.string.nav_change_location)}: $name, $temperature, $condition"
    }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        color = Color.Transparent,
        contentColor = WeatherYouTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(FloatingControlCorner),
        modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = label },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.graphicsLayer {
                scaleX = press
                scaleY = press
            },
        ) {
            val closeColor = WeatherYouTheme.colorScheme.primary
            Surface(
                shape = CircleShape,
                color = closeColor,
                modifier = Modifier
                    .size(FloatingItemSize)
                    .graphicsLayer {
                        scaleX = open().coerceAtLeast(0f)
                        scaleY = scaleX
                        alpha = open().coerceIn(0f, 1f)
                    },
            ) { }
            CloseIcon(open = open, tint = WeatherYouTheme.colorScheme.onPrimary)
            AnimatedContent(
                targetState = location,
                contentKey = { it.id },
                transitionSpec = {
                    (fadeIn() + scaleIn(initialScale = 0.6f)) togetherWith (fadeOut() + scaleOut(targetScale = 0.6f))
                },
                contentAlignment = Alignment.Center,
                label = "cityFace",
                modifier = Modifier.graphicsLayer {
                    val visible = (1f - open() * 1.8f).coerceIn(0f, 1f)
                    alpha = visible
                    scaleX = 0.5f + 0.5f * visible
                    scaleY = scaleX
                },
            ) { city ->
                // The button keeps its size, so its text can only follow the font size so far.
                val density = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1.15f)),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.size(FloatingControlSize),
                    ) {
                        Image(
                            painter = painterResource(city.currentCondition.getStaticIcon(city.isDaylight)),
                            contentDescription = null,
                            modifier = Modifier.size(30.dp),
                        )
                        Text(
                            text = city.currentWeather.temperatureString(),
                            fontSize = 15.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CityPanel(
    locations: List<WeatherLocation>,
    selectedIndex: Int,
    open: () -> Float,
    onLocationClick: (Int) -> Unit,
    onAllLocationsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstShown = (selectedIndex - 2).coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = firstShown)
    Column(modifier) {
        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(start = 8.dp, top = 8.dp, end = 8.dp),
            modifier = Modifier.weight(1f, fill = false),
        ) {
            itemsIndexed(locations, key = { _, city -> city.id }) { index, city ->
                CityRow(
                    location = city,
                    isSelected = index == selectedIndex,
                    onClick = { onLocationClick(index) },
                    // The rows closest to the button come first.
                    modifier = Modifier.growIn((locations.lastIndex - index).coerceIn(0, 5), open),
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(FloatingControlSize)
                .padding(start = 8.dp, end = 8.dp + FloatingItemSize + FloatingControlGap),
        ) {
            Surface(
                onClick = onAllLocationsClick,
                shape = CircleShape,
                color = WeatherYouTheme.colorScheme.secondaryContainer,
                contentColor = WeatherYouTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(FloatingItemSize)
                    .growIn(0, open),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, modifier = Modifier.size(24.dp))
                    Text(
                        text = stringResource(DomainR.string.nav_all_locations),
                        style = WeatherYouTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CityRow(
    location: WeatherLocation,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = when {
            isPressed -> 10.dp
            isSelected -> 28.dp
            else -> 18.dp
        },
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "cityRowCorner",
    )
    val colors = WeatherYouTheme.colorScheme
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
        color = if (isSelected) colors.primaryContainer else colors.surfaceContainerHighest,
        contentColor = if (isSelected) colors.onPrimaryContainer else colors.onSurface,
        modifier = modifier
            .fillMaxWidth()
            .semantics { selected = isSelected },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .heightIn(min = 56.dp)
                .padding(start = 10.dp, top = 8.dp, end = 18.dp, bottom = 8.dp),
        ) {
            // The city's own sky, so white clouds stay visible on light rows.
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        Brush.verticalGradient(expressiveSkyPalette(location.currentCondition, location.isDaylight)),
                        CircleShape,
                    ),
            ) {
                Image(
                    painter = painterResource(location.currentCondition.getStaticIcon(location.isDaylight)),
                    contentDescription = stringResource(location.currentCondition.getString(location.isDaylight)),
                    modifier = Modifier.size(28.dp),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = formatExpressiveLocationName(location.name).first,
                    style = WeatherYouTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (location.isCurrentLocation) {
                    Icon(
                        imageVector = Icons.Rounded.Place,
                        contentDescription = stringResource(DomainR.string.current_location).trim(),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = location.currentWeather.temperatureString(),
                style = WeatherYouTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
