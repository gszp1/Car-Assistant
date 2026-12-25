package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.ui.components.ClockWithDate
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette

private const val ClockWeight = 0.75f
private const val MenuWeight = 0.25f
private const val BackWeight = 0.2f

private const val MenuDescription = "Menu"
private const val BackDescription = "Back"

private val MenuGap = 4.dp
private val MenuInset = 12.dp

@Composable
fun AssistantTopBar(
    tab: AssistantTab,
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
    menuItems: List<AssistantMenuItem> = emptyList(),
    onBack: (() -> Unit)? = null,
) {
    var menuVisible by rememberSaveable(tab) { mutableStateOf(false) }
    var barHeight by remember { mutableIntStateOf(0) }
    val menuOffset = with(LocalDensity.current) {
        IntOffset(-MenuInset.roundToPx(), barHeight + MenuGap.roundToPx())
    }

    AssistantBar(
        palette = palette,
        accent = AssistantBarAccent.BOTTOM,
        modifier = modifier.onSizeChanged { barHeight = it.height },
    ) {
        onBack?.let { back ->
            AssistantTopBarSlot(weight = BackWeight) {
                AssistantBarIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = BackDescription,
                    onClick = back,
                    palette = palette,
                )
            }
        }
        AssistantTopBarSlot(weight = if (onBack == null) ClockWeight else ClockWeight - BackWeight) {
            ClockWithDate(color = palette.iconAccent)
        }
        AssistantTopBarSlot(weight = MenuWeight) {
            AssistantBarIconButton(
                icon = Icons.Default.Menu,
                contentDescription = MenuDescription,
                onClick = { menuVisible = !menuVisible },
                palette = palette,
            )
        }
    }

    AssistantMenu(
        visible = menuVisible,
        onDismiss = { menuVisible = false },
        items = menuItems,
        anchorOffset = menuOffset,
        palette = palette,
    )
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
