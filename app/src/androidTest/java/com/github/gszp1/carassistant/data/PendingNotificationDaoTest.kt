package com.github.gszp1.carassistant.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.gszp1.carassistant.notifications.NotificationChannels
import com.github.gszp1.carassistant.notifications.PendingNotification
import com.github.gszp1.carassistant.notifications.dueAtKilometers
import com.github.gszp1.carassistant.notifications.scheduledAfter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDateTime

private val DueAt = LocalDateTime.of(2027, 12, 25, 9, 0)

@RunWith(AndroidJUnit4::class)
class PendingNotificationDaoTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        CarAssistantDatabase::class.java,
    ).build()

    private val repository = PendingNotificationRepository(database.pendingNotificationDao())

    @After
    fun closeDatabase() = database.close()

    @Test
    fun handsBackTheIdentifierTheAlarmIsBookedAgainst() = runBlocking {
        val id = repository.add(waitingForMileage(194_320))

        assertTrue(id > 0)
        assertEquals(id, repository.pendingNow().single().id)
    }

    @Test
    fun keepsAMomentDownToTheMinute() = runBlocking {
        repository.add(waitingForMoment(DueAt))

        assertEquals(DueAt, repository.pendingNow().single().dueAt)
    }

    @Test
    fun survivesSoADueReminderIsFoundAfterARestart() = runBlocking {
        repository.add(waitingForMileage(194_320))
        repository.add(waitingForMileage(220_000))

        val due = repository.observePending().first().dueAtKilometers(195_000)

        assertEquals(listOf(194_320), due.map(PendingNotification::dueKilometers))
    }

    @Test
    fun keepsTheAlarmsWorthBookingAgainAfterAReboot() = runBlocking {
        repository.add(waitingForMoment(DueAt))
        repository.add(waitingForMileage(194_320))

        val rebookable = repository.pendingNow().scheduledAfter(DueAt.minusDays(1))

        assertEquals(listOf(DueAt), rebookable.map(PendingNotification::dueAt))
    }

    @Test
    fun dropsAReminderOnceItHasGoneOff() = runBlocking {
        val id = repository.add(waitingForMileage(194_320))

        repository.remove(listOf(id))

        assertEquals(emptyList<PendingNotification>(), repository.pendingNow())
    }

    private fun waitingForMileage(dueKilometers: Int) = PendingNotification(
        channel = NotificationChannels.UPDATES,
        title = "Oil change",
        message = "Time for an oil change",
        dueKilometers = dueKilometers,
    )

    private fun waitingForMoment(dueAt: LocalDateTime) = PendingNotification(
        channel = NotificationChannels.ALERTS,
        title = "Inspection",
        message = "Book the yearly inspection",
        dueAt = dueAt,
    )
}
