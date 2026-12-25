package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.ui.theme.DrivePalette

private val ButtonSpacing = 8.dp

private val RemoveButtonColor = Color(0xFFC62828)
private val RemoveButtonContent = Color(0xFFFFFFFF)

internal const val RemoveSelectedLabel = "Remove"
internal const val CancelSelectionLabel = "Cancel"

@Composable
internal fun SelectionActions(
    canRemove: Boolean,
    onRemoveSelected: () -> Unit,
    onCancelSelection: () -> Unit,
    palette: DrivePalette,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ButtonSpacing),
    ) {
        OutlinedButton(
            onClick = onCancelSelection,
            modifier = Modifier.weight(1f),
            border = BorderStroke(1.dp, palette.barOutline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.iconAccent),
        ) {
            Text(text = CancelSelectionLabel)
        }
        Button(
            onClick = onRemoveSelected,
            modifier = Modifier.weight(1f),
            enabled = canRemove,
            colors = ButtonDefaults.buttonColors(
                containerColor = RemoveButtonColor,
                contentColor = RemoveButtonContent,
            ),
        ) {
            Text(text = RemoveSelectedLabel)
        }
    }
}
