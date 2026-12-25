package com.github.gszp1.carassistant.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.github.gszp1.carassistant.statistics.OdometerReading
import java.time.LocalDate

@Entity(tableName = "odometer_readings")
data class OdometerReadingEntity(

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Int = 0,

    @ColumnInfo(name = "read_on")
    val readOn: Long,

    @ColumnInfo(name = "kilometers")
    val kilometers: Int,
) {
    fun toOdometerReading(): OdometerReading = OdometerReading(
        id = id,
        readOn = LocalDate.ofEpochDay(readOn),
        kilometers = kilometers,
    )

    companion object {
        fun from(reading: OdometerReading): OdometerReadingEntity = OdometerReadingEntity(
            id = reading.id,
            readOn = reading.readOn.toEpochDay(),
            kilometers = reading.kilometers,
        )
    }
}
