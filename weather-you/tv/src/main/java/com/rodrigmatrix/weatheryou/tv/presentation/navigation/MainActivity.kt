package com.rodrigmatrix.weatheryou.tv.presentation.navigation

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.tv.material3.DrawerValue
import androidx.tv.material3.Icon
import androidx.tv.material3.NavigationDrawer
import androidx.tv.material3.NavigationDrawerItem
import androidx.tv.material3.NavigationDrawerItemDefaults
import androidx.tv.material3.Text
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.settings.utils.AppThemeManager
import com.rodrigmatrix.weatheryou.tv.R
import com.rodrigmatrix.weatheryou.tv.presentation.theme.WeatherYouTvTheme
import org.koin.android.ext.android.inject

class MainActivity : AppCompatActivity() {

    private val getAppSettingsUseCase by inject<GetAppSettingsUseCase>()
    private val appThemeManager: AppThemeManager by inject()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

                    appThemeManager.setAppTheme(enableFollowSystem = false)
                    appSettings = it
                }
            }
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination?.route
                ?: TvRoutes.Home.javaClass.canonicalName.orEmpty()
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
                        enableExpressiveUi = appSettings.enableExpressiveUi,
                    ),
                ) {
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
                    NavigationDrawer(
                        drawerContent = { drawerValue ->
                            val railBg = if (WeatherYouTheme.isDarkTheme) {
                                Color(0xFF0E131F)
                            } else {
                                WeatherYouTheme.colorScheme.surfaceContainerLow
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .background(railBg)
                                    .padding(vertical = 20.dp, horizontal = 10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_launcher),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                    )
                                    AnimatedVisibility(
                                        visible = drawerValue == DrawerValue.Open,
                                        enter = NavigationDrawerItemDefaults.ContentAnimationEnter,
                                        exit = NavigationDrawerItemDefaults.ContentAnimationExit,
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
                                                navController.navigate(entry.route) {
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
                                            modifier = Modifier.padding(horizontal = 2.dp),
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
                                            )
                                        }
                                    }
                                }
                            }
                        },
                    ) {
                        WeatherYouTvNavHost(navController)
                    }
                }
            }
        }
    }
}