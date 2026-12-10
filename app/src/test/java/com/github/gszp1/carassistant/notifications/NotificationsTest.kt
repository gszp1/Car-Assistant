package com.github.gszp1.carassistant.notifications

import androidx.core.app.NotificationManagerCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationChannelsTest {

    @Test
    fun `channel ids stay unique`() {
        val ids = NotificationChannels.entries.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
    }

    @Test
    fun `channels describe themselves for the system settings`() {
        NotificationChannels.entries.forEach { channel ->
            assertTrue(channel.id, channel.channelName.isNotBlank())
            assertTrue(channel.id, channel.channelDescription.isNotBlank())
            assertTrue(channel.id, channel.importance >= NotificationManagerCompat.IMPORTANCE_LOW)
        }
    }
}

class AppNotificationTest {

    @Test
    fun `every notification gets an id of its own by default`() {
        val first = AppNotification(NotificationChannels.UPDATES, "Fuel", "Tank is nearly empty")
        val second = AppNotification(NotificationChannels.UPDATES, "Fuel", "Tank is nearly empty")
        assertNotEquals(first.id, second.id)
    }

    @Test
    fun `a shared id and tag let a notification be updated`() {
        val posted = AppNotification(
            channel = NotificationChannels.ALERTS,
            title = "Strong wind gusts",
            message = "Up to 70 km/h",
            tag = "weather",
            id = 7,
        )
        val update = posted.copy(message = "Up to 95 km/h")
        assertEquals(posted.tag, update.tag)
        assertEquals(posted.id, update.id)
    }
}
