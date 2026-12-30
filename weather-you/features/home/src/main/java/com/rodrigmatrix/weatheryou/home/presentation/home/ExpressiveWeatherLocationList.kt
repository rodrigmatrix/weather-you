package com.rodrigmatrix.weatheryou.home.presentation.home

import com.rodrigmatrix.weatheryou.components.expressive.ExpressivePressGroupState
import com.rodrigmatrix.weatheryou.components.expressive.rememberExpressivePressGroupState
import android.content.res.Configuration
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowWidthSizeClass
import com.rodrigmatrix.weatheryou.components.WeatherIcon
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherList
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.components.temperature.HighLowTemperature
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.expressiveSkyPalette
import com.rodrigmatrix.weatheryou.core.extensions.getHourWithMinutesString
import com.rodrigmatrix.weatheryou.core.extensions.getTimeZoneHourAndMinutes
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import kotlinx.coroutines.delay
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

private val ExpressiveCardTemperatureStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Bold,
    fontSize = 44.sp,
    lineHeight = 46.sp,
    letterSpacing = (-1.6).sp,
    fontFeatureSettings = "tnum",
)

private val ExpressiveCardRangeStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Medium,
    fontSize = 13.sp,
    lineHeight = 16.sp,
    fontFeatureSettings = "tnum",
)

/**
 * Material 3 Expressive Home Locations List.
 * Renders each saved city with a live atmospheric sky gradient, Lottie animated [WeatherIcon],
 * tabular-numeral typography, staggered spring entrance, tactile press morph, long-press
 * reorderable drag-and-drop with elevation lift, and swipe-to-delete for non-current locations.
 */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveWeatherLocationList(
    weatherLocationList: List<WeatherLocation>,
    isRefreshingLocations: Boolean,
    selectedLocation: WeatherLocation?,
    onItemClick: (WeatherLocation) -> Unit,
    onDismiss: (WeatherLocation) -> Unit,
    onOrderChanged: (List<WeatherLocation>) -> Unit,
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    modifier: Modifier = Modifier,
    alwaysStaticIcons: Boolean = false,
    nativeAdSlot: @Composable () -> Unit = {},
) {
    val view = LocalView.current
    var reorderableDataList by remember { mutableStateOf(emptyList<WeatherLocation>()) }

    val currentLocation = weatherLocationList.firstOrNull { it.isCurrentLocation }
    LaunchedEffect(weatherLocationList) {
        reorderableDataList = weatherLocationList.filter { !it.isCurrentLocation }
    }

    if (weatherLocationList.isEmpty() && !isRefreshingLocations) {
        ExpressiveEmptyLocationsState(
            alwaysStaticIcons = alwaysStaticIcons,
            modifier = modifier,
        )
        return
    }

    val adaptiveInfo = currentWindowAdaptiveInfo()
    val showSelection = adaptiveInfo.windowSizeClass.windowWidthSizeClass != WindowWidthSizeClass.COMPACT
    val listState = rememberLazyGridState()
    val cardPressGroup = rememberExpressivePressGroupState()
    val reorderableLazyGridState = rememberReorderableLazyGridState(
        lazyGridState = listState,
        scrollThresholdPadding = WindowInsets.statusBars.asPaddingValues(),
    ) { from, to ->
        reorderableDataList = reorderableDataList.toMutableList().apply {
            val fromIndex = indexOfFirst { it.id == from.key }
            val toIndex = indexOfFirst { it.id == to.key }
            if (fromIndex != -1 && toIndex != -1) {
                add(toIndex, removeAt(fromIndex))
            }
        }
        val fullOrderedList =
            (if (currentLocation != null) listOf(currentLocation) else emptyList()) + reorderableDataList
        onOrderChanged(fullOrderedList)
        view.performExpressiveHaptic(HapticAction.VirtualKey)
    }

    val deleteLabel = stringResource(DomainR.string.delete_location)
    LazyVerticalGrid(
        columns = GridCells.Fixed(1),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        state = listState,
        modifier = modifier,
    ) {
        item(key = "top_spacer") {
            // The grid spacing below this item adds the rest of the gap above the first card.
            Column {
                Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                Spacer(Modifier.height(4.dp))
            }
        }

        if (currentLocation != null) {
            item(key = currentLocation.id) {
                ExpressiveEntranceContainer(
                    index = 0,
                    itemKey = currentLocation.id,
                ) {
                    with(sharedTransitionScope) {
                        ExpressiveWeatherLocationCard(
                            weatherLocation = currentLocation,
                            isSelected = showSelection && selectedLocation == currentLocation,
                            isDragging = false,
                            pressGroup = cardPressGroup,
                            index = 0,
                            onClick = { onItemClick(currentLocation) },
                            alwaysStaticIcon = alwaysStaticIcons,
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .sharedElement(
                                    sharedContentState = rememberSharedContentState(
                                        key = currentLocation.id,
                                    ),
                                    animatedVisibilityScope = animatedVisibilityScope,
                                ),
                        )
                    }
                }
            }
        }

        itemsIndexed(
            items = reorderableDataList,
            key = { _, item -> item.id },
        ) { index, item ->
            val entranceIndex = if (currentLocation != null) index + 1 else index
            ReorderableItem(
                state = reorderableLazyGridState,
                key = item.id,
            ) { isDragging ->
                ExpressiveEntranceContainer(
                    index = entranceIndex,
                    itemKey = item.id,
                ) {
                    ExpressiveSwipeToDeleteContainer(
                        enabled = !isDragging,
                        onDelete = { onDismiss(item) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        with(sharedTransitionScope) {
                            ExpressiveWeatherLocationCard(
                                weatherLocation = item,
                                isSelected = showSelection && selectedLocation == item,
                                isDragging = isDragging,
                                pressGroup = cardPressGroup,
                                index = entranceIndex,
                                onClick = { onItemClick(item) },
                                alwaysStaticIcon = alwaysStaticIcons,
                                modifier = Modifier
                                    // The swipe is out of reach for screen readers.
                                    .semantics {
                                        customActions = listOf(
                                            CustomAccessibilityAction(deleteLabel) {
                                                onDismiss(item)
                                                true
                                            },
                                        )
                                    }
                                    .longPressDraggableHandle(
                                        onDragStarted = {
                                            view.performExpressiveHaptic(HapticAction.DragStart)
                                        },
                                        onDragStopped = {
                                            view.performExpressiveHaptic(HapticAction.DragEnd)
                                        },
                                    )
                                    .sharedElement(
                                        sharedContentState = rememberSharedContentState(
                                            key = item.id,
                                        ),
                                        animatedVisibilityScope = animatedVisibilityScope,
                                    ),
                            )
                        }
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }, key = "native_ad_home") {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                nativeAdSlot()
            }
        }

        item(key = "bottom_spacer") {
            if (adaptiveInfo.windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.COMPACT) {
                val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                Spacer(Modifier.height(100.dp + navBarBottom))
            } else {
                Spacer(
                    Modifier.windowInsetsBottomHeight(
                        WindowInsets.systemBars.only(WindowInsetsSides.Bottom),
                    ),
                )
            }
        }
    }
}

/**
 * Material 3 Expressive atmospheric location card that grows on press while its neighbours shrink,
 * corner-radius morph (28.dp -> 20.dp), drag lift (1.03x + elevated shadow),
 * live sky gradient, tabular temperature typography, and Lottie [WeatherIcon].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveWeatherLocationCard(
    weatherLocation: WeatherLocation,
    isSelected: Boolean,
    isDragging: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alwaysStaticIcon: Boolean = false,
    pressGroup: ExpressivePressGroupState = rememberExpressivePressGroupState(),
    index: Int = 0,
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    pressGroup.TrackPress(index, interactionSource)

    val fastSpatial = WeatherYouExpressiveTokens.fastSpatialSpec<Float>()
    val fastSpatialDp = WeatherYouExpressiveTokens.fastSpatialSpec<androidx.compose.ui.unit.Dp>()

    val dragScale by animateFloatAsState(
        targetValue = if (isDragging) 1.03f else 1f,
        animationSpec = fastSpatial,
        label = "locationCardScale",
    )
    val cornerRadius by animateDpAsState(
        targetValue = when {
            isDragging -> 22.dp
            isPressed -> 20.dp
            else -> 28.dp
        },
        animationSpec = fastSpatialDp,
        label = "locationCardCorner",
    )
    val elevation by animateDpAsState(
        targetValue = when {
            isDragging -> 14.dp
            isSelected -> 6.dp
            else -> 2.dp
        },
        animationSpec = fastSpatialDp,
        label = "locationCardElevation",
    )

    val skyPalette = remember(weatherLocation.currentCondition, weatherLocation.isDaylight) {
        expressiveSkyPalette(
            condition = weatherLocation.currentCondition,
            isDaylight = weatherLocation.isDaylight,
        )
    }

    val borderColor by animateColorAsState(
        targetValue = when {
            isDragging -> WeatherYouExpressiveTokens.SolarAmber
            isSelected -> Color.White.copy(alpha = 0.72f)
            else -> Color.White.copy(alpha = 0.20f)
        },
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "locationCardBorder",
    )
    val borderWidth by animateDpAsState(
        targetValue = when {
            isDragging -> 2.dp
            isSelected -> 2.dp
            else -> 1.dp
        },
        animationSpec = fastSpatialDp,
        label = "locationCardBorderWidth",
    )

    val (displayCityName, regionSubtitle) = remember(weatherLocation.name) {
        formatLocationDisplayName(weatherLocation.name)
    }
    val localTime = weatherLocation.timeZone.getTimeZoneHourAndMinutes(context).ifEmpty {
        weatherLocation.currentTime.getHourWithMinutesString(context)
    }
    val subtitleText = remember(localTime, regionSubtitle) {
        listOf(localTime, regionSubtitle)
            .filter { it.isNotBlank() }
            .joinToString("\u2003")
    }
    val conditionText = stringResource(
        weatherLocation.currentCondition.getString(weatherLocation.isDaylight),
    )
    val currentTempText = weatherLocation.currentWeather.temperatureString()
    val cardShape = RoundedCornerShape(cornerRadius)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = cardShape,
        color = skyPalette.first(),
        shadowElevation = elevation,
        border = BorderStroke(borderWidth, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val neighbourPress = pressGroup.press(index - 1) + pressGroup.press(index + 1)
                val pressScale = 1f + 0.025f * pressGroup.press(index) - 0.025f * neighbourPress
                scaleX = dragScale * pressScale
                scaleY = dragScale * pressScale
            }
            .semantics {
                contentDescription =
                    "$displayCityName, $currentTempText, $conditionText"
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = skyPalette,
                    ),
                ),
        ) {
            // Subtle atmospheric horizon bloom drawn purely on GPU Canvas
            Canvas(modifier = Modifier.matchParentSize()) {
                val glowCenter = Offset(size.width * 0.72f, size.height * 0.22f)
                val glowRadius = size.maxDimension * 0.48f
                val glowColor = if (weatherLocation.isDaylight) {
                    Color(0xFFFFE6A8).copy(alpha = 0.10f)
                } else {
                    Color(0xFFC8DCFF).copy(alpha = 0.10f)
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                        center = glowCenter,
                        radius = glowRadius,
                    ),
                    radius = glowRadius,
                    center = glowCenter,
                )
            }

            BoxWithConstraints {
                if (maxWidth < StackedCardMaxWidth) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        LocationCardTitle(
                            isCurrentLocation = weatherLocation.isCurrentLocation,
                            cityName = displayCityName,
                            subtitle = subtitleText,
                            stacked = true,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = currentTempText,
                                color = Color.White,
                                style = ExpressiveCardTemperatureStyle,
                                maxLines = 1,
                            )
                            // Gives way to three-digit temperatures.
                            WeatherIcon(
                                weatherCondition = weatherLocation.currentCondition,
                                isDaylight = weatherLocation.isDaylight,
                                onSky = true,
                                alwaysStatic = alwaysStaticIcon,
                                contentDescription = conditionText,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .widthIn(max = 48.dp)
                                    .aspectRatio(1f),
                            )
                        }
                        LocationCardCondition(weatherLocation, conditionText, maxLines = 2)
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                        ) {
                            LocationCardTitle(
                                isCurrentLocation = weatherLocation.isCurrentLocation,
                                cityName = displayCityName,
                                subtitle = subtitleText,
                                stacked = false,
                            )
                            Spacer(Modifier.height(6.dp))
                            LocationCardCondition(weatherLocation, conditionText, maxLines = 1)
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = currentTempText,
                                color = Color.White,
                                style = ExpressiveCardTemperatureStyle,
                                maxLines = 1,
                            )

                            Spacer(Modifier.height(4.dp))

                            WeatherIcon(
                                weatherCondition = weatherLocation.currentCondition,
                                isDaylight = weatherLocation.isDaylight,
                                onSky = true,
                                alwaysStatic = alwaysStaticIcon,
                                contentDescription = conditionText,
                                modifier = Modifier.size(54.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Below this card width the temperature goes under the city name instead of beside it. */
private val StackedCardMaxWidth = 240.dp

@Composable
private fun LocationCardTitle(
    isCurrentLocation: Boolean,
    cityName: String,
    subtitle: String,
    stacked: Boolean,
) {
    if (isCurrentLocation) {
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.18f),
            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.28f)),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = stringResource(DomainR.string.current_location),
                    tint = Color.White,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = stringResource(DomainR.string.current_location).trim(),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(2.dp))
    }

    Text(
        text = cityName,
        color = Color.White,
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = if (stacked) 19.sp else 21.sp,
        lineHeight = if (stacked) 23.sp else 25.sp,
        letterSpacing = (-0.4).sp,
        maxLines = if (stacked) 3 else 1,
        overflow = TextOverflow.Ellipsis,
    )

    if (subtitle.isNotEmpty()) {
        Text(
            text = subtitle,
            color = WeatherYouExpressiveTokens.SkyMutedText,
            style = WeatherYouExpressiveTokens.TelemetryMonoStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LocationCardCondition(
    weatherLocation: WeatherLocation,
    conditionText: String,
    maxLines: Int,
) {
    Text(
        text = conditionText,
        color = Color.White.copy(alpha = 0.94f),
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )

    HighLowTemperature(
        high = weatherLocation.maxTemperature.temperatureString(),
        low = weatherLocation.lowestTemperature.temperatureString(),
        color = WeatherYouExpressiveTokens.SkyMutedText,
        style = ExpressiveCardRangeStyle,
    )
}

@Composable
private fun ExpressiveSwipeToDeleteContainer(
    enabled: Boolean,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val view = LocalView.current
    val revealWidthPx = with(density) { 104.dp.toPx() }
    var isRevealed by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }

    val animatedOffsetPx by animateFloatAsState(
        targetValue = if (isDragging) dragOffsetPx else if (isRevealed) -revealWidthPx else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "swipeRevealOffset",
    )
    val revealFraction = ((-animatedOffsetPx) / revealWidthPx).coerceIn(0f, 1f)

    // Swipe-to-reveal action card: horizontal drag reveals an explicit crimson Delete pill
    // and NEVER auto-deletes on fling/release, preventing accidental deletes during vertical scroll.
    Box(
        modifier = modifier
            .fillMaxWidth()
            // Clip only while swiping, so a pressed card can grow past its resting bounds.
            .graphicsLayer {
                shape = RoundedCornerShape(28.dp)
                clip = animatedOffsetPx != 0f
            },
    ) {
        // Revealed right-side crimson Delete action pill
        if (revealFraction > 0.02f) {
            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .matchParentSize()
                    .background(WeatherYouTheme.colorScheme.errorContainer.copy(alpha = revealFraction))
                    .padding(end = 12.dp),
            ) {
                Surface(
                    onClick = {
                        view.performHapticFeedback(
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                HapticFeedbackConstants.CONFIRM
                            } else {
                                HapticFeedbackConstants.VIRTUAL_KEY
                            },
                        )
                        isRevealed = false
                        dragOffsetPx = 0f
                        onDelete()
                    },
                    shape = RoundedCornerShape(20.dp),
                    color = WeatherYouTheme.colorScheme.error,
                    contentColor = WeatherYouTheme.colorScheme.onError,
                    modifier = Modifier.graphicsLayer {
                        val s = 0.82f + 0.18f * revealFraction
                        scaleX = s
                        scaleY = s
                        alpha = revealFraction
                    },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = stringResource(DomainR.string.delete_location),
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(DomainR.string.delete),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }

        // Foreground card with deliberate horizontal-only swipe-to-reveal
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = animatedOffsetPx
                }
                // Turn off only the gesture: swapping the layout would cancel the reorder drag.
                .pointerInput(revealWidthPx, enabled) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            dragOffsetPx = if (isRevealed) -revealWidthPx else 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            dragOffsetPx = (dragOffsetPx + dragAmount).coerceIn(-revealWidthPx * 1.15f, 0f)
                        },
                        onDragEnd = {
                            val shouldReveal = dragOffsetPx < -(revealWidthPx * 0.55f)
                            if (shouldReveal != isRevealed) {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            }
                            isRevealed = shouldReveal
                            isDragging = false
                            dragOffsetPx = if (shouldReveal) -revealWidthPx else 0f
                        },
                        onDragCancel = {
                            isDragging = false
                            dragOffsetPx = if (isRevealed) -revealWidthPx else 0f
                        },
                    )
                },
        ) {
            content()
        }
    }
}

@Composable
private fun ExpressiveEntranceContainer(
    index: Int,
    itemKey: Any,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val progress = remember(itemKey) { Animatable(0f) }

    LaunchedEffect(itemKey) {
        delay((index.coerceAtMost(7) * 50L))
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.72f,
                stiffness = 320f,
            ),
        )
    }

    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p.coerceIn(0f, 1f)
            translationY = (1f - p) * 26.dp.toPx()
            val s = 0.95f + (0.05f * p)
            scaleX = s
            scaleY = s
        },
    ) {
        content()
    }
}

@Composable
fun ExpressiveEmptyLocationsState(
    alwaysStaticIcons: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f),
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 48.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = WeatherYouTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(
                1.dp,
                WeatherYouTheme.colorScheme.outline.copy(alpha = 0.22f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val p = progress.value
                    alpha = p.coerceIn(0f, 1f)
                    val s = 0.92f + (0.08f * p)
                    scaleX = s
                    scaleY = s
                    translationY = (1f - p) * 20.dp.toPx()
                },
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
            ) {
                WeatherIcon(
                    weatherCondition = WeatherCondition.PartlyCloudy,
                    isDaylight = true,
                    alwaysStatic = alwaysStaticIcons,
                    modifier = Modifier.size(96.dp),
                )
                Text(
                    text = stringResource(DomainR.string.empty_locations),
                    style = WeatherYouTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = WeatherYouTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private fun formatLocationDisplayName(rawName: String): Pair<String, String> {
    val deduped = mutableListOf<String>()
    rawName.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .forEach { part ->
            if (deduped.none { it.equals(part, ignoreCase = true) }) {
                deduped.add(part)
            }
        }
    val primary = deduped.firstOrNull() ?: rawName.trim()
    val secondary = deduped.drop(1).joinToString(", ")
    return primary to secondary
}

private fun View.performExpressiveHaptic(action: HapticAction) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        performHapticFeedback(
            when (action) {
                HapticAction.VirtualKey -> HapticFeedbackConstants.VIRTUAL_KEY
                HapticAction.DragStart -> HapticFeedbackConstants.DRAG_START
                HapticAction.DragEnd -> HapticFeedbackConstants.GESTURE_END
            },
        )
    } else {
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }
}

@Preview(name = "Expressive Locations · Light", showBackground = true)
@Preview(name = "Expressive Locations · Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ExpressiveWeatherLocationCardsPreview() {
    WeatherYouTheme(
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(WeatherYouTheme.colorScheme.background)
                .padding(16.dp),
        ) {
            ExpressiveWeatherLocationCard(
                weatherLocation = PreviewWeatherLocation.copy(
                    name = "San Francisco",
                    isDaylight = true,
                    currentCondition = WeatherCondition.Clear,
                    currentWeather = 21.0,
                    maxTemperature = 24.0,
                    lowestTemperature = 14.0,
                ),
                isSelected = true,
                isDragging = false,
                onClick = { },
                alwaysStaticIcon = true,
            )
            ExpressiveWeatherLocationCard(
                weatherLocation = PreviewWeatherList.first().copy(
                    name = "Toronto",
                    isDaylight = false,
                    currentCondition = WeatherCondition.Snow,
                ),
                isSelected = false,
                isDragging = false,
                onClick = { },
                alwaysStaticIcon = true,
            )
            ExpressiveWeatherLocationCard(
                weatherLocation = PreviewWeatherLocation.copy(
                    id = 99,
                    name = "London",
                    isCurrentLocation = false,
                    isDaylight = true,
                    currentCondition = WeatherCondition.Rain,
                    currentWeather = 13.0,
                    maxTemperature = 15.0,
                    lowestTemperature = 9.0,
                ),
                isSelected = false,
                isDragging = true,
                onClick = { },
                alwaysStaticIcon = true,
            )
        }
    }
}

@Preview(name = "Expressive Empty State · Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ExpressiveEmptyLocationsStatePreview() {
    WeatherYouTheme(
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        Box(modifier = Modifier.background(WeatherYouTheme.colorScheme.background)) {
            ExpressiveEmptyLocationsState(alwaysStaticIcons = true)
        }
    }
}

internal enum class HapticAction {
    VirtualKey,
    DragStart,
    DragEnd,
}
