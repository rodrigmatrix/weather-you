package com.rodrigmatrix.weatheryou.quest

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldLayout
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowWidthSizeClass
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.rodrigmatrix.weatheryou.addlocation.AddLocationScreen
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.core.extensions.toast
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeScreen
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeUiState
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeViewEffect
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeViewModel
import com.rodrigmatrix.weatheryou.home.presentation.navigation.HomeEntry
import com.rodrigmatrix.weatheryou.home.presentation.navigation.HomeNavigationRail
import com.rodrigmatrix.weatheryou.home.presentation.navigation.HomeNavigationSuite
import com.rodrigmatrix.weatheryou.home.presentation.navigation.NavigationEntries
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.details.WeatherDetailsViewState
import com.rodrigmatrix.weatheryou.presentation.about.AboutScreen
import com.rodrigmatrix.weatheryou.quest.ui.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.settings.presentation.settings.SettingsScreen
import com.rodrigmatrix.weatheryou.settings.utils.AppThemeManager
import com.rodrigmatrix.weatheryou.widgets.weather.CurrentWeatherWidget
import com.rodrigmatrix.weatheryou.widgets.weather.animated.CurrentAnimatedWeatherWidget
import kotlinx.coroutines.launch
import org.koin.androidx.compose.getViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherYouTheme {
                WeatherYouMobileApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherYouMobileApp(
    getAppSettingsUseCase: GetAppSettingsUseCase = koinInject<GetAppSettingsUseCase>(),
    appThemeManager: AppThemeManager = koinInject<AppThemeManager>(),
) {
    val defaultSettings = LocalWeatherYouAppSettings.current
    val context = LocalContext.current
    val activity = context as? Activity
    val intent = activity?.intent
    var colorMode by remember { mutableStateOf(ColorMode.Default) }
    var themeMode by remember { mutableStateOf(ThemeMode.Dark) }
    var appSettings by remember { mutableStateOf(defaultSettings) }
    val navController = rememberNavController()
    var currentDestination by remember {
        mutableStateOf(navController.currentDestination?.route.orEmpty())
    }
    val homeViewModel = koinViewModel<HomeViewModel>()
    val homeViewState by homeViewModel.viewState.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val conditionsScaffoldState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    val blurValue = if (conditionsScaffoldState.currentValue == SheetValue.Hidden) {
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
                AppThemePreference.SYSTEM_DEFAULT -> ThemeMode.Dark
                AppThemePreference.LIGHT -> ThemeMode.Light
                AppThemePreference.DARK -> ThemeMode.Dark
            }

            appThemeManager.setAppTheme(enableFollowSystem = false)
            appSettings = it
        }
    }

    navController.addOnDestinationChangedListener { _, destination, _ ->
        currentDestination = destination.route.orEmpty()
    }
    Box(Modifier.blur(blurValue)) {
        WeatherYouAppState(
            appSettings = appSettings,
            currentDestination = currentDestination,
            conditionsScaffoldState = conditionsScaffoldState,
        ) {
            com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme(
                themeMode = themeMode,
                colorMode = colorMode,
                themeSettings = ThemeSettings(
                    showWeatherAnimations = appSettings.enableWeatherAnimations,
                    enableThemeColorForWeatherAnimations = appSettings.enableThemeColorWithWeatherAnimations,
                )
            ) {
                val adaptiveInfo = currentWindowAdaptiveInfo()
                val customNavSuiteType = with(adaptiveInfo) {
                    if (windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.EXPANDED) {
                        NavigationSuiteType.NavigationDrawer
                    } else {
                        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
                    }
                }
                val navSuiteType =
                    NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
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
                        } else {
                            HomeNavigationSuite(
                                navController = navController,
                                currentDestination = currentDestination,
                                homeViewState = homeViewState,
                            )
                        }
                    }
                ) {
                    WeatherHomeNavHost(
                        homeViewModel = homeViewModel,
                        homeViewState = homeViewState,
                        navController = navController,
                        onUpdateWidgets = { },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalPermissionsApi::class)
@Composable
fun WeatherHomeNavHost(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    homeViewState: HomeUiState,
    onUpdateWidgets: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()
    NavHost(
        navController,
        startDestination = HomeEntry.Locations.route,
        modifier = modifier,
    ) {
        composable(HomeEntry.Locations.route) {
            val context = LocalContext.current
            val navigator = rememberListDetailPaneScaffoldNavigator<Int>(
                calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(currentWindowAdaptiveInfo())
            )
            val onNavigateToLocation: (Int) -> Unit = { id ->
                coroutineScope.launch {
                    navigator.navigateTo(
                        pane = ListDetailPaneScaffoldRole.Detail,
                        contentKey = id,
                    )
                }
            }
            HomeScreen(
                navController = navController,
                homeUiState = homeViewState,
                navigator = navigator,
                onAddLocation = {
                    navController.navigate(NavigationEntries.ADD_LOCATION_ROUTE)
                },
                onPermissionGranted = homeViewModel::updateLocations,
                onDialogStateChanged = homeViewModel::onDialogStateChanged,
                onSwipeRefresh = homeViewModel::loadLocations,
                onLocationSelected = homeViewModel::selectLocation,
                onDeleteLocation = homeViewModel::deleteLocation,
                onDeleteLocationConfirmButtonClicked = homeViewModel::deleteLocation,
                onOrderChanged = homeViewModel::orderLocations,
                onNavigateToLocation = onNavigateToLocation,
                locationToolbar = { viewState, _, _, _ ->
                    LocationToolbar(
                        viewState = viewState,
                    )
                },
            )
            LaunchedEffect(homeViewModel) {
                homeViewModel.viewEffect.collect { viewEffect ->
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
                        }
                    }
                }
            }
        }
        composable(HomeEntry.Settings.route) {
            SettingsScreen(onFetchLocations = {  })
        }
        composable(HomeEntry.About.route) {
            AboutScreen()
        }
        composable(NavigationEntries.ADD_LOCATION_ROUTE) {
            AddLocationScreen(navController)
        }
    }
}

@Composable
fun LocationToolbar(
    viewState: WeatherDetailsViewState,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Row {
        IconButton(
            onClick = {
                viewState.weatherLocation?.id?.let {
                    context.openNewPanel(it)
                }
            }
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = null,
            )
        }
    }
}

private fun Context.openNewPanel(locationId: Int) {
    val intent = Intent(this, WeatherLocationActivity::class.java)
    intent.putExtra("locationId", locationId)
    intent.addFlags(
        Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT
                or Intent.FLAG_ACTIVITY_NEW_TASK
                or Intent.FLAG_ACTIVITY_MULTIPLE_TASK
    )
    startActivity(intent)
}