package com.rodrigmatrix.weatheryou.ads.manager

import android.app.Activity
import android.os.Handler
import android.os.Looper
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import com.rodrigmatrix.weatheryou.ads.analytics.logAdLoadFailed
import com.rodrigmatrix.weatheryou.ads.analytics.logAdPaid
import com.rodrigmatrix.weatheryou.ads.consent.AdConsent
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.repository.RemoteConfigRepository
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.firstOrNull

class AdsManagerImpl(
    private val remoteConfigRepository: RemoteConfigRepository,
    private val settingsRepository: SettingsRepository,
    private val analytics: Analytics,
    private val adConsent: AdConsent,
) : AdsManager {

    override suspend fun canShowAds(): Boolean = remoteConfigRepository.getBoolean("show_ads") &&
        settingsRepository.getIsPremiumUser().firstOrNull() == false &&
        adConsent.canRequestAds.value

    override fun showRewardedInterstitial(
        activity: Activity,
        flagId: String,
        isStillWanted: () -> Boolean,
        onRewardGranted: () -> Unit,
        onClosedEarly: () -> Unit,
    ) {
        var isSettled = false
        /** Runs [next] for the first outcome only, and only while the user still waits for it. */
        fun settle(next: () -> Unit) {
            if (isSettled) return
            isSettled = true
            if (isStillWanted()) next()
        }
        // Google waits up to a minute for an answer, which is too long to keep the user waiting.
        Handler(Looper.getMainLooper()).postDelayed({
            settle {
                logNotShown("timeout")
                onRewardGranted()
            }
        }, LOAD_TIMEOUT_MS)
        RewardedInterstitialAd.load(
            activity,
            remoteConfigRepository.getString(flagId),
            AdRequest.Builder().build(),
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) = settle {
                    analytics.logAdLoadFailed(FORMAT, PLACEMENT, adError)
                    onRewardGranted()
                }

                override fun onAdLoaded(ad: RewardedInterstitialAd) = settle {
                    // The phone may have been turned while the ad was loading. It can not be shown then.
                    if (activity.isDestroyed) onRewardGranted() else show(ad, activity, onRewardGranted, onClosedEarly)
                }
            },
        )
    }

    private fun logNotShown(reason: String) = analytics.log(
        AnalyticsEvent.AD_LOAD_FAILED,
        AnalyticsParam.AD_FORMAT to FORMAT,
        AnalyticsParam.PLACEMENT to PLACEMENT,
        AnalyticsParam.REASON to reason,
    )

    private fun show(
        ad: RewardedInterstitialAd,
        activity: Activity,
        onRewardGranted: () -> Unit,
        onClosedEarly: () -> Unit,
    ) {
        var isRewardEarned = false
        ad.setOnPaidEventListener { analytics.logAdPaid(FORMAT, PLACEMENT, it) }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() = analytics.log(
                AnalyticsEvent.AD_REWARDED_SHOWN,
                AnalyticsParam.PLACEMENT to PLACEMENT,
            )

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                logNotShown("not_shown_${error.code}")
                onRewardGranted()
            }

            override fun onAdDismissedFullScreenContent() {
                analytics.log(
                    AnalyticsEvent.AD_REWARDED_CLOSED,
                    AnalyticsParam.PLACEMENT to PLACEMENT,
                    AnalyticsParam.REWARD_EARNED to isRewardEarned,
                )
                // Only now, so the app does not move on behind the ad.
                if (isRewardEarned) onRewardGranted() else onClosedEarly()
            }
        }
        ad.show(activity) { isRewardEarned = true }
    }

    private companion object {
        const val FORMAT = "rewarded_interstitial"
        const val PLACEMENT = "add_location"
        const val LOAD_TIMEOUT_MS = 10_000L
    }
}
