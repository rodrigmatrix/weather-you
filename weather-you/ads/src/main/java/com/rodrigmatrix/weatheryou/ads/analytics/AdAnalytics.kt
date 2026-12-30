package com.rodrigmatrix.weatheryou.ads.analytics

import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdValue
import com.google.android.gms.ads.LoadAdError
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam

/** What one ad earned. AdMob's own events have no placement, so they cannot compare the places ads are in. */
internal fun Analytics.logAdPaid(format: String, placement: String, value: AdValue) = log(
    AnalyticsEvent.AD_PAID,
    AnalyticsParam.AD_FORMAT to format,
    AnalyticsParam.PLACEMENT to placement,
    AnalyticsParam.VALUE to value.valueMicros / 1_000_000.0,
    AnalyticsParam.CURRENCY to value.currencyCode,
)

internal fun Analytics.logAdLoadFailed(format: String, placement: String, error: LoadAdError) = log(
    AnalyticsEvent.AD_LOAD_FAILED,
    AnalyticsParam.AD_FORMAT to format,
    AnalyticsParam.PLACEMENT to placement,
    AnalyticsParam.REASON to when (error.code) {
        AdRequest.ERROR_CODE_NO_FILL -> "no_fill"
        AdRequest.ERROR_CODE_NETWORK_ERROR -> "network"
        else -> "code_${error.code}"
    },
)
