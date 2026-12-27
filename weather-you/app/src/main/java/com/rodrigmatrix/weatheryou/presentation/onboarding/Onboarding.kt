package com.rodrigmatrix.weatheryou.presentation.onboarding

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.content.edit

/** How permission buttons behave. Everything but [Real] only exists to test the screens. */
enum class PermissionMode { Real, Allows, Denies, Blocked, AlreadyAllowed }

enum class OnboardingScenario(
    val isReturningUser: Boolean,
    val permissions: PermissionMode = PermissionMode.Real,
    val supportsNotificationPermission: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
    val supportsDynamicColors: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
) {
    NewUser(isReturningUser = false),
    ReturningUser(isReturningUser = true),
    TestAllows(isReturningUser = false, permissions = PermissionMode.Allows),
    TestDenies(isReturningUser = false, permissions = PermissionMode.Denies),
    TestBlocked(isReturningUser = false, permissions = PermissionMode.Blocked),
    TestAlreadyAllowed(isReturningUser = true, permissions = PermissionMode.AlreadyAllowed),
    TestOlderAndroid(
        isReturningUser = false,
        permissions = PermissionMode.Allows,
        supportsNotificationPermission = false,
        supportsDynamicColors = false,
    ),
}

enum class OnboardingStep { Welcome, Look, Colors, Location, Notifications }

/** Skips the permission steps that have nothing left to ask for. */
internal fun onboardingSteps(
    needsLocation: Boolean,
    needsNotifications: Boolean,
): List<OnboardingStep> = buildList {
    add(OnboardingStep.Welcome)
    add(OnboardingStep.Look)
    add(OnboardingStep.Colors)
    if (needsLocation) add(OnboardingStep.Location)
    if (needsNotifications) add(OnboardingStep.Notifications)
}

/**
 * Remembers whether the current onboarding was seen. Uses SharedPreferences because the answer is
 * needed before the first frame.
 */
internal object OnboardingStore {
    private const val FILE = "onboarding"
    private const val KEY_SEEN_VERSION = "seen_version"
    private const val KEY_NEXT_SCENARIO = "next_scenario"

    /** Raise this to show the onboarding to everyone again. */
    private const val VERSION = 1

    fun pendingScenario(context: Context): OnboardingScenario? {
        val prefs = prefs(context)
        if (prefs.getInt(KEY_SEEN_VERSION, 0) >= VERSION) return null
        val forced = prefs.getString(KEY_NEXT_SCENARIO, null)
        return OnboardingScenario.entries.firstOrNull { it.name == forced }
            ?: if (wasUpdated(context)) OnboardingScenario.ReturningUser else OnboardingScenario.NewUser
    }

    fun markSeen(context: Context) = prefs(context).edit {
        putInt(KEY_SEEN_VERSION, VERSION)
        remove(KEY_NEXT_SCENARIO)
    }

    fun showOnNextLaunch(context: Context, scenario: OnboardingScenario) = prefs(context).edit {
        remove(KEY_SEEN_VERSION)
        putString(KEY_NEXT_SCENARIO, scenario.name)
    }

    private fun wasUpdated(context: Context): Boolean = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        info.lastUpdateTime > info.firstInstallTime
    }.getOrDefault(false)

    private fun prefs(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}

internal fun Context.isGranted(permission: String) =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

internal fun Context.hasLocationPermission() =
    isGranted(Manifest.permission.ACCESS_COARSE_LOCATION) || isGranted(Manifest.permission.ACCESS_FINE_LOCATION)
