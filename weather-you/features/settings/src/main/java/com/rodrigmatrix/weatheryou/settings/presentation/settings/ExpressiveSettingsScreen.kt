package com.rodrigmatrix.weatheryou.settings.presentation.settings

import android.content.res.Configuration
import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.rodrigmatrix.weatheryou.components.location.RequestBackgroundLocationDialog
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.DarkColorScheme
import com.rodrigmatrix.weatheryou.components.theme.LightColorScheme
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.carmineDarkScheme
import com.rodrigmatrix.weatheryou.components.theme.carmineLightScheme
import com.rodrigmatrix.weatheryou.components.theme.cinnamonDarkScheme
import com.rodrigmatrix.weatheryou.components.theme.cinnamonLightScheme
import com.rodrigmatrix.weatheryou.components.theme.darkFernDarkScheme
import com.rodrigmatrix.weatheryou.components.theme.darkFernLightScheme
import com.rodrigmatrix.weatheryou.components.theme.freshEggplantDarkScheme
import com.rodrigmatrix.weatheryou.components.theme.freshEggplantLightScheme
import com.rodrigmatrix.weatheryou.components.theme.gigasDarkScheme
import com.rodrigmatrix.weatheryou.components.theme.gigasLightScheme
import com.rodrigmatrix.weatheryou.components.theme.mosqueDarkScheme
import com.rodrigmatrix.weatheryou.components.theme.mosqueLightScheme
import com.rodrigmatrix.weatheryou.components.theme.peruTanDarkScheme
import com.rodrigmatrix.weatheryou.components.theme.peruTanLightScheme
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.AlertLevelPreference
import com.rodrigmatrix.weatheryou.domain.model.AlertPlacesPreference
import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.domain.model.DistanceUnitPreference
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationUnitPreference
import com.rodrigmatrix.weatheryou.domain.model.PressureUnitPreference
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WindUnitPreference
import com.rodrigmatrix.weatheryou.settings.R as SettingsR
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppColorPreferenceOption
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppThemePreferenceOption
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class SegmentedPosition {
    Single,
    Top,
    Middle,
    Bottom,
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ExpressiveSettingsScreen(
    viewState: SettingsViewState,
    onEditTheme: () -> Unit,
    onSettingsUpdate: (AppSettings) -> Unit,
    onNewTheme: (AppThemePreferenceOption) -> Unit,
    onNewColor: (AppColorPreferenceOption) -> Unit,
    onWeatherAnimationsChange: (Boolean) -> Unit,
    onDismissDialog: () -> Unit,
    onDialogStateChanged: (SettingsDialogState) -> Unit,
    requestBackgroundPermission: () -> Unit,
    requestLocationPermission: () -> Unit,
    onPermissionChanged: () -> Unit,
    debugSection: (@Composable () -> Unit)? = null,
    notificationAccess: NotificationAccess? = null,
) {
    val colors = WeatherYouTheme.colorScheme

    when (viewState.dialogState) {
        SettingsDialogState.HIDDEN -> Unit
        SettingsDialogState.THEME -> ExpressiveThemeAndColorDialog(
            themeMode = viewState.appSettings.appThemePreference,
            colorMode = viewState.appSettings.appColorPreference,
            onThemeModeChange = onNewTheme,
            onColorChange = onNewColor,
            onClose = onDismissDialog,
        )
        SettingsDialogState.TemperatureUnit -> ExpressiveUnitsDialog(
            title = R.string.temperature_unit,
            itemTitle = { it.title },
            selected = viewState.appSettings.temperaturePreference,
            entries = TemperaturePreference.entries,
            onNewUnit = {
                onSettingsUpdate(viewState.appSettings.copy(temperaturePreference = it))
            },
            onDismissRequest = onDismissDialog,
        )
        SettingsDialogState.WindSpeedUnit -> ExpressiveUnitsDialog(
            title = R.string.wind_speed_unit,
            itemTitle = { it.title },
            selected = viewState.appSettings.windUnitPreference,
            entries = WindUnitPreference.entries,
            onNewUnit = {
                onSettingsUpdate(viewState.appSettings.copy(windUnitPreference = it))
            },
            onDismissRequest = onDismissDialog,
        )
        SettingsDialogState.PrecipitationUnit -> ExpressiveUnitsDialog(
            title = R.string.precipitation_unit,
            itemTitle = { it.title },
            selected = viewState.appSettings.precipitationUnitPreference,
            entries = PrecipitationUnitPreference.entries,
            onNewUnit = {
                onSettingsUpdate(viewState.appSettings.copy(precipitationUnitPreference = it))
            },
            onDismissRequest = onDismissDialog,
        )
        SettingsDialogState.DistanceUnit -> ExpressiveUnitsDialog(
            title = R.string.distance_unit,
            itemTitle = { it.title },
            selected = viewState.appSettings.distanceUnitPreference,
            entries = DistanceUnitPreference.entries,
            onNewUnit = {
                onSettingsUpdate(viewState.appSettings.copy(distanceUnitPreference = it))
            },
            onDismissRequest = onDismissDialog,
        )
        SettingsDialogState.PressureUnit -> ExpressiveUnitsDialog(
            title = R.string.pressure,
            itemTitle = { it.title },
            selected = viewState.appSettings.pressureUnitPreference,
            entries = PressureUnitPreference.entries,
            onNewUnit = {
                onSettingsUpdate(viewState.appSettings.copy(pressureUnitPreference = it))
            },
            onDismissRequest = onDismissDialog,
        )
        SettingsDialogState.AlertLevel -> ExpressiveUnitsDialog(
            title = R.string.alert_level,
            itemTitle = { it.title },
            selected = viewState.appSettings.alertLevelPreference,
            entries = AlertLevelPreference.entries,
            onNewUnit = {
                onSettingsUpdate(viewState.appSettings.copy(alertLevelPreference = it))
            },
            onDismissRequest = onDismissDialog,
        )
        SettingsDialogState.AlertPlaces -> ExpressiveUnitsDialog(
            title = R.string.alert_places,
            itemTitle = { it.title },
            selected = viewState.appSettings.alertPlacesPreference,
            entries = AlertPlacesPreference.entries,
            onNewUnit = {
                onSettingsUpdate(viewState.appSettings.copy(alertPlacesPreference = it))
            },
            onDismissRequest = onDismissDialog,
        )
        SettingsDialogState.BackgroundLocation -> RequestBackgroundLocationDialog(
            onRequestPermissionClicked = {
                requestBackgroundPermission()
                onPermissionChanged()
                onDialogStateChanged(SettingsDialogState.HIDDEN)
            },
            onDismissRequest = {
                onPermissionChanged()
                onDialogStateChanged(SettingsDialogState.HIDDEN)
            },
        )
    }

    val activeColorLabel = AppColorPreferenceOption.entries
        .firstOrNull { it.option == viewState.appSettings.appColorPreference }
        ?.let { stringResource(it.title) }
        .orEmpty()
    val activeThemeLabel = stringResource(viewState.appSettings.appThemePreference.title)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(16.dp))

        // Expressive Display Header
        ExpressiveStaggeredGroup(index = 0) {
            Text(
                text = stringResource(R.string.settings),
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                lineHeight = 40.sp,
                letterSpacing = (-0.8).sp,
                color = colors.onBackground,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            )
        }

        Spacer(Modifier.height(16.dp))

        // Group 1: Appearance & Experience
        ExpressiveStaggeredGroup(index = 1) {
            ExpressiveSectionHeader(title = stringResource(R.string.appearance))
            ExpressiveSegmentedGroup {
                ExpressiveOptionRow(
                    title = stringResource(R.string.theme_and_color_mode),
                    subtitle = listOf(activeThemeLabel, activeColorLabel).filter { it.isNotBlank() }.joinToString(),
                    valuePill = null,
                    position = SegmentedPosition.Top,
                    iconContent = {
                        Icon(
                            painter = painterResource(SettingsR.drawable.ic_palette),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    iconContainerColor = colors.primaryContainer,
                    iconTint = colors.onPrimaryContainer,
                    onClick = onEditTheme,
                )
                ExpressiveSwitchRow(
                    title = stringResource(R.string.sky_mode),
                    subtitle = stringResource(R.string.sky_mode_description),
                    checked = viewState.appSettings.enableWeatherAnimations,
                    position = SegmentedPosition.Bottom,
                    iconContent = {
                        Icon(
                            painter = painterResource(SettingsR.drawable.ic_light_mode),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    iconContainerColor = colors.tertiaryContainer,
                    iconTint = colors.onTertiaryContainer,
                    onCheckedChange = onWeatherAnimationsChange,
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Group 2: Units & Measurements
        ExpressiveStaggeredGroup(index = 2) {
            ExpressiveSectionHeader(title = stringResource(R.string.units))
            ExpressiveSegmentedGroup {
                ExpressiveOptionRow(
                    title = stringResource(R.string.temperature_unit),
                    valuePill = stringResource(viewState.appSettings.temperaturePreference.title),
                    position = SegmentedPosition.Top,
                    iconContent = {
                        Icon(
                            painter = painterResource(SettingsR.drawable.ic_thermostat),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    iconContainerColor = colors.primaryContainer,
                    iconTint = colors.onPrimaryContainer,
                    onClick = { onDialogStateChanged(SettingsDialogState.TemperatureUnit) },
                )
                ExpressiveOptionRow(
                    title = stringResource(R.string.wind_speed_unit),
                    valuePill = stringResource(viewState.appSettings.windUnitPreference.title),
                    position = SegmentedPosition.Middle,
                    iconContent = {
                        Icon(
                            painter = painterResource(SettingsR.drawable.ic_air),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    iconContainerColor = colors.secondaryContainer,
                    iconTint = colors.onSecondaryContainer,
                    onClick = { onDialogStateChanged(SettingsDialogState.WindSpeedUnit) },
                )
                ExpressiveOptionRow(
                    title = stringResource(R.string.precipitation_unit),
                    valuePill = stringResource(viewState.appSettings.precipitationUnitPreference.title),
                    position = SegmentedPosition.Middle,
                    iconContent = {
                        Icon(
                            painter = painterResource(SettingsR.drawable.ic_rainy),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    iconContainerColor = colors.primaryContainer,
                    iconTint = colors.onPrimaryContainer,
                    onClick = { onDialogStateChanged(SettingsDialogState.PrecipitationUnit) },
                )
                ExpressiveOptionRow(
                    title = stringResource(R.string.distance_unit),
                    valuePill = stringResource(viewState.appSettings.distanceUnitPreference.title),
                    position = SegmentedPosition.Middle,
                    iconContent = {
                        Icon(
                            painter = painterResource(SettingsR.drawable.ic_distance),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    iconContainerColor = colors.tertiaryContainer,
                    iconTint = colors.onTertiaryContainer,
                    onClick = { onDialogStateChanged(SettingsDialogState.DistanceUnit) },
                )
                ExpressiveOptionRow(
                    title = stringResource(R.string.pressure),
                    valuePill = stringResource(viewState.appSettings.pressureUnitPreference.title),
                    position = SegmentedPosition.Bottom,
                    iconContent = {
                        Icon(
                            painter = painterResource(SettingsR.drawable.ic_pressure),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    iconContainerColor = colors.secondaryContainer,
                    iconTint = colors.onSecondaryContainer,
                    onClick = { onDialogStateChanged(SettingsDialogState.PressureUnit) },
                )
            }
        }

        if (notificationAccess != null) {
            Spacer(Modifier.height(24.dp))
            ExpressiveStaggeredGroup(index = 3) {
                ExpressiveSectionHeader(title = stringResource(R.string.notifications))
                AlertNotificationRows(
                    settings = viewState.appSettings,
                    access = notificationAccess,
                    onSettingsUpdate = onSettingsUpdate,
                    onDialogStateChanged = onDialogStateChanged,
                )
            }
        }

        // Group 4: Location Permissions (only when missing)
        if (!viewState.hasLocationPermission || !viewState.hasBackgroundLocationPermission) {
            Spacer(Modifier.height(24.dp))
            ExpressiveStaggeredGroup(index = 4) {
                ExpressiveSectionHeader(title = stringResource(R.string.location))
                val isForegroundMissing = !viewState.hasLocationPermission
                ExpressiveLocationPermissionCard(
                    description = if (isForegroundMissing) {
                        stringResource(R.string.location_permission_missing)
                    } else {
                        stringResource(R.string.background_location_missing)
                    },
                    buttonLabel = if (isForegroundMissing) {
                        stringResource(R.string.grant_location_permission)
                    } else {
                        stringResource(R.string.enable_background_location)
                    },
                    onAction = if (isForegroundMissing) {
                        requestLocationPermission
                    } else {
                        requestBackgroundPermission
                    },
                )
            }
        }

        if (debugSection != null) {
            Spacer(Modifier.height(24.dp))
            debugSection()
        }

        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Spacer(Modifier.height(120.dp + navBarBottom))
    }
}

@Composable
private fun AlertNotificationRows(
    settings: AppSettings,
    access: NotificationAccess,
    onSettingsUpdate: (AppSettings) -> Unit,
    onDialogStateChanged: (SettingsDialogState) -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val isOn = settings.enableAlertNotifications && access.isAllowed
    val isBlocked = settings.enableAlertNotifications && !access.isAllowed

    Column(Modifier.fillMaxWidth()) {
        ExpressiveSwitchRow(
            title = stringResource(R.string.weather_alerts),
            subtitle = stringResource(
                if (isBlocked) R.string.alert_notifications_blocked else R.string.alert_notifications_description,
            ),
            checked = isOn,
            position = if (isOn) SegmentedPosition.Top else SegmentedPosition.Single,
            iconContent = {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            },
            iconContainerColor = colors.primaryContainer,
            iconTint = colors.onPrimaryContainer,
            onCheckedChange = { isChecked ->
                if (settings.enableAlertNotifications != isChecked) {
                    onSettingsUpdate(settings.copy(enableAlertNotifications = isChecked))
                }
                if (isChecked && !access.isAllowed) access.request()
            },
        )
        AnimatedVisibility(
            visible = isOn,
            enter = expandVertically(WeatherYouExpressiveTokens.defaultSpatialSpec()) +
                fadeIn(WeatherYouExpressiveTokens.defaultEffectsSpec()),
            exit = shrinkVertically(WeatherYouExpressiveTokens.defaultSpatialSpec()) +
                fadeOut(WeatherYouExpressiveTokens.defaultEffectsSpec()),
        ) {
            Column(
                modifier = Modifier.padding(top = 3.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                ExpressiveOptionRow(
                    title = stringResource(R.string.alert_level),
                    subtitle = stringResource(settings.alertLevelPreference.title),
                    valuePill = null,
                    position = SegmentedPosition.Middle,
                    iconContent = {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    iconContainerColor = colors.tertiaryContainer,
                    iconTint = colors.onTertiaryContainer,
                    onClick = { onDialogStateChanged(SettingsDialogState.AlertLevel) },
                )
                ExpressiveOptionRow(
                    title = stringResource(R.string.alert_places),
                    subtitle = stringResource(settings.alertPlacesPreference.title),
                    valuePill = null,
                    position = SegmentedPosition.Bottom,
                    iconContent = {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    iconContainerColor = colors.secondaryContainer,
                    iconTint = colors.onSecondaryContainer,
                    onClick = { onDialogStateChanged(SettingsDialogState.AlertPlaces) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveStaggeredGroup(
    index: Int,
    content: @Composable ColumnScope.() -> Unit,
) {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(24f) }
    val spatialSpec = WeatherYouExpressiveTokens.defaultSpatialSpec<Float>()
    val effectsSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>()

    LaunchedEffect(Unit) {
        delay(index * 45L)
        launch { alpha.animateTo(1f, animationSpec = effectsSpec) }
        launch { offsetY.animateTo(0f, animationSpec = spatialSpec) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                this.alpha = alpha.value
                translationY = offsetY.value
            },
        content = content,
    )
}

@Composable
private fun ExpressiveSectionHeader(title: String) {
    Text(
        text = title,
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.2.sp,
        color = WeatherYouTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
    )
}

@Composable
private fun ExpressiveSegmentedGroup(
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
        content = content,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun segmentedCardShape(
    position: SegmentedPosition,
    isPressed: Boolean,
): RoundedCornerShape {
    val outerTarget: Dp = if (isPressed) 18.dp else 24.dp
    val innerTarget: Dp = if (isPressed) 14.dp else 6.dp
    val outer by animateDpAsState(
        targetValue = outerTarget,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "segmentedOuterCorner",
    )
    val inner by animateDpAsState(
        targetValue = innerTarget,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "segmentedInnerCorner",
    )
    return when (position) {
        SegmentedPosition.Single -> RoundedCornerShape(outer)
        SegmentedPosition.Top -> RoundedCornerShape(
            topStart = outer,
            topEnd = outer,
            bottomStart = inner,
            bottomEnd = inner,
        )
        SegmentedPosition.Middle -> RoundedCornerShape(inner)
        SegmentedPosition.Bottom -> RoundedCornerShape(
            topStart = inner,
            topEnd = inner,
            bottomStart = outer,
            bottomEnd = outer,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveOptionRow(
    title: String,
    valuePill: String?,
    position: SegmentedPosition,
    iconContent: @Composable () -> Unit,
    iconContainerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    subtitle: String? = null,
) {
    val colors = WeatherYouTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "optionRowScale",
    )
    val shape = segmentedCardShape(position = position, isPressed = isPressed)

    Surface(
        onClick = onClick,
        shape = shape,
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = iconContainerColor,
                contentColor = iconTint,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    iconContent()
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (!valuePill.isNullOrBlank()) {
                Surface(
                    shape = CircleShape,
                    color = colors.secondaryContainer.copy(alpha = 0.7f),
                    contentColor = colors.onSecondaryContainer,
                    modifier = Modifier.widthIn(min = 48.dp),
                ) {
                    Text(
                        text = valuePill,
                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveSwitchRow(
    title: String,
    checked: Boolean,
    position: SegmentedPosition,
    iconContent: @Composable () -> Unit,
    iconContainerColor: Color,
    iconTint: Color,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
) {
    val colors = WeatherYouTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "switchRowScale",
    )
    val shape = segmentedCardShape(position = position, isPressed = isPressed)

    Surface(
        shape = shape,
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .toggleable(
                value = checked,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = ripple(),
                onValueChange = onCheckedChange,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = iconContainerColor,
                contentColor = iconTint,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    iconContent()
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    color = colors.onSurface,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            Switch(
                checked = checked,
                onCheckedChange = null,
                thumbContent = {
                    Icon(
                        imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize),
                    )
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onPrimary,
                    checkedTrackColor = colors.primary,
                    checkedIconColor = colors.primary,
                    uncheckedThumbColor = colors.outline,
                    uncheckedTrackColor = colors.surfaceContainerHighest,
                    uncheckedIconColor = colors.surfaceContainerHighest,
                    uncheckedBorderColor = colors.outline,
                ),
            )
        }
    }
}

@Composable
private fun ExpressiveLocationPermissionCard(
    description: String,
    buttonLabel: String,
    onAction: () -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.tertiaryContainer.copy(alpha = 0.65f),
        contentColor = colors.onTertiaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.tertiary,
                    contentColor = colors.onTertiary,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.location),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = colors.onTertiaryContainer,
                )
            }

            Text(
                text = description,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.onTertiaryContainer.copy(alpha = 0.88f),
            )

            Button(
                onClick = onAction,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.tertiary,
                    contentColor = colors.onTertiary,
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(
                    text = buttonLabel,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun <T> ExpressiveUnitsDialog(
    @StringRes title: Int,
    selected: T,
    onNewUnit: (T) -> Unit,
    itemTitle: (T) -> Int,
    entries: List<T>,
    onDismissRequest: () -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme

    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            color = colors.surfaceContainerHigh,
            contentColor = colors.onSurface,
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
            ) {
                Text(
                    text = stringResource(title),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    itemsIndexed(entries) { index, option ->
                        val isSelected = option == selected
                        val position = when {
                            entries.size == 1 -> SegmentedPosition.Single
                            index == 0 -> SegmentedPosition.Top
                            index == entries.lastIndex -> SegmentedPosition.Bottom
                            else -> SegmentedPosition.Middle
                        }
                        val rowShape = segmentedCardShape(position = position, isPressed = false)
                        val containerColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                colors.primaryContainer
                            } else {
                                colors.surfaceContainerLow
                            },
                            animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
                            label = "unitOptionBg",
                        )
                        val contentColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                colors.onPrimaryContainer
                            } else {
                                colors.onSurface
                            },
                            animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
                            label = "unitOptionFg",
                        )

                        Surface(
                            shape = rowShape,
                            color = containerColor,
                            contentColor = contentColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = { onNewUnit(option) },
                                ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = stringResource(itemTitle(option)),
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 15.sp,
                                    color = contentColor,
                                    modifier = Modifier.weight(1f),
                                )
                                AnimatedVisibility(
                                    visible = isSelected,
                                    enter = fadeIn(WeatherYouExpressiveTokens.defaultEffectsSpec()),
                                    exit = fadeOut(WeatherYouExpressiveTokens.defaultEffectsSpec()),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismissRequest) {
                        Text(
                            text = stringResource(R.string.done),
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveThemeAndColorDialog(
    themeMode: AppThemePreference,
    colorMode: AppColorPreference,
    onClose: () -> Unit,
    onColorChange: (AppColorPreferenceOption) -> Unit,
    onThemeModeChange: (AppThemePreferenceOption) -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val availableColors = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AppColorPreferenceOption.entries
        } else {
            AppColorPreferenceOption.entries.drop(1)
        }
    }

    Dialog(onDismissRequest = onClose) {
        Surface(
            color = colors.surfaceContainerHigh,
            contentColor = colors.onSurface,
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.theme_and_color_mode),
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onClose,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = colors.surfaceContainerHighest,
                            contentColor = colors.onSurfaceVariant,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cancel),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                ) {
                    // Theme Mode Segmented Pill Selector
                    Text(
                        text = stringResource(R.string.app_theme),
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = colors.primary,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AppThemePreferenceOption.entries.forEach { option ->
                            val isSelected = option.option == themeMode
                            val bg by animateColorAsState(
                                targetValue = if (isSelected) {
                                    colors.primaryContainer
                                } else {
                                    colors.surfaceContainerLow
                                },
                                animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
                                label = "themeModePillBg",
                            )
                            val fg by animateColorAsState(
                                targetValue = if (isSelected) {
                                    colors.onPrimaryContainer
                                } else {
                                    colors.onSurfaceVariant
                                },
                                animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
                                label = "themeModePillFg",
                            )
                            val cornerRadius by animateDpAsState(
                                targetValue = if (isSelected) 22.dp else 14.dp,
                                animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
                                label = "themeModePillRadius",
                            )
                            val pillShape = RoundedCornerShape(cornerRadius)

                            Surface(
                                shape = pillShape,
                                color = bg,
                                contentColor = fg,
                                border = if (isSelected) {
                                    BorderStroke(1.5.dp, colors.primary)
                                } else {
                                    null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(pillShape)
                                    .selectable(
                                        selected = isSelected,
                                        role = Role.RadioButton,
                                        onClick = { onThemeModeChange(option) },
                                    ),
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(option.icon),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = stringResource(option.title),
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Color Mode Segmented Swatch List
                    Text(
                        text = stringResource(R.string.color_mode),
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = colors.primary,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup(),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        availableColors.forEachIndexed { index, option ->
                            val isSelected = colorMode == option.option
                            val scheme = option.previewColorScheme()
                            val position = when {
                                availableColors.size == 1 -> SegmentedPosition.Single
                                index == 0 -> SegmentedPosition.Top
                                index == availableColors.lastIndex -> SegmentedPosition.Bottom
                                else -> SegmentedPosition.Middle
                            }
                            val rowShape = segmentedCardShape(position = position, isPressed = false)
                            val rowBg by animateColorAsState(
                                targetValue = if (isSelected) {
                                    colors.primaryContainer
                                } else {
                                    colors.surfaceContainerLow
                                },
                                animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
                                label = "colorOptionBg",
                            )
                            val rowFg by animateColorAsState(
                                targetValue = if (isSelected) {
                                    colors.onPrimaryContainer
                                } else {
                                    colors.onSurface
                                },
                                animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
                                label = "colorOptionFg",
                            )

                            Surface(
                                shape = rowShape,
                                color = rowBg,
                                contentColor = rowFg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(rowShape)
                                    .selectable(
                                        selected = isSelected,
                                        role = Role.RadioButton,
                                        onClick = { onColorChange(option) },
                                    )
                                    .semantics(mergeDescendants = true) { },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    // Two-tone expressive palette swatch
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(scheme.primaryContainer)
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) scheme.primary else colors.outlineVariant,
                                                shape = CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(scheme.primary),
                                        )
                                    }

                                    Text(
                                        text = stringResource(option.title),
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 15.sp,
                                        color = rowFg,
                                        modifier = Modifier.weight(1f),
                                    )

                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = colors.primary,
                                            modifier = Modifier.size(20.dp),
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
}

@Composable
fun AppColorPreferenceOption.previewColorScheme(): ColorScheme = when (this) {
    AppColorPreferenceOption.DYNAMIC -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (WeatherYouTheme.isDarkTheme) {
            dynamicDarkColorScheme(LocalContext.current)
        } else {
            dynamicLightColorScheme(LocalContext.current)
        }
    } else {
        if (WeatherYouTheme.isDarkTheme) DarkColorScheme else LightColorScheme
    }
    AppColorPreferenceOption.DEFAULT -> if (WeatherYouTheme.isDarkTheme) {
        WeatherYouExpressiveTokens.ExpressiveDarkColorScheme
    } else {
        WeatherYouExpressiveTokens.ExpressiveLightColorScheme
    }
    AppColorPreferenceOption.MOSQUE -> if (WeatherYouTheme.isDarkTheme) mosqueDarkScheme else mosqueLightScheme
    AppColorPreferenceOption.DARK_FERN -> if (WeatherYouTheme.isDarkTheme) darkFernDarkScheme else darkFernLightScheme
    AppColorPreferenceOption.FRESH_EGGPLANT -> if (WeatherYouTheme.isDarkTheme) freshEggplantDarkScheme else freshEggplantLightScheme
    AppColorPreferenceOption.CARMINE -> if (WeatherYouTheme.isDarkTheme) carmineDarkScheme else carmineLightScheme
    AppColorPreferenceOption.CINNAMON -> if (WeatherYouTheme.isDarkTheme) cinnamonDarkScheme else cinnamonLightScheme
    AppColorPreferenceOption.PERU_TAN -> if (WeatherYouTheme.isDarkTheme) peruTanDarkScheme else peruTanLightScheme
    AppColorPreferenceOption.GIGAS -> if (WeatherYouTheme.isDarkTheme) gigasDarkScheme else gigasLightScheme
}

@Preview(name = "Expressive Settings Light", showBackground = true)
@Composable
private fun ExpressiveSettingsLightPreview() {
    WeatherYouTheme(
        themeMode = ThemeMode.Light,
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        ExpressiveSettingsScreen(
            viewState = SettingsViewState(
                hasLocationPermission = false,
            ),
            onEditTheme = { },
            onSettingsUpdate = { },
            onNewTheme = { },
            onNewColor = { },
            onWeatherAnimationsChange = { },
            onDismissDialog = { },
            onDialogStateChanged = { },
            requestBackgroundPermission = { },
            requestLocationPermission = { },
            onPermissionChanged = { },
        )
    }
}

@Preview(name = "Expressive Settings Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ExpressiveSettingsDarkPreview() {
    WeatherYouTheme(
        themeMode = ThemeMode.Dark,
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        ExpressiveSettingsScreen(
            viewState = SettingsViewState(),
            onEditTheme = { },
            onSettingsUpdate = { },
            onNewTheme = { },
            onNewColor = { },
            onWeatherAnimationsChange = { },
            onDismissDialog = { },
            onDialogStateChanged = { },
            requestBackgroundPermission = { },
            requestLocationPermission = { },
            onPermissionChanged = { },
        )
    }
}
