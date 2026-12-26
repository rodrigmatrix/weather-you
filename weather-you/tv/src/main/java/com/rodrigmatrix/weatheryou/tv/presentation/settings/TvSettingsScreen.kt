package com.rodrigmatrix.weatheryou.tv.presentation.settings

import android.content.res.Configuration
import android.view.Gravity
import android.view.KeyEvent
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.zIndex
import androidx.tv.material3.Icon
import androidx.tv.material3.Switch
import androidx.tv.material3.SwitchDefaults
import androidx.tv.material3.Text
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.DistanceUnitPreference
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationUnitPreference
import com.rodrigmatrix.weatheryou.domain.model.PressureUnitPreference
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WindUnitPreference
import com.rodrigmatrix.weatheryou.settings.R as SettingsR
import com.rodrigmatrix.weatheryou.settings.presentation.settings.SettingsDialogState
import com.rodrigmatrix.weatheryou.settings.presentation.settings.SettingsViewModel
import com.rodrigmatrix.weatheryou.settings.presentation.settings.SettingsViewState
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppColorPreferenceOption
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppThemePreferenceOption
import com.rodrigmatrix.weatheryou.tv.presentation.theme.WeatherYouTvTheme
import org.koin.androidx.compose.koinViewModel

private enum class TvSegmentedPosition {
    Single,
    Top,
    Middle,
    Bottom,
}

private fun tvSegmentedShape(position: TvSegmentedPosition): RoundedCornerShape {
    val outer = 22.dp
    val inner = 8.dp
    return when (position) {
        TvSegmentedPosition.Single -> RoundedCornerShape(outer)
        TvSegmentedPosition.Top -> RoundedCornerShape(
            topStart = outer,
            topEnd = outer,
            bottomStart = inner,
            bottomEnd = inner,
        )
        TvSegmentedPosition.Middle -> RoundedCornerShape(inner)
        TvSegmentedPosition.Bottom -> RoundedCornerShape(
            topStart = inner,
            topEnd = inner,
            bottomStart = outer,
            bottomEnd = outer,
        )
    }
}

@Composable
fun TvSettingsScreen(
    modifier: Modifier = Modifier,
    viewmodel: SettingsViewModel = koinViewModel(),
) {
    val viewState by viewmodel.viewState.collectAsState()

    TvSettingsScreen(
        viewState = viewState,
        onClose = viewmodel::hideDialogs,
        onColorChange = viewmodel::onNewColorTheme,
        onThemeModeChange = viewmodel::onNewTheme,
        onSettingsChange = viewmodel::onSettingsUpdate,
        onDialogStateChange = viewmodel::onDialogStateChanged,
        onEditTheme = viewmodel::onEditTheme,
        onDismissDialog = viewmodel::hideDialogs,
        onWeatherAnimationsChange = viewmodel::onWeatherAnimationsChange,
        onExpressiveUiChange = viewmodel::onExpressiveUiChange,
        modifier = modifier,
    )
}

@Composable
fun TvSettingsScreen(
    viewState: SettingsViewState,
    onClose: () -> Unit,
    onDialogStateChange: (SettingsDialogState) -> Unit,
    onColorChange: (AppColorPreferenceOption) -> Unit,
    onSettingsChange: (AppSettings) -> Unit,
    onThemeModeChange: (AppThemePreferenceOption) -> Unit,
    onWeatherAnimationsChange: (Boolean) -> Unit,
    onEditTheme: () -> Unit,
    onDismissDialog: () -> Unit,
    modifier: Modifier = Modifier,
    onExpressiveUiChange: (Boolean) -> Unit = { },
) {
    val colors = WeatherYouTheme.colorScheme
    val appSettings = viewState.appSettings

    when (viewState.dialogState) {
        SettingsDialogState.HIDDEN -> Unit
        SettingsDialogState.THEME -> TvThemeAndColorModeSelector(
            themeMode = appSettings.appThemePreference,
            colorMode = appSettings.appColorPreference,
            onClose = onClose,
            onColorChange = onColorChange,
            onThemeModeChange = onThemeModeChange,
        )

        SettingsDialogState.TemperatureUnit -> UnitsDialog(
            title = R.string.temperature_unit,
            entries = TemperaturePreference.entries,
            selected = appSettings.temperaturePreference,
            onNewUnit = {
                onSettingsChange(appSettings.copy(temperaturePreference = it))
            },
            itemTitle = { it.title },
            onDismissRequest = onDismissDialog,
        )

        SettingsDialogState.WindSpeedUnit -> UnitsDialog(
            title = R.string.wind_speed_unit,
            entries = WindUnitPreference.entries,
            selected = appSettings.windUnitPreference,
            onNewUnit = {
                onSettingsChange(appSettings.copy(windUnitPreference = it))
            },
            itemTitle = { it.title },
            onDismissRequest = onDismissDialog,
        )

        SettingsDialogState.PrecipitationUnit -> UnitsDialog(
            title = R.string.precipitation_unit,
            entries = PrecipitationUnitPreference.entries,
            selected = appSettings.precipitationUnitPreference,
            onNewUnit = {
                onSettingsChange(appSettings.copy(precipitationUnitPreference = it))
            },
            itemTitle = { it.title },
            onDismissRequest = onDismissDialog,
        )

        SettingsDialogState.DistanceUnit -> UnitsDialog(
            title = R.string.distance_unit,
            entries = DistanceUnitPreference.entries,
            selected = appSettings.distanceUnitPreference,
            onNewUnit = {
                onSettingsChange(appSettings.copy(distanceUnitPreference = it))
            },
            itemTitle = { it.title },
            onDismissRequest = onDismissDialog,
        )

        SettingsDialogState.BackgroundLocation -> Unit
        SettingsDialogState.PressureUnit -> UnitsDialog(
            title = R.string.pressure,
            entries = PressureUnitPreference.entries,
            selected = appSettings.pressureUnitPreference,
            onNewUnit = {
                onSettingsChange(appSettings.copy(pressureUnitPreference = it))
            },
            itemTitle = { it.title },
            onDismissRequest = onDismissDialog,
        )
    }

    val activeColorOption = remember(appSettings.appColorPreference) {
        AppColorPreferenceOption.entries.firstOrNull { it.option == appSettings.appColorPreference }
            ?: AppColorPreferenceOption.DEFAULT
    }
    val activeColorScheme = activeColorOption.tvPreviewColorScheme()
    val activeThemeLabel = stringResource(appSettings.appThemePreference.title)
    val activeColorLabel = stringResource(activeColorOption.title)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 20.dp),
    ) {
        Text(
            text = stringResource(R.string.settings),
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            letterSpacing = (-0.5).sp,
            color = colors.onBackground,
            modifier = Modifier.padding(bottom = 20.dp),
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Left Column: Units & Measurements
            Column(modifier = Modifier.weight(1f)) {
                SettingTitle(stringResource(R.string.units))
                TvSegmentedGroup {
                    TvSettingOptionRow(
                        title = stringResource(R.string.temperature_unit),
                        valuePill = stringResource(appSettings.temperaturePreference.title),
                        icon = SettingsR.drawable.ic_thermostat,
                        iconContainerColor = colors.primaryContainer,
                        iconTint = colors.onPrimaryContainer,
                        position = TvSegmentedPosition.Top,
                        onClick = { onDialogStateChange(SettingsDialogState.TemperatureUnit) },
                    )
                    TvSettingOptionRow(
                        title = stringResource(R.string.wind_speed_unit),
                        valuePill = stringResource(appSettings.windUnitPreference.title),
                        icon = SettingsR.drawable.ic_air,
                        iconContainerColor = colors.secondaryContainer,
                        iconTint = colors.onSecondaryContainer,
                        position = TvSegmentedPosition.Middle,
                        onClick = { onDialogStateChange(SettingsDialogState.WindSpeedUnit) },
                    )
                    TvSettingOptionRow(
                        title = stringResource(R.string.precipitation_unit),
                        valuePill = stringResource(appSettings.precipitationUnitPreference.title),
                        icon = SettingsR.drawable.ic_rainy,
                        iconContainerColor = colors.primaryContainer,
                        iconTint = colors.onPrimaryContainer,
                        position = TvSegmentedPosition.Middle,
                        onClick = { onDialogStateChange(SettingsDialogState.PrecipitationUnit) },
                    )
                    TvSettingOptionRow(
                        title = stringResource(R.string.distance_unit),
                        valuePill = stringResource(appSettings.distanceUnitPreference.title),
                        icon = SettingsR.drawable.ic_distance,
                        iconContainerColor = colors.tertiaryContainer,
                        iconTint = colors.onTertiaryContainer,
                        position = TvSegmentedPosition.Middle,
                        onClick = { onDialogStateChange(SettingsDialogState.DistanceUnit) },
                    )
                    TvSettingOptionRow(
                        title = stringResource(R.string.pressure),
                        valuePill = stringResource(appSettings.pressureUnitPreference.title),
                        icon = SettingsR.drawable.ic_pressure,
                        iconContainerColor = colors.secondaryContainer,
                        iconTint = colors.onSecondaryContainer,
                        position = TvSegmentedPosition.Bottom,
                        onClick = { onDialogStateChange(SettingsDialogState.PressureUnit) },
                    )
                }
            }

            // Right Column: Appearance & Experience
            Column(modifier = Modifier.weight(1f)) {
                SettingTitle(stringResource(R.string.appearance))
                TvSegmentedGroup {
                    TvThemeOptionRow(
                        title = stringResource(R.string.theme_and_color_mode),
                        subtitle = "$activeThemeLabel · $activeColorLabel",
                        swatchOuterColor = activeColorScheme.primaryContainer,
                        swatchInnerColor = activeColorScheme.primary,
                        position = TvSegmentedPosition.Top,
                        onClick = onEditTheme,
                    )
                    TvSwitchRow(
                        title = stringResource(R.string.enable_weather_animations),
                        checked = appSettings.enableWeatherAnimations,
                        iconContent = {
                            Icon(
                                painter = painterResource(SettingsR.drawable.ic_light_mode),
                                contentDescription = null,
                                tint = colors.onTertiaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        iconContainerColor = colors.tertiaryContainer,
                        position = TvSegmentedPosition.Middle,
                        onCheckedChange = onWeatherAnimationsChange,
                    )
                    TvSwitchRow(
                        title = "Theme color with weather animations",
                        checked = appSettings.enableThemeColorWithWeatherAnimations,
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.ColorLens,
                                contentDescription = null,
                                tint = colors.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        iconContainerColor = colors.primaryContainer,
                        position = TvSegmentedPosition.Middle,
                        onCheckedChange = { enabled ->
                            onSettingsChange(
                                appSettings.copy(enableThemeColorWithWeatherAnimations = enabled),
                            )
                        },
                    )
                    TvSwitchRow(
                        title = stringResource(R.string.enable_expressive_ui),
                        checked = appSettings.enableExpressiveUi,
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = colors.onSecondaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        iconContainerColor = colors.secondaryContainer,
                        position = TvSegmentedPosition.Bottom,
                        onCheckedChange = onExpressiveUiChange,
                    )
                }
            }
        }
    }
}

@Composable
private fun TvSegmentedGroup(
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        content = content,
    )
}

@Composable
fun SettingTitle(
    title: String,
) {
    Text(
        text = title,
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = WeatherYouTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 8.dp, bottom = 10.dp),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TvSettingOptionRow(
    title: String,
    @DrawableRes icon: Int,
    valuePill: String,
    iconContainerColor: Color,
    iconTint: Color,
    position: TvSegmentedPosition,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WeatherYouTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "tvSettingOptionScale",
    )
    val restingContainer = colors.surfaceContainerLow.takeOrElse {
        colors.surfaceVariant.copy(alpha = 0.55f)
    }
    val restingBorder = colors.outlineVariant.takeOrElse {
        colors.onSurfaceVariant.copy(alpha = 0.30f)
    }
    val containerColor by animateColorAsState(
        targetValue = if (isFocused) {
            colors.primaryContainer.copy(alpha = 0.55f)
        } else {
            restingContainer
        },
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "tvSettingOptionContainer",
    )
    val shape = tvSegmentedShape(position)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = containerColor,
        contentColor = colors.onSurface,
        border = BorderStroke(
            width = if (isFocused) 2.dp else 1.dp,
            color = if (isFocused) colors.primary else restingBorder.copy(alpha = 0.35f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (isFocused) 1f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconContainerColor),
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }

            Text(
                text = title,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            Surface(
                shape = CircleShape,
                color = if (isFocused) {
                    colors.primary.copy(alpha = 0.22f)
                } else {
                    colors.secondaryContainer.copy(alpha = 0.75f)
                },
                contentColor = if (isFocused) colors.onSurface else colors.onSecondaryContainer,
                modifier = Modifier.widthIn(min = 52.dp),
            ) {
                Text(
                    text = valuePill,
                    style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = if (isFocused) colors.onSurface else colors.onSecondaryContainer,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = if (isFocused) colors.primary else colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TvThemeOptionRow(
    title: String,
    subtitle: String,
    swatchOuterColor: Color,
    swatchInnerColor: Color,
    position: TvSegmentedPosition,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WeatherYouTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "tvThemeOptionScale",
    )
    val restingContainer = colors.surfaceContainerLow.takeOrElse {
        colors.surfaceVariant.copy(alpha = 0.55f)
    }
    val restingBorder = colors.outlineVariant.takeOrElse {
        colors.onSurfaceVariant.copy(alpha = 0.30f)
    }
    val containerColor by animateColorAsState(
        targetValue = if (isFocused) {
            colors.primaryContainer.copy(alpha = 0.55f)
        } else {
            restingContainer
        },
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "tvThemeOptionContainer",
    )
    val shape = tvSegmentedShape(position)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = containerColor,
        contentColor = colors.onSurface,
        border = BorderStroke(
            width = if (isFocused) 2.dp else 1.dp,
            color = if (isFocused) colors.primary else restingBorder.copy(alpha = 0.35f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (isFocused) 1f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.primaryContainer),
            ) {
                Icon(
                    painter = painterResource(SettingsR.drawable.ic_palette),
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f),
            ) {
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
                Text(
                    text = subtitle,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Live two-tone palette swatch dot
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(swatchOuterColor)
                    .border(
                        width = 1.5.dp,
                        color = if (isFocused) colors.primary else restingBorder,
                        shape = CircleShape,
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(swatchInnerColor),
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = if (isFocused) colors.primary else colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TvSwitchRow(
    title: String,
    checked: Boolean,
    iconContent: @Composable () -> Unit,
    iconContainerColor: Color,
    position: TvSegmentedPosition,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WeatherYouTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "tvSwitchRowScale",
    )
    val restingContainer = colors.surfaceContainerLow.takeOrElse {
        colors.surfaceVariant.copy(alpha = 0.55f)
    }
    val restingBorder = colors.outlineVariant.takeOrElse {
        colors.onSurfaceVariant.copy(alpha = 0.30f)
    }
    val containerColor by animateColorAsState(
        targetValue = if (isFocused) {
            colors.primaryContainer.copy(alpha = 0.55f)
        } else {
            restingContainer
        },
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "tvSwitchRowContainer",
    )
    val shape = tvSegmentedShape(position)

    Surface(
        onClick = { onCheckedChange(!checked) },
        interactionSource = interactionSource,
        shape = shape,
        color = containerColor,
        contentColor = colors.onSurface,
        border = BorderStroke(
            width = if (isFocused) 2.dp else 1.dp,
            color = if (isFocused) colors.primary else restingBorder.copy(alpha = 0.35f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (isFocused) 1f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconContainerColor),
            ) {
                iconContent()
            }

            Text(
                text = title,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            Switch(
                checked = checked,
                onCheckedChange = null,
                thumbContent = if (checked) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize),
                        )
                    }
                } else {
                    null
                },
                modifier = Modifier.focusProperties { canFocus = false },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> UnitsDialog(
    @StringRes title: Int,
    selected: T,
    itemTitle: (T) -> Int,
    onNewUnit: (T) -> Unit,
    entries: List<T>,
    onDismissRequest: () -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val focusRequester = remember { FocusRequester() }
    val selectedIndex = remember(entries, selected) {
        entries.indexOf(selected).coerceAtLeast(0)
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Dialog(onDismissRequest = onDismissRequest) {
        (LocalView.current.parent as? DialogWindowProvider)?.window?.setGravity(Gravity.END)

        val sheetBg = colors.surfaceContainerHigh.takeOrElse { colors.surface }
        val sheetBorder = colors.outlineVariant.takeOrElse {
            colors.onSurfaceVariant.copy(alpha = 0.40f)
        }

        Column(
            modifier = Modifier.onKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN &&
                    keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                ) {
                    onDismissRequest()
                    return@onKeyEvent true
                }
                false
            },
        ) {
            Surface(
                color = sheetBg,
                contentColor = colors.onSurface,
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, sheetBorder),
                modifier = Modifier
                    .fillMaxHeight()
                    .width(340.dp)
                    .padding(14.dp)
                    .align(Alignment.End),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                ) {
                    Text(
                        text = stringResource(title),
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        color = colors.onSurface,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = sheetBorder.copy(alpha = 0.55f))
                    Spacer(Modifier.height(14.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .selectableGroup(),
                    ) {
                        itemsIndexed(entries) { index, option ->
                            val isSelected = option == selected
                            TvSheetSelectableRow(
                                label = stringResource(itemTitle(option)),
                                selected = isSelected,
                                onClick = { onNewUnit(option) },
                                modifier = if (index == selectedIndex) {
                                    Modifier.focusRequester(focusRequester)
                                } else {
                                    Modifier
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TvSheetSelectableRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    val colors = WeatherYouTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "tvSheetRowScale",
    )
    val restingContainer = colors.surfaceContainerLow.takeOrElse {
        colors.surfaceVariant.copy(alpha = 0.45f)
    }
    val containerColor by animateColorAsState(
        targetValue = when {
            isFocused -> colors.primaryContainer.copy(alpha = 0.65f)
            selected -> colors.primaryContainer.copy(alpha = 0.40f)
            else -> restingContainer
        },
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "tvSheetRowContainer",
    )
    val rowShape = RoundedCornerShape(16.dp)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = rowShape,
        color = containerColor,
        contentColor = colors.onSurface,
        border = when {
            isFocused -> BorderStroke(2.dp, colors.primary)
            selected -> BorderStroke(1.dp, colors.primary.copy(alpha = 0.55f))
            else -> null
        },
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (isFocused) 1f else 0f)
            .semantics(mergeDescendants = true) { }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            if (leadingContent != null) {
                leadingContent()
            }

            Text(
                text = label,
                fontFamily = FontFamily.SansSerif,
                fontWeight = if (selected || isFocused) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            if (selected) {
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

@Preview(device = Devices.TV_1080p, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun TvSettingsScreenPreview() {
    WeatherYouTvTheme {
        TvSettingsScreen(
            viewState = SettingsViewState(),
            onClose = { },
            onDialogStateChange = { },
            onColorChange = { },
            onSettingsChange = { },
            onThemeModeChange = { },
            onWeatherAnimationsChange = { },
            onEditTheme = { },
            onDismissDialog = { },
            onExpressiveUiChange = { },
        )
    }
}
