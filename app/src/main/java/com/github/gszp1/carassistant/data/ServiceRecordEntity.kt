package com.github.gszp1.carassistant.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.github.gszp1.carassistant.statistics.ServiceRecord
import com.github.gszp1.carassistant.statistics.ServiceType
import java.time.LocalDate

@Entity(
    tableName = "service_records",
    indices = [Index(value = ["type"])],
)
data class ServiceRecordEntity(

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Int = 0,

    @ColumnInfo(name = "type")
    val type: String,

    @ColumnInfo(name = "performed_on")
    val performedOn: Long,
) {
    fun toServiceRecord(): ServiceRecord? {
        val knownType = ServiceType.entries.firstOrNull { it.id == type } ?: return null
        return ServiceRecord(
            id = id,
            type = knownType,
            performedOn = LocalDate.ofEpochDay(performedOn),
        )
    }

    companion object {
        fun from(record: ServiceRecord): ServiceRecordEntity = ServiceRecordEntity(
            id = record.id,
            type = record.type.id,
            performedOn = record.performedOn.toEpochDay(),
        )
    }
}
