package com.rodrigmatrix.weatheryou.home.presentation.home

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.view.RoundedCorner
import android.view.accessibility.AccessibilityManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarExitDirection
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.view.WindowCompat
import androidx.compose.runtime.DisposableEffect
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.MultiplePermissionsState
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.rememberPermissionState
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.home.presentation.navigation.homeNavigationSuiteType
import com.rodrigmatrix.weatheryou.home.presentation.navigation.isShortWindow
import com.rodrigmatrix.weatheryou.components.WeatherIcon
import com.rodrigmatrix.weatheryou.components.expressive.LocalPagerMotionOffset
import com.rodrigmatrix.weatheryou.components.expressive.LocalSharedSky
import com.rodrigmatrix.weatheryou.components.location.RequestBackgroundLocationDialog
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherList
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.extensions.toast
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.details.WeatherDetailsScreen
import kotlin.math.abs
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class, ExperimentalSharedTransitionApi::class,
    ExperimentalMaterial3AdaptiveApi::class
)
@Composable
fun HomeScreen(
    navController: NavController,
    homeUiState: HomeUiState,
    homeViewEffect: Flow<HomeViewEffect>,
    navigator: ThreePaneScaffoldNavigator<Int>,
    onLocationSelected: (WeatherLocation?) -> Unit,
    onDialogStateChanged: (HomeDialogState) -> Unit,
    onSwipeRefresh: () -> Unit,
    onDeleteLocation: (WeatherLocation) -> Unit,
    onDeleteLocationConfirmButtonClicked: () -> Unit,
    onAddLocation: () -> Unit,
    onPermissionGranted: () -> Unit,
    onOrderChanged: (List<WeatherLocation>) -> Unit,
    backgroundLocationPermissionState: PermissionState = rememberPermissionState(
        permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            android.Manifest.permission.ACCESS_BACKGROUND_LOCATION
        } else {
            android.Manifest.permission.ACCESS_FINE_LOCATION
        },
        onPermissionResult = {
            onPermissionGranted()
        }
    ),
    locationPermissionState: MultiplePermissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.ACCESS_COARSE_LOCATION,
            android.Manifest.permission.ACCESS_FINE_LOCATION,
        ),
        onPermissionsResult = {
            if (it.all { it.value }) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    onPermissionGranted()
                    onDialogStateChanged(HomeDialogState.BackgroundLocation)
                } else {
                    onPermissionGranted()
                }
            } else {
                onPermissionGranted()
            }
        }
    ),
    onUpdateWidgets: () -> Unit,
    onAddedLocationOpened: () -> Unit,
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    homeNativeAdSlot: @Composable () -> Unit = {},
    detailsNativeAdSlot: @Composable () -> Unit = {},
) {
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState {
        homeUiState.locationsList.size
    }
    val context = LocalContext.current
    val onNavigateToLocation: (Int) -> Unit = { id ->
        coroutineScope.launch {
            navigator.navigateTo(
                pane = ListDetailPaneScaffoldRole.Detail,
                contentKey = id,
            )
        }
    }

    LaunchedEffect(pagerState, homeUiState.locationsList) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            if (page < homeUiState.locationsList.size) {
                onLocationSelected(homeUiState.locationsList.getOrNull(page))
            }
        }
    }

    LaunchedEffect(homeUiState.locationsList) {
        if (homeUiState.locationsList.isEmpty() && navigator.canNavigateBack()) {
            navigator.navigateBack()
        }
    }

    // Open straight into the first city's weather. Runs once per launch, so going back to the
    // list stays on the list. Unfolding to two panes also fills the empty weather pane.
    val isSinglePane = navigator.scaffoldDirective.maxHorizontalPartitions == 1
    var launchLocationHandled by rememberSaveable { mutableStateOf(false) }
    var openedOnLaunch by remember { mutableStateOf(false) }
    val hasLocations = homeUiState.locationsList.isNotEmpty()
    LaunchedEffect(hasLocations, isSinglePane) {
        if (hasLocations && (!launchLocationHandled || !isSinglePane)) {
            launchLocationHandled = true
            if (navigator.currentDestination?.contentKey == null) {
                openedOnLaunch = true
                navigator.navigateTo(
                    pane = ListDetailPaneScaffoldRole.Detail,
                    contentKey = homeUiState.locationsList.run { getOrNull(pagerState.currentPage) ?: first() }.id,
                )
            }
        }
    }
    LaunchedEffect(homeUiState.locationToOpen) {
        val id = homeUiState.locationToOpen ?: return@LaunchedEffect
        val page = homeUiState.locationsList.indexOfFirst { it.id == id && !it.isCurrentLocation }
        try {
            if (page >= 0) {
                coroutineScope {
                    // Together with the pane, which would slide in with the previous city otherwise.
                    launch { pagerState.scrollToPage(page) }
                    if (navigator.currentDestination?.contentKey != id) {
                        navigator.navigateTo(pane = ListDetailPaneScaffoldRole.Detail, contentKey = id)
                    }
                }
            }
        } finally {
            // Also when the user goes somewhere else meanwhile, or the city would open later on its own.
            onAddedLocationOpened()
        }
    }
    // With one pane, keep the list from flashing by before the weather slides in.
    val hideListPane = isSinglePane && hasLocations && (
        !launchLocationHandled ||
            (openedOnLaunch && navigator.currentDestination?.pane == ListDetailPaneScaffoldRole.Detail)
        )

    val showsSky = WeatherYouTheme.themeSettings.showWeatherAnimations &&
        hasLocations &&
        (LocalSharedSky.current != null || navigator.currentDestination?.contentKey != null)
    StatusBarIconsEffect(useLightIcons = showsSky)

    when (homeUiState.dialogState) {
        HomeDialogState.BackgroundLocation -> {
            RequestBackgroundLocationDialog(
                onRequestPermissionClicked = {
                    backgroundLocationPermissionState.launchPermissionRequest()
                    onDialogStateChanged(HomeDialogState.Hidden)
                },
                onDismissRequest = {
                    onPermissionGranted()
                    onDialogStateChanged(HomeDialogState.Hidden)
                },
            )
        }
        HomeDialogState.DeleteLocation -> {
            DeleteLocationDialog(
                onDismiss = {
                    onDialogStateChanged(HomeDialogState.Hidden)
                },
                onDeleteLocationClicked = onDeleteLocationConfirmButtonClicked,
            )
        }
        HomeDialogState.Hidden -> Unit
    }

    HomeScreen(
        homeUiState = homeUiState,
        pagerState = pagerState,
        navigator = navigator,
        hideListPane = hideListPane,
        showLocationPermissionRequest = homeUiState.showLocationPermissionRequest(locationPermissionState),
        onLocationSelected = onLocationSelected,
        onSwipeRefresh = onSwipeRefresh,
        onDeleteLocation = onDeleteLocation,
        onDeleteLocationClicked = {
            onDialogStateChanged(HomeDialogState.DeleteLocation)
        },
        onAddLocation = onAddLocation,
        onRequestPermission = locationPermissionState::launchMultiplePermissionRequest,
        onOrderChanged = onOrderChanged,
        onNavigateToLocation = onNavigateToLocation,
        animatedVisibilityScope = animatedVisibilityScope,
        sharedTransitionScope = sharedTransitionScope,
        homeNativeAdSlot = homeNativeAdSlot,
        detailsNativeAdSlot = detailsNativeAdSlot,
    )

    LaunchedEffect(navigator) {
        homeViewEffect.collect { viewEffect ->
            when (viewEffect) {
                is HomeViewEffect.Error -> {
                    context.toast(viewEffect.stringRes)
                }

                HomeViewEffect.ShowInAppReview -> {

                }

                HomeViewEffect.UpdateWidgets -> {
                    onUpdateWidgets()
                }

                is HomeViewEffect.OpenLocation -> {
                    onNavigateToLocation(viewEffect.id)
                    pagerState.animateScrollToPage(viewEffect.page)
                }
            }
        }
    }
}

/** Keeps status bar icons white over the dark sky and follows the theme everywhere else. */
@Composable
private fun StatusBarIconsEffect(useLightIcons: Boolean) {
    val activity = LocalActivity.current
    val view = LocalView.current
    val isDarkTheme = WeatherYouTheme.isDarkTheme
    DisposableEffect(activity, view, useLightIcons, isDarkTheme) {
        val controller = activity?.window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = !useLightIcons && !isDarkTheme
        onDispose { controller?.isAppearanceLightStatusBars = !isDarkTheme }
    }
}

@OptIn(
    ExperimentalMaterialApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalMaterial3AdaptiveApi::class
)
@Composable
fun WeatherLocationsListScreen(
    uiState: HomeUiState,
    navigator: ThreePaneScaffoldNavigator<Int>,
    showLocationPermissionRequest: Boolean,
    onItemClick: (WeatherLocation) -> Unit,
    onSwipeRefresh: () -> Unit,
    onDeleteLocation: (WeatherLocation) -> Unit,
    onSearchLocationClick: () -> Unit,
    onRequestPermission: () -> Unit,
    onOrderChanged: (List<WeatherLocation>) -> Unit,
    onNavigateToLocation: (Int) -> Unit,
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    modifier: Modifier = Modifier,
    homeNativeAdSlot: @Composable () -> Unit = {},
) {
    val pullToRefreshState = rememberPullToRefreshState()
    PullToRefreshBox(
        state = pullToRefreshState,
        isRefreshing = uiState.isLoading,
        onRefresh = onSwipeRefresh,
        indicator = {
            PullToRefreshDefaults.LoadingIndicator(
                isRefreshing = uiState.isLoading,
                state = pullToRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        },
        modifier = modifier,
    ) {
        when {
            showLocationPermissionRequest -> {
                RequestLocationPermission(
                    onRequestPermission = onRequestPermission,
                )
            }

            uiState.isLoading.not() && uiState.locationsList.isEmpty() -> {
                WeatherLocationsEmptyState(
                    Modifier
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    ExpressiveWeatherLocationList(
                        weatherLocationList = uiState.locationsList,
                        isRefreshingLocations = uiState.isRefreshingLocations,
                        selectedLocation = uiState.selectedWeatherLocation,
                        onItemClick = onItemClick,
                        onDismiss = onDeleteLocation,
                        onOrderChanged = onOrderChanged,
                        animatedVisibilityScope = animatedVisibilityScope,
                        sharedTransitionScope = sharedTransitionScope,
                        nativeAdSlot = homeNativeAdSlot,
                        modifier = Modifier,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class
)
@Composable
fun HomeScreen(
    homeUiState: HomeUiState,
    pagerState: PagerState,
    showLocationPermissionRequest: Boolean,
    navigator: ThreePaneScaffoldNavigator<Int>,
    onLocationSelected: (WeatherLocation?) -> Unit,
    onSwipeRefresh: () -> Unit,
    onDeleteLocation: (WeatherLocation) -> Unit,
    onDeleteLocationClicked: () -> Unit,
    onAddLocation: () -> Unit,
    onRequestPermission: () -> Unit,
    onOrderChanged: (List<WeatherLocation>) -> Unit,
    onNavigateToLocation: (Int) -> Unit,
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    hideListPane: Boolean = false,
    homeNativeAdSlot: @Composable () -> Unit = {},
    detailsNativeAdSlot: @Composable () -> Unit = {},
) {
    val coroutineScope = rememberCoroutineScope()
    val adaptiveInfo = currentWindowAdaptiveInfo()
    // Very wide windows give the details pane room for its own second column.
    val listPaneProportion = if (LocalConfiguration.current.screenWidthDp >= 1200) 0.28f else 0.35f
    val paneExpansionState = rememberPaneExpansionState(
        keyProvider = navigator.scaffoldValue,
        anchors = listOf(
            PaneExpansionAnchor.Proportion(listPaneProportion),
            PaneExpansionAnchor.Proportion(0.55f),
        ),
    )
    var showDragHandle by remember { mutableStateOf(true) }
    LaunchedEffect(listPaneProportion) {
        if (showDragHandle) paneExpansionState.setFirstPaneProportion(listPaneProportion)
    }
    val paneInteractionSource = remember { MutableInteractionSource() }
    val isPaneDragging by paneInteractionSource.collectIsDraggedAsState()
    val navSuiteType = homeNavigationSuiteType(adaptiveInfo)
    // In a short window the toolbar would cover a third of the weather. With the city list beside
    // it, tapping and swiping a city already do the same things.
    val usesCityButton = navSuiteType != NavigationSuiteType.NavigationRail &&
        navigator.scaffoldDirective.maxHorizontalPartitions == 1
    val showToolbar = !usesCityButton && !(adaptiveInfo.isShortWindow() && navigator.scaffoldDirective.maxHorizontalPartitions > 1)

    BackHandler(navigator.canNavigateBack()) {
        coroutineScope.launch {
            navigator.navigateBack()
            onLocationSelected(null)
        }
    }

    val context = LocalContext.current
    val cityButtonScroll = remember { CityButtonScrollConnection(context) }
    LaunchedEffect(pagerState.currentPage) { cityButtonScroll.isShown = true }

    val exitAlwaysScrollBehavior = FloatingToolbarDefaults.exitAlwaysScrollBehavior(
        exitDirection = FloatingToolbarExitDirection.Bottom,
        snapAnimationSpec = spring(),
    )
    Box {
        ListDetailPaneScaffold(
            value = navigator.scaffoldValue,
            directive = navigator.scaffoldDirective,
            listPane = {
                AnimatedPane(
                    modifier = Modifier
                        .preferredWidth(260.dp)
                        .graphicsLayer { alpha = if (hideListPane) 0f else 1f }
                ) {
                    WeatherLocationsListScreen(
                        uiState = homeUiState,
                        navigator = navigator,
                        showLocationPermissionRequest = showLocationPermissionRequest,
                        onItemClick = { location ->
                            coroutineScope.launch {
                                onLocationSelected(location)
                                onNavigateToLocation(location.id)
                                pagerState.scrollToPage(homeUiState.locationsList.indexOfFirst { it.id == location.id })
                            }
                        },
                        onSwipeRefresh = onSwipeRefresh,
                        onDeleteLocation = onDeleteLocation,
                        onSearchLocationClick = onAddLocation,
                        onRequestPermission = onRequestPermission,
                        onOrderChanged = onOrderChanged,
                        onNavigateToLocation = onNavigateToLocation,
                        animatedVisibilityScope = animatedVisibilityScope,
                        sharedTransitionScope = sharedTransitionScope,
                        homeNativeAdSlot = homeNativeAdSlot,
                    )
                }
            },
            detailPane = {
                if (navigator.currentDestination?.contentKey != null) {
                    AnimatedPane(
                        enterTransition = slideInHorizontally() + fadeIn(),
                        exitTransition = slideOutHorizontally() + fadeOut()
                    ) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .nestedScroll(if (usesCityButton) cityButtonScroll else exitAlwaysScrollBehavior),
                        ) {
                            val view = LocalView.current
                            val density = LocalDensity.current
                            val displayTopCornerRadius = remember(view, density) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    val px = view.rootWindowInsets
                                        ?.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT)
                                        ?.radius ?: 0
                                    if (px > 0) with(density) { px.toDp() } else 32.dp
                                } else {
                                    32.dp
                                }
                            }
                            HorizontalPager(
                                state = pagerState,
                                beyondViewportPageCount = 1,
                                modifier = Modifier,
                            ) { page ->
                                val pageOffset = remember(pagerState, page) {
                                    { pagerState.currentPageOffsetFraction - (page - pagerState.currentPage) }
                                }
                                val pageModifier = Modifier.graphicsLayer {
                                    val rawOffset = abs(pageOffset()).coerceIn(0f, 1f)
                                    val s = 1f - rawOffset * 0.055f
                                    scaleX = s
                                    scaleY = s
                                    alpha = 1f - rawOffset * 0.35f
                                    val activeCorner = displayTopCornerRadius * (rawOffset * 4f).coerceIn(0f, 1f)
                                    shape = RoundedCornerShape(
                                        topStart = activeCorner,
                                        topEnd = activeCorner,
                                        bottomStart = activeCorner,
                                        bottomEnd = activeCorner,
                                    )
                                    clip = rawOffset > 0.005f
                                }
                                homeUiState.locationsList.getOrNull(page)?.let {
                                    CompositionLocalProvider(LocalPagerMotionOffset provides pageOffset) {
                                    WeatherDetailsScreen(
                                        weatherLocation = it,
                                        isUpdating = homeUiState.isRefreshingLocations,
                                        onCloseClick = {
                                            coroutineScope.launch {
                                                navigator.navigateBack()
                                                onLocationSelected(null)
                                            }
                                        },
                                        onFullScreenModeChange = { fullScreen ->
                                            showDragHandle = fullScreen.not()
                                            if (fullScreen) {
                                                paneExpansionState.setFirstPaneProportion(0f)
                                            } else {
                                                paneExpansionState.setFirstPaneProportion(listPaneProportion)
                                            }
                                        },
                                        animatedVisibilityScope = animatedVisibilityScope,
                                        sharedTransitionScope = sharedTransitionScope,
                                        onDeleteLocationClicked = onDeleteLocationClicked,
                                        onSwipeRefresh = onSwipeRefresh,
                                        nativeAdSlot = detailsNativeAdSlot,
                                        modifier = pageModifier,
                                    )
                                    }
                                }
                            }
                            val navBarBottomPadding = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()
                            val extraHiddenOffsetPx = with(density) { (navBarBottomPadding + 28.dp).toPx() }
                            AnimatedVisibility(
                                visible = showDragHandle && showToolbar,
                                enter = slideInVertically { it } + fadeIn(),
                                exit = slideOutVertically { it } + fadeOut(),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = navBarBottomPadding)
                                    .graphicsLayer {
                                        val limit = exitAlwaysScrollBehavior.state.offsetLimit
                                        val exitFraction = if (limit < 0f) {
                                            (exitAlwaysScrollBehavior.state.offset / limit).coerceIn(0f, 1f)
                                        } else {
                                            0f
                                        }
                                        translationY = exitFraction * extraHiddenOffsetPx
                                        alpha = 1f - ((exitFraction - 0.75f) / 0.25f).coerceIn(0f, 1f)
                                    },
                            ) {
                                LocationBottomToolbar(
                                    isCurrentLocation = homeUiState.selectedWeatherLocation?.isCurrentLocation == true,
                                    canNavigateBack = pagerState.canScrollBackward,
                                    canNavigateForward = pagerState.canScrollForward,
                                    onNavigateBack = {
                                        coroutineScope.launch {
                                            navigator.navigateBack()
                                            onLocationSelected(null)
                                        }
                                    },
                                    scrollBehavior = exitAlwaysScrollBehavior,
                                    onDeleteLocationClicked = onDeleteLocationClicked,
                                    onPreviousLocationClicked = {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                        }
                                    },
                                    navSuiteType = navSuiteType,
                                    onNextLocationClicked = {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            },
            paneExpansionDragHandle = {
                if (navigator.scaffoldValue.primary != PaneAdaptedValue.Hidden && showDragHandle) {
                    Surface(
                        onClick = { },
                        shape = WeatherYouTheme.shapes.large,
                        shadowElevation = 6.dp,
                        interactionSource = paneInteractionSource,
                        color = if (WeatherYouTheme.themeSettings.showWeatherAnimations) {
                            WeatherYouTheme.colorScheme.surface.copy(alpha = 0.4f)
                        } else {
                            WeatherYouTheme.colorScheme.primary
                        },
                        modifier = Modifier
                            .scale(
                                if (isPaneDragging) {
                                    1.5f
                                } else {
                                    1f
                                }
                            )
                            .size(
                                height = 40.dp,
                                width = 10.dp,
                            )
                            .paneExpansionDraggable(
                                state = paneExpansionState,
                                minTouchTargetSize = 0.dp,
                                interactionSource = paneInteractionSource,
                            ),
                    ) { }
                }
            },
            paneExpansionState = paneExpansionState,
            modifier = if (WeatherYouTheme.themeSettings.showWeatherAnimations && navSuiteType == NavigationSuiteType.NavigationRail) {
                Modifier
            } else {
                Modifier.background(WeatherYouTheme.colorScheme.background)
            },
        )
        if (usesCityButton) {
            // The home bar shrinks into it: it is there at once when a city
            // opens, and stays until the home bar has grown back on the way out.
            AnimatedVisibility(
                visible = navigator.currentDestination?.contentKey != null && showDragHandle,
                enter = EnterTransition.None,
                exit = fadeOut(tween(durationMillis = 100, delayMillis = 40)),
            ) {
                CityButton(
                    locations = homeUiState.locationsList,
                    selectedIndex = pagerState.currentPage,
                    isShown = cityButtonScroll.isShown,
                    onLocationClick = { index ->
                        coroutineScope.launch { pagerState.animateScrollToPage(index) }
                    },
                    onAllLocationsClick = {
                        coroutineScope.launch {
                            navigator.navigateBack()
                            onLocationSelected(null)
                        }
                    },
                )
            }
        }
    }
}

/** Moves the city button out of the way while reading down and brings it back on the way up. */
private class CityButtonScrollConnection(context: Context) : NestedScrollConnection {
    var isShown by mutableStateOf(true)
    private val accessibility = context.getSystemService(AccessibilityManager::class.java)
    private val threshold = 12 * context.resources.displayMetrics.density
    private var travelled = 0f

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        val delta = consumed.y
        if (delta == 0f) return Offset.Zero
        travelled = if (travelled * delta < 0f) delta else travelled + delta
        if (travelled > threshold) isShown = true
        if (travelled < -threshold && accessibility?.isTouchExplorationEnabled != true) isShown = false
        return Offset.Zero
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LocationBottomToolbar(
    isCurrentLocation: Boolean,
    canNavigateBack: Boolean,
    canNavigateForward: Boolean,
    onNavigateBack: () -> Unit,
    navSuiteType: NavigationSuiteType ,
    scrollBehavior: FloatingToolbarScrollBehavior,
    onDeleteLocationClicked: () -> Unit,
    onPreviousLocationClicked: () -> Unit,
    onNextLocationClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WeatherYouTheme.colorScheme
    val toolbarContentColor = colors.onSurface
    HorizontalFloatingToolbar(
        expanded = true,
        leadingContent = {
            AnimatedVisibility(navSuiteType != NavigationSuiteType.NavigationRail) {
                FilledIconButton(
                    onClick = onNavigateBack,
                    shapes = IconButtonDefaults.shapes(),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                    ),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.List,
                        tint = colors.onPrimary,
                        contentDescription = stringResource(DomainR.string.locations),
                    )
                }
            }
        },
        trailingContent = {
            AnimatedVisibility(!isCurrentLocation) {
                IconButton(
                    onClick = onDeleteLocationClicked,
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        tint = toolbarContentColor,
                        contentDescription = stringResource(DomainR.string.delete_location)
                    )
                }
            }
        },
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
            toolbarContainerColor = colors.surfaceContainerHigh,
            toolbarContentColor = toolbarContentColor,
        ),
        expandedShadowElevation = 15.dp,
        scrollBehavior = scrollBehavior,
        modifier = modifier.padding(bottom = 16.dp),
    ) {
        if (canNavigateBack || canNavigateForward) {
            IconButton(
                onClick = onPreviousLocationClicked,
                enabled = canNavigateBack,
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    tint = toolbarContentColor.copy(alpha = if (canNavigateBack) 1f else 0.38f),
                    contentDescription = stringResource(DomainR.string.previous_location)
                )
            }
            IconButton(
                onClick = onNextLocationClicked,
                enabled = canNavigateForward,
                shapes = IconButtonDefaults.shapes(),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    tint = toolbarContentColor.copy(alpha = if (canNavigateForward) 1f else 0.38f),
                    contentDescription = stringResource(DomainR.string.next_location)
                )
            }
        }
    }
}

@Composable
fun WeatherLocationsEmptyState(
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = 200.dp)
    ) {
        WeatherIcon(
            weatherCondition = WeatherCondition.PartlyCloudy,
            isDaylight = false,
            modifier = Modifier
                .size(120.dp)
                .padding(10.dp)
        )
        Text(
            text = stringResource(R.string.empty_locations),
            style = WeatherYouTheme.typography.headlineSmall,
            color = WeatherYouTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(10.dp)
        )
    }
}

@Composable
fun RequestLocationPermission(
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = 200.dp)
    ) {
        Image(
            imageVector = Icons.Filled.Place,
            contentDescription = stringResource(R.string.location_image),
            modifier = Modifier
                .size(120.dp)
                .padding(10.dp),
            colorFilter = ColorFilter.tint(WeatherYouTheme.colorScheme.primary)
        )
        Text(
            text = stringResource(R.string.enable_location),
            style = WeatherYouTheme.typography.headlineSmall,
            color = WeatherYouTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(10.dp)
        )
        Text(
            text = stringResource(R.string.enable_location_description),
            style = WeatherYouTheme.typography.titleSmall,
            color = WeatherYouTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(16.dp)
        )
        Button(
            onClick = onRequestPermission,
            modifier = Modifier
        ) {
            Text(
                text = stringResource(R.string.grant_location_permission),
                style = WeatherYouTheme.typography.titleSmall,
                color = WeatherYouTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
fun DeleteLocationDialog(
    onDeleteLocationClicked: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.delete_location_title))
        },
        confirmButton = {
            TextButton(onClick = onDeleteLocationClicked) {
                Text(text = stringResource(R.string.delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel))
            }
        }
    )
}


@Composable
fun SearchLocationBar(
    onSearchLocationClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = WeatherYouTheme.colorScheme.secondaryContainer,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 24.dp, start = 16.dp, end = 16.dp),
        onClick = onSearchLocationClick,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.padding(start = 16.dp),
                tint = WeatherYouTheme.colorScheme.primary,
            )

            Text(
                text = stringResource(id = R.string.search_location),
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                style = WeatherYouTheme.typography.bodyMedium,
                color = WeatherYouTheme.colorScheme.onSurface,
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3AdaptiveApi::class)
@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeScreenPreview() {
    WeatherYouTheme {
        SharedTransitionLayout {
            HomeScreen(
                homeUiState = HomeUiState(
                    locationsList = PreviewWeatherList,
                    selectedWeatherLocation = PreviewWeatherList.first(),
                ),
                pagerState = rememberPagerState { 0 },
                navigator = rememberListDetailPaneScaffoldNavigator<Int>(
                    calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(currentWindowAdaptiveInfo())
                ),
                showLocationPermissionRequest = false,
                onLocationSelected = { },
                onSwipeRefresh = { },
                onDeleteLocation = { },
                onDeleteLocationClicked = { },
                onAddLocation = { },
                onRequestPermission = { },
                onOrderChanged = { },
                onNavigateToLocation = { },
                animatedVisibilityScope = this@SharedTransitionLayout as AnimatedVisibilityScope,
                sharedTransitionScope = this,
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3AdaptiveApi::class)
@Preview(device = Devices.PIXEL_C)
@Preview(device = Devices.PIXEL_C, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeScreenWithLocationPreview() {
    WeatherYouTheme {
        SharedTransitionLayout {
            HomeScreen(
                homeUiState = HomeUiState(
                    locationsList = PreviewWeatherList,
                    selectedWeatherLocation = PreviewWeatherList.first(),
                ),
                pagerState = rememberPagerState { 0 },
                navigator = rememberListDetailPaneScaffoldNavigator<Int>(
                    calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(currentWindowAdaptiveInfo())
                ),
                showLocationPermissionRequest = false,
                onLocationSelected = { },
                onSwipeRefresh = { },
                onDeleteLocation = { },
                onDeleteLocationClicked = { },
                onAddLocation = { },
                onRequestPermission = { },
                onOrderChanged = { },
                onNavigateToLocation = { },
                animatedVisibilityScope = this@SharedTransitionLayout as AnimatedVisibilityScope,
                sharedTransitionScope = this,
            )
        }
    }
}
