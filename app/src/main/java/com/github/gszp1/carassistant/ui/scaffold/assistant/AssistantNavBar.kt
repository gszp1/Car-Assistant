package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette

private const val StatisticsLabel = "Statistics"
private const val NotificationsLabel = "Notifications"

@Composable
fun AssistantNavBar(
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
    onOpenStatistics: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
) {
    AssistantBar(
        palette = palette,
        accent = AssistantBarAccent.TOP,
        modifier = modifier,
    ) {
        AssistantBarItem(
            text = StatisticsLabel,
            icon = Icons.Default.BarChart,
            onClick = onOpenStatistics,
            modifier = Modifier.weight(1f),
        )
        AssistantBarItem(
            text = NotificationsLabel,
            icon = Icons.Default.Notifications,
            onClick = onOpenNotifications,
            modifier = Modifier.weight(1f),
        )
    }
}
