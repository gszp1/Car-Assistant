package com.github.gszp1.carassistant.statistics

import androidx.compose.runtime.Immutable
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private const val KilometersPerMeasure = 100.0

@Immutable
data class FuelStatistics(
    val refuelCount: Int,
    val totalLiters: Double,
    val totalCost: Double,
    val averagePricePerLiter: Double?,
    val daysSinceLastRefuel: Long?,
    val averageConsumption: Double?,
    val costPer100Kilometers: Double?,
) {
    companion object {
        val Empty = FuelStatistics(
            refuelCount = 0,
            totalLiters = 0.0,
            totalCost = 0.0,
            averagePricePerLiter = null,
            daysSinceLastRefuel = null,
            averageConsumption = null,
            costPer100Kilometers = null,
        )
    }
}

fun List<FuelEntry>.statistics(today: LocalDate = LocalDate.now()): FuelStatistics {
    if (isEmpty()) return FuelStatistics.Empty

    val totalLiters = sumOf(FuelEntry::liters)
    val totalCost = sumOf(FuelEntry::cost)
    val burned = tankToTank()

    return FuelStatistics(
        refuelCount = size,
        totalLiters = totalLiters,
        totalCost = totalCost,
        averagePricePerLiter = if (totalLiters > 0.0) totalCost / totalLiters else null,
        daysSinceLastRefuel = daysSinceLastRefuel(today),
        averageConsumption = burned?.let { it.liters / it.kilometers * KilometersPerMeasure },
        costPer100Kilometers = burned?.let { it.cost / it.kilometers * KilometersPerMeasure },
    )
}

private class BurnedFuel(val liters: Double, val cost: Double, val kilometers: Int)

private fun List<FuelEntry>.tankToTank(): BurnedFuel? {
    var liters = 0.0
    var cost = 0.0
    var kilometers = 0

    var carriedLiters = 0.0
    var carriedCost = 0.0
    var lastFullTank: Int? = null

    for (entry in sortedWith(compareBy({ it.filledOn }, { it.odometer ?: Int.MIN_VALUE }))) {
        val reading = entry.odometer
        if (reading == null) {
            lastFullTank = null
            carriedLiters = 0.0
            carriedCost = 0.0
            continue
        }

        carriedLiters += entry.liters
        carriedCost += entry.cost
        if (!entry.filledUp) continue

        val previousFullTank = lastFullTank
        if (previousFullTank != null && reading > previousFullTank) {
            liters += carriedLiters
            cost += carriedCost
            kilometers += reading - previousFullTank
        }

        lastFullTank = reading
        carriedLiters = 0.0
        carriedCost = 0.0
    }

    return if (kilometers > 0) BurnedFuel(liters, cost, kilometers) else null
}

private fun List<FuelEntry>.daysSinceLastRefuel(today: LocalDate): Long? {
    val last = maxOfOrNull(FuelEntry::filledOn) ?: return null
    return ChronoUnit.DAYS.between(last, today).coerceAtLeast(0)
}
