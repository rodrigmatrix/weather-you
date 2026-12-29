package com.rodrigmatrix.weatheryou.tv.presentation.home

import android.Manifest
import android.os.Build
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItem
import androidx.tv.material3.ListItemDefaults
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.MultiplePermissionsState
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.rodrigmatrix.weatheryou.components.LastFocusedCard
import com.rodrigmatrix.weatheryou.components.LocalLastFocusedCard
import com.rodrigmatrix.weatheryou.components.WeatherIcon
import com.rodrigmatrix.weatheryou.components.WeatherLocationCardContent
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveWeatherSkyBackdrop
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.components.extensions.shimmerLoadingAnimation
import com.rodrigmatrix.weatheryou.components.particle.WeatherAnimationsBackground
import com.rodrigmatrix.weatheryou.components.temperature.HighLowTemperature
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.expressiveSkyPalette
import com.rodrigmatrix.weatheryou.components.theme.formatExpressiveLocationName
import com.rodrigmatrix.weatheryou.core.extensions.getTimeZoneHourAndMinutes
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeDialogState
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeUiState
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeViewModel
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.ConditionType
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.ConditionsBottomSheet
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.ConditionsViewModel
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.ExpressiveConditionsOverlay
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.TemperatureType
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.details.ExpressiveWeatherAlertsOverlay
import com.rodrigmatrix.weatheryou.tv.components.TvAdCard
import com.rodrigmatrix.weatheryou.tv.components.TvCard
import com.rodrigmatrix.weatheryou.tv.components.TvUpgradeBannerCard
import com.rodrigmatrix.weatheryou.tv.components.rememberTvAdSlot
import com.rodrigmatrix.weatheryou.tv.presentation.details.TvExpressiveWeatherDetailsPane
import com.rodrigmatrix.weatheryou.tv.presentation.details.TvWeatherDetailsScreen
import com.rodrigmatrix.weatheryou.tv.presentation.navigation.TvRoutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private val TvLocationTempStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Bold,
    fontSize = 32.sp,
    lineHeight = 34.sp,
    letterSpacing = (-1.0).sp,
    fontFeatureSettings = "tnum",
)

private val TvLocationMetaStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    fontFeatureSettings = "tnum",
)

@OptIn(
    ExperimentalPermissionsApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
internal fun TvWeatherLocationsScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    particleTick: Long,
    conditionsViewModel: ConditionsViewModel = koinViewModel(),
    locationPermissionState: MultiplePermissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ),
        onPermissionsResult = {
            viewModel.onLocationPermissionGranted()
        },
    ),
    scrollState: ScrollState = rememberScrollState(),
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    scaffoldState: SheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
    ),
    navController: NavController,
) {
    val uiState by viewModel.viewState.collectAsState()
    val conditionsViewState by conditionsViewModel.viewState.collectAsState()
    var locationToDelete: WeatherLocation? by remember { mutableStateOf(null) }
    val isExpressive = WeatherYouTheme.themeSettings.enableExpressiveUi
    val activeLocation = uiState.getSelectedOrFirstLocation()

    val navigateToSearch: () -> Unit = {
        navController.navigate(TvRoutes.Search) {
            launchSingleTop = true
        }
    }
    val navigateToAbout: () -> Unit = {
        navController.navigate(TvRoutes.About) {
            launchSingleTop = true
        }
    }

    when (uiState.dialogState) {
        HomeDialogState.BackgroundLocation -> Unit
        HomeDialogState.DeleteLocation -> DeleteLocationDialog(
            locationName = locationToDelete?.name?.let { formatExpressiveLocationName(it).first },
            onConfirmButtonClick = {
                locationToDelete?.let { viewModel.deleteLocation(it) }
                locationToDelete = null
            },
            onDismissButtonClick = {
                locationToDelete = null
                viewModel.onDialogStateChanged(HomeDialogState.Hidden)
            },
        )
        HomeDialogState.Hidden -> Unit
    }

    if (!isExpressive) {
        TvWeatherLocationsScreen(
            uiState = uiState,
            particleTick = particleTick,
            showLocationPermissionRequest = uiState.showLocationPermissionRequest(locationPermissionState),
            onRequestPermission = locationPermissionState::launchMultiplePermissionRequest,
            onWeatherLocationClicked = viewModel::selectLocation,
            onDeleteLocation = {
                locationToDelete = it
                viewModel.onDialogStateChanged(HomeDialogState.DeleteLocation)
            },
            onExpandDay = { day ->
                val targetLocation = activeLocation ?: return@TvWeatherLocationsScreen
                coroutineScope.launch {
                    conditionsViewModel.setConditions(
                        weatherLocation = targetLocation,
                        day = day,
                    )
                    scaffoldState.expand()
                }
            },
            onAddLocationClick = navigateToSearch,
            onUpgradeClick = navigateToAbout,
            modifier = modifier,
        )
        if (conditionsViewState.weatherLocation != null) {
            Column {
                Spacer(Modifier.height(20.dp))
                ConditionsBottomSheet(
                    viewState = conditionsViewState,
                    bottomSheetState = scaffoldState,
                    onClick = { day ->
                        val targetLocation = activeLocation ?: return@ConditionsBottomSheet
                        conditionsViewModel.setConditions(
                            weatherLocation = targetLocation,
                            day = day,
                        )
                    },
                    onTemperatureTypeChange = conditionsViewModel::onTemperatureTypeChange,
                    scrollState = scrollState,
                    onTypeChange = conditionsViewModel::onTypeChange,
                    onDismissRequest = {
                        coroutineScope.launch {
                            conditionsViewModel.hideConditions()
                            scaffoldState.hide()
                        }
                    },
                )
            }
        }
        return
    }

    // Hoisted per-city selected hour index so selecting an hour morphs the entire TV sky & hero
    var selectedHourIndex by remember(activeLocation?.id) { mutableIntStateOf(0) }
    val activeHours = remember(activeLocation?.hours) { activeLocation?.hours?.take(24).orEmpty() }
    val selectedHour = if (selectedHourIndex > 0) activeHours.getOrNull(selectedHourIndex) else null
    val activeCondition = selectedHour?.weatherCondition
        ?: activeLocation?.currentCondition
        ?: WeatherCondition.Clear
    val activeDaylight = selectedHour?.isDaylight
        ?: activeLocation?.isDaylight
        ?: true

    // Synchronized fullscreen blurred overlay states (1:1 with mobile, zero nested offscreen layers)
    var activeAlerts by remember { mutableStateOf<List<WeatherAlert>>(emptyList()) }
    var cachedAlerts by remember { mutableStateOf<List<WeatherAlert>>(emptyList()) }
    LaunchedEffect(activeAlerts) {
        if (activeAlerts.isNotEmpty()) {
            cachedAlerts = activeAlerts
        }
    }

    var cachedConditionsState by remember { mutableStateOf(conditionsViewState) }
    LaunchedEffect(conditionsViewState) {
        if (conditionsViewState.weatherLocation != null) {
            cachedConditionsState = conditionsViewState
        }
    }

    val isConditionsOpen = conditionsViewState.weatherLocation != null
    val isAlertsOpen = activeAlerts.isNotEmpty()
    val conditionsProgress by animateFloatAsState(
        targetValue = if (isConditionsOpen) 1f else 0f,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "tvConditionsOverlayProgress",
    )
    val alertsProgress by animateFloatAsState(
        targetValue = if (isAlertsOpen) 1f else 0f,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "tvAlertsOverlayProgress",
    )
    val overlayProgress = maxOf(conditionsProgress, alertsProgress)

    // Closing a sheet goes back to the card that opened it.
    val lastFocusedCard = remember { LastFocusedCard() }
    val isSheetOpen = isConditionsOpen || isAlertsOpen
    var wasSheetOpen by remember { mutableStateOf(false) }
    LaunchedEffect(isSheetOpen) {
        if (wasSheetOpen && !isSheetOpen) lastFocusedCard.requestFocus()
        wasSheetOpen = isSheetOpen
    }

    val density = LocalDensity.current
    val blurRadiusPx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && overlayProgress > 0.01f) {
        with(density) { (18f * overlayProgress.coerceIn(0f, 1f)).dp.toPx() }
    } else {
        0f
    }

    val showSkyBackdrop = WeatherYouTheme.themeSettings.showWeatherAnimations
    val isCustomTheme = WeatherYouTheme.themeSettings.enableThemeColorForWeatherAnimations &&
        WeatherYouTheme.colorMode != ColorMode.Default

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .background(
                if (overlayProgress > 0.001f) {
                    Color(0xFF080C16)
                } else {
                    WeatherYouTheme.colorScheme.background
                },
            ),
    ) {
        // Main Living-Room Split-View Observatory (single-layer BlurEffect, never CompositingStrategy.Offscreen)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (overlayProgress > 0.001f) {
                        val p = overlayProgress.coerceIn(0f, 1.05f)
                        val s = 1f - 0.04f * p
                        scaleX = s
                        scaleY = s
                        if (blurRadiusPx > 0.5f) {
                            renderEffect = BlurEffect(
                                radiusX = blurRadiusPx,
                                radiusY = blurRadiusPx,
                                edgeTreatment = TileMode.Decal,
                            )
                        }
                    }
                },
        ) {
            if (showSkyBackdrop) {
                ExpressiveWeatherSkyBackdrop(
                    condition = activeCondition,
                    isDaylight = activeDaylight,
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds(),
                )
                if (isCustomTheme) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(WeatherYouTheme.colorScheme.primary.copy(alpha = 0.18f)),
                    )
                }
            }

            when {
                uiState.showLocationPermissionRequest(locationPermissionState) -> {
                    RequestLocationPermission(
                        onRequestPermission = locationPermissionState::launchMultiplePermissionRequest,
                        onAddLocationClick = navigateToSearch,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                uiState.isLoading.not() && uiState.locationsList.isEmpty() -> {
                    WeatherLocationsEmptyState(
                        onAddLocationClick = navigateToSearch,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                uiState.locationsList.isEmpty() -> {
                    WeatherLocationsLoadingState(
                        size = 4,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                else -> CompositionLocalProvider(LocalLastFocusedCard provides lastFocusedCard) {
                    TvExpressiveSplitViewContent(
                        locationsList = uiState.locationsList,
                        selectedLocation = activeLocation,
                        selectedHourIndex = selectedHourIndex,
                        isRefreshing = uiState.isRefreshingLocations,
                        showSkyBackdrop = showSkyBackdrop,
                        onLocationSelected = { location ->
                            viewModel.selectLocation(location)
                        },
                        onDeleteLocation = { location ->
                            locationToDelete = location
                            viewModel.onDialogStateChanged(HomeDialogState.DeleteLocation)
                        },
                        onAddLocationClick = navigateToSearch,
                        onUpgradeClick = navigateToAbout,
                        onHourSelected = { index ->
                            selectedHourIndex = index
                        },
                        onRefresh = {
                            selectedHourIndex = 0
                            viewModel.updateLocations()
                        },
                        onOpenConditions = { day, type, temperatureType ->
                            val targetLocation = activeLocation ?: return@TvExpressiveSplitViewContent
                            coroutineScope.launch {
                                conditionsViewModel.setConditions(
                                    weatherLocation = targetLocation,
                                    day = day,
                                    type = type,
                                    temperatureType = temperatureType,
                                )
                                scrollState.scrollTo(0)
                            }
                        },
                        onOpenAlerts = { alerts ->
                            activeAlerts = alerts
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        // Fullscreen Blurred Expressive Conditions Overlay
        if ((isConditionsOpen || conditionsProgress > 0.01f) && cachedConditionsState.weatherLocation != null) {
            ExpressiveConditionsOverlay(
                viewState = if (isConditionsOpen) conditionsViewState else cachedConditionsState,
                progress = conditionsProgress,
                isOpen = isConditionsOpen,
                scrollState = scrollState,
                onTypeChange = conditionsViewModel::onTypeChange,
                onClick = { day ->
                    val targetLocation = activeLocation
                        ?: cachedConditionsState.weatherLocation
                        ?: return@ExpressiveConditionsOverlay
                    conditionsViewModel.setConditions(
                        weatherLocation = targetLocation,
                        day = day,
                    )
                },
                onTemperatureTypeChange = conditionsViewModel::onTemperatureTypeChange,
                onDismissRequest = conditionsViewModel::hideConditions,
            )
        }

        // Fullscreen Blurred Expressive Weather Alerts Overlay
        if ((isAlertsOpen || alertsProgress > 0.01f) && cachedAlerts.isNotEmpty()) {
            ExpressiveWeatherAlertsOverlay(
                alerts = if (isAlertsOpen) activeAlerts else cachedAlerts,
                progress = alertsProgress,
                isOpen = isAlertsOpen,
                onDismissRequest = { activeAlerts = emptyList() },
            )
        }
    }
}

@Composable
private fun TvExpressiveSplitViewContent(
    locationsList: List<WeatherLocation>,
    selectedLocation: WeatherLocation?,
    selectedHourIndex: Int,
    isRefreshing: Boolean,
    showSkyBackdrop: Boolean,
    onLocationSelected: (WeatherLocation) -> Unit,
    onDeleteLocation: (WeatherLocation) -> Unit,
    onAddLocationClick: () -> Unit,
    onUpgradeClick: () -> Unit,
    onHourSelected: (Int) -> Unit,
    onRefresh: () -> Unit,
    onOpenConditions: (WeatherDay, ConditionType, TemperatureType) -> Unit,
    onOpenAlerts: (List<WeatherAlert>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val railBackground = if (showSkyBackdrop) {
        Color(0x42081122)
    } else {
        WeatherYouTheme.colorScheme.surfaceContainerLow.takeOrElse {
            WeatherYouTheme.colorScheme.surface
        }
    }
    val dividerColor = if (showSkyBackdrop) {
        Color.White.copy(alpha = 0.10f)
    } else {
        WeatherYouTheme.colorScheme.outlineVariant
            .takeOrElse { WeatherYouTheme.colorScheme.onSurface.copy(alpha = 0.25f) }
            .copy(alpha = 0.35f)
    }

    Row(modifier = modifier.fillMaxSize()) {
        // Left Locations Rail (~26% / ~229dp on 1080p TV)
        TvExpressiveLocationsRail(
            locationsList = locationsList,
            selectedLocation = selectedLocation,
            showSkyBackdrop = showSkyBackdrop,
            onLocationSelected = onLocationSelected,
            onDeleteLocation = onDeleteLocation,
            onAddLocationClick = onAddLocationClick,
            onUpgradeClick = onUpgradeClick,
            modifier = Modifier
                .weight(0.26f)
                .fillMaxHeight()
                .background(railBackground),
        )

        // Crisp 1dp vertical hairline divider
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(dividerColor),
        )

        // Forecast and metrics columns (~74% / ~651dp on 1080p TV)
        Box(
            modifier = Modifier
                .weight(0.74f)
                .fillMaxHeight(),
        ) {
            selectedLocation?.let { location ->
                TvExpressiveWeatherDetailsPane(
                    weatherLocation = location,
                    selectedHourIndex = selectedHourIndex,
                    onHourSelected = onHourSelected,
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    onOpenConditions = onOpenConditions,
                    onOpenAlerts = onOpenAlerts,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun TvExpressiveLocationsRail(
    locationsList: List<WeatherLocation>,
    selectedLocation: WeatherLocation?,
    showSkyBackdrop: Boolean,
    onLocationSelected: (WeatherLocation) -> Unit,
    onDeleteLocation: (WeatherLocation) -> Unit,
    onAddLocationClick: () -> Unit,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val accentColor = WeatherYouExpressiveTokens.accentColor()
    val addButtonBg = if (showSkyBackdrop) {
        Color(0x52122038)
    } else {
        WeatherYouTheme.colorScheme.surfaceContainerHigh.takeOrElse {
            WeatherYouTheme.colorScheme.secondaryContainer
        }
    }
    val addButtonBorder = if (showSkyBackdrop) {
        Color.White.copy(alpha = 0.22f)
    } else {
        WeatherYouTheme.colorScheme.outlineVariant
            .takeOrElse { WeatherYouTheme.colorScheme.onSurface.copy(alpha = 0.28f) }
            .copy(alpha = 0.55f)
    }

    Column(modifier = modifier) {
        // Clean top header row: Locations title + focusable circular '+' Add City button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 14.dp, top = 18.dp, bottom = 10.dp),
        ) {
            Text(
                text = stringResource(R.string.locations),
                color = primaryColor,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Surface(
                onClick = onAddLocationClick,
                shape = ClickableSurfaceDefaults.shape(shape = CircleShape),
                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.10f),
                colors = ClickableSurfaceDefaults.colors(
                    containerColor = addButtonBg,
                    contentColor = primaryColor,
                    focusedContainerColor = accentColor,
                    focusedContentColor = Color(0xFF0D1524),
                ),
                border = ClickableSurfaceDefaults.border(
                    border = Border(
                        border = BorderStroke(1.dp, addButtonBorder),
                        shape = CircleShape,
                    ),
                    focusedBorder = Border(
                        border = BorderStroke(2.dp, Color.White),
                        shape = CircleShape,
                    ),
                ),
                glow = ClickableSurfaceDefaults.glow(
                    focusedGlow = Glow(
                        elevationColor = accentColor.copy(alpha = 0.45f),
                        elevation = 8.dp,
                    ),
                ),
                modifier = Modifier.size(40.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.add_location),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        val adSlot = rememberTvAdSlot(onOpenAbout = onUpgradeClick)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 18.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            val locationCard: @Composable (WeatherLocation) -> Unit = { weatherLocation ->
                val isSelected = selectedLocation?.id == weatherLocation.id
                TvExpressiveLocationCard(
                    weatherLocation = weatherLocation,
                    isSelected = isSelected,
                    showSkyBackdrop = showSkyBackdrop,
                    onClick = { onLocationSelected(weatherLocation) },
                    onLongClick = {
                        if (!weatherLocation.isCurrentLocation) {
                            onDeleteLocation(weatherLocation)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            val firstLocation = locationsList.firstOrNull()
            if (firstLocation != null) {
                item(key = firstLocation.id) { locationCard(firstLocation) }
            }

            // Sponsored card sits right below the first city so it is visible without scrolling.
            if (adSlot != null) {
                item(key = "tv_ad_card") {
                    TvAdCard(
                        campaign = adSlot.campaign,
                        onClick = adSlot.onClick,
                        onDismiss = adSlot.onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            items(
                items = locationsList.drop(1),
                key = { it.id },
            ) { weatherLocation ->
                locationCard(weatherLocation)
            }

            item(key = "tv_upgrade_banner") {
                Spacer(Modifier.height(4.dp))
                TvUpgradeBannerCard(
                    onClick = onUpgradeClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TvExpressiveLocationCard(
    weatherLocation: WeatherLocation,
    isSelected: Boolean,
    showSkyBackdrop: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val accentColor = WeatherYouExpressiveTokens.accentColor()
    val cardShape = RoundedCornerShape(22.dp)
    val skyStops = remember(weatherLocation.currentCondition, weatherLocation.isDaylight) {
        expressiveSkyPalette(weatherLocation.currentCondition, weatherLocation.isDaylight)
    }
    val (cityName, regionName) = remember(weatherLocation.name) {
        formatExpressiveLocationName(weatherLocation.name)
    }
    val localTime = weatherLocation.timeZone.getTimeZoneHourAndMinutes(context)
    val subtitleText = remember(regionName, localTime) {
        when {
            !regionName.isNullOrBlank() && localTime.isNotBlank() -> "$localTime\u2003$regionName"
            !regionName.isNullOrBlank() -> regionName
            else -> localTime
        }
    }
    val conditionText = stringResource(
        weatherLocation.currentCondition.getString(weatherLocation.isDaylight),
    )

    val pillHeight by animateDpAsState(
        targetValue = if (isSelected) 42.dp else 0.dp,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "tvSelectedPillHeight",
    )
    val pillAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "tvSelectedPillAlpha",
    )

    val restingBorderColor = when {
        isSelected -> Color.White.copy(alpha = 0.30f)
        showSkyBackdrop -> Color.White.copy(alpha = 0.14f)
        else -> WeatherYouTheme.colorScheme.outlineVariant
            .takeOrElse { Color.White.copy(alpha = 0.16f) }
            .copy(alpha = 0.45f)
    }

    val atmosphericAlphaTop = if (isSelected) 0.62f else 0.46f
    val atmosphericAlphaBottom = if (isSelected) 0.48f else 0.34f
    val glassBackdropColor = if (showSkyBackdrop) {
        Color(0x550C182E)
    } else {
        Color(0xD910192B)
    }

    TvCard(
        onClick = onClick,
        onLongClick = if (!weatherLocation.isCurrentLocation) onLongClick else null,
        shape = CardDefaults.shape(shape = cardShape),
        colors = CardDefaults.colors(
            containerColor = glassBackdropColor,
            contentColor = Color.White,
            focusedContainerColor = Color(0x780C182E),
            focusedContentColor = Color.White,
        ),
        scale = CardDefaults.scale(focusedScale = 1.03f),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, restingBorderColor),
                shape = cardShape,
            ),
            focusedBorder = Border(
                border = BorderStroke(2.dp, accentColor),
                shape = cardShape,
            ),
        ),
        glow = CardDefaults.glow(
            focusedGlow = Glow(
                elevationColor = accentColor.copy(alpha = 0.40f),
                elevation = 8.dp,
            ),
        ),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            skyStops.first().copy(alpha = atmosphericAlphaTop),
                            skyStops.last().copy(alpha = atmosphericAlphaBottom),
                        ),
                    ),
                )
                .background(Color(0x550C182E)),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
            ) {
                // Luminous 3dp vertical accent pill on the left edge when selected
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(pillHeight)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = pillAlpha)),
                )

                Spacer(Modifier.width(9.dp))

                // City and temperature first, so names stay readable in the narrow rail
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (weatherLocation.isCurrentLocation) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = stringResource(R.string.current_location),
                                tint = accentColor,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .size(14.dp),
                            )
                        }
                        Text(
                            text = cityName,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.2).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = weatherLocation.currentWeather.temperatureString(),
                            color = Color.White,
                            style = TvLocationTempStyle,
                            maxLines = 1,
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = subtitleText,
                            color = Color(0xCCEBF4FF),
                            style = TvLocationMetaStyle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        HighLowTemperature(
                            high = weatherLocation.maxTemperature.temperatureString(),
                            low = weatherLocation.lowestTemperature.temperatureString(),
                            color = Color(0xCCEBF4FF),
                            style = TvLocationMetaStyle.copy(fontWeight = FontWeight.SemiBold),
                            spacing = 6.dp,
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        WeatherIcon(
                            weatherCondition = weatherLocation.currentCondition,
                            isDaylight = weatherLocation.isDaylight,
                            onSky = true,
                            contentDescription = conditionText,
                            modifier = Modifier.size(28.dp),
                        )
                        Text(
                            text = conditionText,
                            color = Color(0xDCEBF4FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TvWeatherLocationsScreen(
    uiState: HomeUiState,
    particleTick: Long,
    showLocationPermissionRequest: Boolean,
    onRequestPermission: () -> Unit,
    onWeatherLocationClicked: (WeatherLocation) -> Unit,
    onDeleteLocation: (WeatherLocation) -> Unit,
    onExpandDay: (WeatherDay) -> Unit,
    onAddLocationClick: () -> Unit,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        when {
            showLocationPermissionRequest -> {
                RequestLocationPermission(
                    onRequestPermission = onRequestPermission,
                    onAddLocationClick = onAddLocationClick,
                    modifier = Modifier,
                )
            }

            uiState.isLoading.not() && uiState.locationsList.isEmpty() -> {
                WeatherLocationsEmptyState(
                    onAddLocationClick = onAddLocationClick,
                    modifier = Modifier,
                )
            }

            else -> {
                if (uiState.locationsList.isEmpty()) {
                    WeatherLocationsLoadingState(
                        size = 4,
                    )
                } else {
                    TvWeatherLocationsContent(
                        locationsList = uiState.locationsList,
                        particleTick = particleTick,
                        currentLocation = uiState.getSelectedOrFirstLocation(),
                        onWeatherLocationClicked = onWeatherLocationClicked,
                        onDeleteLocation = onDeleteLocation,
                        onExpandDay = onExpandDay,
                        onUpgradeClick = onUpgradeClick,
                        modifier = Modifier,
                    )
                }
            }
        }
    }
}

@Composable
private fun WeatherLocationsLoadingState(
    size: Int,
    modifier: Modifier = Modifier,
) {
    val cardCount = size.coerceAtLeast(1)
    if (WeatherYouTheme.themeSettings.enableExpressiveUi) {
        Row(modifier = modifier.fillMaxSize()) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight(),
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(26.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .shimmerLoadingAnimation(),
                    )
                    Spacer(Modifier.height(6.dp))
                }
                items(cardCount) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(94.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0x450C182E))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(22.dp))
                            .shimmerLoadingAnimation(),
                    )
                }
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .weight(0.65f)
                    .fillMaxHeight()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0x450C182E))
                        .shimmerLoadingAnimation(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0x450C182E))
                        .shimmerLoadingAnimation(),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    repeat(2) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(132.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(Color(0x450C182E))
                                .shimmerLoadingAnimation(),
                        )
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        items(cardCount) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(WeatherYouTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
                    .shimmerLoadingAnimation(),
            )
        }
    }
}

@Composable
private fun TvWeatherLocationsContent(
    locationsList: List<WeatherLocation>,
    particleTick: Long,
    currentLocation: WeatherLocation?,
    onWeatherLocationClicked: (WeatherLocation) -> Unit,
    onDeleteLocation: (WeatherLocation) -> Unit,
    onExpandDay: (WeatherDay) -> Unit,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier) {
        WeatherLocationsList(
            weatherLocationsList = locationsList,
            particleTick = particleTick,
            currentLocation = currentLocation,
            onWeatherLocationClicked = onWeatherLocationClicked,
            onDeleteLocation = onDeleteLocation,
            onUpgradeClick = onUpgradeClick,
            modifier = Modifier.weight(1f),
        )
        currentLocation?.let { selectedLocation ->
            TvWeatherDetailsScreen(
                weatherLocation = selectedLocation,
                particleTick = particleTick,
                onExpandDay = onExpandDay,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun RequestLocationPermission(
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier,
    onAddLocationClick: (() -> Unit)? = null,
) {
    val isExpressiveSky = WeatherYouTheme.themeSettings.enableExpressiveUi &&
        WeatherYouTheme.themeSettings.showWeatherAnimations
    val containerColor = if (isExpressiveSky) {
        Color(0xCC0D1829)
    } else {
        WeatherYouTheme.colorScheme.surfaceContainerHigh.takeOrElse {
            WeatherYouTheme.colorScheme.secondaryContainer
        }
    }
    val borderColor = if (isExpressiveSky) {
        Color.White.copy(alpha = 0.16f)
    } else {
        WeatherYouTheme.colorScheme.outlineVariant
            .takeOrElse { WeatherYouTheme.colorScheme.onSurface.copy(alpha = 0.20f) }
            .copy(alpha = 0.45f)
    }
    val primaryText = WeatherYouExpressiveTokens.primaryContentColor()
    val secondaryText = WeatherYouExpressiveTokens.mutedContentColor()
    val accentColor = WeatherYouExpressiveTokens.accentColor()

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 24.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(containerColor)
                .border(1.dp, borderColor, RoundedCornerShape(28.dp))
                .padding(horizontal = 32.dp, vertical = 28.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.18f)),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = stringResource(R.string.location_image),
                    tint = accentColor,
                    modifier = Modifier.size(34.dp),
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.enable_location),
                color = primaryText,
                style = WeatherYouTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.enable_location_description),
                style = WeatherYouTheme.typography.bodyLarge,
                color = secondaryText,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.colors(
                        containerColor = accentColor,
                        contentColor = Color(0xFF0D1524),
                        focusedContainerColor = Color.White,
                        focusedContentColor = Color(0xFF0D1524),
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.grant_location_permission),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (onAddLocationClick != null) {
                    Button(
                        onClick = onAddLocationClick,
                        colors = ButtonDefaults.colors(
                            containerColor = Color.White.copy(alpha = 0.12f),
                            contentColor = primaryText,
                            focusedContainerColor = accentColor.copy(alpha = 0.28f),
                            focusedContentColor = Color.White,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.add_location),
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherLocationsEmptyState(
    modifier: Modifier = Modifier,
    onAddLocationClick: () -> Unit = {},
) {
    val primaryText = WeatherYouExpressiveTokens.primaryContentColor()
    val secondaryText = WeatherYouExpressiveTokens.mutedContentColor()
    val accentColor = WeatherYouExpressiveTokens.accentColor()

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 24.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 460.dp),
        ) {
            WeatherIcon(
                weatherCondition = WeatherCondition.PartlyCloudy,
                isDaylight = true,
                modifier = Modifier.size(112.dp),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.empty_locations),
                style = WeatherYouTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = primaryText,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.add_location_description),
                style = WeatherYouTheme.typography.bodyLarge,
                color = secondaryText,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(22.dp))
            Button(
                onClick = onAddLocationClick,
                colors = ButtonDefaults.colors(
                    containerColor = accentColor,
                    contentColor = Color(0xFF0D1524),
                    focusedContainerColor = Color.White,
                    focusedContentColor = Color(0xFF0D1524),
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.add_location),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun WeatherLocationsList(
    weatherLocationsList: List<WeatherLocation>,
    particleTick: Long,
    currentLocation: WeatherLocation?,
    onWeatherLocationClicked: (WeatherLocation) -> Unit,
    onDeleteLocation: (WeatherLocation) -> Unit,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val adSlot = rememberTvAdSlot(onOpenAbout = onUpgradeClick)
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .padding(8.dp)
            .fillMaxSize(),
    ) {
        item {
            Spacer(Modifier.height(4.dp))
        }
        items(weatherLocationsList) { weatherLocation ->
            TvCard(
                onClick = { onWeatherLocationClicked(weatherLocation) },
                onLongClick = {
                    if (!weatherLocation.isCurrentLocation) {
                        onDeleteLocation(weatherLocation)
                    }
                },
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Box {
                    if (WeatherYouTheme.themeSettings.showWeatherAnimations) {
                        WeatherAnimationsBackground(
                            particleTick = particleTick,
                            weatherLocation = weatherLocation,
                            modifier = Modifier.height(130.dp),
                        )
                    }
                    WeatherLocationCardContent(
                        weatherLocation = weatherLocation,
                        isRefreshingLocations = false,
                    )
                }
            }
        }
        if (adSlot != null) {
            item(key = "tv_ad_card") {
                TvAdCard(
                    campaign = adSlot.campaign,
                    onClick = adSlot.onClick,
                    onDismiss = adSlot.onDismiss,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .fillMaxWidth(),
                )
            }
        }
        item(key = "tv_upgrade_banner") {
            TvUpgradeBannerCard(
                onClick = onUpgradeClick,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .fillMaxWidth(),
            )
        }
        item(key = "tv_list_bottom_spacer") {
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun DeleteLocationDialog(
    onConfirmButtonClick: () -> Unit,
    onDismissButtonClick: () -> Unit,
    locationName: String? = null,
) {
    val dialogShape = RoundedCornerShape(28.dp)
    val itemShape = RoundedCornerShape(16.dp)
    val errorColor = WeatherYouTheme.colorScheme.error
    val onErrorColor = WeatherYouTheme.colorScheme.onError
    val errorContainerColor = WeatherYouTheme.colorScheme.errorContainer

    Dialog(onDismissRequest = onDismissButtonClick) {
        Column(
            modifier = Modifier
                .widthIn(min = 320.dp, max = 420.dp)
                .clip(dialogShape)
                .background(Color(0xF2121B2D))
                .border(1.dp, Color.White.copy(alpha = 0.14f), dialogShape)
                .padding(24.dp),
        ) {
            Text(
                text = stringResource(R.string.delete_location_title),
                color = Color.White,
                style = WeatherYouTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
            if (!locationName.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = locationName,
                    color = Color(0xCCEBF4FF),
                    style = WeatherYouTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(20.dp))
            ListItem(
                selected = false,
                onClick = onConfirmButtonClick,
                shape = ListItemDefaults.shape(shape = itemShape),
                colors = ListItemDefaults.colors(
                    containerColor = errorContainerColor.copy(alpha = 0.35f),
                    contentColor = Color(0xFFFFB4AB),
                    focusedContainerColor = errorColor,
                    focusedContentColor = onErrorColor,
                ),
                leadingContent = {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                headlineContent = {
                    Text(
                        text = stringResource(R.string.delete),
                        style = WeatherYouTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
            )
            Spacer(Modifier.height(8.dp))
            ListItem(
                selected = false,
                onClick = onDismissButtonClick,
                shape = ListItemDefaults.shape(shape = itemShape),
                colors = ListItemDefaults.colors(
                    containerColor = Color.White.copy(alpha = 0.08f),
                    contentColor = Color.White,
                    focusedContainerColor = Color.White.copy(alpha = 0.20f),
                    focusedContentColor = Color.White,
                ),
                leadingContent = {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                headlineContent = {
                    Text(
                        text = stringResource(R.string.cancel),
                        style = WeatherYouTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    )
                },
            )
        }
    }
}
