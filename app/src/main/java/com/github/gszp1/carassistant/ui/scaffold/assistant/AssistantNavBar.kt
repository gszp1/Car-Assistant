package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette

@Composable
fun AssistantNavBar(
    selected: AssistantTab,
    onSelect: (AssistantTab) -> Unit,
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
) {
    AssistantBar(
        palette = palette,
        accent = AssistantBarAccent.TOP,
        modifier = modifier,
    ) {
        AssistantTab.entries.forEach { tab ->
            AssistantBarItem(
                text = tab.label,
                icon = tab.icon,
                onClick = { onSelect(tab) },
                palette = palette,
                modifier = Modifier.weight(1f),
                selected = tab == selected,
            )
        }
    }
}
