package com.rodrigmatrix.weatheryou.tv.ads

/** Persisted per-device ad state used to decide whether a campaign may be shown. */
data class TvAdState(
    val dismissedCampaignIds: Set<String> = emptySet(),
    val impressionCounts: Map<String, Int> = emptyMap(),
    /** No ad is shown at all until this timestamp. */
    val snoozedUntilMillis: Long = 0L,
)

object TvAdSelector {

    /**
     * Returns the campaign that should be shown for [placement] right now, or null.
     *
     * Ordering: highest priority first, then fewest impressions on this device, then id for a
     * stable result. Dismissing a campaign hides it permanently; the repository additionally
     * snoozes all ads briefly so the next campaign does not replace a dismissed card instantly.
     */
    fun select(
        campaigns: List<TvAdCampaign>,
        placement: String,
        state: TvAdState,
        nowMillis: Long,
    ): TvAdCampaign? {
        if (state.snoozedUntilMillis > nowMillis) return null
        return campaigns
            .asSequence()
            .filter { it.enabled }
            .filter { it.placement.equals(placement, ignoreCase = true) }
            .filter { it.id !in state.dismissedCampaignIds }
            .filter { it.startEpochMillis <= 0L || nowMillis >= it.startEpochMillis }
            .filter { it.endEpochMillis <= 0L || nowMillis < it.endEpochMillis }
            .filter { campaign ->
                val maxImpressions = campaign.maxImpressionsPerDevice
                maxImpressions <= 0 || (state.impressionCounts[campaign.id] ?: 0) < maxImpressions
            }
            .sortedWith(
                compareByDescending<TvAdCampaign> { it.priority }
                    .thenBy { state.impressionCounts[it.id] ?: 0 }
                    .thenBy { it.id },
            )
            .firstOrNull()
    }
}
