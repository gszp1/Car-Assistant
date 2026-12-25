package com.github.gszp1.carassistant.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.gszp1.carassistant.statistics.ServiceRecord
import com.github.gszp1.carassistant.statistics.ServiceType
import com.github.gszp1.carassistant.statistics.latestByType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

private val OilChangedOn = LocalDate.of(2026, 9, 14)

@RunWith(AndroidJUnit4::class)
class ServiceRecordDaoTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        CarAssistantDatabase::class.java,
    ).build()

    private val repository = ServiceRecordRepository(database.serviceRecordDao())

    @After
    fun closeDatabase() = database.close()

    @Test
    fun keepsTheDayAndKindOfEachJob() = runBlocking {
        repository.add(ServiceRecord(type = ServiceType.OIL_CHANGE, performedOn = OilChangedOn))

        val stored = repository.observeRecords().first().single()

        assertEquals(ServiceType.OIL_CHANGE, stored.type)
        assertEquals(OilChangedOn, stored.performedOn)
    }

    @Test
    fun removesAJobByIdentifier() = runBlocking {
        repository.add(ServiceRecord(type = ServiceType.OIL_CHANGE, performedOn = OilChangedOn))
        val stored = repository.observeRecords().first().single()

        repository.remove(listOf(stored.id))

        assertEquals(emptyList<ServiceRecord>(), repository.observeRecords().first())
    }

    @Test
    fun reportsTheMostRecentJobOfEachKind() = runBlocking {
        repository.add(
            ServiceRecord(type = ServiceType.OIL_CHANGE, performedOn = OilChangedOn.minusYears(1)),
        )
        repository.add(ServiceRecord(type = ServiceType.OIL_CHANGE, performedOn = OilChangedOn))

        assertEquals(
            mapOf(ServiceType.OIL_CHANGE to OilChangedOn),
            repository.observeRecords().first().latestByType(),
        )
    }
}
