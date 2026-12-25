package com.github.gszp1.carassistant.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

private val Today = LocalDate.of(2026, 12, 25)
private val LastInspection = LocalDate.of(2026, 4, 2)

class ServiceIntervalNotificationSettingsTest {

    @Test
    fun `counts the interval from the last inspection on record`() {
        val settings = ServiceIntervalNotificationSettings(LastInspection) { Today }
        settings.months = "12"

        assertEquals(LocalDate.of(2027, 4, 2), settings.dueOn)
        assertTrue(settings.isComplete)
    }

    @Test
    fun `counts from today when no inspection was ever logged`() {
        val settings = ServiceIntervalNotificationSettings(lastInspection = null) { Today }
        settings.months = "12"

        assertEquals(LocalDate.of(2027, 12, 25), settings.dueOn)
    }

    @Test
    fun `lands on a day that exists when the month is shorter`() {
        val settings = ServiceIntervalNotificationSettings(LocalDate.of(2026, 8, 31)) { Today }
        settings.months = "6"

        assertEquals(LocalDate.of(2027, 2, 28), settings.dueOn)
    }

    @Test
    fun `works out a day that already went by, so an overdue inspection is not lost`() {
        val settings = ServiceIntervalNotificationSettings(LastInspection) { Today }
        settings.months = "6"

        assertEquals(LocalDate.of(2026, 10, 2), settings.dueOn)
    }

    @Test
    fun `an interval is required`() {
        val settings = ServiceIntervalNotificationSettings(LastInspection) { Today }
        assertFalse(settings.isComplete)
        assertNull(settings.dueOn)

        settings.months = "0"
        assertFalse(settings.isComplete)

        settings.months = "18"
        assertTrue(settings.isComplete)
    }
}
