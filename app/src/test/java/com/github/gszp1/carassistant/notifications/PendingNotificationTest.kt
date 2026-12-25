package com.github.gszp1.carassistant.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

private val Now = LocalDateTime.of(2026, 12, 25, 21, 0)

private fun waitingForMileage(dueKilometers: Int) = PendingNotification(
    id = dueKilometers,
    channel = NotificationChannels.UPDATES,
    title = "Oil change",
    message = "Time for an oil change",
    dueKilometers = dueKilometers,
)

private fun waitingForMoment(dueAt: LocalDateTime) = PendingNotification(
    id = dueAt.dayOfYear,
    channel = NotificationChannels.UPDATES,
    title = "Inspection",
    message = "Book the yearly inspection",
    dueAt = dueAt,
)

class PendingNotificationTest {

    private val pending = listOf(
        waitingForMileage(190_000),
        waitingForMileage(185_000),
        waitingForMoment(Now.minusDays(2)),
        waitingForMoment(Now.plusDays(30)),
    )

    @Test
    fun `holds back reminders the car has not driven up to`() {
        assertEquals(emptyList<PendingNotification>(), pending.dueAtKilometers(184_000))
    }

    @Test
    fun `releases every reminder the car drove past, nearest target first`() {
        assertEquals(
            listOf(185_000, 190_000),
            pending.dueAtKilometers(195_000).map(PendingNotification::dueKilometers),
        )
    }

    @Test
    fun `never mixes up the two ways of coming due`() {
        // A reminder waiting for a moment must not be released by a mileage, nor the other way.
        assertTrue(pending.dueAtKilometers(999_999).all { it.dueKilometers != null })
        assertTrue(pending.dueByTime(Now).all { it.dueAt != null })
    }

    @Test
    fun `finds the moments that already went by`() {
        assertEquals(listOf(Now.minusDays(2)), pending.dueByTime(Now).map(PendingNotification::dueAt))
    }

    @Test
    fun `finds the moments still ahead, which are the alarms worth booking again`() {
        assertEquals(
            listOf(Now.plusDays(30)),
            pending.scheduledAfter(Now).map(PendingNotification::dueAt),
        )
    }

    @Test
    fun `a reminder with neither a moment nor a mileage goes out straight away`() {
        val immediate = PendingNotification(
            channel = NotificationChannels.UPDATES,
            title = "Done",
            message = "",
        )

        assertTrue(immediate.isImmediate)
        assertFalse(waitingForMileage(185_000).isImmediate)
        assertFalse(waitingForMoment(Now).isImmediate)
    }

    @Test
    fun `keeps its identifier so the row, the alarm and the notification stay tied together`() {
        val notification = waitingForMileage(185_000).copy(id = 42).toNotification()

        assertEquals(42, notification.id)
        assertEquals("Oil change", notification.title)
        assertEquals(NotificationChannels.UPDATES, notification.channel)
    }
}
