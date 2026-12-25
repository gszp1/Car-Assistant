package com.github.gszp1.carassistant.statistics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

private val Today = LocalDate.of(2026, 12, 25)

private fun refuel(
    daysAgo: Long,
    liters: Double,
    odometer: Int?,
    filledUp: Boolean = true,
    pricePerLiter: Double = 6.0,
) = FuelEntry(
    filledOn = Today.minusDays(daysAgo),
    liters = liters,
    pricePerLiter = pricePerLiter,
    odometer = odometer,
    filledUp = filledUp,
)

class FuelConsumptionTest {

    @Test
    fun `measures nothing from a single full tank`() {
        val statistics = listOf(refuel(daysAgo = 0, liters = 40.0, odometer = 100_000))
            .statistics(Today)

        assertNull(statistics.averageConsumption)
        assertNull(statistics.costPer100Kilometers)
    }

    @Test
    fun `measures the fuel burned between two full tanks`() {
        val statistics = listOf(
            refuel(daysAgo = 14, liters = 45.0, odometer = 100_000),
            refuel(daysAgo = 0, liters = 37.0, odometer = 100_500),
        ).statistics(Today)

        assertEquals(7.4, statistics.averageConsumption!!, 0.001)
        assertEquals(44.4, statistics.costPer100Kilometers!!, 0.001)
    }

    @Test
    fun `ignores the fuel in the tank before the first full fill`() {
        val statistics = listOf(
            refuel(daysAgo = 30, liters = 20.0, odometer = 99_000),
            refuel(daysAgo = 14, liters = 45.0, odometer = 100_000),
            refuel(daysAgo = 0, liters = 37.0, odometer = 100_500),
        ).statistics(Today)

        assertEquals(82.0 / 1_500 * 100, statistics.averageConsumption!!, 0.001)
    }

    @Test
    fun `carries a partial top-up over to the next full tank`() {
        val statistics = listOf(
            refuel(daysAgo = 20, liters = 45.0, odometer = 100_000),
            refuel(daysAgo = 10, liters = 10.0, odometer = 100_200, filledUp = false),
            refuel(daysAgo = 0, liters = 27.0, odometer = 100_500),
        ).statistics(Today)

        assertEquals(7.4, statistics.averageConsumption!!, 0.001)
    }

    @Test
    fun `averages over every measurable stretch`() {
        val statistics = listOf(
            refuel(daysAgo = 30, liters = 45.0, odometer = 100_000),
            refuel(daysAgo = 15, liters = 40.0, odometer = 100_500),
            refuel(daysAgo = 0, liters = 34.0, odometer = 101_000),
        ).statistics(Today)

        assertEquals(7.4, statistics.averageConsumption!!, 0.001)
    }

    @Test
    fun `stops measuring across a refuel with no mileage noted down`() {
        val statistics = listOf(
            refuel(daysAgo = 30, liters = 45.0, odometer = 100_000),
            refuel(daysAgo = 20, liters = 40.0, odometer = null),
            refuel(daysAgo = 10, liters = 40.0, odometer = 101_000),
            refuel(daysAgo = 0, liters = 37.0, odometer = 101_500),
        ).statistics(Today)

        // Only 101 000 → 101 500 can be accounted for; the gap in between is unknown.
        assertEquals(7.4, statistics.averageConsumption!!, 0.001)
    }

    @Test
    fun `prices each stretch with what was actually paid for it`() {
        val statistics = listOf(
            refuel(daysAgo = 14, liters = 45.0, odometer = 100_000, pricePerLiter = 6.0),
            refuel(daysAgo = 0, liters = 37.0, odometer = 100_500, pricePerLiter = 7.0),
        ).statistics(Today)

        // 37 l at 7.00 zł over 500 km.
        assertEquals(51.8, statistics.costPer100Kilometers!!, 0.001)
    }

    @Test
    fun `reads refuels as odometer readings`() {
        val entries = listOf(
            refuel(daysAgo = 14, liters = 45.0, odometer = 100_000),
            refuel(daysAgo = 7, liters = 40.0, odometer = null),
            refuel(daysAgo = 0, liters = 37.0, odometer = 100_500),
        )

        assertEquals(
            listOf(100_000, 100_500),
            entries.odometerReadings().map(OdometerReading::kilometers),
        )
    }
}
