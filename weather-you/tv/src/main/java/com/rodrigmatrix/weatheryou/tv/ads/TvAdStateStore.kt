package com.rodrigmatrix.weatheryou.tv.ads

import android.content.Context

interface TvAdStateStore {
    fun readState(): TvAdState
    fun dismiss(campaignId: String, snoozeUntilMillis: Long)
    fun recordImpression(campaignId: String)
}

class SharedPreferencesTvAdStateStore(context: Context) : TvAdStateStore {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun readState(): TvAdState {
        val dismissed = prefs.getStringSet(KEY_DISMISSED_IDS, emptySet())
            .orEmpty()
            .toSet()
        val impressions = buildMap {
            prefs.all.forEach { (key, value) ->
                if (key.startsWith(KEY_IMPRESSION_PREFIX) && value is Int) {
                    put(key.removePrefix(KEY_IMPRESSION_PREFIX), value)
                }
            }
        }
        return TvAdState(
            dismissedCampaignIds = dismissed,
            impressionCounts = impressions,
            snoozedUntilMillis = prefs.getLong(KEY_SNOOZED_UNTIL, 0L),
        )
    }

    override fun dismiss(campaignId: String, snoozeUntilMillis: Long) {
        val dismissed = prefs.getStringSet(KEY_DISMISSED_IDS, emptySet())
            .orEmpty()
            .toMutableSet()
            .apply { add(campaignId) }
        prefs.edit()
            .putStringSet(KEY_DISMISSED_IDS, dismissed)
            .putLong(
                KEY_SNOOZED_UNTIL,
                maxOf(snoozeUntilMillis, prefs.getLong(KEY_SNOOZED_UNTIL, 0L)),
            )
            .apply()
    }

    override fun recordImpression(campaignId: String) {
        val key = KEY_IMPRESSION_PREFIX + campaignId
        prefs.edit()
            .putInt(key, prefs.getInt(key, 0) + 1)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "tv_ad_state"
        const val KEY_DISMISSED_IDS = "dismissed_campaign_ids"
        const val KEY_SNOOZED_UNTIL = "snoozed_until_millis"
        const val KEY_IMPRESSION_PREFIX = "impressions_"
    }
}
