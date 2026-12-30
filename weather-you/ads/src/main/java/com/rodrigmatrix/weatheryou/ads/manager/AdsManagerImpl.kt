package com.rodrigmatrix.weatheryou.ads.manager

import android.app.Activity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import com.rodrigmatrix.weatheryou.ads.analytics.logAdLoadFailed
import com.rodrigmatrix.weatheryou.ads.analytics.logAdPaid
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
) : AdsManager {

    override suspend fun showRewardedInterstitial(
        activity: Activity,
        showAd: Boolean,
        flagId: String,
        onRewardGranted: () -> Unit,
    ) {
        showAd(showAd, onRewardGranted) {
            val adRequest = AdRequest.Builder().build()
            val adId = remoteConfigRepository.getString(flagId)

            RewardedInterstitialAd.load(activity, adId, adRequest, object : RewardedInterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    analytics.logAdLoadFailed(FORMAT, PLACEMENT, adError)
                    onRewardGranted()
                }

                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    var isRewardEarned = false
                    ad.setOnPaidEventListener { analytics.logAdPaid(FORMAT, PLACEMENT, it) }
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdShowedFullScreenContent() = analytics.log(
                            AnalyticsEvent.AD_REWARDED_SHOWN,
                            AnalyticsParam.PLACEMENT to PLACEMENT,
                        )

                        override fun onAdDismissedFullScreenContent() = analytics.log(
                            AnalyticsEvent.AD_REWARDED_CLOSED,
                            AnalyticsParam.PLACEMENT to PLACEMENT,
                            AnalyticsParam.REWARD_EARNED to isRewardEarned,
                        )
                    }
                    ad.show(activity) {
                        isRewardEarned = true
                        onRewardGranted()
                    }
                }
            })
        }
    }

    private suspend fun showAd(
        showAd: Boolean,
        rewardGrantedCallback: () -> Unit,
        adContent : () -> Unit,
    ) {
        if (showAd && remoteConfigRepository.getBoolean("show_ads") &&
            settingsRepository.getIsPremiumUser().firstOrNull() == false) {
            adContent()
        } else {
            rewardGrantedCallback()
        }
    }

    private companion object {
        const val FORMAT = "rewarded_interstitial"
        const val PLACEMENT = "add_location"
    }
}