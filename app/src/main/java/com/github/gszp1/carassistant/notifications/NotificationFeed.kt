package com.github.gszp1.carassistant.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.github.gszp1.carassistant.data.PendingNotificationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
class NotificationFeed internal constructor(
    private val scope: CoroutineScope,
    private val notifier: Notifier,
    private val store: PendingNotificationStore,
) {
    var pending: List<PendingNotification> by mutableStateOf(emptyList())
        private set

    val canRemove: Boolean
        get() = pending.isNotEmpty()

    internal suspend fun observePending() {
        store.observePending().collect { stored -> pending = stored }
    }

    fun post(notification: AppNotification): Boolean = notifier.post(notification)

    fun add(notification: AppNotification, settings: NotificationSettings): Boolean {
        val planned = settings.plan(notification) ?: return false
        if (planned.isImmediate) return notifier.post(notification)
        if (!notifier.enabled) return false

        scope.launch {
            val id = store.add(planned)
            planned.dueAt?.let { due ->
                notifier.schedule(planned.copy(id = id).toNotification(), due)
            }
        }
        return true
    }

    fun remove(notifications: Collection<PendingNotification>) {
        if (notifications.isEmpty()) return
        notifications.forEach { pending -> notifier.cancel(pending.toNotification()) }
        scope.launch { store.remove(notifications.map(PendingNotification::id)) }
    }

    fun deliverReached(kilometers: Int) {
        val due = pending.dueAtKilometers(kilometers)
        if (due.isEmpty()) return
        due.forEach { reminder -> notifier.post(reminder.toNotification()) }
        scope.launch { store.remove(due.map(PendingNotification::id)) }
    }
}

@Composable
fun rememberNotificationFeed(notifier: Notifier = rememberNotifier()): NotificationFeed {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val feed = remember(context, scope, notifier) {
        NotificationFeed(
            scope = scope,
            notifier = notifier,
            store = PendingNotificationRepository.create(context.applicationContext),
        )
    }
    LaunchedEffect(feed) { feed.observePending() }
    return feed
}
