package com.github.gszp1.carassistant.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.github.gszp1.carassistant.statistics.FuelEntry
import java.time.LocalDate

@Entity(tableName = "fuel_entries")
data class FuelEntryEntity(

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Int = 0,

    @ColumnInfo(name = "filled_on")
    val filledOn: Long,

    @ColumnInfo(name = "liters")
    val liters: Double,

    @ColumnInfo(name = "price_per_liter")
    val pricePerLiter: Double,

    @ColumnInfo(name = "odometer")
    val odometer: Int? = null,

    @ColumnInfo(name = "filled_up", defaultValue = "1")
    val filledUp: Boolean = true,
) {
    fun toFuelEntry(): FuelEntry = FuelEntry(
        id = id,
        filledOn = LocalDate.ofEpochDay(filledOn),
        liters = liters,
        pricePerLiter = pricePerLiter,
        odometer = odometer,
        filledUp = filledUp,
    )

    companion object {
        fun from(entry: FuelEntry): FuelEntryEntity = FuelEntryEntity(
            id = entry.id,
            filledOn = entry.filledOn.toEpochDay(),
            liters = entry.liters,
            pricePerLiter = entry.pricePerLiter,
            odometer = entry.odometer,
            filledUp = entry.filledUp,
        )
    }
}
