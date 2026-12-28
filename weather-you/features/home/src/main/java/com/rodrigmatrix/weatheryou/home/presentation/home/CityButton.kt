package com.rodrigmatrix.weatheryou.home.presentation.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.expressiveSkyPalette
import com.rodrigmatrix.weatheryou.components.theme.formatExpressiveLocationName
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.home.presentation.navigation.CityPillHeight
import com.rodrigmatrix.weatheryou.home.presentation.navigation.CityPillShift
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingControlGap
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingControlBottom
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingControlEdge
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingControlElevation
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingControlOpenCorner
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingItemSize
import com.rodrigmatrix.weatheryou.home.presentation.navigation.FloatingScrim
import com.rodrigmatrix.weatheryou.home.presentation.navigation.LocalCityPillSize
import com.rodrigmatrix.weatheryou.home.presentation.navigation.floatingBorder
import com.rodrigmatrix.weatheryou.home.presentation.navigation.growIn
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val MaxPanelWidth = 420.dp
private val MaxPillWidth = 300.dp

/**
 * The open city's weather in a small pill. It grows into the list of
 * cities, and the arrow turns around to close it. The button on its left
 * goes back to all cities, and leaves while the list is open.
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
    val corner by animateDpAsState(
        targetValue = if (isOpen) FloatingControlOpenCorner else CityPillHeight / 2,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "cityCorner",
    )
    val pill = LocalCityPillSize.current
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
    val maxListHeight = LocalConfiguration.current.screenHeightDp.dp * 0.5f

    Box(modifier.fillMaxSize()) {
        FloatingScrim(isOpen = isOpen, onDismiss = { isOpen = false })
        if (shown > 0.01f) {
            BackToCitiesButton(
                onClick = onAllLocationsClick,
                enabled = !isOpen,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = FloatingControlBottom)
                    .graphicsLayer {
                        val closed = (1f - open.value).coerceIn(0f, 1f)
                        translationX = -direction * (pill.width + FloatingControlGap.toPx()) / 2
                        translationY = (1f - shown) * 96.dp.toPx()
                        scaleX = 0.4f + 0.6f * closed
                        scaleY = scaleX
                        alpha = (closed * 2f - 1f).coerceIn(0f, 1f) * shown.coerceIn(0f, 1f)
                    },
            )
            Surface(
                shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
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
                        // The open list is centered. The pill makes room for the button beside it.
                        translationX = direction * CityPillShift.toPx() * (1f - open.value)
                        translationY = (1f - shown) * 96.dp.toPx()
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
                                    // Back to a button first, so it can turn into the home bar.
                                    coroutineScope.launch {
                                        snapshotFlow { open.value }.first { it < 0.12f }
                                        onAllLocationsClick()
                                    }
                                },
                                modifier = Modifier.heightIn(max = maxListHeight + 112.dp),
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

@Composable
private fun BackToCitiesButton(onClick: () -> Unit, enabled: Boolean, modifier: Modifier = Modifier) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (isPressed) 14.dp else CityPillHeight / 2,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "backCorner",
    )
    val label = stringResource(DomainR.string.nav_all_locations)
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
        color = WeatherYouTheme.colorScheme.primary,
        contentColor = WeatherYouTheme.colorScheme.onPrimary,
        shadowElevation = FloatingControlElevation,
        modifier = modifier
            .size(CityPillHeight)
            .semantics {
                contentDescription = label
                role = Role.Button
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(24.dp))
        }
    }
}

/** Grows up and to both sides from the pill. The panel is measured once, at its full size. */
@Composable
private fun GrowingPanel(
    open: () -> Float,
    panel: @Composable () -> Unit,
    button: @Composable () -> Unit,
) {
    val pill = LocalCityPillSize.current
    Layout(contents = listOf(panel, button)) { (panels, buttons), constraints ->
        val pillHeight = CityPillHeight.roundToPx()
        val panelWidth = minOf(constraints.maxWidth, MaxPanelWidth.roundToPx())
        val face = buttons.first().measure(
            Constraints(
                maxWidth = minOf(constraints.maxWidth - (CityPillShift * 2).roundToPx(), MaxPillWidth.roundToPx()),
                minHeight = pillHeight,
                maxHeight = pillHeight,
            ),
        )
        pill.width = face.width
        val content = panels.firstOrNull()?.measure(
            Constraints(minWidth = panelWidth, maxWidth = panelWidth, maxHeight = constraints.maxHeight),
        )
        val progress = if (content == null) 0f else open()
        val width = lerp(face.width.toFloat(), panelWidth.toFloat(), progress)
            .coerceIn(face.width * 0.94f, constraints.maxWidth.toFloat()).roundToInt()
        val height = lerp(pillHeight.toFloat(), (content?.height ?: pillHeight).toFloat(), progress)
            .coerceIn(pillHeight * 0.94f, constraints.maxHeight.toFloat()).roundToInt()
        layout(width, height) {
            content?.place((width - content.width) / 2, height - content.height)
            face.place((width - face.width) / 2, height - pillHeight)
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
        targetValue = if (isPressed) 0.94f else 1f,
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
        contentColor = WeatherYouTheme.colorScheme.onSurface,
        shape = CircleShape,
        modifier = Modifier.semantics {
            contentDescription = label
            role = Role.Button
        },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .clearAndSetSemantics { }
                .graphicsLayer {
                    scaleX = press
                    scaleY = press
                }
                .padding(start = 14.dp, end = 14.dp),
        ) {
            AnimatedContent(
                targetState = location,
                contentKey = { it.id },
                transitionSpec = {
                    (fadeIn() + scaleIn(initialScale = 0.8f)) togetherWith
                        (fadeOut() + scaleOut(targetScale = 0.8f)) using SizeTransform(clip = false)
                },
                contentAlignment = Alignment.Center,
                label = "cityFace",
                modifier = Modifier.weight(1f, fill = false),
            ) { city ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CityWeatherIcon(
                        location = city,
                        size = 30.dp,
                        // White clouds need their sky behind them on a light pill.
                        showSky = !WeatherYouTheme.isDarkTheme,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    Text(
                        text = formatExpressiveLocationName(city.name).first,
                        style = WeatherYouTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Text(
                        text = city.currentWeather.temperatureString(),
                        style = WeatherYouTheme.typography.titleMedium,
                        maxLines = 1,
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer { rotationZ = open() * 180f },
            )
        }
    }
}

@Composable
private fun CityWeatherIcon(
    location: WeatherLocation,
    size: Dp,
    showSky: Boolean,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .then(
                if (showSky) {
                    Modifier.background(
                        Brush.verticalGradient(expressiveSkyPalette(location.currentCondition, location.isDaylight)),
                        CircleShape,
                    )
                } else {
                    Modifier
                },
            ),
    ) {
        Image(
            painter = painterResource(location.currentCondition.getStaticIcon(location.isDaylight)),
            contentDescription = contentDescription,
            modifier = Modifier.size(if (showSky) size * 0.7f else size * 0.9f),
        )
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
                // The pill itself stays below this row.
                .padding(start = 8.dp, top = 8.dp, end = 8.dp, bottom = CityPillHeight + 4.dp),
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
            CityWeatherIcon(
                location = location,
                size = 40.dp,
                showSky = true,
                contentDescription = stringResource(location.currentCondition.getString(location.isDaylight)),
            )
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
