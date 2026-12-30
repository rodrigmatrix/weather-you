package com.rodrigmatrix.weatheryou.settings.presentation.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

/** Too short for someone to have read and closed the permission dialog. */
private const val NO_DIALOG_MILLIS = 1_000L

internal class NotificationAccess(
    val isAllowed: Boolean,
    /** Asks for permission, or opens the notification settings of the app when Android will not ask. */
    val request: () -> Unit,
)

@Composable
internal fun rememberNotificationAccess(onAllowed: () -> Unit): NotificationAccess {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val currentOnAllowed by rememberUpdatedState(onAllowed)
    // Saved, to notice a change made in the phone's settings after this screen was recreated.
    var isAllowed by rememberSaveable { mutableStateOf(context.areNotificationsAllowed()) }
    var requestedAt by remember { mutableLongStateOf(0L) }
    val refresh = {
        val wasAllowed = isAllowed
        isAllowed = context.areNotificationsAllowed()
        if (isAllowed && !wasAllowed) currentOnAllowed()
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        refresh()
        // Android stops showing the dialog after it was denied twice, and then also needs no explanation.
        val needsExplanation = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true
        if (!isGranted && !needsExplanation && SystemClock.elapsedRealtime() - requestedAt < NO_DIALOG_MILLIS) {
            context.openNotificationSettings()
        }
    }
    LifecycleResumeEffect(Unit) {
        refresh()
        onPauseOrDispose { }
    }
    return NotificationAccess(isAllowed) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestedAt = SystemClock.elapsedRealtime()
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            context.openNotificationSettings()
        }
    }
}

private fun Context.areNotificationsAllowed() = NotificationManagerCompat.from(this).areNotificationsEnabled()

private fun Context.openNotificationSettings() {
    startActivity(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
        },
    )
}
