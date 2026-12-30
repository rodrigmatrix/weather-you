package com.rodrigmatrix.weatheryou.tv.ads

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Parses the Remote Config `tv_ad_campaigns` JSON array.
 *
 * Expected shape:
 * ```json
 * [
 *   {
 *     "id": "plus_launch",
 *     "headline": "Get more from every forecast",
 *     "body": "More cities, synced across phone, TV and Wear OS.",
 *     "sponsor": "Weather You",
 *     "cta": "See Weather You Plus",
 *     "placement": "home_rail",
 *     "action": "open_about",
 *     "priority": 10,
 *     "startEpochSeconds": 0,
 *     "endEpochSeconds": 0,
 *     "enabled": true,
 *     "maxImpressionsPerDevice": 0
 *   }
 * ]
 * ```
 *
 * Unknown fields are ignored and malformed payloads return an empty list so a bad Remote Config
 * value can never break the TV home screen. Entries without an `id` or `headline` are skipped.
 */
object TvAdCampaignsParser {

    // 2100-01-01T00:00:00Z, keeps second -> millis conversion far from overflow.
    private const val MAX_EPOCH_SECONDS = 4_102_444_800L

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    fun parse(raw: String): List<TvAdCampaign> {
        if (raw.isBlank()) return emptyList()
        val entries = runCatching { json.decodeFromString<List<TvAdCampaignDto>>(raw) }
            .getOrDefault(emptyList())
        return entries.mapNotNull { it.toCampaign() }.distinctBy { it.id }
    }

    @Serializable
    private data class TvAdCampaignDto(
        val id: String = "",
        val headline: String = "",
        val body: String = "",
        val sponsor: String = "",
        val cta: String = "",
        val placement: String = TV_AD_PLACEMENT_HOME_RAIL,
        val action: String = "",
        val priority: Int = 0,
        val startEpochSeconds: Long = 0L,
        val endEpochSeconds: Long = 0L,
        val enabled: Boolean = true,
        val maxImpressionsPerDevice: Int = 0,
    ) {
        fun toCampaign(): TvAdCampaign? {
            val normalizedId = id.trim()
            val normalizedHeadline = headline.trim()
            if (normalizedId.isEmpty() || normalizedHeadline.isEmpty()) return null
            return TvAdCampaign(
                id = normalizedId,
                headline = normalizedHeadline,
                body = body.trim(),
                sponsor = sponsor.trim(),
                ctaLabel = cta.trim(),
                placement = placement.trim().lowercase().ifEmpty { TV_AD_PLACEMENT_HOME_RAIL },
                action = TvAdAction.fromRemote(action),
                priority = priority,
                startEpochMillis = startEpochSeconds.coerceIn(0L, MAX_EPOCH_SECONDS) * 1_000L,
                endEpochMillis = endEpochSeconds.coerceIn(0L, MAX_EPOCH_SECONDS) * 1_000L,
                enabled = enabled,
                maxImpressionsPerDevice = maxImpressionsPerDevice.coerceAtLeast(0),
            )
        }
    }
}
