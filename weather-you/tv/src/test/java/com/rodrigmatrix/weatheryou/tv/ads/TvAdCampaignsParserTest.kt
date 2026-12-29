package com.rodrigmatrix.weatheryou.tv.ads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TvAdCampaignsParserTest {

    @Test
    fun `parse maps all fields and converts epoch seconds to millis`() {
        val raw = """
            [
              {
                "id": "  spring_promo  ",
                "headline": "  Fresh forecast every morning  ",
                "body": "  More cities on every screen  ",
                "sponsor": "  Acme  ",
                "cta": "  Open  ",
                "placement": "  Home_Rail ",
                "action": "  OPEN_ABOUT ",
                "priority": 7,
                "startEpochSeconds": 1700000000,
                "endEpochSeconds": 1800000000,
                "enabled": true,
                "maxImpressionsPerDevice": 4,
                "unknownField": "ignored"
              }
            ]
        """.trimIndent()

        val campaigns = TvAdCampaignsParser.parse(raw)

        assertEquals(1, campaigns.size)
        val campaign = campaigns.single()
        assertEquals("spring_promo", campaign.id)
        assertEquals("Fresh forecast every morning", campaign.headline)
        assertEquals("More cities on every screen", campaign.body)
        assertEquals("Acme", campaign.sponsor)
        assertEquals("Open", campaign.ctaLabel)
        assertEquals("home_rail", campaign.placement)
        assertEquals(TvAdAction.OPEN_ABOUT, campaign.action)
        assertEquals(7, campaign.priority)
        assertEquals(1_700_000_000_000L, campaign.startEpochMillis)
        assertEquals(1_800_000_000_000L, campaign.endEpochMillis)
        assertTrue(campaign.enabled)
        assertEquals(4, campaign.maxImpressionsPerDevice)
    }

    @Test
    fun `parse uses safe defaults for missing optional fields`() {
        val campaigns = TvAdCampaignsParser.parse("""[{"id":"minimal","headline":"Minimal"}]""")

        val campaign = campaigns.single()
        assertEquals("minimal", campaign.id)
        assertEquals("Minimal", campaign.headline)
        assertEquals("", campaign.body)
        assertEquals("", campaign.sponsor)
        assertEquals("", campaign.ctaLabel)
        assertEquals(TV_AD_PLACEMENT_HOME_RAIL, campaign.placement)
        assertEquals(TvAdAction.NONE, campaign.action)
        assertEquals(0, campaign.priority)
        assertEquals(0L, campaign.startEpochMillis)
        assertEquals(0L, campaign.endEpochMillis)
        assertTrue(campaign.enabled)
        assertEquals(0, campaign.maxImpressionsPerDevice)
    }

    @Test
    fun `parse maps unknown or external actions to NONE so clicks stay in-app`() {
        val raw = """
            [
              {"id":"a","headline":"A","action":"open_url"},
              {"id":"b","headline":"B","action":"https://example.com"},
              {"id":"c","headline":"C","action":"open_play_store"},
              {"id":"d","headline":"D","action":"Open_About"}
            ]
        """.trimIndent()

        val actions = TvAdCampaignsParser.parse(raw).associate { it.id to it.action }

        assertEquals(TvAdAction.NONE, actions["a"])
        assertEquals(TvAdAction.NONE, actions["b"])
        assertEquals(TvAdAction.NONE, actions["c"])
        assertEquals(TvAdAction.OPEN_ABOUT, actions["d"])
    }

    @Test
    fun `parse skips entries without id or headline`() {
        val raw = """
            [
              {"id":"","headline":"Missing id"},
              {"id":"no_headline","headline":"   "},
              {"id":"valid","headline":"Valid"}
            ]
        """.trimIndent()

        val ids = TvAdCampaignsParser.parse(raw).map { it.id }

        assertEquals(listOf("valid"), ids)
    }

    @Test
    fun `parse deduplicates ids keeping the first entry`() {
        val raw = """
            [
              {"id":"dup","headline":"First"},
              {"id":"dup","headline":"Second"}
            ]
        """.trimIndent()

        val campaigns = TvAdCampaignsParser.parse(raw)

        assertEquals(1, campaigns.size)
        assertEquals("First", campaigns.single().headline)
    }

    @Test
    fun `parse returns empty list for blank or malformed payloads`() {
        assertTrue(TvAdCampaignsParser.parse("").isEmpty())
        assertTrue(TvAdCampaignsParser.parse("   ").isEmpty())
        assertTrue(TvAdCampaignsParser.parse("{not json").isEmpty())
        assertTrue(TvAdCampaignsParser.parse("""{"id":"object-not-array"}""").isEmpty())
        assertTrue(TvAdCampaignsParser.parse("null").isEmpty())
    }

    @Test
    fun `parse clamps negative counters and disables entries when requested`() {
        val raw = """
            [
              {
                "id":"clamped",
                "headline":"Clamped",
                "startEpochSeconds":-5,
                "endEpochSeconds":-9,
                "maxImpressionsPerDevice":-2,
                "enabled":false
              }
            ]
        """.trimIndent()

        val campaign = TvAdCampaignsParser.parse(raw).single()

        assertEquals(0L, campaign.startEpochMillis)
        assertEquals(0L, campaign.endEpochMillis)
        assertEquals(0, campaign.maxImpressionsPerDevice)
        assertFalse(campaign.enabled)
    }
}
