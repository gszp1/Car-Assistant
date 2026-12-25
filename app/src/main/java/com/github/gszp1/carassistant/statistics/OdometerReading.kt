package com.github.gszp1.carassistant.statistics

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Immutable
data class OdometerReading(
    val id: Int = 0,
    val readOn: LocalDate,
    val kilometers: Int,
)

interface OdometerReadingStore {

    fun observeReadings(): Flow<List<OdometerReading>>

    suspend fun remove(ids: Collection<Int>)

    suspend fun add(reading: OdometerReading)
}
