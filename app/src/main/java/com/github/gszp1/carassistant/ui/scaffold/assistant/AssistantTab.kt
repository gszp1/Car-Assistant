package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.ui.graphics.vector.ImageVector

enum class AssistantTab(
    val label: String,
    val icon: ImageVector,
) {
    STATISTICS("Statistics", Icons.Default.BarChart),
    ENTRIES("Entries", Icons.Default.FormatListBulleted),
    NOTIFICATIONS("Notifications", Icons.Default.Notifications),
}
