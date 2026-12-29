package com.rodrigmatrix.weatheryou.locationdetails.presentaion.details

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowWidthSizeClass
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveAirQualityCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveCloudCoverCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveEntranceRegistry
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveFeelsLikeCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveForecastLens
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveHeroWeather
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveHourlyForecastCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveHumidityCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveMoonCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveNextHourRainCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressivePrecipitationCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressivePressGroupState
import com.rodrigmatrix.weatheryou.components.expressive.ExpressivePressSlot
import com.rodrigmatrix.weatheryou.components.expressive.ExpressivePressureCard
import com.rodrigmatrix.weatheryou.components.expressive.LocalExpressivePressSlot
import com.rodrigmatrix.weatheryou.components.expressive.rememberExpressivePressGroupState
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveStaggeredEntrance
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveSunriseSunsetCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveTenDayForecastCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveUvIndexCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveVisibilityCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveWeatherSkyBackdrop
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveWindCard
import com.rodrigmatrix.weatheryou.components.expressive.LocalExpressiveEntranceRegistry
import com.rodrigmatrix.weatheryou.components.expressive.LocalSharedSky
import com.rodrigmatrix.weatheryou.components.expressive.LocalWeatherMapCard
import com.rodrigmatrix.weatheryou.components.expressive.LocalIsRaining
import com.rodrigmatrix.weatheryou.components.expressive.expressiveSectionMotion
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.expressiveSkyPalette
import com.rodrigmatrix.weatheryou.core.extensions.getDateTimeFromTimezone
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import com.rodrigmatrix.weatheryou.domain.model.WeatherCard
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.ConditionType
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.TemperatureType
import kotlinx.coroutines.delay
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState


/** Narrowest details pane that fits the forecast and the metrics side by side. */
private val MetricsColumnMinPaneWidth = 680.dp

private fun WeatherCard.isFullWidthMetric() = this == WeatherCard.CloudCover || this == WeatherCard.Moon

/** Pairs the cards that share a grid row, so pressing one squeezes the other. */
private fun metricPressSlots(
    cards: List<WeatherCard>,
    state: ExpressivePressGroupState,
): Map<WeatherCard, ExpressivePressSlot> = buildMap {
    var rowStart: WeatherCard? = null
    cards.forEach { card ->
        val start = rowStart
        when {
            card.isFullWidthMetric() -> {
                put(card, ExpressivePressSlot(state, card, null, null))
                rowStart = null
            }
            start == null -> {
                put(card, ExpressivePressSlot(state, card, null, null))
                rowStart = card
            }
            else -> {
                put(start, ExpressivePressSlot(state, start, null, card))
                put(card, ExpressivePressSlot(state, card, start, null))
                rowStart = null
            }
        }
    }
}

@Composable
private fun DetailsGrid(
    state: LazyGridState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    content: LazyGridScope.() -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = state,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = contentPadding,
        modifier = modifier,
        content = content,
    )
}

/**
 * Material 3 Expressive Weather Details layout for Mobile & Tablet/Foldable.
 * Section order: Hero -> Alert -> Next-Hour Rain -> Hourly -> 10-Day -> Reorderable Metric Grid -> Attribution.
 * Legacy [WeatherDetailsContent] remains intact and selectable via Settings.
 */
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
fun ExpressiveWeatherDetailsContent(
    viewState: WeatherDetailsViewState,
    isUpdating: Boolean,
    onOpenConditionsClick: (
        WeatherDay,
        ConditionType,
        TemperatureType,
    ) -> Unit,
    onWeatherCardListOrderChange: (List<WeatherCard>) -> Unit,
    paddingValues: PaddingValues,
    modifier: Modifier = Modifier,
    onOpenAlertsClick: ((List<WeatherAlert>) -> Unit)? = null,
    onRefresh: () -> Unit = { },
    alwaysStaticIcons: Boolean = false,
    nativeAdSlot: @Composable () -> Unit = {},
) {
    val weatherLocation = viewState.weatherLocation ?: return
    val view = LocalView.current
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val isExpanded = adaptiveInfo.windowSizeClass.windowWidthSizeClass != WindowWidthSizeClass.COMPACT
    val horizontalPadding = if (isExpanded) 24.dp else 16.dp

    // Metric cards only (Hours & FutureDays are anchored in fixed Expressive order above)
    var metricCards by remember {
        mutableStateOf(
            viewState.weatherCardList.filterNot {
                it == WeatherCard.Hours || it == WeatherCard.FutureDays
            },
        )
    }
    LaunchedEffect(viewState.weatherCardList) {
        metricCards = viewState.weatherCardList.filterNot {
            it == WeatherCard.Hours || it == WeatherCard.FutureDays
        }
    }

    val metricPressGroup = rememberExpressivePressGroupState()
    val metricPressSlots = remember(metricCards) { metricPressSlots(metricCards, metricPressGroup) }

    val listState = rememberLazyGridState()
    val metricsColumnState = rememberLazyGridState()
    var showWeatherAlertsSheet by remember { mutableStateOf(false) }

    val firstDay = weatherLocation.days.firstOrNull()
    var selectedHourIndex by remember(weatherLocation.id) { mutableIntStateOf(0) }
    var forecastLens by remember(weatherLocation.id) { mutableStateOf(ExpressiveForecastLens.Conditions) }
    val activeConditionType = when (forecastLens) {
        ExpressiveForecastLens.Conditions -> ConditionType.Conditions
        ExpressiveForecastLens.Precipitation -> ConditionType.Precipitation
        ExpressiveForecastLens.Wind -> ConditionType.Wind
    }
    // The first tile is called "Now", so it shows the same measured weather as the big number above it.
    val hours = remember(viewState.todayWeatherHoursList, weatherLocation) {
        viewState.todayWeatherHoursList.mapIndexed { index, hour ->
            if (index == 0) {
                hour.copy(
                    temperature = weatherLocation.currentWeather,
                    weatherCondition = weatherLocation.currentCondition,
                    isDaylight = weatherLocation.isDaylight,
                )
            } else {
                hour
            }
        }
    }
    val selectedHour = if (selectedHourIndex > 0) {
        hours.getOrNull(selectedHourIndex)
    } else {
        null
    }
    val activeCondition = selectedHour?.weatherCondition ?: weatherLocation.currentCondition
    val activeDaylight = selectedHour?.isDaylight ?: weatherLocation.isDaylight
    val isRaining = activeCondition in setOf(
        WeatherCondition.Rain,
        WeatherCondition.HeavyRain,
        WeatherCondition.Drizzle,
        WeatherCondition.Showers,
        WeatherCondition.ScatteredShowers,
        WeatherCondition.MixedRainfall,
        WeatherCondition.FreezingRain,
        WeatherCondition.FreezingDrizzle,
        WeatherCondition.Thunderstorm,
        WeatherCondition.Thunderstorms,
        WeatherCondition.SevereThunderstorm,
        WeatherCondition.ScatteredThunderstorms,
        WeatherCondition.IsolatedThunderstorms,
    )
    val showSkyBackdrop = WeatherYouTheme.themeSettings.showWeatherAnimations
    // Large screens draw one sky behind both panes, so report what to show instead of drawing it.
    val sharedSky = LocalSharedSky.current
    val drawsOwnSky = sharedSky == null
    LaunchedEffect(sharedSky, weatherLocation.id, activeCondition, activeDaylight) {
        sharedSky?.report(weatherLocation.id, activeCondition, activeDaylight)
    }
    val isCustomTheme = WeatherYouTheme.themeSettings.enableThemeColorForWeatherAnimations &&
        WeatherYouTheme.colorMode != ColorMode.Default
    val pullToRefreshState = rememberPullToRefreshState()

    val entranceRegistry = remember(weatherLocation.id) { ExpressiveEntranceRegistry() }

    CompositionLocalProvider(
        LocalIsRaining provides (isRaining && showSkyBackdrop),
        LocalExpressiveEntranceRegistry provides entranceRegistry,
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (drawsOwnSky || !showSkyBackdrop) {
                    Modifier.background(WeatherYouTheme.colorScheme.background)
                } else {
                    Modifier
                },
            ),
    ) {
        if (showSkyBackdrop && drawsOwnSky) {
            // Zero-recomposition GPU atmospheric sky that smoothly morphs when an hourly slot is tapped
            ExpressiveWeatherSkyBackdrop(
                condition = activeCondition,
                isDaylight = activeDaylight,
                modifier = Modifier.fillMaxSize(),
            )
            // Harmonize subtle theme tint only when user enabled theme color with weather animations
            if (isCustomTheme) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(WeatherYouTheme.colorScheme.primary.copy(alpha = 0.22f)),
                )
            }
        }

        val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

        // Only play the pull-down M3E polygon animation on explicit user pull or Refresh tap,
        // holding for a smooth minimum visual beat (~1.35s) so it never flashes away too quickly.
        var isUserRefreshHolding by remember { mutableStateOf(false) }
        var userRefreshTriggerId by remember { mutableIntStateOf(0) }
        LaunchedEffect(userRefreshTriggerId) {
            if (userRefreshTriggerId > 0) {
                isUserRefreshHolding = true
                delay(1350L)
                isUserRefreshHolding = false
            }
        }
        val showRefreshAnimation = isUserRefreshHolding || (isUpdating && userRefreshTriggerId > 0)
        val triggerUserRefresh = {
            selectedHourIndex = 0
            userRefreshTriggerId++
            onRefresh()
        }

        // Ripple the sections once when the refreshed data settles in
        LaunchedEffect(showRefreshAnimation) {
            if (!showRefreshAnimation && userRefreshTriggerId > 0) entranceRegistry.settle()
        }

        // The pull tracks the finger 1:1; the spring only holds and releases the refreshing state.
        val refreshHold = animateFloatAsState(
            targetValue = if (showRefreshAnimation) 1f else 0f,
            animationSpec = spring(dampingRatio = 0.62f, stiffness = 340f),
            label = "ptrRefreshHold",
        )
        val pullReveal = {
            maxOf(pullToRefreshState.distanceFraction.coerceIn(0f, 1.25f), refreshHold.value)
        }
        val isIndicatorVisible by remember { derivedStateOf { pullReveal() > 0.02f } }

        PullToRefreshBox(
            state = pullToRefreshState,
            isRefreshing = showRefreshAnimation,
            onRefresh = triggerUserRefresh,
            indicator = {
                if (isIndicatorVisible) {
                    val pillBg = if (showSkyBackdrop) {
                        Color(0xE00C182E)
                    } else {
                        WeatherYouTheme.colorScheme.surfaceContainerHigh
                    }
                    val pillBorder = if (showSkyBackdrop) {
                        Color(0x28FFFFFF)
                    } else {
                        WeatherYouTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    }
                    Surface(
                        shape = CircleShape,
                        color = pillBg,
                        border = BorderStroke(1.dp, pillBorder),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = statusBarHeight)
                            .size(48.dp)
                            .graphicsLayer {
                                val reveal = pullReveal()
                                val scale = 0.4f + 0.6f * reveal
                                translationY = (-28f + 36f * reveal).dp.toPx()
                                scaleX = scale
                                scaleY = scale
                                alpha = reveal.coerceIn(0f, 1f)
                            },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            if (showRefreshAnimation) {
                                LoadingIndicator(
                                    color = WeatherYouExpressiveTokens.accentColor(),
                                    modifier = Modifier.size(34.dp),
                                )
                            } else {
                                // Polygon morphs with the finger until the refresh threshold
                                LoadingIndicator(
                                    progress = { pullReveal().coerceIn(0f, 1f) },
                                    color = WeatherYouExpressiveTokens.accentColor(),
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
            // Wide panes show the metrics beside the forecast instead of below it.
            val showMetricsColumn = maxWidth >= MetricsColumnMinPaneWidth
            val gridContentPadding = PaddingValues(
                top = 8.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 20.dp,
            )
            val reorderableLazyListState = rememberReorderableLazyGridState(
                lazyGridState = if (showMetricsColumn) metricsColumnState else listState,
                scrollThresholdPadding = WindowInsets.statusBars.asPaddingValues(),
            ) { from, to ->
                metricCards = metricCards.toMutableList().apply {
                    val fromIndex = indexOfFirst { it.name == from.key }
                    val toIndex = indexOfFirst { it.name == to.key }
                    if (fromIndex != -1 && toIndex != -1) {
                        add(toIndex, removeAt(fromIndex))
                    }
                }
                onWeatherCardListOrderChange(
                    listOf(WeatherCard.Hours, WeatherCard.FutureDays) + metricCards,
                )
                view.performHapticFeedback(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
                    } else {
                        HapticFeedbackConstants.VIRTUAL_KEY
                    },
                )
            }

            val contentModifier = modifier
                    .padding(top = statusBarHeight)
                    .clipToBounds()
                    .graphicsLayer {
                        translationY = pullReveal() * 58.dp.toPx()
                    }
                    .padding(horizontal = horizontalPadding)

            val forecastSections: LazyGridScope.() -> Unit = {
        // 1. Unboxed Hero Weather Stage (preserves live Lottie WeatherIcon + rolling temp)
        item(span = { GridItemSpan(2) }, key = "expressive_hero") {
            ExpressiveStaggeredEntrance(
                index = 0,
                animationKey = weatherLocation.id,
                // Hero recedes behind the forecast as it scrolls away
                modifier = Modifier.graphicsLayer {
                    val scrolled = if (listState.firstVisibleItemIndex == 0) {
                        listState.firstVisibleItemScrollOffset.toFloat()
                    } else {
                        0f
                    }
                    val fraction = (scrolled / size.height.coerceAtLeast(1f)).coerceIn(0f, 1f)
                    translationY = scrolled * 0.22f
                    alpha = 1f - fraction * 0.85f
                    scaleX = 1f - fraction * 0.08f
                    scaleY = 1f - fraction * 0.08f
                },
            ) {
                ExpressiveHeroWeather(
                    weatherLocation = weatherLocation,
                    selectedHour = selectedHour,
                    isUpdating = showRefreshAnimation,
                    onRefreshClick = triggerUserRefresh,
                    alwaysStaticIcon = alwaysStaticIcons,
                )
            }
        }

        // 2. Conditional Weather Alerts
        val alerts = weatherLocation.alerts
        if (alerts.isNotEmpty()) {
            item(span = { GridItemSpan(2) }, key = "expressive_alerts") {
                ExpressiveStaggeredEntrance(index = 1, animationKey = weatherLocation.id) {
                    ExpressiveWeatherAlertsCard(
                        alerts = alerts,
                        onClick = {
                            if (onOpenAlertsClick != null) {
                                onOpenAlertsClick(alerts)
                            } else {
                                showWeatherAlertsSheet = true
                            }
                        },
                    )
                }
            }
        }

        // 3. Conditional Next-Hour Precipitation Wave
        val nextHourForecast = weatherLocation.nextHourForecast
        if (nextHourForecast != null && nextHourForecast.hasUpcomingPrecipitation()) {
            item(span = { GridItemSpan(2) }, key = "expressive_next_hour_rain") {
                ExpressiveStaggeredEntrance(index = 1, animationKey = weatherLocation.id) {
                    ExpressiveNextHourRainCard(
                        nextHourForecast = nextHourForecast,
                        onClick = {
                            firstDay?.let { today ->
                                onOpenConditionsClick(
                                    today,
                                    ConditionType.Precipitation,
                                    TemperatureType.Actual,
                                )
                            }
                        },
                    )
                }
            }
        }

        // 4. Hourly Forecast (Synchronized 3-mode Forecast Lens: Conditions / Precipitation / Wind)
        if (hours.isNotEmpty()) {
            item(span = { GridItemSpan(2) }, key = "expressive_hourly") {
                ExpressiveStaggeredEntrance(index = 2, animationKey = weatherLocation.id) {
                    ExpressiveHourlyForecastCard(
                        hoursList = hours,
                        selectedIndex = selectedHourIndex,
                        onHourSelected = { idx ->
                            selectedHourIndex = idx
                        },
                        alwaysStaticIcons = alwaysStaticIcons,
                        lens = forecastLens,
                        onLensChange = { forecastLens = it },
                        onDetailsClick = {
                            firstDay?.let { today ->
                                onOpenConditionsClick(
                                    today,
                                    activeConditionType,
                                    TemperatureType.Actual,
                                )
                            }
                        },
                    )
                }
            }
        }

        // 5. 10-Day Forecast (Synchronized with Hourly Forecast Lens!)
        if (viewState.futureDaysList.isNotEmpty()) {
            item(span = { GridItemSpan(2) }, key = "expressive_ten_day") {
                ExpressiveStaggeredEntrance(index = 3, animationKey = weatherLocation.id) {
                    ExpressiveTenDayForecastCard(
                        futureDaysList = viewState.futureDaysList,
                        minWeekTemperature = weatherLocation.minWeekTemperature,
                        maxWeekTemperature = weatherLocation.maxWeekTemperature,
                        alwaysStaticIcons = alwaysStaticIcons,
                        lens = forecastLens,
                        onDayClick = { day ->
                            onOpenConditionsClick(
                                day,
                                activeConditionType,
                                TemperatureType.Actual,
                            )
                        },
                    )
                }
            }
        }

            }

            val weatherMapCard = LocalWeatherMapCard.current
            val metricSections: LazyGridScope.() -> Unit = {
        // 5a. Optional weather map preview
        if (weatherMapCard != null) {
            item(span = { GridItemSpan(2) }, key = "expressive_weather_map") {
                ExpressiveStaggeredEntrance(index = 4, animationKey = weatherLocation.id) {
                    weatherMapCard(weatherLocation)
                }
            }
        }
        // 5b. Optional Air Quality Card (WeatherAPI enrichment, only shown when available)
        val airQuality = weatherLocation.airQuality
        if (airQuality != null) {
            item(span = { GridItemSpan(2) }, key = "expressive_air_quality") {
                ExpressiveStaggeredEntrance(index = 4, animationKey = weatherLocation.id) {
                    ExpressiveAirQualityCard(
                        airQuality = airQuality,
                        onClick = {
                            firstDay?.let {
                                onOpenConditionsClick(it, ConditionType.AirQuality, TemperatureType.Actual)
                            }
                        },
                    )
                }
            }
        }

        // 6. Reorderable 2-Column Expressive Metric Instruments Grid
        itemsIndexed(
            items = metricCards,
            span = { _, item ->
                if (item.isFullWidthMetric()) {
                    GridItemSpan(2)
                } else {
                    GridItemSpan(1)
                }
            },
            key = { _, item -> item.name },
        ) { metricIndex, item ->
            ReorderableItem(
                state = reorderableLazyListState,
                key = item.name,
            ) { isDragging ->
                val scale by animateFloatAsState(
                    targetValue = if (isDragging) 1.06f else 1f,
                    animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
                    label = "dragScale_${item.name}",
                )
                val dragModifier = Modifier
                    .longPressDraggableHandle(
                        onDragStarted = {
                            view.performHapticFeedback(
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                                    HapticFeedbackConstants.DRAG_START
                                } else {
                                    HapticFeedbackConstants.LONG_PRESS
                                },
                            )
                        },
                        onDragStopped = {
                            view.performHapticFeedback(
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                    HapticFeedbackConstants.GESTURE_END
                                } else {
                                    HapticFeedbackConstants.VIRTUAL_KEY
                                },
                            )
                        },
                    )
                    .scale(scale)
                    .expressiveSectionMotion(
                        index = metricIndex % 2,
                        animationKey = weatherLocation.id,
                        entranceKey = item.name,
                        cascadeIndex = metricIndex % 2 + 1,
                    )

                CompositionLocalProvider(LocalExpressivePressSlot provides metricPressSlots[item]) {
                when (item) {
                    WeatherCard.UvIndex -> ExpressiveUvIndexCard(
                        uvIndex = weatherLocation.uvIndex,
                        onClick = {
                            firstDay?.let {
                                onOpenConditionsClick(it, ConditionType.UvIndex, TemperatureType.Actual)
                            }
                        },
                        modifier = dragModifier,
                    )

                    WeatherCard.Wind -> ExpressiveWindCard(
                        windSpeed = weatherLocation.windSpeed,
                        windDirection = weatherLocation.windDirection,
                        windGust = weatherLocation.windGust,
                        onClick = {
                            firstDay?.let {
                                onOpenConditionsClick(it, ConditionType.Wind, TemperatureType.Actual)
                            }
                        },
                        modifier = dragModifier,
                    )

                    WeatherCard.SunriseSunset -> ExpressiveSunriseSunsetCard(
                        sunrise = weatherLocation.sunrise,
                        sunset = weatherLocation.sunset,
                        currentTime = weatherLocation.timeZone.getDateTimeFromTimezone(),
                        onClick = {
                            firstDay?.let {
                                onOpenConditionsClick(it, ConditionType.SunriseSunset, TemperatureType.Actual)
                            }
                        },
                        modifier = dragModifier,
                    )

                    WeatherCard.Humidity -> ExpressiveHumidityCard(
                        humidity = weatherLocation.humidity,
                        dewPoint = weatherLocation.dewPoint,
                        onClick = {
                            firstDay?.let {
                                onOpenConditionsClick(it, ConditionType.Humidity, TemperatureType.Actual)
                            }
                        },
                        modifier = dragModifier,
                    )

                    WeatherCard.Pressure -> ExpressivePressureCard(
                        pressure = weatherLocation.pressure,
                        trend = weatherLocation.pressureTrend,
                        onClick = {
                            firstDay?.let {
                                onOpenConditionsClick(it, ConditionType.Pressure, TemperatureType.Actual)
                            }
                        },
                        modifier = dragModifier,
                    )

                    WeatherCard.Visibility -> ExpressiveVisibilityCard(
                        visibility = weatherLocation.visibility,
                        cloudCover = weatherLocation.cloudCover,
                        onClick = {
                            firstDay?.let {
                                onOpenConditionsClick(it, ConditionType.Visibility, TemperatureType.Actual)
                            }
                        },
                        modifier = dragModifier,
                    )

                    WeatherCard.FeelsLike -> ExpressiveFeelsLikeCard(
                        actual = weatherLocation.currentWeather,
                        feelsLike = weatherLocation.feelsLike,
                        onClick = {
                            firstDay?.let {
                                onOpenConditionsClick(it, ConditionType.Conditions, TemperatureType.FeelsLike)
                            }
                        },
                        modifier = dragModifier,
                    )

                    WeatherCard.Precipitation -> ExpressivePrecipitationCard(
                        probability = weatherLocation.precipitationProbability,
                        amount = firstDay?.precipitationAmount ?: 0.0,
                        type = weatherLocation.precipitationType,
                        onClick = {
                            firstDay?.let {
                                onOpenConditionsClick(it, ConditionType.Precipitation, TemperatureType.Actual)
                            }
                        },
                        modifier = dragModifier,
                    )

                    WeatherCard.Moon -> ExpressiveMoonCard(
                        moonPhase = firstDay?.moonPhase ?: MoonPhase.Full,
                        moonrise = firstDay?.moonrise,
                        moonset = firstDay?.moonset,
                        onClick = {
                            firstDay?.let {
                                onOpenConditionsClick(it, ConditionType.Moon, TemperatureType.Actual)
                            }
                        },
                        modifier = dragModifier,
                    )

                    WeatherCard.CloudCover -> ExpressiveCloudCoverCard(
                        cloudCover = weatherLocation.cloudCover,
                        cloudCoverLow = weatherLocation.cloudCoverLow,
                        cloudCoverMid = weatherLocation.cloudCoverMid,
                        cloudCoverHigh = weatherLocation.cloudCoverHigh,
                        onClick = {
                            firstDay?.let {
                                onOpenConditionsClick(it, ConditionType.CloudCover, TemperatureType.Actual)
                            }
                        },
                        modifier = dragModifier,
                    )

                    WeatherCard.Hours, WeatherCard.FutureDays -> Unit
                }
                }
            }
        }

        // 6b. Non-intrusive Native Ad Slot
        item(span = { GridItemSpan(2) }, key = "expressive_native_ad") {
            nativeAdSlot()
        }

        // 7. Attribution
        item(span = { GridItemSpan(2) }, key = "expressive_attribution") {
            Spacer(Modifier.height(4.dp))
            AppleWeatherAttribution()
        }
            }

            if (showMetricsColumn) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = contentModifier,
                ) {
                    DetailsGrid(listState, gridContentPadding, Modifier.weight(1f), forecastSections)
                    DetailsGrid(metricsColumnState, gridContentPadding, Modifier.weight(1f), metricSections)
                }
            } else {
                DetailsGrid(listState, gridContentPadding, contentModifier) {
                    forecastSections()
                    metricSections()
                }
            }
            }
        }

        // Seamless edge-to-edge top status-bar gradient (no hard seam below status bar!)
        val skyTopColor = if (showSkyBackdrop) {
            expressiveSkyPalette(activeCondition, activeDaylight).first()
        } else {
            WeatherYouTheme.colorScheme.background
        }
        // Over a shared sky the scrim would show where the pane starts, so add it only once
        // content scrolls under the status bar.
        val topScrimAlpha by animateFloatAsState(
            targetValue = if (drawsOwnSky || listState.canScrollBackward || metricsColumnState.canScrollBackward) 1f else 0f,
            label = "topScrimAlpha",
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .graphicsLayer { alpha = topScrimAlpha }
                .height(statusBarHeight + 24.dp)
                .background(
                    Brush.verticalGradient(
                        0.0f to skyTopColor.copy(alpha = if (showSkyBackdrop) 0.56f else 0.96f),
                        0.68f to skyTopColor.copy(alpha = if (showSkyBackdrop) 0.28f else 0.85f),
                        1.0f to Color.Transparent,
                    ),
                ),
        )
    }
    }

    if (showWeatherAlertsSheet && weatherLocation.alerts.isNotEmpty()) {
        WeatherAlertsBottomSheet(
            alerts = weatherLocation.alerts,
            onDismissRequest = { showWeatherAlertsSheet = false },
        )
    }
}
