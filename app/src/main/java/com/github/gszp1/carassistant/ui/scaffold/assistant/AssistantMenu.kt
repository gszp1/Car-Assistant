package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.ui.components.DrivePanel
import com.github.gszp1.carassistant.ui.components.DrivePopup
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette

private const val MenuWidthFraction = 4f / 9f
private val MenuItemHeight = 56.dp
private val MenuItemPadding = 16.dp
private val MenuItemSpacing = 12.dp
private val MenuIconSize = 22.dp
private val MenuCorner = 10.dp
private val MenuOrigin = TransformOrigin(1f, 0f)

data class AssistantMenuItem(
    val label: String,
    val icon: ImageVector? = null,
    val onClick: () -> Unit = {},
)

@Composable
fun AssistantMenu(
    visible: Boolean,
    onDismiss: () -> Unit,
    items: List<AssistantMenuItem> = emptyList(),
    anchorOffset: IntOffset = IntOffset.Zero,
    palette: DrivePalette = LocalDrivePalette.current,
) {
    val menuWidth = LocalConfiguration.current.screenWidthDp.dp * MenuWidthFraction
    DrivePopup(
        visible = visible,
        onDismiss = onDismiss,
        label = "AssistantMenu",
        alignment = Alignment.TopEnd,
        anchorOffset = anchorOffset,
        transformOrigin = MenuOrigin,
    ) {
        DrivePanel(
            modifier = Modifier
                .width(menuWidth)
                .height(MenuItemHeight * items.size.coerceAtLeast(1)),
            palette = palette,
            corner = MenuCorner,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                items.forEach { item ->
                    AssistantMenuRow(
                        item = item,
                        palette = palette,
                        onDismiss = onDismiss,
                    )
                }
            }
        }
    }
}

@Composable
private fun AssistantMenuRow(
    item: AssistantMenuItem,
    palette: DrivePalette,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(MenuItemHeight)
            .clickable {
                item.onClick()
                onDismiss()
            }
            .padding(horizontal = MenuItemPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MenuItemSpacing),
    ) {
        if (item.icon != null) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = palette.iconAccent,
                modifier = Modifier.size(MenuIconSize),
            )
        }
        Text(
            text = item.label,
            color = palette.iconAccent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}
