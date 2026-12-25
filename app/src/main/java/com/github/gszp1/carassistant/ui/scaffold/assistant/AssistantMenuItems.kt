package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.NotificationAdd
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Speed

private const val AddFuelEntryLabel = "Add refuel"
private const val AddOdometerReadingLabel = "Add reading"
private const val RemoveEntriesLabel = "Remove"
private const val AddServiceRecordLabel = "Add service"
private const val AddNotificationLabel = "Add"
private const val RemoveNotificationLabel = "Remove"

fun assistantMenuItems(
    tab: AssistantTab,
    onAddOdometerReading: () -> Unit,
    onAddFuelEntry: () -> Unit,
    onAddServiceRecord: () -> Unit,
    onRemoveEntries: () -> Unit,
    onAddNotification: () -> Unit,
    onRemoveNotifications: () -> Unit,
): List<AssistantMenuItem> = when (tab) {
    AssistantTab.STATISTICS -> listOf(
        AssistantMenuItem(
            label = AddOdometerReadingLabel,
            icon = Icons.Default.Speed,
            onClick = onAddOdometerReading,
        ),
        AssistantMenuItem(
            label = AddFuelEntryLabel,
            icon = Icons.Default.LocalGasStation,
            onClick = onAddFuelEntry,
        ),
        AssistantMenuItem(
            label = AddServiceRecordLabel,
            icon = Icons.Default.Build,
            onClick = onAddServiceRecord,
        ),
    )
    AssistantTab.ENTRIES -> listOf(
        AssistantMenuItem(
            label = RemoveEntriesLabel,
            icon = Icons.Default.Delete,
            onClick = onRemoveEntries,
        ),
    )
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
