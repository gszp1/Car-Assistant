package com.github.gszp1.carassistant.notifications

import android.content.Intent
import java.util.concurrent.atomic.AtomicInteger

private val autoIds = AtomicInteger(1)

/** Identifier for a notification that should never replace an already visible one. */
fun nextNotificationId(): Int = autoIds.getAndIncrement()

/**
 * A notification to show in the system shade. Posting twice with the same [tag] and [id] updates
 * the visible notification instead of adding another one.
 *
 * @param channel channel the notification belongs to.
 * @param title first line, shown in bold.
 * @param message single line of body text, collapsed with an ellipsis when it does not fit.
 * @param longMessage body text shown once the notification is expanded; defaults to [message].
 * @param tag optional label grouping notifications of one feature, so they can be cancelled.
 * @param id numeric identifier; defaults to a fresh one on every notification.
 * @param ongoing keeps the notification undismissable, for something still in progress.
 * @param autoCancel dismisses the notification once the user taps it.
 * @param contentIntent what to open on tap; defaults to the main screen of the app.
 * @param timeoutMillis cancels the notification automatically after the given time.
 */
data class AppNotification(
    val channel: NotificationChannels,
    val title: String,
    val message: String,
    val longMessage: String? = null,
    val tag: String? = null,
    val id: Int = nextNotificationId(),
    val ongoing: Boolean = false,
    val autoCancel: Boolean = true,
    val contentIntent: Intent? = null,
    val timeoutMillis: Long? = null,
)
