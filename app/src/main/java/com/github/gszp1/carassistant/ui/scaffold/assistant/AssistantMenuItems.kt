package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationAdd
import androidx.compose.material.icons.filled.NotificationsOff

private const val AddNotificationLabel = "Add"
private const val RemoveNotificationLabel = "Remove"

fun assistantMenuItems(
    tab: AssistantTab,
    onAddNotification: () -> Unit,
    onRemoveNotifications: () -> Unit,
): List<AssistantMenuItem> = when (tab) {
    AssistantTab.STATISTICS -> emptyList()
    AssistantTab.NOTIFICATIONS -> listOf(
        AssistantMenuItem(
            label = AddNotificationLabel,
            icon = Icons.Default.NotificationAdd,
            onClick = onAddNotification,
        ),
        AssistantMenuItem(
            label = RemoveNotificationLabel,
            icon = Icons.Default.NotificationsOff,
            onClick = onRemoveNotifications,
        ),
    )
}
