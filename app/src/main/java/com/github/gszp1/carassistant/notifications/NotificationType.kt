package com.github.gszp1.carassistant.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import java.time.LocalDate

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

    fun plan(notification: AppNotification): PendingNotification?
}

fun notificationTypes(
    currentKilometers: Int?,
    lastInspection: LocalDate?,
): List<NotificationType> = listOf(
    TimeNotificationType,
    MileageNotificationType(currentKilometers = currentKilometers),
    ServiceIntervalNotificationType(lastInspection = lastInspection),
)
