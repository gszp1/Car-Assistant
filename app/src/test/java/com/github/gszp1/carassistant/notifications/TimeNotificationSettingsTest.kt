package com.github.gszp1.carassistant.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class TimeNotificationSettingsTest {

    private val date = LocalDate.of(2026, 12, 24)
    private val time = LocalTime.of(7, 30)

    @Test
    fun `both the date and the time are required`() {
        val settings = TimeNotificationSettings()
        assertFalse(settings.isComplete)

        settings.date = date
        assertFalse(settings.isComplete)

        settings.time = time
        assertTrue(settings.isComplete)
    }

    @Test
    fun `the due moment joins both parameters`() {
        val settings = TimeNotificationSettings()
        assertNull(settings.dueAt)

        settings.date = date
        settings.time = time
        assertEquals(LocalDateTime.of(2026, 12, 24, 7, 30), settings.dueAt)
    }
}
