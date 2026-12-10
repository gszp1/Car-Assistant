package com.github.gszp1.carassistant.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.github.gszp1.carassistant.MainActivity
import com.github.gszp1.carassistant.R
import java.time.LocalDateTime
import java.time.ZoneId

class Notifier(context: Context) {

    private val context = context.applicationContext

    private val manager = NotificationManagerCompat.from(context.applicationContext)

    private val alarms = context.getSystemService(AlarmManager::class.java)

    val enabled: Boolean
        get() = manager.areNotificationsEnabled()

    fun post(notification: AppNotification): Boolean {
        if (!enabled) return false
        manager.notify(notification.tag, notification.id, notification.build())
        return true
    }

    fun schedule(notification: AppNotification, at: LocalDateTime): Boolean {
        if (!enabled) return false
        val dueAtMillis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val pending = alarmIntent(notification, PendingIntent.FLAG_UPDATE_CURRENT) ?: return false
        if (canScheduleExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAtMillis, pending)
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAtMillis, pending)
        }
        return true
    }

    fun cancel(notification: AppNotification) {
        alarmIntent(notification, PendingIntent.FLAG_NO_CREATE)?.let { pending ->
            alarms.cancel(pending)
            pending.cancel()
        }
        cancel(notification.tag, notification.id)
    }

    fun cancel(tag: String?, id: Int) = manager.cancel(tag, id)

    fun cancelAll() = manager.cancelAll()

    private fun AppNotification.build() = NotificationCompat.Builder(context, channel.id)
        .setSmallIcon(R.drawable.ic_notification)
        .setColor(context.getColor(R.color.notification_accent))
        .setContentTitle(title)
        .apply {
            val body = longMessage ?: message
            if (body.isNotBlank()) {
                setContentText(message)
                setStyle(NotificationCompat.BigTextStyle().bigText(body))
            }
        }
        .setContentIntent(contentPendingIntent())
        .setAutoCancel(autoCancel)
        .setOngoing(ongoing)
        .setOnlyAlertOnce(ongoing)
        .apply { timeoutMillis?.let(::setTimeoutAfter) }
        .build()

    private fun alarmIntent(notification: AppNotification, flags: Int): PendingIntent? =
        PendingIntent.getBroadcast(
            context,
            notification.id,
            ScheduledNotificationReceiver.intent(context, notification),
            flags or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun canScheduleExactAlarms(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()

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
