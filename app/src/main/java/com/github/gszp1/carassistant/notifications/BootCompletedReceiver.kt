package com.github.gszp1.carassistant.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.LocalDateTime

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val notifier = Notifier(context)
        awaitOutsideScreen(context) { store ->
            val now = LocalDateTime.now()
            val stored = store.pendingNow()

            val overdue = stored.dueByTime(now)
            overdue.forEach { pending -> notifier.post(pending.toNotification()) }
            if (overdue.isNotEmpty()) store.remove(overdue.map(PendingNotification::id))

            stored.scheduledAfter(now).forEach { pending ->
                notifier.schedule(pending.toNotification(), pending.dueAt ?: return@forEach)
            }
        }
    }
}
