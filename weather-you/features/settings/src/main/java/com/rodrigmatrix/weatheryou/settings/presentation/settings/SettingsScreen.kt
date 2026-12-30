package com.rodrigmatrix.weatheryou.settings.presentation.settings

import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.ActivityCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.MultiplePermissionsState
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.rememberPermissionState
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppColorPreferenceOption
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppThemePreferenceOption
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel(),
    onFetchLocations: () -> Unit,
    debugSection: (@Composable () -> Unit)? = null,
    openColors: Boolean = false,
    onColorsOpened: () -> Unit = { },
    // Null where the app does not check for alerts, which hides the setting.
    onAlertNotificationsAllowed: (() -> Unit)? = null,
    backgroundLocationPermissionState: PermissionState = rememberPermissionState(
        permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            android.Manifest.permission.ACCESS_BACKGROUND_LOCATION
        } else {
            android.Manifest.permission.ACCESS_FINE_LOCATION
        },
        onPermissionResult = {
            viewModel.onPermissionChanged()
        }
    ),
    locationPermissionState: MultiplePermissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.ACCESS_COARSE_LOCATION,
            android.Manifest.permission.ACCESS_FINE_LOCATION,
        ),
        onPermissionsResult = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                viewModel.onDialogStateChanged(SettingsDialogState.BackgroundLocation)
            } else {
                viewModel.onPermissionChanged()
            }
        }
    ),
) {
    val context = LocalContext.current
    val viewState by viewModel.viewState.collectAsState()
    val notificationAccess = onAlertNotificationsAllowed?.let { rememberNotificationAccess(onAllowed = it) }

    SettingsScreen(
        viewState = viewState,
        onEditTheme = viewModel::onEditTheme,
        onSettingsUpdate = {
            viewModel.onSettingsUpdate(it)
            onFetchLocations()
            viewModel.onDialogStateChanged(SettingsDialogState.HIDDEN)
        },
        onNewColor = viewModel::onNewColorTheme,
        onNewTheme = viewModel::onNewTheme,
        onWeatherAnimationsChange = viewModel::onWeatherAnimationsChange,
        debugSection = debugSection,
        onDismissDialog = viewModel::hideDialogs,
        onDialogStateChanged = viewModel::onDialogStateChanged,
        requestBackgroundPermission = backgroundLocationPermissionState::launchPermissionRequest,
        requestLocationPermission = locationPermissionState::launchMultiplePermissionRequest,
        onPermissionChanged = viewModel::onPermissionChanged,
        notificationAccess = notificationAccess,
    )

    LaunchedEffect(openColors) {
        if (openColors) {
            viewModel.onEditTheme()
            onColorsOpened()
        }
    }
    LaunchedEffect(Unit) {
        viewModel.viewEffect.collect { viewEffect ->
            when (viewEffect) {
                SettingsViewEffect.OnPermissionChanged -> {
                    viewModel.updateLocationsState(
                        hasBackgroundLocationPermission = hasBackgroundLocationPermission(context),
                        hasLocationPermission = hasLocationPermission(context),
                    )
                }
            }
        }
    }
    LaunchedEffect(Unit) {
        viewModel.updateLocationsState(
            hasBackgroundLocationPermission = hasBackgroundLocationPermission(context),
            hasLocationPermission = hasLocationPermission(context),
        )
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
internal fun SettingsScreen(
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
    ExpressiveSettingsScreen(
        viewState = viewState,
        onEditTheme = onEditTheme,
        onSettingsUpdate = onSettingsUpdate,
        onNewTheme = onNewTheme,
        onNewColor = onNewColor,
        onWeatherAnimationsChange = onWeatherAnimationsChange,
        onDismissDialog = onDismissDialog,
        onDialogStateChanged = onDialogStateChanged,
        requestBackgroundPermission = requestBackgroundPermission,
        requestLocationPermission = requestLocationPermission,
        onPermissionChanged = onPermissionChanged,
        debugSection = debugSection,
        notificationAccess = notificationAccess,
    )
}

private fun hasBackgroundLocationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        ActivityCompat.checkSelfPermission(context,
            android.Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
    } else {
        ActivityCompat.checkSelfPermission(context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(context,
                    android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }
}

private fun hasLocationPermission(context: Context): Boolean {
    return ActivityCompat.checkSelfPermission(context,
        android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(context,
                android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun UvIndexCardPreview() {
    WeatherYouTheme {
        SettingsScreen(
            viewState = SettingsViewState(),
            onEditTheme = { },
            onSettingsUpdate = { },
            onNewTheme = { },
            onNewColor = { },
            onDismissDialog = { },
            onWeatherAnimationsChange = { },
            onPermissionChanged = { },
            onDialogStateChanged = { },
            requestBackgroundPermission = { },
            requestLocationPermission = { },
        )
    }
}
