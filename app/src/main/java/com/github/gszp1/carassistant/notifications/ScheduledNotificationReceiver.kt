package com.github.gszp1.carassistant.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.github.gszp1.carassistant.data.PendingNotificationRepository

private const val ExtraChannel = "channel"
private const val ExtraTitle = "title"
private const val ExtraMessage = "message"
private const val ExtraLongMessage = "long_message"
private const val ExtraTag = "tag"
private const val ExtraId = "id"
private const val ExtraOngoing = "ongoing"
private const val ExtraAutoCancel = "auto_cancel"

class ScheduledNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val notification = intent.toAppNotification() ?: return
        Notifier(context).post(notification)
        awaitOutsideScreen(context) { store -> store.remove(listOf(notification.id)) }
    }

    companion object {

        fun intent(context: Context, notification: AppNotification): Intent =
            Intent(context, ScheduledNotificationReceiver::class.java)
                .putExtra(ExtraChannel, notification.channel.name)
                .putExtra(ExtraTitle, notification.title)
                .putExtra(ExtraMessage, notification.message)
                .putExtra(ExtraLongMessage, notification.longMessage)
                .putExtra(ExtraTag, notification.tag)
                .putExtra(ExtraId, notification.id)
                .putExtra(ExtraOngoing, notification.ongoing)
                .putExtra(ExtraAutoCancel, notification.autoCancel)
    }
}

private fun Intent.toAppNotification(): AppNotification? {
    val channel = getStringExtra(ExtraChannel)
        ?.let { name -> NotificationChannels.entries.firstOrNull { it.name == name } }
        ?: return null
    return AppNotification(
        channel = channel,
        title = getStringExtra(ExtraTitle) ?: return null,
        message = getStringExtra(ExtraMessage) ?: return null,
        longMessage = getStringExtra(ExtraLongMessage),
        tag = getStringExtra(ExtraTag),
        id = getIntExtra(ExtraId, nextNotificationId()),
        ongoing = getBooleanExtra(ExtraOngoing, false),
        autoCancel = getBooleanExtra(ExtraAutoCancel, true),
    )
}
