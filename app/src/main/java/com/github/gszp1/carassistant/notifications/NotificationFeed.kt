package com.github.gszp1.carassistant.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Stable
class NotificationFeed internal constructor(private val notifier: Notifier) {

    var posted: List<AppNotification> by mutableStateOf(emptyList())
        private set

    val canRemove: Boolean
        get() = posted.isNotEmpty()

    fun post(notification: AppNotification): Boolean = add(notification, ImmediateSettings)

    fun add(notification: AppNotification, settings: NotificationSettings): Boolean {
        if (!settings.deliver(notifier, notification)) return false
        posted = posted + notification
        return true
    }

    fun remove(notifications: Collection<AppNotification>) {
        if (notifications.isEmpty()) return
        notifications.forEach(notifier::cancel)
        val removed = notifications.mapTo(mutableSetOf(), AppNotification::id)
        posted = posted.filterNot { it.id in removed }
    }
}

@Composable
fun rememberNotificationFeed(notifier: Notifier = rememberNotifier()): NotificationFeed =
    remember(notifier) { NotificationFeed(notifier) }
