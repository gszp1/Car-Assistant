package com.github.gszp1.carassistant.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.gszp1.carassistant.statistics.OdometerReading
import com.github.gszp1.carassistant.statistics.odometerStatistics
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

private val ReadOn = LocalDate.of(2026, 12, 25)

@RunWith(AndroidJUnit4::class)
class OdometerReadingDaoTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        CarAssistantDatabase::class.java,
    ).build()

    private val repository = OdometerReadingRepository(database.odometerReadingDao())

    @After
    fun closeDatabase() = database.close()

    @Test
    fun keepsTheDayAndTheMileageOfEachReading() = runBlocking {
        repository.add(OdometerReading(readOn = ReadOn, kilometers = 184_320))

        val stored = repository.observeReadings().first().single()

        assertEquals(ReadOn, stored.readOn)
        assertEquals(184_320, stored.kilometers)
    }

    @Test
    fun removesAReadingByIdentifier() = runBlocking {
        repository.add(OdometerReading(readOn = ReadOn, kilometers = 184_320))
        val stored = repository.observeReadings().first().single()

        repository.remove(listOf(stored.id))

        assertEquals(emptyList<OdometerReading>(), repository.observeReadings().first())
    }

    @Test
    fun measuresTheDistanceAcrossStoredReadings() = runBlocking {
        repository.add(OdometerReading(readOn = ReadOn.minusDays(30), kilometers = 183_084))
        repository.add(OdometerReading(readOn = ReadOn, kilometers = 184_320))

        val odometer = repository.observeReadings().first().odometerStatistics()

        assertEquals(184_320, odometer.currentKilometers)
        assertEquals(1_236, odometer.distanceLogged)
    }
}
