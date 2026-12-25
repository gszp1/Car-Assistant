package com.github.gszp1.carassistant.notifications

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

object ImmediateSettings : NotificationSettings {

    override val isComplete = true

    @Composable
    override fun Controls(modifier: Modifier) = Unit

    override fun plan(notification: AppNotification): PendingNotification = PendingNotification(
        channel = notification.channel,
        title = notification.title,
        message = notification.message,
    )
}
