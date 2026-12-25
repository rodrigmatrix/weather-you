package com.rodrigmatrix.weatheryou.home.presentation.home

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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.grid.GridCells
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
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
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
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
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
    val listState = rememberLazyGridState()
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

    LazyVerticalGrid(
        columns = GridCells.Fixed(1),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        state = listState,
        modifier = modifier,
    ) {
        item(key = "status_bar_spacer") {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
        }

        item(key = "expressive_header") {
            ExpressiveLocationHeader(
                locationCount = weatherLocationList.size,
                isRefreshing = isRefreshingLocations,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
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
                            isSelected = selectedLocation == currentLocation,
                            isDragging = false,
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
                                isSelected = selectedLocation == item,
                                isDragging = isDragging,
                                onClick = { onItemClick(item) },
                                alwaysStaticIcon = alwaysStaticIcons,
                                modifier = Modifier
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

        item(key = "bottom_spacer") {
            if (adaptiveInfo.windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.COMPACT) {
                Spacer(Modifier.height(116.dp))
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
 * Expressive header with bold "Weather" title and a tabular-numeral location count pill.
 */
@Composable
fun ExpressiveLocationHeader(
    locationCount: Int,
    isRefreshing: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val titleColor = WeatherYouTheme.colorScheme.onBackground
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = "Weather",
            color = titleColor,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 34.sp,
            letterSpacing = (-0.8).sp,
        )

        Surface(
            shape = CircleShape,
            color = WeatherYouTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
            border = BorderStroke(
                width = 1.dp,
                color = WeatherYouTheme.colorScheme.outline.copy(alpha = 0.2f),
            ),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = WeatherYouTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = if (isRefreshing) "$locationCount · Syncing" else "$locationCount",
                    color = WeatherYouTheme.colorScheme.onSecondaryContainer,
                    style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }
    }
}

/**
 * Material 3 Expressive atmospheric location card with tactile spring press,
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
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val fastSpatial = WeatherYouExpressiveTokens.fastSpatialSpec<Float>()
    val fastSpatialDp = WeatherYouExpressiveTokens.fastSpatialSpec<androidx.compose.ui.unit.Dp>()

    val scale by animateFloatAsState(
        targetValue = when {
            isDragging -> 1.03f
            isPressed -> 0.97f
            else -> 1f
        },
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
        expressiveLocationSkyPalette(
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

    val localTime = weatherLocation.timeZone.getTimeZoneHourAndMinutes(context).ifEmpty {
        weatherLocation.currentTime.getHourWithMinutesString(context)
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
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                contentDescription =
                    "${weatherLocation.name}, $currentTempText, $conditionText"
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
                val glowCenter = Offset(size.width * 0.88f, size.height * 0.20f)
                val glowRadius = size.maxDimension * 0.52f
                val glowColor = if (weatherLocation.isDaylight) {
                    Color(0x33FFE6A8)
                } else {
                    Color(0x24C8DCFF)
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
                    if (weatherLocation.isCurrentLocation) {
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
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                    }

                    Text(
                        text = weatherLocation.name,
                        color = Color.White,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        lineHeight = 25.sp,
                        letterSpacing = (-0.4).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (localTime.isNotEmpty()) {
                        Text(
                            text = localTime,
                            color = WeatherYouExpressiveTokens.SkyMutedText,
                            style = WeatherYouExpressiveTokens.TelemetryMonoStyle,
                            maxLines = 1,
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = conditionText,
                        color = Color.White.copy(alpha = 0.94f),
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Text(
                        text = "H ${weatherLocation.maxTemperature.temperatureString()}  ·  L ${weatherLocation.lowestTemperature.temperatureString()}",
                        color = WeatherYouExpressiveTokens.SkyMutedText,
                        style = ExpressiveCardRangeStyle,
                        maxLines = 1,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = weatherLocation.currentWeather.temperatureString(),
                        color = Color.White,
                        style = ExpressiveCardTemperatureStyle,
                        maxLines = 1,
                    )

                    Spacer(Modifier.height(4.dp))

                    WeatherIcon(
                        weatherCondition = weatherLocation.currentCondition,
                        isDaylight = weatherLocation.isDaylight,
                        alwaysStatic = alwaysStaticIcon,
                        contentDescription = conditionText,
                        modifier = Modifier.size(54.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressiveSwipeToDeleteContainer(
    enabled: Boolean,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            // Allow settling to EndToStart without deleting mid-drag; deletion happens
            // only in LaunchedEffect once the user lifts their finger and the swipe settles.
            value == SwipeToDismissBoxValue.EndToStart
        },
        positionalThreshold = { totalDistance -> totalDistance * 0.65f },
    )

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onDelete()
            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = enabled,
        modifier = modifier,
        backgroundContent = {
            val isTriggered = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart
            val pillScale by animateFloatAsState(
                targetValue = if (isTriggered) 1.06f else 0.90f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                label = "swipeDeletePillScale",
            )
            val backgroundColor by animateColorAsState(
                targetValue = if (isTriggered) {
                    WeatherYouTheme.colorScheme.error
                } else {
                    WeatherYouTheme.colorScheme.errorContainer
                },
                label = "swipeDeleteBg",
            )
            val contentColor by animateColorAsState(
                targetValue = if (isTriggered) {
                    WeatherYouTheme.colorScheme.onError
                } else {
                    WeatherYouTheme.colorScheme.onErrorContainer
                },
                label = "swipeDeleteContent",
            )

            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(28.dp))
                    .background(backgroundColor)
                    .padding(horizontal = 24.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = contentColor.copy(alpha = 0.16f),
                    modifier = Modifier.graphicsLayer {
                        scaleX = pillScale
                        scaleY = pillScale
                    },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = stringResource(DomainR.string.delete_location),
                            tint = contentColor,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(DomainR.string.delete),
                            color = contentColor,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        },
        content = { content() },
    )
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

internal fun expressiveLocationSkyPalette(
    condition: WeatherCondition,
    isDaylight: Boolean,
): List<Color> = when {
    condition in listOf(
        WeatherCondition.Thunderstorm,
        WeatherCondition.Thunderstorms,
        WeatherCondition.SevereThunderstorm,
        WeatherCondition.ScatteredThunderstorms,
        WeatherCondition.IsolatedThunderstorms,
    ) -> listOf(Color(0xFF1A2233), Color(0xFF28334A), Color(0xFF39465E))

    condition in listOf(
        WeatherCondition.Snow,
        WeatherCondition.HeavySnow,
        WeatherCondition.Flurries,
        WeatherCondition.Blizzard,
        WeatherCondition.SnowShowers,
        WeatherCondition.ScatteredSnowShowers,
        WeatherCondition.MixedRainAndSnow,
        WeatherCondition.BlowingSnow,
    ) -> if (isDaylight) {
        listOf(Color(0xFF475C75), Color(0xFF6A819B), Color(0xFF98AEC2))
    } else {
        listOf(Color(0xFF162030), Color(0xFF263449), Color(0xFF3A4C66))
    }

    condition in listOf(
        WeatherCondition.Rain,
        WeatherCondition.HeavyRain,
        WeatherCondition.Drizzle,
        WeatherCondition.Showers,
        WeatherCondition.ScatteredShowers,
        WeatherCondition.MixedRainfall,
        WeatherCondition.Cloudy,
        WeatherCondition.MostlyCloudy,
    ) -> if (isDaylight) {
        listOf(Color(0xFF475769), Color(0xFF607185), Color(0xFF8393A6))
    } else {
        listOf(Color(0xFF18202C), Color(0xFF232E3F), Color(0xFF313F54))
    }

    condition in listOf(
        WeatherCondition.Fog,
        WeatherCondition.Haze,
        WeatherCondition.Smoke,
        WeatherCondition.Dust,
    ) -> listOf(Color(0xFF5A6770), Color(0xFF7B8890), Color(0xFFA2ADB3))

    isDaylight -> listOf(Color(0xFF24589C), Color(0xFF3A79BC), Color(0xFF629FD8))

    else -> listOf(Color(0xFF0A1024), Color(0xFF1B2444), Color(0xFF31446B))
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
            ExpressiveLocationHeader(locationCount = 3)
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
