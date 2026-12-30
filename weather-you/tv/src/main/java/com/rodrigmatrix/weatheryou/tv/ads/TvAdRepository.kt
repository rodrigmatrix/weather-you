package com.rodrigmatrix.weatheryou.tv.ads

import com.rodrigmatrix.weatheryou.data.remote.remoteconfig.WeatherYouRemoteConfigKeys
import com.rodrigmatrix.weatheryou.domain.repository.RemoteConfigRepository

/**
 * Resolves the TV ad campaign that should be displayed right now.
 *
 * Remote campaigns are only read when [WeatherYouRemoteConfigKeys.TV_SHOW_ADS] is `true`.
 * Debug builds fall back to a built-in sample campaign when Remote Config provides none, mirroring
 * how the phone native ad card shows test ads in debug builds. Release builds never show sample
 * content.
 */
class TvAdRepository(
    private val remoteConfigRepository: RemoteConfigRepository,
    private val stateStore: TvAdStateStore,
    private val debugPreviewEnabled: Boolean,
    private val snoozeDurationMillis: Long = DEFAULT_SNOOZE_DURATION_MILLIS,
    private val clock: () -> Long = System::currentTimeMillis,
) {

    fun loadCampaign(placement: String = TV_AD_PLACEMENT_HOME_RAIL): TvAdCampaign? {
        val remoteEnabled = remoteConfigRepository.getBoolean(WeatherYouRemoteConfigKeys.TV_SHOW_ADS)
        val remoteCampaigns = if (remoteEnabled) {
            TvAdCampaignsParser.parse(
                remoteConfigRepository.getString(WeatherYouRemoteConfigKeys.TV_AD_CAMPAIGNS),
            )
        } else {
            emptyList()
        }
        val campaigns = if (remoteCampaigns.isEmpty() && debugPreviewEnabled) {
            TvAdCampaignsParser.parse(DEBUG_SAMPLE_CAMPAIGN_JSON)
        } else {
            remoteCampaigns
        }
        return TvAdSelector.select(
            campaigns = campaigns,
            placement = placement,
            state = stateStore.readState(),
            nowMillis = clock(),
        )
    }

    fun recordImpression(campaign: TvAdCampaign) {
        stateStore.recordImpression(campaign.id)
    }

    fun dismiss(campaign: TvAdCampaign) {
        stateStore.dismiss(
            campaignId = campaign.id,
            snoozeUntilMillis = clock() + snoozeDurationMillis,
        )
    }

    companion object {
        const val DEFAULT_SNOOZE_DURATION_MILLIS: Long = 24L * 60L * 60L * 1000L

        val DEBUG_SAMPLE_CAMPAIGN_JSON = """
            [
              {
                "id": "debug_preview_sample",
                "headline": "Your brand here on Weather You TV",
                "body": "Debug preview of the TV ad slot. Configure campaigns remotely with the tv_ad_campaigns parameter.",
                "sponsor": "Weather You Demo",
                "cta": "See Weather You Plus",
                "placement": "home_rail",
                "action": "open_about",
                "priority": 0,
                "enabled": true
              }
            ]
        """.trimIndent()
    }
}
