package com.rodrigmatrix.weatheryou.presentation.app

import android.app.Activity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.SheetValue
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.updateAll
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowWidthSizeClass
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveWeatherSkyBackdrop
import com.rodrigmatrix.weatheryou.components.expressive.LocalSharedSky
import com.rodrigmatrix.weatheryou.components.expressive.SharedSkyState
import com.rodrigmatrix.weatheryou.components.particle.WeatherAnimationsBackground
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeViewModel
import com.rodrigmatrix.weatheryou.home.presentation.navigation.HomeEntry
import com.rodrigmatrix.weatheryou.home.presentation.navigation.HomeNavigationRail
import com.rodrigmatrix.weatheryou.home.presentation.navigation.HomeNavigationSuite
import com.rodrigmatrix.weatheryou.home.presentation.navigation.NavigationEntries
import com.rodrigmatrix.weatheryou.home.presentation.navigation.homeNavigationSuiteType
import com.rodrigmatrix.weatheryou.presentation.navigation.WeatherHomeNavHost
import com.rodrigmatrix.weatheryou.settings.utils.AppThemeManager
import com.rodrigmatrix.weatheryou.widgets.weather.CurrentWeatherWidget
import com.rodrigmatrix.weatheryou.widgets.weather.animated.CurrentAnimatedWeatherWidget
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
    onLaunchContentReady: () -> Unit = {},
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
    val blurValue = if (appSettings.enableExpressiveUi || conditionsScaffoldState.currentValue == SheetValue.Hidden) {
        0.dp
    } else {
        64.dp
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
            colorMode = when (it.appColorPreference) {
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
            themeMode = when (it.appThemePreference) {
                AppThemePreference.SYSTEM_DEFAULT -> ThemeMode.System
                AppThemePreference.LIGHT -> ThemeMode.Light
                AppThemePreference.DARK -> ThemeMode.Dark
            }

            appThemeManager.setAppTheme(enableFollowSystem = true)
            appSettings = it
        }
    }

    navController.addOnDestinationChangedListener { _, destination, _ ->
        currentDestination = destination.route.orEmpty()
    }
    val homeScreenNavigator = rememberListDetailPaneScaffoldNavigator<Int>(
        calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(currentWindowAdaptiveInfo())
    )
    val isLaunchContentReady = if (homeViewState.locationsList.isEmpty()) {
        !homeViewState.isLoading
    } else {
        homeScreenNavigator.currentDestination?.contentKey != null
    }
    LaunchedEffect(isLaunchContentReady) {
        if (isLaunchContentReady) {
            // Let the opened pane compose before the first draw.
            repeat(2) { withFrameNanos { } }
            onLaunchContentReady()
        }
    }
    // Only run the legacy 60fps particleTick CompositionLocal when Legacy Weather Animations are active.
    // Expressive mode renders sky animations purely in GPU Canvas draw phase with zero parent recomposition!
    val particleTickValue = if (!appSettings.enableExpressiveUi && appSettings.enableWeatherAnimations) {
        val infiniteTransition = rememberInfiniteTransition(label = "particleTick")
        val tick by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1_000_000f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 100_000,
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "particleTick",
        )
        tick.toLong()
    } else {
        0L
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
    Box(Modifier.blur(blurValue).fillMaxSize()) {
        WeatherYouAppState(
            appSettings = appSettings,
            currentDestination = currentDestination,
            conditionsScaffoldState = conditionsScaffoldState,
            particleTick = particleTickValue,
        ) {
            WeatherYouTheme(
                themeMode = themeMode,
                colorMode = colorMode,
                themeSettings = ThemeSettings(
                    showWeatherAnimations = appSettings.enableWeatherAnimations,
                    enableThemeColorForWeatherAnimations = appSettings.enableThemeColorWithWeatherAnimations,
                    enableExpressiveUi = appSettings.enableExpressiveUi,
                )
            ) {
                val skyLocation = homeViewState.getSelectedOrFirstLocation().takeIf {
                    WeatherYouTheme.themeSettings.enableExpressiveUi &&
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
                } else if (!WeatherYouTheme.themeSettings.enableExpressiveUi &&
                    WeatherYouTheme.themeSettings.showWeatherAnimations && navSuiteType == NavigationSuiteType.NavigationRail) {
                    homeViewState.getSelectedOrFirstLocation()?.let {
                        WeatherAnimationsBackground(
                            weatherLocation = it,
                            particleTick = WeatherYouAppState.particleTick,
                            modifier = Modifier.fillMaxSize(),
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
                                        CurrentWeatherWidget().updateAll(context)
                                        CurrentAnimatedWeatherWidget().updateAll(context)
                                    }
                                },
                                homeScreenNavigator = homeScreenNavigator,
                            )
                            if (navSuiteType != NavigationSuiteType.NavigationRail) {
                                HomeNavigationSuite(
                                    navController = navController,
                                    currentDestination = currentDestination,
                                    homeScreenNavigator = homeScreenNavigator,
                                    onSearchClick = {
                                        navController.navigate(NavigationEntries.ADD_LOCATION_ROUTE)
                                    },
                                    modifier = Modifier.align(Alignment.BottomCenter),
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