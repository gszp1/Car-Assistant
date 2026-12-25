package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.statistics.ServiceType
import com.github.gszp1.carassistant.statistics.formatDay
import com.github.gszp1.carassistant.ui.components.DrivePanel
import com.github.gszp1.carassistant.ui.components.DrivePopup
import com.github.gszp1.carassistant.ui.components.DriveTextField
import com.github.gszp1.carassistant.ui.components.PanelPadding
import com.github.gszp1.carassistant.ui.components.dismissOnTap
import com.github.gszp1.carassistant.ui.components.pickDate
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette
import java.time.LocalDate

private const val DialogWidthFraction = 0.8f
private const val DialogPanelAlpha = 0.95f

private val DialogOrigin = TransformOrigin(0.5f, 0.5f)
private val ScreenInsetVertical = 48.dp
private val ContentSpacing = 12.dp

internal const val AddServiceRecordTitle = "New service"
internal const val ServiceTypeLabel = "What was done"
internal const val ServiceDateLabel = "Date"
internal const val AddServiceRecordConfirm = "Add"

@Composable
fun AddServiceRecordDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onAdd: (ServiceType, LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    types: List<ServiceType> = ServiceType.entries,
    palette: DrivePalette = LocalDrivePalette.current,
) {
    DrivePopup(
        visible = visible,
        onDismiss = onDismiss,
        label = "AddServiceRecordDialog",
        modifier = Modifier.fillMaxSize(),
        alignment = Alignment.Center,
        transformOrigin = DialogOrigin,
    ) {
        var type by remember(visible) { mutableStateOf<ServiceType?>(null) }
        var performedOn by remember(visible) { mutableStateOf<LocalDate?>(null) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .dismissOnTap(onDismiss)
                .imePadding()
                .padding(vertical = ScreenInsetVertical),
            contentAlignment = Alignment.Center,
        ) {
            DrivePanel(
                modifier = modifier
                    .fillMaxWidth(DialogWidthFraction)
                    .dismissOnTap {},
                palette = palette,
                alpha = DialogPanelAlpha,
            ) {
                Column(
                    modifier = Modifier.padding(PanelPadding),
                    verticalArrangement = Arrangement.spacedBy(ContentSpacing),
                ) {
                    Text(
                        text = AddServiceRecordTitle,
                        modifier = Modifier.fillMaxWidth(),
                        color = palette.barLabel,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    ServiceTypeField(
                        types = types,
                        selected = type,
                        onSelect = { picked -> type = picked },
                        palette = palette,
                    )
                    ServiceDateField(
                        performedOn = performedOn,
                        onPick = { picked -> performedOn = picked },
                        palette = palette,
                    )
                    Button(
                        onClick = {
                            onAdd(type ?: return@Button, performedOn ?: return@Button)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = type != null && performedOn != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.iconAccent,
                            contentColor = palette.onAccent,
                        ),
                    ) {
                        Text(text = AddServiceRecordConfirm)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceTypeField(
    types: List<ServiceType>,
    selected: ServiceType?,
    onSelect: (ServiceType) -> Unit,
    palette: DrivePalette,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        DriveTextField(
            value = selected?.label.orEmpty(),
            onValueChange = {},
            label = ServiceTypeLabel,
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            palette = palette,
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = palette.contentCenter,
        ) {
            types.forEach { type ->
                DropdownMenuItem(
                    text = { Text(text = type.label) },
                    onClick = {
                        onSelect(type)
                        expanded = false
                    },
                    colors = MenuDefaults.itemColors(textColor = palette.barLabel),
                )
            }
        }
    }
}

@Composable
private fun ServiceDateField(
    performedOn: LocalDate?,
    onPick: (LocalDate) -> Unit,
    palette: DrivePalette,
) {
    val context = LocalContext.current
    DriveTextField(
        value = performedOn?.let(::formatDay).orEmpty(),
        onValueChange = {},
        label = ServiceDateLabel,
        readOnly = true,
        onClick = { context.pickDate(performedOn, onPick) },
        palette = palette,
    )
}
