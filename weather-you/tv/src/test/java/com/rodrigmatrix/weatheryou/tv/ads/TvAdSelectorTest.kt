package com.rodrigmatrix.weatheryou.tv.ads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TvAdSelectorTest {

    private val now = 1_700_000_000_000L

    private fun campaign(
        id: String,
        placement: String = TV_AD_PLACEMENT_HOME_RAIL,
        priority: Int = 0,
        enabled: Boolean = true,
        startEpochMillis: Long = 0L,
        endEpochMillis: Long = 0L,
        maxImpressionsPerDevice: Int = 0,
    ) = TvAdCampaign(
        id = id,
        headline = "Headline $id",
        body = "",
        sponsor = "",
        ctaLabel = "",
        placement = placement,
        action = TvAdAction.OPEN_ABOUT,
        priority = priority,
        startEpochMillis = startEpochMillis,
        endEpochMillis = endEpochMillis,
        enabled = enabled,
        maxImpressionsPerDevice = maxImpressionsPerDevice,
    )

    @Test
    fun `select picks the highest priority eligible campaign`() {
        val campaigns = listOf(
            campaign("low", priority = 1),
            campaign("high", priority = 10),
            campaign("mid", priority = 5),
        )

        val selected = TvAdSelector.select(campaigns, TV_AD_PLACEMENT_HOME_RAIL, TvAdState(), now)

        assertEquals("high", selected?.id)
    }

    @Test
    fun `select skips disabled campaigns and other placements`() {
        val campaigns = listOf(
            campaign("disabled", enabled = false, priority = 100),
            campaign("other_placement", placement = "details_pane", priority = 100),
            campaign("valid", priority = 1),
        )

        val selected = TvAdSelector.select(campaigns, TV_AD_PLACEMENT_HOME_RAIL, TvAdState(), now)

        assertEquals("valid", selected?.id)
    }

    @Test
    fun `select skips dismissed campaigns`() {
        val campaigns = listOf(
            campaign("dismissed", priority = 10),
            campaign("next", priority = 1),
        )
        val state = TvAdState(dismissedCampaignIds = setOf("dismissed"))

        val selected = TvAdSelector.select(campaigns, TV_AD_PLACEMENT_HOME_RAIL, state, now)

        assertEquals("next", selected?.id)
    }

    @Test
    fun `select respects start and end windows`() {
        val campaigns = listOf(campaign("windowed", startEpochMillis = now + 1_000L, endEpochMillis = now + 5_000L))

        assertNull(TvAdSelector.select(campaigns, TV_AD_PLACEMENT_HOME_RAIL, TvAdState(), now))
        assertEquals(
            "windowed",
            TvAdSelector.select(campaigns, TV_AD_PLACEMENT_HOME_RAIL, TvAdState(), now + 1_000L)?.id,
        )
        assertEquals(
            "windowed",
            TvAdSelector.select(campaigns, TV_AD_PLACEMENT_HOME_RAIL, TvAdState(), now + 4_999L)?.id,
        )
        assertNull(TvAdSelector.select(campaigns, TV_AD_PLACEMENT_HOME_RAIL, TvAdState(), now + 5_000L))
    }

    @Test
    fun `select respects max impressions per device`() {
        val campaigns = listOf(campaign("capped", maxImpressionsPerDevice = 2))

        assertNull(
            TvAdSelector.select(
                campaigns,
                TV_AD_PLACEMENT_HOME_RAIL,
                TvAdState(impressionCounts = mapOf("capped" to 2)),
                now,
            ),
        )
        assertEquals(
            "capped",
            TvAdSelector.select(
                campaigns,
                TV_AD_PLACEMENT_HOME_RAIL,
                TvAdState(impressionCounts = mapOf("capped" to 1)),
                now,
            )?.id,
        )
    }

    @Test
    fun `select rotates equal priority campaigns by fewest impressions then id`() {
        val campaigns = listOf(campaign("b"), campaign("a"))

        assertEquals(
            "a",
            TvAdSelector.select(campaigns, TV_AD_PLACEMENT_HOME_RAIL, TvAdState(), now)?.id,
        )
        assertEquals(
            "b",
            TvAdSelector.select(
                campaigns,
                TV_AD_PLACEMENT_HOME_RAIL,
                TvAdState(impressionCounts = mapOf("a" to 1, "b" to 0)),
                now,
            )?.id,
        )
    }

    @Test
    fun `select returns null while snoozed and resumes when the snooze expires`() {
        val campaigns = listOf(campaign("a"))

        assertNull(
            TvAdSelector.select(
                campaigns,
                TV_AD_PLACEMENT_HOME_RAIL,
                TvAdState(snoozedUntilMillis = now + 1_000L),
                now,
            ),
        )
        assertNull(
            TvAdSelector.select(
                campaigns,
                TV_AD_PLACEMENT_HOME_RAIL,
                TvAdState(snoozedUntilMillis = now + 1_000L),
                now + 999L,
            ),
        )
        assertEquals(
            "a",
            TvAdSelector.select(
                campaigns,
                TV_AD_PLACEMENT_HOME_RAIL,
                TvAdState(snoozedUntilMillis = now + 1_000L),
                now + 1_000L,
            )?.id,
        )
    }

    @Test
    fun `select returns null when nothing is eligible`() {
        assertNull(TvAdSelector.select(emptyList(), TV_AD_PLACEMENT_HOME_RAIL, TvAdState(), now))
        assertNull(
            TvAdSelector.select(
                listOf(campaign("off", enabled = false)),
                TV_AD_PLACEMENT_HOME_RAIL,
                TvAdState(),
                now,
            ),
        )
    }
}
