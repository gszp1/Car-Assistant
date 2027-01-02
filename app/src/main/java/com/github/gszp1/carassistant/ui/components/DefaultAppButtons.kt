package com.github.gszp1.carassistant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.launcher.DefaultAppRole
import com.github.gszp1.carassistant.launcher.DefaultApps
import com.github.gszp1.carassistant.launcher.GridApp
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette

private val ButtonSpacing = 8.dp
private val ButtonCorner = 12.dp
private val ButtonPaddingHorizontal = 12.dp
private val ButtonPaddingVertical = 6.dp
private val ButtonIconSize = 32.dp

@Composable
internal fun DefaultAppButtons(
    defaultApps: DefaultApps,
    onChooseApp: (DefaultAppRole) -> Unit,
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
) {
    if (isPortrait()) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(ButtonSpacing),
        ) {
            DefaultAppRole.entries.forEach { role ->
                DefaultAppButton(
                    role = role,
                    app = defaultApps.selected(role),
                    onClick = { onChooseApp(role) },
                    modifier = Modifier.fillMaxWidth(),
                    palette = palette,
                )
            }
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonSpacing),
        ) {
            DefaultAppRole.entries.forEach { role ->
                DefaultAppButton(
                    role = role,
                    app = defaultApps.selected(role),
                    onClick = { onChooseApp(role) },
                    modifier = Modifier.weight(1f),
                    palette = palette,
                )
            }
        }
    }
}

@Composable
private fun DefaultAppButton(
    role: DefaultAppRole,
    app: GridApp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(ButtonCorner),
        color = Color.Transparent,
        contentColor = palette.iconAccent,
        border = BorderStroke(1.dp, palette.barOutline),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = ButtonPaddingHorizontal,
                vertical = ButtonPaddingVertical,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ButtonSpacing),
        ) {
            AppIcon(packageName = app.packageName, modifier = Modifier.size(ButtonIconSize))
            Column {
                Text(
                    text = "Default ${role.label.lowercase()}",
                    color = palette.barLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = app.label,
                    color = palette.iconAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
