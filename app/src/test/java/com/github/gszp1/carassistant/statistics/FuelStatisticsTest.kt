package com.github.gszp1.carassistant.statistics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

private val Today = LocalDate.of(2026, 12, 25)

private fun entry(
    daysAgo: Long,
    liters: Double,
    pricePerLiter: Double,
) = FuelEntry(
    filledOn = Today.minusDays(daysAgo),
    liters = liters,
    pricePerLiter = pricePerLiter,
)

class FuelStatisticsTest {

    @Test
    fun `reports nothing for an empty log`() {
        val statistics = emptyList<FuelEntry>().statistics(Today)

        assertEquals(0, statistics.refuelCount)
        assertEquals(0.0, statistics.totalCost, 0.0)
        assertNull(statistics.averagePricePerLiter)
        assertNull(statistics.daysSinceLastRefuel)
    }

    @Test
    fun `adds up litres, cost and the number of refuellings`() {
        val statistics = listOf(
            entry(daysAgo = 10, liters = 40.0, pricePerLiter = 6.0),
            entry(daysAgo = 3, liters = 20.0, pricePerLiter = 6.5),
        ).statistics(Today)

        assertEquals(2, statistics.refuelCount)
        assertEquals(60.0, statistics.totalLiters, 0.001)
        assertEquals(370.0, statistics.totalCost, 0.001)
    }

    @Test
    fun `weights the average price by the litres bought`() {
        val statistics = listOf(
            entry(daysAgo = 10, liters = 40.0, pricePerLiter = 6.0),
            entry(daysAgo = 3, liters = 10.0, pricePerLiter = 7.0),
        ).statistics(Today)

        assertEquals(6.2, statistics.averagePricePerLiter!!, 0.001)
    }

    @Test
    fun `counts the days from the most recent refuelling`() {
        val statistics = listOf(
            entry(daysAgo = 3, liters = 20.0, pricePerLiter = 6.5),
            entry(daysAgo = 17, liters = 40.0, pricePerLiter = 6.0),
        ).statistics(Today)

        assertEquals(3L, statistics.daysSinceLastRefuel)
    }

    @Test
    fun `counts no days for a refuelling made today`() {
        val statistics = listOf(entry(daysAgo = 0, liters = 20.0, pricePerLiter = 6.5))
            .statistics(Today)

        assertEquals(0L, statistics.daysSinceLastRefuel)
    }

    @Test
    fun `keeps the day count at zero for an entry dated ahead of today`() {
        val statistics = listOf(entry(daysAgo = -2, liters = 20.0, pricePerLiter = 6.5))
            .statistics(Today)

        assertEquals(0L, statistics.daysSinceLastRefuel)
    }
}
