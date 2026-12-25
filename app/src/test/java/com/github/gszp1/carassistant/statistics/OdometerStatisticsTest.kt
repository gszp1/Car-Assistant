package com.github.gszp1.carassistant.statistics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

private val ReadOn = LocalDate.of(2026, 12, 25)

private fun reading(daysAgo: Long, kilometers: Int) = OdometerReading(
    readOn = ReadOn.minusDays(daysAgo),
    kilometers = kilometers,
)

class OdometerStatisticsTest {

    @Test
    fun `reports nothing for an empty log`() {
        val odometer = emptyList<OdometerReading>().odometerStatistics()

        assertEquals(0, odometer.readingCount)
        assertNull(odometer.currentKilometers)
        assertNull(odometer.distanceLogged)
        assertNull(odometer.averagePerDay)
    }

    @Test
    fun `knows the mileage but no distance from a single reading`() {
        val odometer = listOf(reading(daysAgo = 0, kilometers = 184_320)).odometerStatistics()

        assertEquals(1, odometer.readingCount)
        assertEquals(184_320, odometer.currentKilometers)
        assertNull(odometer.distanceLogged)
        assertNull(odometer.sinceLastReading)
        assertNull(odometer.averagePerDay)
    }

    @Test
    fun `measures the distance between the first and the last reading`() {
        val odometer = listOf(
            reading(daysAgo = 100, kilometers = 176_840),
            reading(daysAgo = 30, kilometers = 183_084),
            reading(daysAgo = 0, kilometers = 184_320),
        ).odometerStatistics()

        assertEquals(184_320, odometer.currentKilometers)
        assertEquals(7_480, odometer.distanceLogged)
        assertEquals(1_236, odometer.sinceLastReading)
    }

    @Test
    fun `averages the distance over the days that were logged`() {
        val odometer = listOf(
            reading(daysAgo = 10, kilometers = 100_000),
            reading(daysAgo = 0, kilometers = 100_500),
        ).odometerStatistics()

        assertEquals(50.0, odometer.averagePerDay!!, 0.001)
    }

    @Test
    fun `averages nothing when every reading was taken on the same day`() {
        val odometer = listOf(
            reading(daysAgo = 0, kilometers = 100_000),
            reading(daysAgo = 0, kilometers = 100_040),
        ).odometerStatistics()

        assertEquals(40, odometer.distanceLogged)
        assertNull(odometer.averagePerDay)
    }

    @Test
    fun `orders readings by day before measuring, whatever order they arrive in`() {
        val odometer = listOf(
            reading(daysAgo = 0, kilometers = 184_320),
            reading(daysAgo = 100, kilometers = 176_840),
            reading(daysAgo = 30, kilometers = 183_084),
        ).odometerStatistics()

        assertEquals(184_320, odometer.currentKilometers)
        assertEquals(1_236, odometer.sinceLastReading)
    }
}
