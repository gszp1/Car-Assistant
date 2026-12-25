package com.github.gszp1.carassistant.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.gszp1.carassistant.statistics.UsageEventType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UsageEventDaoTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        CarAssistantDatabase::class.java,
    ).build()

    private val repository = UsageEventRepository(database.usageEventDao())

    @After
    fun closeDatabase() = database.close()

    @Test
    fun countsEveryRecordedEvent() = runBlocking {
        repeat(3) { repository.record(UsageEventType.NAVIGATION) }

        assertEquals(3, repository.observeCount(UsageEventType.NAVIGATION).first())
    }

    @Test
    fun countsNothingBeforeTheFirstEvent() = runBlocking {
        assertEquals(0, repository.observeCount(UsageEventType.NAVIGATION).first())
    }
}
