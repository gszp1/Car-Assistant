package com.github.gszp1.carassistant.notifications

import android.content.Context
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationManagerCompat

enum class NotificationChannels(
    val id: String,
    val channelName: String,
    val channelDescription: String,
    val importance: Int,
) {
    ALERTS(
        id = "alerts",
        channelName = "Driving alerts",
        channelDescription = "Warnings that need attention while driving.",
        importance = NotificationManagerCompat.IMPORTANCE_HIGH,
    ),
    UPDATES(
        id = "updates",
        channelName = "Assistant updates",
        channelDescription = "Reminders and summaries from the assistant.",
        importance = NotificationManagerCompat.IMPORTANCE_DEFAULT,
    ),
    ;

    private fun toCompat(): NotificationChannelCompat =
        NotificationChannelCompat.Builder(id, importance)
            .setName(channelName)
            .setDescription(channelDescription)
            .build()

    companion object {
        fun registerAll(context: Context) {
            NotificationManagerCompat.from(context)
                .createNotificationChannelsCompat(entries.map { it.toCompat() })
        }
    }
}
