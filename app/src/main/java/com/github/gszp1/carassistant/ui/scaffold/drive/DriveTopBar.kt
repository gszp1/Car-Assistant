package com.github.gszp1.carassistant.ui.scaffold.drive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Palette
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.launcher.DefaultApps
import com.github.gszp1.carassistant.launcher.GridApp
import com.github.gszp1.carassistant.launcher.GridApps
import com.github.gszp1.carassistant.ui.components.AppGridMenu
import com.github.gszp1.carassistant.ui.components.Clock
import com.github.gszp1.carassistant.ui.components.StyleMenu
import com.github.gszp1.carassistant.ui.components.isPortrait
import com.github.gszp1.carassistant.ui.theme.DriveMode
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette
import com.github.gszp1.carassistant.ui.theme.Styles

private val MenuGap = 4.dp
private val MenuInset = 12.dp

private const val ClockSizeSp = 48f
private const val SideButtonWeight = 1f
private const val ClockWeight = 1f

private const val PortraitClockSizeSp = 34f
private const val PortraitSideButtonWeight = 0.9f
private const val PortraitClockWeight = 1.2f

@Composable
fun DriveTopBar(
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
    accentWidth: Dp = 3.dp,
    onSelectStyle: (Styles) -> Unit = {},
    onSelectMode: (DriveMode) -> Unit = {},
    automaticModeEnabled: Boolean = false,
    onToggleAutomaticMode: () -> Unit = {},
    onOpenAppGrid: () -> Unit = {},
    grid: GridApps = GridApps.Empty,
    onLaunchApp: (GridApp) -> Unit = {},
    defaultApps: DefaultApps = DefaultApps.Initial,
) {
    val portrait = isPortrait()
    val curve = if (portrait) FlatTopArcCurve else TopArcCurve
    val sideWeight = if (portrait) PortraitSideButtonWeight else SideButtonWeight
    val clockWeight = if (portrait) PortraitClockWeight else ClockWeight
    var stylesVisible by rememberSaveable { mutableStateOf(false) }
    var appGridVisible by rememberSaveable { mutableStateOf(false) }
    var anchorHeight by remember { mutableIntStateOf(0) }
    val menuOffset = with(LocalDensity.current) {
        IntOffset(MenuInset.roundToPx(), MenuGap.roundToPx())
    }

    Box(
        modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .arcBarBackground(palette) { size, scale -> topArcPath(size, scale, curve) }
            .arcOutline(palette.barCenter, accentWidth) { size -> topArcOutlinePath(size, curve) }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .weight(sideWeight)
                    .fillMaxHeight(BarSafeContentHeight)
                    .onSizeChanged { anchorHeight = it.height },
            ) {
                DriveBarButton(
                    text = "Style",
                    onClick = { stylesVisible = !stylesVisible },
                    modifier = Modifier.fillMaxSize(),
                    icon = Icons.Default.Palette,
                )
                StyleMenu(
                    visible = stylesVisible,
                    onDismiss = { stylesVisible = false },
                    onSelectStyle = onSelectStyle,
                    onSelectMode = onSelectMode,
                    automaticModeEnabled = automaticModeEnabled,
                    onToggleAutomaticMode = onToggleAutomaticMode,
                    anchorOffset = menuOffset.copy(y = anchorHeight + menuOffset.y),
                    palette = palette,
                )
            }
            Clock(
                modifier = Modifier.weight(clockWeight),
                textSizeSp = if (portrait) PortraitClockSizeSp else ClockSizeSp,
            )
            DriveBarButton(
                text = "Applications",
                onClick = {
                    appGridVisible = true
                    onOpenAppGrid()
                },
                modifier = Modifier
                    .weight(sideWeight)
                    .fillMaxHeight(BarSafeContentHeight),
                icon = Icons.Default.GridView
            )
        }
        AppGridMenu(
            visible = appGridVisible,
            onDismiss = { appGridVisible = false },
            palette = palette,
            grid = grid,
            onLaunchApp = onLaunchApp,
            defaultApps = defaultApps,
        )
    }
}
