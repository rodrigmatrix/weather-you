package com.rodrigmatrix.weatheryou.alerts

import com.rodrigmatrix.weatheryou.domain.model.AlertSeverity
import com.rodrigmatrix.weatheryou.domain.model.LocationAlerts
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertPlanTest {

    private val now = DateTime(2026, 12, 30, 12, 0, DateTimeZone.UTC)

    private fun alert(
        id: String,
        event: String = "Storm",
        severity: String = "moderate",
        start: DateTime = now,
        end: DateTime? = now.plusHours(6),
    ) = WeatherAlert(id = id, description = event, severity = severity, eventOnsetTime = start, expireTime = end)

    private fun place(id: Int, vararg alerts: WeatherAlert) = LocationAlerts(id, "City $id", alerts.toList())

    private fun unchecked(id: Int) = LocationAlerts(id, "City $id", alerts = null)

    private fun plan(
        vararg places: LocationAlerts,
        notified: List<NotifiedAlert> = emptyList(),
        minimum: AlertSeverity = AlertSeverity.UNKNOWN,
        at: DateTime = now,
    ) = planAlertNotifications(places.toList(), notified, minimum, at)

    @Test
    fun `an alert is announced once`() {
        val first = plan(place(1, alert("a")))
        assertFalse(first.notifications.single().isSilent)
        val second = plan(place(1, alert("a")), notified = first.notified)
        assertTrue(second.notifications.isEmpty())
        assertEquals(first.notified, second.notified)
    }

    @Test
    fun `one alert for two places is one notification`() {
        val plan = plan(place(1, alert("a")), place(2, alert("a")))
        assertEquals(listOf(1, 2), plan.notifications.single().places.map { it.locationId })
    }

    @Test
    fun `a known alert that reaches another place is updated silently`() {
        val first = plan(place(1, alert("a")))
        val second = plan(place(1, alert("a")), place(-1, alert("a")), notified = first.notified)
        val update = second.notifications.single()
        assertTrue(update.isSilent)
        assertEquals(first.notifications.single().tag, update.tag)
        assertEquals(listOf(1, -1), update.places.map { it.locationId })
        assertTrue(plan(place(1, alert("a")), place(-1, alert("a")), notified = second.notified).notifications.isEmpty())
    }

    @Test
    fun `two alerts with the same name on one day both get a notification`() {
        val morning = alert("a", severity = "severe", end = now.plusHours(2))
        val evening = alert("b", start = now.plusHours(8), end = now.plusHours(11))
        val together = plan(place(1, morning, evening))
        assertEquals(2, together.notifications.map { it.tag }.distinct().size)
        val later = plan(place(1, morning, evening), notified = plan(place(1, morning)).notified)
        assertEquals("b", later.notifications.single().tag)
        assertFalse(later.notifications.single().isSilent)
        assertTrue(later.outdated.isEmpty())
    }

    @Test
    fun `an alert that gets worse under the same id makes a sound`() {
        val first = plan(place(1, alert("a")))
        val worse = plan(place(1, alert("a", severity = "extreme")), notified = first.notified)
        assertFalse(worse.notifications.single().isSilent)
    }

    @Test
    fun `an alert that lasts longer is updated silently`() {
        val first = plan(place(1, alert("a")))
        val longer = plan(place(1, alert("a", end = now.plusHours(9))), notified = first.notified)
        assertTrue(longer.notifications.single().isSilent)
    }

    @Test
    fun `a withdrawn alert loses its notification and comes back silently`() {
        val first = plan(place(1, alert("a")))
        val withdrawn = plan(place(1), notified = first.notified)
        assertEquals(listOf("a"), withdrawn.outdated)
        assertTrue(plan(place(1), notified = withdrawn.notified).outdated.isEmpty())
        assertTrue(plan(place(1, alert("a")), notified = withdrawn.notified).notifications.single().isSilent)
    }

    @Test
    fun `an update of the same event is silent and replaces it`() {
        val first = plan(place(1, alert("a")))
        val update = plan(place(1, alert("b")), notified = first.notified).notifications.single()
        assertTrue(update.isSilent)
        assertEquals(first.notifications.single().tag, update.tag)
    }

    @Test
    fun `an update that got worse or is extreme makes a sound`() {
        val first = plan(place(1, alert("a")))
        assertFalse(plan(place(1, alert("b", severity = "severe")), notified = first.notified).notifications.single().isSilent)
        val extreme = plan(place(1, alert("c", severity = "extreme")))
        assertFalse(plan(place(1, alert("d", severity = "extreme")), notified = extreme.notified).notifications.single().isSilent)
    }

    @Test
    fun `the same event on another day is new`() {
        val plan = plan(place(1, alert("a"), alert("b", start = now.plusDays(1), end = now.plusDays(2))))
        assertEquals(2, plan.notifications.size)
    }

    @Test
    fun `less serious alerts are left out until they are wanted`() {
        val places = place(1, alert("a"), alert("b", event = "Tornado", severity = "Perigo"))
        val severe = plan(places, minimum = AlertSeverity.SEVERE)
        assertEquals("b", severe.notifications.single().alert.id)
        assertEquals("a", plan(places, notified = severe.notified).notifications.single().alert.id)
    }

    @Test
    fun `alerts that ended are ignored and forgotten`() {
        val first = plan(place(1, alert("a")))
        val later = plan(place(1, alert("a")), notified = first.notified, at = now.plusHours(7))
        assertTrue(later.notifications.isEmpty())
        assertEquals(listOf("a"), later.outdated)
        val muchLater = plan(place(1), notified = later.notified, at = now.plusHours(13))
        assertTrue(muchLater.notified.isEmpty())
        assertTrue(muchLater.outdated.isEmpty())
    }

    @Test
    fun `an alert that was extended right before its end is silent`() {
        val first = plan(place(1, alert("a", end = now.plusMinutes(30))))
        val ended = plan(place(1), notified = first.notified, at = now.plusMinutes(40))
        listOf("a", "b").forEach { id ->
            val extended = place(1, alert(id, end = now.plusHours(5)))
            assertTrue(plan(extended, notified = first.notified, at = now.plusHours(1)).notifications.single().isSilent)
            assertTrue(plan(extended, notified = ended.notified, at = now.plusHours(1)).notifications.single().isSilent)
        }
    }

    @Test
    fun `a second storm after the first one ended makes a sound`() {
        val first = plan(place(1, alert("a", end = now.plusHours(1))))
        val second = place(1, alert("b", start = now.plusHours(3), end = now.plusHours(5)))
        assertFalse(plan(second, notified = first.notified, at = now.plusHours(2)).notifications.single().isSilent)
    }

    @Test
    fun `an alert is not replaced while one of its places could not be checked`() {
        val first = plan(place(1, alert("a")), place(2, alert("a")))
        val second = plan(place(1, alert("b")), unchecked(2), notified = first.notified)
        assertEquals("b", second.notifications.single().tag)
        assertTrue(second.outdated.isEmpty())
        val third = plan(place(1, alert("b")), place(2, alert("a")), notified = second.notified)
        assertTrue(third.notifications.isEmpty())
    }

    @Test
    fun `an alert that comes back does not take over the notification of its replacement`() {
        val first = plan(place(1, alert("a")))
        val replaced = plan(place(1, alert("b")), notified = first.notified)
        val both = plan(place(1, alert("a"), alert("b")), notified = replaced.notified)
        assertEquals(2, both.notified.map { it.tag }.distinct().size)
    }

    @Test
    fun `a place that was removed loses its notification`() {
        val first = plan(place(1, alert("a")), place(2, alert("b", event = "Snow")))
        val removed = plan(place(1, alert("a")), notified = first.notified)
        assertEquals(listOf("b"), removed.outdated)
        assertTrue(plan(place(1, alert("a")), notified = removed.notified).outdated.isEmpty())
    }

    @Test
    fun `a place that could not be checked keeps its history`() {
        val first = plan(place(1, alert("a")))
        val offline = plan(unchecked(1), notified = first.notified)
        assertTrue(offline.outdated.isEmpty())
        assertTrue(plan(place(1, alert("a")), notified = offline.notified).notifications.isEmpty())
    }

    @Test
    fun `an alert without an end stays known while it lasts`() {
        var notified = plan(place(1, alert("a", end = null))).notified
        repeat(5) { day ->
            val next = plan(place(1, alert("a", end = null)), notified = notified, at = now.plusDays(day + 1))
            assertTrue(next.notifications.isEmpty())
            notified = next.notified
        }
    }
}
