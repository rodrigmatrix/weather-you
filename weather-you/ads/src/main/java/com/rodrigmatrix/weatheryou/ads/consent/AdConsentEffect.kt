package com.rodrigmatrix.weatheryou.ads.consent

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.rodrigmatrix.weatheryou.ads.BuildConfig
import com.rodrigmatrix.weatheryou.domain.repository.RemoteConfigRepository
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import org.koin.compose.koinInject

/** Asks people who can get ads for consent. Looks again on each [screen], as the settings arrive a bit later. */
@Composable
fun AdConsentEffect(
    screen: String,
    adConsent: AdConsent = koinInject(),
    settingsRepository: SettingsRepository = koinInject(),
    remoteConfigRepository: RemoteConfigRepository = koinInject(),
) {
    val activity = LocalActivity.current ?: return
    LaunchedEffect(screen) {
        val hasAds = BuildConfig.DEBUG || remoteConfigRepository.getBoolean("show_ads")
        if (hasAds && !settingsRepository.getIsPremiumUser().first()) adConsent.request(activity)
    }
}
