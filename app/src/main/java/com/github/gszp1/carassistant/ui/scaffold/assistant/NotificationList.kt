package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.notifications.AppNotification
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette

private val ListPadding = 16.dp
private val RowSpacing = 8.dp
private val RowPadding = 16.dp
private val RowCorner = 12.dp
private val SelectIconSize = 26.dp
private val SelectIconSpacing = 12.dp

private val RemoveButtonColor = Color(0xFFC62828)
private val RemoveButtonContent = Color(0xFFFFFFFF)

internal const val NoNotificationsMessage = "No notifications added yet"
internal const val RemoveSelectedLabel = "Remove"
internal const val CancelSelectionLabel = "Cancel"

@Composable
fun NotificationList(
    notifications: List<AppNotification>,
    modifier: Modifier = Modifier,
    selecting: Boolean = false,
    selectedIds: Set<Int> = emptySet(),
    onToggleSelection: (AppNotification) -> Unit = {},
    onRemoveSelected: () -> Unit = {},
    onCancelSelection: () -> Unit = {},
    palette: DrivePalette = LocalDrivePalette.current,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(ListPadding),
        verticalArrangement = Arrangement.spacedBy(RowSpacing),
    ) {
        if (notifications.isEmpty()) {
            EmptyMessage(palette)
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(RowSpacing),
            ) {
                items(notifications, key = AppNotification::id) { notification ->
                    NotificationRow(
                        notification = notification,
                        selecting = selecting,
                        selected = notification.id in selectedIds,
                        onToggleSelection = { onToggleSelection(notification) },
                        palette = palette,
                    )
                }
            }
        }

        if (selecting) {
            Row(horizontalArrangement = Arrangement.spacedBy(RowSpacing)) {
                OutlinedButton(
                    onClick = onCancelSelection,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, palette.barOutline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = palette.iconAccent,
                    ),
                ) {
                    Text(text = CancelSelectionLabel)
                }
                Button(
                    onClick = onRemoveSelected,
                    modifier = Modifier.weight(1f),
                    enabled = selectedIds.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RemoveButtonColor,
                        contentColor = RemoveButtonContent,
                    ),
                ) {
                    Text(text = RemoveSelectedLabel)
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.EmptyMessage(palette: DrivePalette) {
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = NoNotificationsMessage,
            color = palette.barLabel,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun NotificationRow(
    notification: AppNotification,
    selecting: Boolean,
    selected: Boolean,
    onToggleSelection: () -> Unit,
    palette: DrivePalette,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (selecting) Modifier.clickable(onClick = onToggleSelection) else Modifier),
        shape = RoundedCornerShape(RowCorner),
        color = palette.contentCenter,
        border = BorderStroke(1.dp, palette.barOutline),
    ) {
        Row(
            modifier = Modifier.padding(RowPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SelectIconSpacing),
        ) {
            if (selecting) {
                Icon(
                    imageVector = if (selected) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.RadioButtonUnchecked
                    },
                    contentDescription = null,
                    tint = if (selected) palette.iconAccent else palette.barLabel,
                    modifier = Modifier.size(SelectIconSize),
                )
            }
            Text(
                text = notification.title,
                color = palette.iconAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
