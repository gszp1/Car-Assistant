package com.github.gszp1.carassistant.statistics

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Immutable
data class FuelEntry(
    val id: Int = 0,
    val filledOn: LocalDate,
    val liters: Double,
    val pricePerLiter: Double,
    val odometer: Int? = null,
    val filledUp: Boolean = true,
) {
    val cost: Double get() = liters * pricePerLiter
}

fun List<FuelEntry>.odometerReadings(): List<OdometerReading> = mapNotNull { entry ->
    entry.odometer?.let { reading ->
        OdometerReading(readOn = entry.filledOn, kilometers = reading)
    }
}

interface FuelEntryStore {

    fun observeEntries(): Flow<List<FuelEntry>>

    suspend fun remove(ids: Collection<Int>)

    suspend fun add(entry: FuelEntry)
}
