package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import com.github.gszp1.carassistant.ui.scaffold.drive.DriveBarButton
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import androidx.compose.ui.unit.dp

internal val AssistantBarAccentHeight = 3.dp

private val AssistantBarIconSize = 28.dp

internal enum class AssistantBarAccent { TOP, BOTTOM }

@Composable
internal fun AssistantBar(
    palette: DrivePalette,
    accent: AssistantBarAccent,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .background(palette.contentCenter)
    ) {
        if (accent == AssistantBarAccent.TOP) {
            AssistantBarAccentLine(palette)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            content = content,
        )
        if (accent == AssistantBarAccent.BOTTOM) {
            AssistantBarAccentLine(palette)
        }
    }
}

@Composable
internal fun AssistantBarItem(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DriveBarButton(
        text = text,
        onClick = onClick,
        modifier = modifier.fillMaxHeight(),
        icon = icon,
        shape = RectangleShape,
    )
}

@Composable
internal fun AssistantBarIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    palette: DrivePalette,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.fillMaxHeight(),
        shape = RectangleShape,
        colors = ButtonDefaults.textButtonColors(contentColor = palette.iconAccent),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(AssistantBarIconSize),
        )
    }
}

@Composable
private fun AssistantBarAccentLine(palette: DrivePalette) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(AssistantBarAccentHeight)
            .background(palette.barCenter)
    )
}
