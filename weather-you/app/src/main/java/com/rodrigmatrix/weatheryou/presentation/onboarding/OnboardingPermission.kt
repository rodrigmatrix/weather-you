package com.rodrigmatrix.weatheryou.presentation.onboarding

import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

internal class OnboardingPermission(
    val isGranted: Boolean,
    /** Android no longer shows its dialog, so only the phone's settings can turn this on. */
    val isBlocked: Boolean,
    /** Asked and refused on this screen, so moving on becomes the main action. */
    val isDenied: Boolean,
    val request: () -> Unit,
)

/** A denial that comes back faster than anyone can tap means Android did not show its dialog. */
private const val NO_DIALOG_MILLIS = 400L

@Composable
internal fun rememberOnboardingPermission(
    mode: PermissionMode,
    permissions: List<String>,
): OnboardingPermission {
    val context = LocalContext.current
    fun anyGranted() = permissions.any(context::isGranted)

    var isGranted by rememberSaveable(mode, permissions) {
        mutableStateOf(if (mode == PermissionMode.Real) anyGranted() else mode == PermissionMode.AlreadyAllowed)
    }
    var isBlocked by rememberSaveable(mode, permissions) { mutableStateOf(false) }
    var isDenied by rememberSaveable(mode, permissions) { mutableStateOf(false) }
    var requestedAt by remember { mutableLongStateOf(0L) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        isGranted = anyGranted()
        isBlocked = !isGranted && SystemClock.elapsedRealtime() - requestedAt < NO_DIALOG_MILLIS
        isDenied = !isGranted && !isBlocked
    }
    LifecycleResumeEffect(mode, permissions) {
        // Back from the phone's settings.
        if (mode == PermissionMode.Real) {
            isGranted = anyGranted()
            if (isGranted) {
                isBlocked = false
                isDenied = false
            }
        }
        onPauseOrDispose { }
    }
    return OnboardingPermission(
        isGranted = isGranted,
        isBlocked = isBlocked,
        isDenied = isDenied,
        request = {
            when {
                isBlocked -> context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
                )
                mode == PermissionMode.Real -> {
                    requestedAt = SystemClock.elapsedRealtime()
                    launcher.launch(permissions.toTypedArray())
                }
                mode == PermissionMode.Allows -> isGranted = true
                mode == PermissionMode.Blocked -> isBlocked = true
                mode == PermissionMode.Denies -> isDenied = true
                else -> Unit
            }
        },
    )
}
