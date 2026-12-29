package com.rodrigmatrix.weatheryou.tv.ads

import com.rodrigmatrix.weatheryou.data.remote.remoteconfig.WeatherYouRemoteConfigKeys
import com.rodrigmatrix.weatheryou.domain.repository.RemoteConfigRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TvAdRepositoryTest {

    private class FakeRemoteConfigRepository : RemoteConfigRepository {
        val strings = mutableMapOf<String, String>()
        val booleans = mutableMapOf<String, Boolean>()
        override fun getString(key: String): String = strings[key].orEmpty()
        override fun getLong(key: String): Long = 0L
        override fun getBoolean(key: String): Boolean = booleans[key] ?: false
    }

    private class FakeTvAdStateStore : TvAdStateStore {
        var state = TvAdState()
        override fun readState(): TvAdState = state
        override fun dismiss(campaignId: String, snoozeUntilMillis: Long) {
            state = state.copy(
                dismissedCampaignIds = state.dismissedCampaignIds + campaignId,
                snoozedUntilMillis = maxOf(snoozeUntilMillis, state.snoozedUntilMillis),
            )
        }

        override fun recordImpression(campaignId: String) {
            val current = state.impressionCounts[campaignId] ?: 0
            state = state.copy(
                impressionCounts = state.impressionCounts + (campaignId to current + 1),
            )
        }
    }

    private val remote = FakeRemoteConfigRepository()
    private val store = FakeTvAdStateStore()
    private var now = 1_700_000_000_000L

    private fun repository(debugPreviewEnabled: Boolean = false) = TvAdRepository(
        remoteConfigRepository = remote,
        stateStore = store,
        debugPreviewEnabled = debugPreviewEnabled,
        clock = { now },
    )

    private fun enableRemoteCampaigns(json: String) {
        remote.booleans[WeatherYouRemoteConfigKeys.TV_SHOW_ADS] = true
        remote.strings[WeatherYouRemoteConfigKeys.TV_AD_CAMPAIGNS] = json
    }

    @Test
    fun `remote campaigns stay hidden while the kill switch is off in release`() {
        remote.strings[WeatherYouRemoteConfigKeys.TV_AD_CAMPAIGNS] =
            """[{"id":"remote","headline":"Remote","action":"open_about"}]"""

        assertNull(repository(debugPreviewEnabled = false).loadCampaign())
    }

    @Test
    fun `debug preview shows the built-in sample when remote has no campaigns`() {
        val campaign = repository(debugPreviewEnabled = true).loadCampaign()

        assertEquals("debug_preview_sample", campaign?.id)
        assertEquals(TvAdAction.OPEN_ABOUT, campaign?.action)
        assertEquals(TV_AD_PLACEMENT_HOME_RAIL, campaign?.placement)
    }

    @Test
    fun `remote campaigns replace the debug sample`() {
        enableRemoteCampaigns("""[{"id":"remote","headline":"Remote","priority":5}]""")

        val campaign = repository(debugPreviewEnabled = true).loadCampaign()

        assertEquals("remote", campaign?.id)
    }

    @Test
    fun `debug falls back to the sample when remote campaigns are blank or malformed`() {
        enableRemoteCampaigns("")
        assertEquals("debug_preview_sample", repository(debugPreviewEnabled = true).loadCampaign()?.id)

        enableRemoteCampaigns("{broken")
        assertEquals("debug_preview_sample", repository(debugPreviewEnabled = true).loadCampaign()?.id)
    }

    @Test
    fun `release returns null when remote campaigns are blank or malformed`() {
        enableRemoteCampaigns("")
        assertNull(repository(debugPreviewEnabled = false).loadCampaign())

        enableRemoteCampaigns("{broken")
        assertNull(repository(debugPreviewEnabled = false).loadCampaign())
    }

    @Test
    fun `remote campaigns with another placement do not fall back to the debug sample`() {
        enableRemoteCampaigns("""[{"id":"elsewhere","headline":"Elsewhere","placement":"details_pane"}]""")

        assertNull(repository(debugPreviewEnabled = true).loadCampaign())
        assertEquals(
            "elsewhere",
            repository(debugPreviewEnabled = true).loadCampaign("details_pane")?.id,
        )
    }

    @Test
    fun `recorded impressions count toward the per-device limit`() {
        enableRemoteCampaigns(
            """[{"id":"capped","headline":"Capped","maxImpressionsPerDevice":1}]""",
        )
        val repository = repository()

        val first = repository.loadCampaign()
        assertEquals("capped", first?.id)

        repository.recordImpression(first!!)

        assertNull(repository.loadCampaign())
        assertEquals(mapOf("capped" to 1), store.state.impressionCounts)
    }

    @Test
    fun `dismissing snoozes all ads for 24 hours then shows the next campaign`() {
        enableRemoteCampaigns(
            """
            [
              {"id":"first","headline":"First","priority":10},
              {"id":"second","headline":"Second","priority":1}
            ]
            """.trimIndent(),
        )
        val repository = repository()

        val first = repository.loadCampaign()
        assertEquals("first", first?.id)

        repository.dismiss(first!!)
        assertEquals(now + TvAdRepository.DEFAULT_SNOOZE_DURATION_MILLIS, store.state.snoozedUntilMillis)

        now += 60 * 60 * 1000L
        assertNull(repository.loadCampaign())

        now += TvAdRepository.DEFAULT_SNOOZE_DURATION_MILLIS
        assertEquals("second", repository.loadCampaign()?.id)
        assertEquals(setOf("first"), store.state.dismissedCampaignIds)
    }

    @Test
    fun `a dismissed campaign never returns after the snooze expires`() {
        enableRemoteCampaigns("""[{"id":"only","headline":"Only"}]""")
        val repository = repository()

        repository.dismiss(repository.loadCampaign()!!)
        now += TvAdRepository.DEFAULT_SNOOZE_DURATION_MILLIS

        assertNull(repository.loadCampaign())
    }

    @Test
    fun `remote campaign time windows follow the repository clock`() {
        now = 1_700_000_000_000L
        enableRemoteCampaigns(
            """
            [
              {
                "id":"scheduled",
                "headline":"Scheduled",
                "startEpochSeconds": 1700000100,
                "endEpochSeconds": 1700000200
              }
            ]
            """.trimIndent(),
        )
        val repository = repository()

        assertNull(repository.loadCampaign())

        now = 1_700_000_150_000L
        assertEquals("scheduled", repository.loadCampaign()?.id)

        now = 1_700_000_200_000L
        assertNull(repository.loadCampaign())
    }
}
