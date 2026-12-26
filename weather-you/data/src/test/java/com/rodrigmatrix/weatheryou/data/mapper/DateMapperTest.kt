package com.rodrigmatrix.weatheryou.data.mapper

import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class DateMapperTest {

    private val originalZone = DateTimeZone.getDefault()

    @Before
    fun setUp() {
        DateTimeZone.setDefault(DateTimeZone.forID("America/Sao_Paulo"))
    }

    @After
    fun tearDown() {
        DateTimeZone.setDefault(originalZone)
    }

    @Test
    fun `midnight in a city west of the device stays on the same day`() {
        val stored = DateTime(2026, 12, 26, 0, 0, DateTimeZone.forID("America/New_York")).toEntityString()

        val restored = stored.toDateTime("America/New_York")

        assertEquals("2026-12-26 00:00:00", restored.toEntityString())
        assertEquals(6, restored.dayOfWeek)
    }

    @Test
    fun `round trip keeps the instant for zones on both sides of the device`() {
        listOf("America/Los_Angeles", "America/Sao_Paulo", "Asia/Tokyo", "Asia/Kolkata").forEach { id ->
            val original = DateTime(2026, 12, 26, 21, 30, DateTimeZone.forID(id))

            assertEquals(id, original.millis, original.toEntityString().toDateTime(id).millis)
        }
    }

    @Test
    fun `blank or unknown zone falls back to the device zone`() {
        listOf("", "Not/AZone").forEach { id ->
            val restored = "2026-12-26 10:00:00".toDateTime(id)

            assertEquals("2026-12-26 10:00:00", restored.toEntityString())
            assertEquals(DateTimeZone.getDefault(), restored.zone)
            assertEquals(DateTimeZone.getDefault(), id.getCurrentTime().zone)
            assertNull(id.toDateTimeZoneOrNull())
        }
    }

    @Test
    fun `midnight skipped by daylight saving moves to the next hour`() {
        val restored = "2018-11-04 00:00:00".toDateTime("America/Sao_Paulo")

        assertEquals("2018-11-04 01:00:00", restored.toEntityString())
    }
}
