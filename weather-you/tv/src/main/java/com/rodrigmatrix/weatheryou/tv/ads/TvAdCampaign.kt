package com.rodrigmatrix.weatheryou.tv.ads

const val TV_AD_PLACEMENT_HOME_RAIL = "home_rail"

/**
 * In-app destinations only. Android TV quality rules (TV-AU / TV-AA) forbid clickable
 * non-fullscreen ads that open a web page or a store listing, and Android TV ships no browser.
 */
enum class TvAdAction {
    NONE,
    OPEN_ABOUT,
    ;

    companion object {
        fun fromRemote(raw: String): TvAdAction = when (raw.trim().lowercase()) {
            "open_about" -> OPEN_ABOUT
            else -> NONE
        }
    }
}

/**
 * A TV-native sponsored card configured from Firebase Remote Config (`tv_ad_campaigns`).
 *
 * Rendered as first-party Compose UI: the Google Mobile Ads SDK does not support Android TV, so
 * the TV app never requests AdMob ads. Click-throughs stay in-app.
 */
data class TvAdCampaign(
    val id: String,
    val headline: String,
    val body: String,
    val sponsor: String,
    val ctaLabel: String,
    val placement: String,
    val action: TvAdAction,
    val priority: Int,
    /** 0 means eligible immediately. */
    val startEpochMillis: Long,
    /** 0 means no end date. */
    val endEpochMillis: Long,
    val enabled: Boolean,
    /** 0 means unlimited on this device. */
    val maxImpressionsPerDevice: Int,
)
