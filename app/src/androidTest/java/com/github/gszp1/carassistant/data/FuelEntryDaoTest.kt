package com.github.gszp1.carassistant.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.gszp1.carassistant.statistics.FuelEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

private val FilledOn = LocalDate.of(2026, 12, 20)

@RunWith(AndroidJUnit4::class)
class FuelEntryDaoTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        CarAssistantDatabase::class.java,
    ).build()

    private val dao = database.fuelEntryDao()

    @After
    fun closeDatabase() = database.close()

    @Test
    fun listsTheMostRecentRefuelFirst() = runBlocking {
        dao.insert(entry(FilledOn.minusDays(9), liters = 40.0))
        dao.insert(entry(FilledOn, liters = 20.0))

        assertEquals(
            listOf(20.0, 40.0),
            dao.observeAll().first().map(FuelEntryEntity::liters),
        )
    }

    @Test
    fun keepsWhatWasTypedInForEachRefuel() = runBlocking {
        dao.insert(entry(FilledOn, liters = 41.5, pricePerLiter = 6.19))

        val stored = dao.observeAll().first().single().toFuelEntry()

        assertEquals(FilledOn, stored.filledOn)
        assertEquals(41.5, stored.liters, 0.001)
        assertEquals(6.19, stored.pricePerLiter, 0.001)
    }

    @Test
    fun removesOnlyThePickedRefuels() = runBlocking {
        dao.insert(entry(FilledOn.minusDays(9), liters = 40.0))
        dao.insert(entry(FilledOn, liters = 20.0))
        val removed = dao.observeAll().first().first { it.liters == 20.0 }

        dao.deleteByIds(listOf(removed.id))

        assertEquals(
            listOf(40.0),
            dao.observeAll().first().map(FuelEntryEntity::liters),
        )
    }

    private fun entry(
        filledOn: LocalDate,
        liters: Double,
        pricePerLiter: Double = 6.0,
    ) = FuelEntryEntity.from(
        FuelEntry(filledOn = filledOn, liters = liters, pricePerLiter = pricePerLiter),
    )
}
