package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.github.gszp1.carassistant.ui.components.ClockWithDate
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette

private const val ClockWeight = 0.75f
private const val MenuWeight = 0.25f

private const val MenuDescription = "Menu"

@Composable
fun AssistantTopBar(
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
    onOpenMenu: () -> Unit = {},
) {
    AssistantBar(
        palette = palette,
        accent = AssistantBarAccent.BOTTOM,
        modifier = modifier,
    ) {
        AssistantTopBarSlot(weight = ClockWeight) {
            ClockWithDate(color = palette.iconAccent)
        }
        AssistantTopBarSlot(weight = MenuWeight) {
            AssistantBarIconButton(
                icon = Icons.Default.Menu,
                contentDescription = MenuDescription,
                onClick = onOpenMenu,
                palette = palette,
            )
        }
    }
}

@Composable
private fun RowScope.AssistantTopBarSlot(
    weight: Float,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .fillMaxHeight(),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
