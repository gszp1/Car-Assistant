package com.github.gszp1.carassistant.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MileageNotificationSettingsTest {

    @Test
    fun `the interval counts from the mileage the car is on now`() {
        val settings = MileageNotificationSettings(currentKilometers = 184_320)
        settings.interval = "10000"

        assertEquals(194_320, settings.dueKilometers)
        assertTrue(settings.isComplete)
    }

    @Test
    fun `an interval typed with grouping spaces still reads`() {
        val settings = MileageNotificationSettings(currentKilometers = 184_320)
        settings.interval = "10 000"

        assertEquals(194_320, settings.dueKilometers)
    }

    @Test
    fun `there is nothing to count from before the first odometer reading`() {
        val settings = MileageNotificationSettings(currentKilometers = null)
        settings.interval = "10000"

        assertNull(settings.dueKilometers)
        assertFalse(settings.isComplete)
    }

    @Test
    fun `asks for an interval rather than blaming a missing odometer reading`() {
        val settings = MileageNotificationSettings(currentKilometers = 184_320)

        assertEquals(NoIntervalMessage, settings.hint())

        settings.interval = "10000"
        assertEquals("Due at 194,320 km", settings.hint())
    }

    @Test
    fun `asks for an odometer reading when the car has none on record`() {
        val settings = MileageNotificationSettings(currentKilometers = null)
        settings.interval = "10000"

        assertEquals(NoMileageMessage, settings.hint())
    }

    @Test
    fun `an interval is required and has to move the car somewhere`() {
        val settings = MileageNotificationSettings(currentKilometers = 184_320)
        assertFalse(settings.isComplete)

        settings.interval = "0"
        assertFalse(settings.isComplete)

        settings.interval = "abc"
        assertFalse(settings.isComplete)

        settings.interval = "5000"
        assertTrue(settings.isComplete)
    }
}
