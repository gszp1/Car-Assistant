package com.github.gszp1.carassistant.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.github.gszp1.carassistant.MainActivity
import com.github.gszp1.carassistant.R

class Notifier(context: Context) {

    private val context = context.applicationContext

    private val manager = NotificationManagerCompat.from(context.applicationContext)

    val enabled: Boolean
        get() = manager.areNotificationsEnabled()

    fun post(notification: AppNotification): Boolean {
        if (!enabled) return false
        manager.notify(notification.tag, notification.id, notification.build())
        return true
    }

    fun cancel(notification: AppNotification) = cancel(notification.tag, notification.id)

    fun cancel(tag: String?, id: Int) = manager.cancel(tag, id)

    fun cancelAll() = manager.cancelAll()

    private fun AppNotification.build() = NotificationCompat.Builder(context, channel.id)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle(title)
        .setContentText(message)
        .setStyle(NotificationCompat.BigTextStyle().bigText(longMessage ?: message))
        .setContentIntent(contentPendingIntent())
        .setAutoCancel(autoCancel)
        .setOngoing(ongoing)
        .setOnlyAlertOnce(ongoing)
        .apply { timeoutMillis?.let(::setTimeoutAfter) }
        .build()

    private fun AppNotification.contentPendingIntent(): PendingIntent {
        val intent = contentIntent?.let(::Intent) ?: Intent(context, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

@Composable
fun rememberNotifier(): Notifier {
    val context = LocalContext.current
    return remember(context) { Notifier(context) }
}
