package com.rodrigmatrix.weatheryou.ads.manager

import android.app.Activity

interface AdsManager {

    /** Whether this person gets ads now. False for Plus, without consent, or when ads are turned off remotely. */
    suspend fun canShowAds(): Boolean

    /**
     * Calls exactly one of the two, unless nobody waits for the ad anymore once it is loaded. When there is no ad or it cannot be shown the reward is granted too,
     * as that is not the user's choice. Google requires a page before it that offers to skip the ad.
     */
    fun showRewardedInterstitial(
        activity: Activity,
        flagId: String,
        isStillWanted: () -> Boolean,
        onRewardGranted: () -> Unit,
        onClosedEarly: () -> Unit,
    )
}
