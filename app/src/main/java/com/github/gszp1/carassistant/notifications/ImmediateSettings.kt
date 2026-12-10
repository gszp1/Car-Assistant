package com.github.gszp1.carassistant.notifications

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

object ImmediateSettings : NotificationSettings {

    override val isComplete = true

    @Composable
    override fun Controls(modifier: Modifier) = Unit

    override fun deliver(notifier: Notifier, notification: AppNotification): Boolean =
        notifier.post(notification)
}
