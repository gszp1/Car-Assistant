package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.github.gszp1.carassistant.notifications.AppNotification
import com.github.gszp1.carassistant.notifications.NotificationChannels
import com.github.gszp1.carassistant.notifications.NotificationFeed
import com.github.gszp1.carassistant.notifications.rememberNotificationFeed

@Composable
fun AssistantScreen(
    modifier: Modifier = Modifier,
    notifications: NotificationFeed = rememberNotificationFeed(),
) {
    var addingNotification by rememberSaveable { mutableStateOf(false) }
    var selectingToRemove by rememberSaveable { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(emptySet<Int>()) }
    val template = remember(addingNotification) { blankNotification() }

    AssistantScaffold(
        modifier = modifier,
        menuItems = { tab ->
            assistantMenuItems(
                tab = tab,
                onAddNotification = { addingNotification = true },
                onRemoveNotifications = {
                    selectingToRemove = !selectingToRemove
                    selectedIds = emptySet()
                },
            )
        },
        content = { tab ->
            when (tab) {
                AssistantTab.NOTIFICATIONS -> NotificationList(
                    notifications = notifications.posted,
                    selecting = selectingToRemove,
                    selectedIds = selectedIds,
                    onToggleSelection = { notification ->
                        selectedIds = if (notification.id in selectedIds) {
                            selectedIds - notification.id
                        } else {
                            selectedIds + notification.id
                        }
                    },
                    onRemoveSelected = {
                        notifications.remove(notifications.posted.filter { it.id in selectedIds })
                        selectedIds = emptySet()
                        selectingToRemove = false
                    },
                    onCancelSelection = {
                        selectedIds = emptySet()
                        selectingToRemove = false
                    },
                )
                AssistantTab.STATISTICS -> AssistantTabLabel(tab)
            }
        },
    )

    AddNotificationDialog(
        visible = addingNotification,
        template = template,
        onDismiss = { addingNotification = false },
        onAdd = { notification, settings ->
            notifications.add(notification, settings)
            addingNotification = false
        },
    )
}

private fun blankNotification() = AppNotification(
    channel = NotificationChannels.UPDATES,
    title = "",
    message = "",
)
