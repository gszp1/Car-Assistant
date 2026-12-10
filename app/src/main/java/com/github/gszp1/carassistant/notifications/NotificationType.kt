package com.github.gszp1.carassistant.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

@Stable
interface NotificationType {

    val label: String

    fun newSettings(): NotificationSettings
}

@Stable
interface NotificationSettings {

    val isComplete: Boolean

    @Composable
    fun Controls(modifier: Modifier)

    fun deliver(notifier: Notifier, notification: AppNotification): Boolean
}

val NotificationTypes: List<NotificationType> = listOf(
    TimeNotificationType,
)
