package com.rodrigmatrix.weatheryou.domain.analytics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Firebase silently drops what breaks these rules, so a mistake would only show as missing data. */
class AnalyticsNamesTest {

    private val events = constants(AnalyticsEvent)
    private val params = constants(AnalyticsParam)
    private val userProperties = constants(UserProperty)

    @Test
    fun `names are valid and unique`() {
        listOf(events, params, userProperties).forEach { names ->
            assertTrue(names.isNotEmpty())
            assertEquals(names.size, names.toSet().size)
            names.forEach { name ->
                assertTrue(name, name.matches(Regex("[a-z][a-z0-9_]*")))
                assertTrue(name, RESERVED_PREFIXES.none(name::startsWith))
            }
        }
    }

    @Test
    fun `names fit the length limits`() {
        (events + params).forEach { assertTrue(it, it.length <= 40) }
        userProperties.forEach { assertTrue(it, it.length <= 24) }
    }

    @Test
    fun `events do not use a name Firebase logs by itself`() {
        assertEquals(emptyList<String>(), events.filter { it in RESERVED_EVENTS })
    }

    @Test
    fun `there are fewer user properties than Firebase keeps`() = assertTrue(userProperties.size <= 25)

    private fun constants(names: Any): List<String> =
        names.javaClass.fields.mapNotNull { it.get(null) as? String }

    private companion object {
        val RESERVED_PREFIXES = listOf("firebase_", "google_", "ga_")
        val RESERVED_EVENTS = setOf(
            "ad_activeview", "ad_click", "ad_exposure", "ad_impression", "ad_query", "ad_reward",
            "adunit_exposure", "app_background", "app_clear_data", "app_exception", "app_remove",
            "app_store_refund", "app_store_subscription_cancel", "app_store_subscription_convert",
            "app_store_subscription_renew", "app_update", "app_upgrade", "error", "first_open",
            "in_app_purchase", "notification_dismiss", "notification_foreground", "notification_open",
            "notification_receive", "os_update", "session_start", "user_engagement",
        )
    }
}
