package com.rodrigmatrix.weatheryou.locationdetails.presentaion.details

import android.net.Uri
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.ExpressiveConditionsOverlay
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.WeatherYouSmallAppBar
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.components.preview.PreviewFutureDaysForecast
import com.rodrigmatrix.weatheryou.components.preview.PreviewHourlyForecast
import com.rodrigmatrix.weatheryou.components.preview.PreviewLightDark
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import com.rodrigmatrix.weatheryou.domain.model.WeatherCard
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.ConditionType
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.ConditionsViewModel
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.TemperatureType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@ExperimentalMaterial3Api
@Composable
fun WeatherDetailsScreen(
    weatherLocation: WeatherLocation?,
    isUpdating: Boolean,
    onCloseClick: () -> Unit,
    onDeleteLocationClicked: () -> Unit,
    onFullScreenModeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onSwipeRefresh: () -> Unit = { },
    pageCount: Int = 1,
    currentPage: Int = 0,
    viewModel: WeatherDetailsViewModel = koinViewModel(key = weatherLocation?.id.toString()) {
        parametersOf(weatherLocation)
    },
    conditionsViewModel: ConditionsViewModel = koinViewModel(key = "conditions_${weatherLocation?.id.toString()}"),
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    scrollState: ScrollState = rememberScrollState(),
    scaffoldState: SheetState = WeatherYouAppState.conditionsScaffoldState ?: rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = {
            scrollState.value == 0
        }
    ),
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    nativeAdSlot: @Composable () -> Unit = {},
) {
    val viewState by viewModel.viewState.collectAsState()
    val conditionsViewState by conditionsViewModel.viewState.collectAsState()

    val isExpressiveSheetOpen = conditionsViewState.weatherLocation != null
    var alertsOverlayList by remember { mutableStateOf<List<WeatherAlert>>(emptyList()) }
    var cachedAlertsOverlay by remember { mutableStateOf<List<WeatherAlert>>(emptyList()) }
    LaunchedEffect(alertsOverlayList) {
        if (alertsOverlayList.isNotEmpty()) {
            cachedAlertsOverlay = alertsOverlayList
        }
    }
    val isExpressiveAlertsOpen = alertsOverlayList.isNotEmpty()
    val isAnyExpressiveOverlayOpen = isExpressiveSheetOpen || isExpressiveAlertsOpen

    val expressiveSheetProgress by animateFloatAsState(
        targetValue = if (isExpressiveSheetOpen) 1f else 0f,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "expressiveSheetProgress",
    )
    val expressiveAlertsProgress by animateFloatAsState(
        targetValue = if (isExpressiveAlertsOpen) 1f else 0f,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "expressiveAlertsProgress",
    )
    val combinedOverlayProgress = maxOf(expressiveSheetProgress, expressiveAlertsProgress)

    var cachedSheetState by remember { mutableStateOf(conditionsViewState) }
    LaunchedEffect(conditionsViewState) {
        if (conditionsViewState.weatherLocation != null) {
            cachedSheetState = conditionsViewState
        }
    }
    LaunchedEffect(isAnyExpressiveOverlayOpen) {
        onFullScreenModeChange(isAnyExpressiveOverlayOpen)
    }

    val density = LocalDensity.current
    val blurRadiusPx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && combinedOverlayProgress > 0.01f) {
        with(density) { (18f * combinedOverlayProgress.coerceIn(0f, 1f)).dp.toPx() }
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (combinedOverlayProgress > 0.001f) {
                    Modifier.background(Color(0xFF080C16))
                } else {
                    Modifier
                },
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (combinedOverlayProgress > 0.001f) {
                        val p = combinedOverlayProgress.coerceIn(0f, 1.05f)
                        val s = 1f - 0.045f * p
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
            WeatherYouTheme(
                themeMode = if (WeatherYouTheme.themeSettings.showWeatherAnimations) {
                    ThemeMode.Dark
                } else {
                    WeatherYouTheme.themeMode
                },
                colorMode = WeatherYouTheme.colorMode,
                themeSettings = WeatherYouTheme.themeSettings,
            ) {
                with(sharedTransitionScope) {
                    WeatherDetailsScreen(
                        viewState = viewState,
                        isUpdating = isUpdating,
                        onExpandedButtonClick = viewModel::onFutureWeatherButtonClick,
                        onCloseClick = onCloseClick,
                        onDeleteClick = onDeleteLocationClicked,
                        onOpenConditionsClick = { day, type, temperatureType ->
                            coroutineScope.launch {
                                conditionsViewModel.setConditions(
                                    weatherLocation = viewState.weatherLocation!!,
                                    day = day,
                                    type = type,
                                    temperatureType = temperatureType,
                                )
                                scrollState.scrollTo(0)
                            }
                        },
                        onOpenAlertsClick = { alerts ->
                            alertsOverlayList = alerts
                        },
                        onFullScreenModeChange = {
                            viewModel.onFullScreenModeChange(it)
                            onFullScreenModeChange(it)
                        },
                        onWeatherCardListOrderChange = viewModel::onWeatherCardListOrderChange,
                        onSwipeRefresh = onSwipeRefresh,
                        pageCount = pageCount,
                        currentPage = currentPage,
                        nativeAdSlot = nativeAdSlot,
                        modifier = modifier,
                    )
                }
            }
        }

        // 1:1 In-window synchronized spring-animated fullscreen blurred Conditions overlay
        if ((isExpressiveSheetOpen || expressiveSheetProgress > 0.01f) && cachedSheetState.weatherLocation != null) {
            ExpressiveConditionsOverlay(
                viewState = if (isExpressiveSheetOpen) conditionsViewState else cachedSheetState,
                progress = expressiveSheetProgress,
                isOpen = isExpressiveSheetOpen,
                scrollState = scrollState,
                onTypeChange = conditionsViewModel::onTypeChange,
                onClick = {
                    conditionsViewModel.setConditions(
                        weatherLocation = viewState.weatherLocation!!,
                        day = it,
                    )
                },
                onTemperatureTypeChange = conditionsViewModel::onTemperatureTypeChange,
                onDismissRequest = {
                    conditionsViewModel.hideConditions()
                },
            )
        }

        // 1:1 In-window synchronized blurred Weather Alerts overlay (pinned header + Custom Tabs)
        if ((isExpressiveAlertsOpen || expressiveAlertsProgress > 0.01f) && cachedAlertsOverlay.isNotEmpty()) {
            ExpressiveWeatherAlertsOverlay(
                alerts = if (isExpressiveAlertsOpen) alertsOverlayList else cachedAlertsOverlay,
                progress = expressiveAlertsProgress,
                isOpen = isExpressiveAlertsOpen,
                onDismissRequest = { alertsOverlayList = emptyList() },
            )
        }
    }
}

@ExperimentalMaterial3Api
@Composable
fun WeatherDetailsScreen(
    viewState: WeatherDetailsViewState,
    isUpdating: Boolean,
    onExpandedButtonClick: (Boolean) -> Unit,
    onOpenConditionsClick: (
        WeatherDay,
        ConditionType,
        TemperatureType,
    ) -> Unit,
    onFullScreenModeChange: (Boolean) -> Unit,
    onWeatherCardListOrderChange: (List<WeatherCard>) -> Unit,
    onCloseClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSwipeRefresh: () -> Unit = { },
    onOpenAlertsClick: ((List<WeatherAlert>) -> Unit)? = null,
    pageCount: Int = 1,
    currentPage: Int = 0,
    nativeAdSlot: @Composable () -> Unit = {},
) {
    Scaffold(
        containerColor = Color.Transparent,
        modifier = modifier,
    ) { paddingValues ->
        ExpressiveWeatherDetailsContent(
            viewState = viewState,
            isUpdating = isUpdating,
            onOpenConditionsClick = onOpenConditionsClick,
            onOpenAlertsClick = onOpenAlertsClick,
            onWeatherCardListOrderChange = onWeatherCardListOrderChange,
            paddingValues = paddingValues,
            onRefresh = onSwipeRefresh,
            pageCount = pageCount,
            currentPage = currentPage,
            nativeAdSlot = nativeAdSlot,
        )
    }
}

@Composable
fun AppleWeatherAttribution(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth(),
    ) {
        Image(
            painter = painterResource(
                when {
                    WeatherYouTheme.themeSettings.showWeatherAnimations -> com.rodrigmatrix.weatheryou.locationdetails.R.drawable.ic_apple_weather_light
                    WeatherYouTheme.isDarkTheme -> com.rodrigmatrix.weatheryou.locationdetails.R.drawable.ic_apple_weather_light
                    else -> com.rodrigmatrix.weatheryou.locationdetails.R.drawable.ic_apple_weather_dark
                }
            ),
            contentDescription = stringResource(R.string.apple_weather),
        )
        Spacer(Modifier.height(10.dp))
        val attributionColor = if (
            WeatherYouTheme.themeSettings.enableExpressiveUi &&
            WeatherYouTheme.themeSettings.showWeatherAnimations
        ) {
            WeatherYouExpressiveTokens.mutedContentColor()
        } else {
            WeatherYouTheme.colorScheme.onBackground
        }
        Text(
            text = buildAnnotatedString {
                append(stringResource(R.string.for_more_information))
                append(" ")
                withStyle(
                    style = SpanStyle(
                        textDecoration = TextDecoration.Underline
                    ),
                ) {
                    append(stringResource(R.string.visit_apple_weather))
                }
            },
            style = WeatherYouTheme.typography.bodyMedium,
            color = attributionColor,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .clickable(
                    onClick = {
                        val intent = CustomTabsIntent
                            .Builder()
                            .build()
                        intent.launchUrl(
                            context,
                            Uri.parse("https://developer.apple.com/weatherkit/data-source-attribution/")
                        )
                    }
                )
        )
        Spacer(Modifier.height(6.dp))
    }
}

@ExperimentalMaterial3Api
@Composable
fun SmallScreenTopAppBar(
    title: String,
    onCloseClick: () -> Unit,
    onDeleteButtonClick: () -> Unit,
    onFullScreenModeChange: (Boolean) -> Unit,
    showDeleteButton: Boolean,
    isFullScreenMode: Boolean,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val navSuiteType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
    WeatherYouSmallAppBar(
        title = {
            Text(
                text = "",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = WeatherYouTheme.typography.bodyLarge,
                color = WeatherYouTheme.colorScheme.onBackground,
            )
        },
        navigationIcon = {
            IconButton(onClick = onCloseClick) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    tint = WeatherYouTheme.colorScheme.primary,
                    contentDescription = stringResource(R.string.back)
                )
            }
        },
        actions = {
            Row {
                if (navSuiteType != NavigationSuiteType.NavigationBar) {
                    Crossfade(
                        if (isFullScreenMode) {
                            com.rodrigmatrix.weatheryou.locationdetails.R.drawable.ic_close_fullscreen
                        } else {
                            com.rodrigmatrix.weatheryou.locationdetails.R.drawable.ic_open_in_full
                        }, label = "fullscreen_icon"
                    ) { icon ->
                        IconButton(onClick = {
                            onFullScreenModeChange(!isFullScreenMode)
                        }) {
                            Icon(
                                painter = painterResource(icon),
                                tint = WeatherYouTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp),
                                contentDescription = null,
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                }
                if (showDeleteButton) {
                    IconButton(onClick = onDeleteButtonClick) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            tint = WeatherYouTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                            contentDescription = stringResource(R.string.delete_location)
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent
        ),
        scrollBehavior = scrollBehavior,
    )
}

private fun View.performHapticAction(action: HapticAction) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        performHapticFeedback(
            when (action) {
                HapticAction.VirtualKey -> HapticFeedbackConstants.VIRTUAL_KEY
                HapticAction.DragStart -> HapticFeedbackConstants.DRAG_START
                HapticAction.DragEnd -> HapticFeedbackConstants.GESTURE_END
            }
        )
    } else {
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }
}

enum class HapticAction {
    VirtualKey,
    DragStart,
    DragEnd,
}

@ExperimentalMaterial3Api
@PreviewLightDark
@Composable
fun WeatherDetailsScreenPreview() {
    WeatherYouTheme {
        WeatherDetailsScreen(
            viewState = WeatherDetailsViewState(
                weatherLocation = PreviewWeatherLocation,
                todayWeatherHoursList = PreviewHourlyForecast,
                futureDaysList = PreviewFutureDaysForecast,
            ),
            isUpdating = true,
            onExpandedButtonClick = { },
            onCloseClick = {},
            onDeleteClick = {},
            onOpenConditionsClick = { _, _, _ -> },
            onFullScreenModeChange = { },
            onWeatherCardListOrderChange = { },
            modifier = Modifier.background(WeatherYouTheme.colorScheme.background)
        )
    }
}
