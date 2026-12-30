package com.rodrigmatrix.weatheryou.presentation.app

import android.app.Activity
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldLayout
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowWidthSizeClass
import com.rodrigmatrix.weatheryou.R
import com.rodrigmatrix.weatheryou.ads.consent.AdConsentEffect
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveWeatherSkyBackdrop
import com.rodrigmatrix.weatheryou.components.expressive.LocalSharedSky
import com.rodrigmatrix.weatheryou.components.expressive.SharedSkyState
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.compose.ScreenViewEffect
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.SetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeViewModel
import com.rodrigmatrix.weatheryou.home.presentation.navigation.HomeEntry
import com.rodrigmatrix.weatheryou.home.presentation.navigation.HomeNavigationRail
import com.rodrigmatrix.weatheryou.home.presentation.navigation.HomeNavigationSuite
import com.rodrigmatrix.weatheryou.home.presentation.navigation.NavigationEntries
import com.rodrigmatrix.weatheryou.home.presentation.navigation.homeNavigationSuiteType
import com.rodrigmatrix.weatheryou.presentation.navigation.WeatherHomeNavHost
import com.rodrigmatrix.weatheryou.presentation.onboarding.OnboardingScreen
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingStore
import com.rodrigmatrix.weatheryou.components.onboarding.hasLocationPermission
import com.rodrigmatrix.weatheryou.settings.utils.AppThemeManager
import com.rodrigmatrix.weatheryou.widgets.weather.WeatherWidgets
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3AdaptiveApi::class,
    ExperimentalSharedTransitionApi::class
)
@Composable
fun WeatherYouMobileApp(
    getAppSettingsUseCase: GetAppSettingsUseCase = koinInject<GetAppSettingsUseCase>(),
    appThemeManager: AppThemeManager = koinInject<AppThemeManager>(),
    analytics: Analytics = koinInject<Analytics>(),
    onLaunchContentReady: () -> Unit = {},
    alertLocationId: Int? = null,
    onAlertLocationOpened: () -> Unit = {},
) {
    val defaultSettings = LocalWeatherYouAppSettings.current
    val context = LocalContext.current
    val activity = context as? Activity
    val intent = activity?.intent
    var colorMode by remember { mutableStateOf(ColorMode.Default) }
    var themeMode by remember { mutableStateOf(ThemeMode.System) }
    var appSettings by remember { mutableStateOf(defaultSettings) }
    val navController = rememberNavController()
    var currentDestination by remember {
        mutableStateOf(navController.currentDestination?.route.orEmpty())
    }
    val homeViewModel = koinViewModel<HomeViewModel>()
    val homeViewState by homeViewModel.viewState.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val sharedSky = remember { SharedSkyState() }
    val conditionsScaffoldState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    var onboarding by rememberSaveable { mutableStateOf(OnboardingStore.pendingScenario(context)) }
    var addCityAfterOnboarding by rememberSaveable { mutableStateOf(false) }
    val setAppSettingsUseCase = koinInject<SetAppSettingsUseCase>()
    LaunchedEffect(onboarding, addCityAfterOnboarding) {
        if (onboarding == null && addCityAfterOnboarding) {
            // The navigation graph is set once the app's own screens are drawn.
            withFrameNanos { }
            navController.navigate(NavigationEntries.ADD_LOCATION_ROUTE)
            // Last, because changing it restarts this effect.
            addCityAfterOnboarding = false
        }
    }
    LaunchedEffect(alertLocationId, onboarding == null) {
        if (alertLocationId == null || onboarding != null) return@LaunchedEffect
        // The navigation graph is set once the app's own screens are drawn.
        withFrameNanos { }
        navController.popBackStack(HomeEntry.Locations.route, inclusive = false)
        homeViewModel.openAlertLocation(alertLocationId)
        onAlertLocationOpened()
    }
    LaunchedEffect(Unit) {
        val latitude = intent?.extras?.getDouble("latitude")
        val longitude = intent?.extras?.getDouble("longitude")
        if (latitude != null && longitude != null) {
            homeViewModel.openLocation(latitude = latitude, longitude = longitude)
        }
    }
    LaunchedEffect(Unit) {
        getAppSettingsUseCase().collect {
            colorMode = it.colorMode()
            themeMode = it.themeMode()
            appSettings = it
        }
    }
    LaunchedEffect(onboarding == null, appSettings.appThemePreference) {
        // It can restart the activity, which would cut off the color animation of the setup.
        if (onboarding == null) appThemeManager.setAppTheme(enableFollowSystem = true)
    }

    navController.addOnDestinationChangedListener { _, destination, _ ->
        currentDestination = destination.route.orEmpty()
    }
    ScreenViewEffect(
        analytics = analytics,
        // Arguments are not part of the name, and there is no route before the first screen is drawn.
        screen = if (onboarding != null) "onboarding" else currentDestination.substringBefore('?').ifEmpty { null },
    )
    var openColors by rememberSaveable { mutableStateOf(false) }
    val homeScreenNavigator = rememberListDetailPaneScaffoldNavigator<Int>(
        calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(currentWindowAdaptiveInfo())
    )
    val isLaunchContentReady = when {
        onboarding != null -> true
        homeViewState.locationsList.isEmpty() -> !homeViewState.isLoading
        else -> homeScreenNavigator.currentDestination?.contentKey != null
    }
    LaunchedEffect(isLaunchContentReady) {
        if (isLaunchContentReady) {
            // Let the opened pane compose before the first draw.
            repeat(2) { withFrameNanos { } }
            onLaunchContentReady()
        }
    }
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val customNavSuiteType = with (adaptiveInfo) {
        if (windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.EXPANDED) {
            NavigationSuiteType.NavigationDrawer
        } else {
            homeNavigationSuiteType(adaptiveInfo)
        }
    }
    val navSuiteType = homeNavigationSuiteType(adaptiveInfo)
    Box(Modifier.fillMaxSize()) {
        WeatherYouAppState(
            appSettings = appSettings,
            currentDestination = currentDestination,
            conditionsScaffoldState = conditionsScaffoldState,
            particleTick = 0L,
        ) {
            WeatherYouTheme(
                themeMode = if (onboarding == null) themeMode else themeMode.withoutOverride(),
                colorMode = colorMode,
                themeSettings = ThemeSettings(
                    showWeatherAnimations = appSettings.enableWeatherAnimations,
                    enableThemeColorForWeatherAnimations = appSettings.enableThemeColorWithWeatherAnimations,
                ),
                animateColors = onboarding == null,
            ) {
                onboarding?.let { scenario ->
                    OnboardingScreen(
                        scenario = scenario,
                        settings = appSettings,
                        onSettingsChange = { newSettings ->
                            coroutineScope.launch { setAppSettingsUseCase(newSettings).collect() }
                        },
                        onFinish = {
                            OnboardingStore.markSeen(context)
                            analytics.log(
                                AnalyticsEvent.ONBOARDING_COMPLETED,
                                AnalyticsParam.RETURNING_USER to scenario.isReturningUser,
                                AnalyticsParam.LOCATION_ALLOWED to context.hasLocationPermission(),
                                AnalyticsParam.NOTIFICATIONS_ALLOWED to
                                    NotificationManagerCompat.from(context).areNotificationsEnabled(),
                            )
                            if (context.hasLocationPermission()) {
                                homeViewModel.onLocationPermissionGranted()
                            } else {
                                addCityAfterOnboarding = homeViewState.locationsList.isEmpty()
                            }
                            onboarding = null
                        },
                        onStepViewed = { step ->
                            analytics.log(
                                AnalyticsEvent.ONBOARDING_STEP_VIEWED,
                                AnalyticsParam.STEP to step,
                                AnalyticsParam.RETURNING_USER to scenario.isReturningUser,
                            )
                        },
                    )
                    return@WeatherYouTheme
                }
                AdConsentEffect(screen = currentDestination)
                val skyLocation = homeViewState.getSelectedOrFirstLocation().takeIf {
                    WeatherYouTheme.themeSettings.showWeatherAnimations &&
                        navSuiteType == NavigationSuiteType.NavigationRail
                }
                if (skyLocation != null) {
                    val (condition, isDaylight) = sharedSky.skyFor(skyLocation.id)
                        ?: (skyLocation.currentCondition to skyLocation.isDaylight)
                    ExpressiveWeatherSkyBackdrop(
                        condition = condition,
                        isDaylight = isDaylight,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (appSettings.enableThemeColorWithWeatherAnimations && colorMode != ColorMode.Default) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(WeatherYouTheme.colorScheme.primary.copy(alpha = 0.22f)),
                        )
                    }
                }

                CompositionLocalProvider(
                    LocalSharedSky provides sharedSky.takeIf { skyLocation != null },
                ) {
                NavigationSuiteScaffoldLayout(
                    layoutType = customNavSuiteType,
                    navigationSuite = {
                        if (navSuiteType == NavigationSuiteType.NavigationRail) {
                            HomeNavigationRail(
                                navController = navController,
                                currentDestination = currentDestination,
                                homeViewState = homeViewState,
                                appSettings = appSettings,
                            )
                        } else null
                    }
                ) {
                    Box(
                        // The rail covers the start inset; keep content clear of a cutout on the end.
                        if (navSuiteType == NavigationSuiteType.NavigationRail) {
                            Modifier
                                .then(
                                    if (currentDestination == HomeEntry.Locations.route && skyLocation != null) {
                                        Modifier
                                    } else {
                                        Modifier.background(WeatherYouTheme.colorScheme.background)
                                    },
                                )
                                .consumeWindowInsets(
                                    WindowInsets.systemBars.union(WindowInsets.displayCutout)
                                        .only(WindowInsetsSides.Start),
                                )
                                .windowInsetsPadding(
                                    WindowInsets.systemBars.union(WindowInsets.displayCutout)
                                        .only(WindowInsetsSides.End),
                                )
                        } else {
                            Modifier
                        },
                    ) {
                        SharedTransitionLayout {
                            WeatherHomeNavHost(
                                homeViewModel = homeViewModel,
                                homeViewState = homeViewState,
                                navController = navController,
                                onUpdateWidgets = {
                                    coroutineScope.launch {
                                        WeatherWidgets.updateAll(context)
                                    }
                                },
                                homeScreenNavigator = homeScreenNavigator,
                                openColors = openColors,
                                onColorsOpened = { openColors = false },
                            )
                            if (navSuiteType != NavigationSuiteType.NavigationRail) {
                                HomeNavigationSuite(
                                    navController = navController,
                                    currentDestination = currentDestination,
                                    homeScreenNavigator = homeScreenNavigator,
                                    onSearchClick = {
                                        navController.navigate(NavigationEntries.ADD_LOCATION_ROUTE)
                                    },
                                    logo = R.drawable.ic_launcher_foreground,
                                    isSkyModeEnabled = appSettings.enableWeatherAnimations,
                                    onSkyModeChange = { enabled ->
                                        coroutineScope.launch {
                                            setAppSettingsUseCase(
                                                appSettings.copy(enableWeatherAnimations = enabled),
                                            ).collect()
                                        }
                                    },
                                    onColorsClick = { openColors = true },
                                )
                            }
                        }
                    }
                }
                }
            }
        }
    }
}

/**
 * The device's own light or dark for [ThemeMode.System]. During the setup the activity can still be held on
 * the theme it was started with, which [androidx.compose.foundation.isSystemInDarkTheme] would return.
 */
internal fun ThemeMode.withoutOverride(): ThemeMode {
    if (this != ThemeMode.System) return this
    val night = Resources.getSystem().configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    return if (night == Configuration.UI_MODE_NIGHT_YES) ThemeMode.Dark else ThemeMode.Light
}

internal fun AppSettings.colorMode(): ColorMode = when (appColorPreference) {
    AppColorPreference.DYNAMIC -> ColorMode.Dynamic
    AppColorPreference.DEFAULT -> ColorMode.Default
    AppColorPreference.MOSQUE -> ColorMode.Mosque
    AppColorPreference.DARK_FERN -> ColorMode.DarkFern
    AppColorPreference.FRESH_EGGPLANT -> ColorMode.FreshEggplant
    AppColorPreference.CARMINE -> ColorMode.Carmine
    AppColorPreference.CINNAMON -> ColorMode.Cinnamon
    AppColorPreference.PERU_TAN -> ColorMode.PeruTan
    AppColorPreference.GIGAS -> ColorMode.Gigas
}

internal fun AppSettings.themeMode(): ThemeMode = when (appThemePreference) {
    AppThemePreference.SYSTEM_DEFAULT -> ThemeMode.System
    AppThemePreference.LIGHT -> ThemeMode.Light
    AppThemePreference.DARK -> ThemeMode.Dark
}
