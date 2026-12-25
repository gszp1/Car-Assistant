package com.github.gszp1.carassistant.statistics

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

enum class ServiceType(
    val id: String,
    val label: String,
    val statisticLabel: String,
) {
    OIL_CHANGE("oil_change", "Oil change", "Last oil change"),
    INSPECTION("inspection", "Inspection", "Last inspection"),
}


@Immutable
data class ServiceRecord(
    val id: Int = 0,
    val type: ServiceType,
    val performedOn: LocalDate,
)

interface ServiceRecordStore {

    fun observeRecords(): Flow<List<ServiceRecord>>

    suspend fun remove(ids: Collection<Int>)

    suspend fun add(record: ServiceRecord)
}

fun List<ServiceRecord>.latestByType(): Map<ServiceType, LocalDate> =
    groupingBy(ServiceRecord::type).fold(LocalDate.MIN) { latest, record ->
        maxOf(latest, record.performedOn)
    }
