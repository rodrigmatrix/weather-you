package com.rodrigmatrix.weatheryou.wearos.presentation.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.RadioButton
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Switch
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.ToggleChip
import androidx.wear.compose.material.ToggleChipDefaults
import androidx.wear.compose.material.dialog.Dialog
import com.rodrigmatrix.weatheryou.domain.R as DomainStrings
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.DistanceUnitPreference
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationUnitPreference
import com.rodrigmatrix.weatheryou.domain.model.PressureUnitPreference
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WindUnitPreference
import com.rodrigmatrix.weatheryou.wearos.theme.WeatherYouTheme
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    SettingsScreen(
        viewState = viewState,
        onDialogStateChanged = viewModel::onDialogStateChanged,
        onDismissDialog = viewModel::hideDialogs,
        onSettingsUpdate = viewModel::updateSettings,
        modifier = modifier,
    )
}

@Composable
fun SettingsScreen(
    viewState: SettingsViewState,
    onDialogStateChanged: (SettingsDialogState) -> Unit,
    onDismissDialog: () -> Unit,
    onSettingsUpdate: (AppSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScalingLazyListState()
    val focusRequester = remember { FocusRequester() }
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        timeText = { TimeText() },
        positionIndicator = { PositionIndicator(scalingLazyListState = scrollState) },
        modifier = modifier,
    ) {
        ScalingLazyColumn(
            state = scrollState,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxSize()
                .onRotaryScrollEvent {
                    coroutineScope.launch {
                        scrollState.scrollBy(it.verticalScrollPixels)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    true
                }
                .focusRequester(focusRequester)
                .focusable(),
        ) {
            item {
                ListHeader {
                    Text(text = stringResource(DomainStrings.string.settings))
                }
            }
            item {
                ToggleChip(
                    checked = viewState.appSettings.enableWeatherAnimations,
                    onCheckedChange = { enabled ->
                        onSettingsUpdate(
                            viewState.appSettings.copy(enableWeatherAnimations = enabled)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(DomainStrings.string.enable_weather_animations),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    toggleControl = {
                        Switch(checked = viewState.appSettings.enableWeatherAnimations)
                    },
                    colors = ToggleChipDefaults.toggleChipColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                UnitPreferenceChip(
                    titleRes = DomainStrings.string.temperature_unit,
                    selectedRes = viewState.appSettings.temperaturePreference.title,
                    onClick = { onDialogStateChanged(SettingsDialogState.TemperatureUnit) },
                )
            }
            item {
                UnitPreferenceChip(
                    titleRes = DomainStrings.string.wind_speed_unit,
                    selectedRes = viewState.appSettings.windUnitPreference.title,
                    onClick = { onDialogStateChanged(SettingsDialogState.WindSpeedUnit) },
                )
            }
            item {
                UnitPreferenceChip(
                    titleRes = DomainStrings.string.precipitation_unit,
                    selectedRes = viewState.appSettings.precipitationUnitPreference.title,
                    onClick = { onDialogStateChanged(SettingsDialogState.PrecipitationUnit) },
                )
            }
            item {
                UnitPreferenceChip(
                    titleRes = DomainStrings.string.distance_unit,
                    selectedRes = viewState.appSettings.distanceUnitPreference.title,
                    onClick = { onDialogStateChanged(SettingsDialogState.DistanceUnit) },
                )
            }
            item {
                UnitPreferenceChip(
                    titleRes = DomainStrings.string.pressure,
                    selectedRes = viewState.appSettings.pressureUnitPreference.title,
                    onClick = { onDialogStateChanged(SettingsDialogState.PressureUnit) },
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    when (viewState.dialogState) {
        SettingsDialogState.Hidden -> Unit
        SettingsDialogState.TemperatureUnit -> UnitSelectionDialog(
            titleRes = DomainStrings.string.temperature_unit,
            entries = TemperaturePreference.entries,
            selected = viewState.appSettings.temperaturePreference,
            itemTitleRes = { it.title },
            onSelect = {
                onSettingsUpdate(viewState.appSettings.copy(temperaturePreference = it))
            },
            onDismiss = onDismissDialog,
        )
        SettingsDialogState.WindSpeedUnit -> UnitSelectionDialog(
            titleRes = DomainStrings.string.wind_speed_unit,
            entries = WindUnitPreference.entries,
            selected = viewState.appSettings.windUnitPreference,
            itemTitleRes = { it.title },
            onSelect = {
                onSettingsUpdate(viewState.appSettings.copy(windUnitPreference = it))
            },
            onDismiss = onDismissDialog,
        )
        SettingsDialogState.PrecipitationUnit -> UnitSelectionDialog(
            titleRes = DomainStrings.string.precipitation_unit,
            entries = PrecipitationUnitPreference.entries,
            selected = viewState.appSettings.precipitationUnitPreference,
            itemTitleRes = { it.title },
            onSelect = {
                onSettingsUpdate(viewState.appSettings.copy(precipitationUnitPreference = it))
            },
            onDismiss = onDismissDialog,
        )
        SettingsDialogState.DistanceUnit -> UnitSelectionDialog(
            titleRes = DomainStrings.string.distance_unit,
            entries = DistanceUnitPreference.entries,
            selected = viewState.appSettings.distanceUnitPreference,
            itemTitleRes = { it.title },
            onSelect = {
                onSettingsUpdate(viewState.appSettings.copy(distanceUnitPreference = it))
            },
            onDismiss = onDismissDialog,
        )
        SettingsDialogState.PressureUnit -> UnitSelectionDialog(
            titleRes = DomainStrings.string.pressure,
            entries = PressureUnitPreference.entries,
            selected = viewState.appSettings.pressureUnitPreference,
            itemTitleRes = { it.title },
            onSelect = {
                onSettingsUpdate(viewState.appSettings.copy(pressureUnitPreference = it))
            },
            onDismiss = onDismissDialog,
        )
    }
}

@Composable
private fun UnitPreferenceChip(
    @StringRes titleRes: Int,
    @StringRes selectedRes: Int,
    onClick: () -> Unit,
) {
    Chip(
        onClick = onClick,
        colors = ChipDefaults.secondaryChipColors(),
        label = {
            Text(
                text = stringResource(titleRes),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        secondaryLabel = {
            Text(
                text = stringResource(selectedRes),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun <T> UnitSelectionDialog(
    @StringRes titleRes: Int,
    entries: List<T>,
    selected: T,
    itemTitleRes: (T) -> Int,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        showDialog = true,
        onDismissRequest = onDismiss,
    ) {
        val listState = rememberScalingLazyListState()
        ScalingLazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                ListHeader {
                    Text(text = stringResource(titleRes))
                }
            }
            items(entries) { entry ->
                val isSelected = entry == selected
                ToggleChip(
                    checked = isSelected,
                    onCheckedChange = { onSelect(entry) },
                    label = {
                        Text(
                            text = stringResource(itemTitleRes(entry)),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    toggleControl = {
                        RadioButton(selected = isSelected)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    WeatherYouTheme {
        SettingsScreen(
            viewState = SettingsViewState(),
            onDialogStateChanged = {},
            onDismissDialog = {},
            onSettingsUpdate = {},
        )
    }
}
