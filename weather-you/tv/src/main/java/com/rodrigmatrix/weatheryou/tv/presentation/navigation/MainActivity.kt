package com.rodrigmatrix.weatheryou.tv.presentation.navigation

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.tv.material3.DrawerValue
import androidx.tv.material3.Icon
import androidx.tv.material3.ModalNavigationDrawer
import androidx.tv.material3.NavigationDrawerItem
import androidx.tv.material3.NavigationDrawerItemDefaults
import androidx.tv.material3.Text
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingStore
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouSpacing
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.compose.ScreenViewEffect
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.analytics.OpenSource
import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.SetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.settings.utils.AppThemeManager
import com.rodrigmatrix.weatheryou.tv.R
import com.rodrigmatrix.weatheryou.tv.presentation.onboarding.TvOnboardingScreen
import com.rodrigmatrix.weatheryou.tv.presentation.theme.WeatherYouTvTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : AppCompatActivity() {

    private val getAppSettingsUseCase by inject<GetAppSettingsUseCase>()
    private val setAppSettingsUseCase by inject<SetAppSettingsUseCase>()
    private val appThemeManager: AppThemeManager by inject()
    private val analytics: Analytics by inject()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            analytics.log(AnalyticsEvent.APP_OPENED, AnalyticsParam.SOURCE to OpenSource.LAUNCHER)
        }
        setContent {
            val defaultSettings = LocalWeatherYouAppSettings.current
            var colorMode by remember { mutableStateOf(ColorMode.Default) }
            var themeMode by remember { mutableStateOf(ThemeMode.Dark) }
            var appSettings by remember { mutableStateOf(defaultSettings) }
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

                    appSettings = it
                }
            }
            var onboarding by rememberSaveable { mutableStateOf(OnboardingStore.pendingScenario(this)) }
            var addCity by rememberSaveable { mutableStateOf(false) }
            LaunchedEffect(onboarding == null, appSettings.appThemePreference) {
                // It can restart the activity, which would cut off the color animation of the setup.
                if (onboarding == null) appThemeManager.setAppTheme(enableFollowSystem = false)
            }
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination?.route
                ?: TvRoutes.Home.javaClass.canonicalName.orEmpty()
            ScreenViewEffect(
                analytics = analytics,
                screen = if (onboarding != null) "onboarding" else tvScreenName(currentDestination),
            )
            val infiniteTransition = rememberInfiniteTransition(label = "particleTick")
            val particleTick by infiniteTransition.animateFloat(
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
            WeatherYouAppState(
                appSettings = appSettings,
                currentDestination = currentDestination,
                conditionsScaffoldState = null,
                particleTick = particleTick.toLong(),
            ) {
                WeatherYouTvTheme(
                    themeMode = themeMode,
                    colorMode = colorMode,
                    themeSettings = ThemeSettings(
                        showWeatherAnimations = appSettings.enableWeatherAnimations,
                        enableThemeColorForWeatherAnimations = appSettings.enableThemeColorWithWeatherAnimations,
                    ),
                    animateColors = onboarding == null,
                ) {
                    AnimatedContent(
                        targetState = onboarding,
                        transitionSpec = {
                            fadeIn(tween(420, delayMillis = 120)) togetherWith
                                (fadeOut(tween(320)) + scaleOut(tween(420), targetScale = 1.08f))
                        },
                        label = "tvOnboarding",
                    ) { scenario ->
                        if (scenario != null) {
                            TvOnboardingScreen(
                                scenario = scenario,
                                settings = appSettings,
                                onSettingsChange = { settings ->
                                    lifecycleScope.launch { setAppSettingsUseCase(settings).collect { } }
                                },
                                onFinish = { hasLocation ->
                                    OnboardingStore.markSeen(this@MainActivity)
                                    analytics.log(
                                        AnalyticsEvent.ONBOARDING_COMPLETED,
                                        AnalyticsParam.RETURNING_USER to scenario.isReturningUser,
                                        AnalyticsParam.LOCATION_ALLOWED to hasLocation,
                                    )
                                    addCity = !hasLocation && !scenario.isReturningUser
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
                        } else {
                            TvAppContent(navController, currentDestination)
                            LaunchedEffect(Unit) {
                                if (!addCity) return@LaunchedEffect
                                // The navigation graph is set once the first screen is drawn.
                                withFrameNanos { }
                                navController.navigate(TvRoutes.Search) { launchSingleTop = true }
                                // Last, so it still happens when the theme restarts the activity before.
                                addCity = false
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Takes no width, so the title cannot push the menu open before its items have grown. */
private fun Modifier.overlappingEnd(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity))
    layout(0, placeable.height) { placeable.placeRelative(0, 0) }
}

private val ClosedDrawerWidth = 80.dp

/** The navigation on the side and the open screen. */
@Composable
private fun TvAppContent(navController: NavHostController, currentDestination: String) {
    val drawerColors = NavigationDrawerItemDefaults.colors(
        containerColor = Color.Transparent,
        contentColor = WeatherYouTheme.colorScheme.onSurfaceVariant,
        inactiveContentColor = WeatherYouTheme.colorScheme.onSurfaceVariant,
        selectedContainerColor = WeatherYouTheme.colorScheme.primaryContainer,
        selectedContentColor = WeatherYouTheme.colorScheme.onPrimaryContainer,
        focusedContainerColor = WeatherYouTheme.colorScheme.primary,
        focusedContentColor = WeatherYouTheme.colorScheme.onPrimary,
        focusedSelectedContainerColor = WeatherYouTheme.colorScheme.primary,
        focusedSelectedContentColor = WeatherYouTheme.colorScheme.onPrimary,
        pressedContainerColor = WeatherYouTheme.colorScheme.primary.copy(alpha = 0.85f),
        pressedContentColor = WeatherYouTheme.colorScheme.onPrimary,
        pressedSelectedContainerColor = WeatherYouTheme.colorScheme.primary.copy(alpha = 0.85f),
        pressedSelectedContentColor = WeatherYouTheme.colorScheme.onPrimary,
    )
    val drawerItemShape = NavigationDrawerItemDefaults.shape(
        shape = CircleShape,
        focusedShape = CircleShape,
        pressedShape = CircleShape,
        selectedShape = CircleShape,
        focusedSelectedShape = CircleShape,
        pressedSelectedShape = CircleShape,
    )
    val content = remember { FocusRequester() }
    var isContentFocused by remember { mutableStateOf(false) }
    val selectedItem = remember { FocusRequester() }
    // Picking a page closes the menu and starts on that page's content, which may still be loading.
    LaunchedEffect(currentDestination) {
        // Until the last page is gone, it could take the focus and lose it again.
        navController.visibleEntries.first { it.size == 1 }
        repeat(40) {
            delay(50)
            // The page can have put it somewhere already, like on a city that was just added.
            if (isContentFocused) return@LaunchedEffect
            if (runCatching { content.requestFocus() }.getOrDefault(false)) return@LaunchedEffect
        }
    }
    // The open menu covers the screen instead of squeezing it.
    ModalNavigationDrawer(
        drawerContent = { drawerValue ->
            val railBg = if (WeatherYouTheme.isDarkTheme) {
                Color(0xFF0E131F)
            } else {
                WeatherYouTheme.colorScheme.surfaceContainerLow
            }
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .focusProperties { onEnter = { selectedItem.requestFocus() } }
                    .focusGroup()
                    .background(railBg)
                    .clipToBounds()
                    .padding(vertical = 20.dp, horizontal = 10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = WeatherYouSpacing.Small),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo),
                        contentDescription = null,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp)),
                    )
                    // Only fades: the opening menu uncovers it, the same way as the labels below.
                    AnimatedVisibility(
                        visible = drawerValue == DrawerValue.Open,
                        enter = fadeIn(),
                        exit = fadeOut(tween(90)),
                        modifier = Modifier.overlappingEnd(),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = stringResource(id = R.string.app_name),
                                style = WeatherYouTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = WeatherYouTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        space = 8.dp,
                        alignment = Alignment.CenterVertically,
                    ),
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    TvScreenEntry.entries.forEach { entry ->
                        val route = entry.route.javaClass.canonicalName
                        val isSelected = currentDestination == route
                        NavigationDrawerItem(
                            selected = isSelected,
                            onClick = {
                                if (entry.route == TvRoutes.Home) {
                                    // Restoring here would bring back the page that was open over Home.
                                    navController.popBackStack(TvRoutes.Home, inclusive = false)
                                } else navController.navigate(entry.route) {
                                    launchSingleTop = true
                                    restoreState = true
                                    popUpTo(TvRoutes.Home) {
                                        saveState = true
                                    }
                                }
                            },
                            shape = drawerItemShape,
                            colors = drawerColors,
                            leadingContent = {
                                Icon(
                                    imageVector = if (isSelected) entry.selectedIcon else entry.icon,
                                    contentDescription = null,
                                )
                            },
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .then(if (isSelected) Modifier.focusRequester(selectedItem) else Modifier),
                        ) {
                            Text(
                                text = stringResource(entry.stringRes),
                                style = WeatherYouTheme.typography.titleMedium.copy(
                                    fontWeight = if (isSelected) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Medium
                                    },
                                ),
                                // Wrapping while the menu is still narrow would make the label jump.
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        },
    ) {
        WeatherYouTvNavHost(
            navController,
            Modifier
                .padding(start = ClosedDrawerWidth)
                .onFocusChanged { isContentFocused = it.hasFocus }
                .focusRequester(content)
                .focusGroup(),
        )
    }
}
