package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.notifications.AppNotification
import com.github.gszp1.carassistant.notifications.NotificationSettings
import com.github.gszp1.carassistant.notifications.NotificationType
import com.github.gszp1.carassistant.ui.components.DrivePanel
import com.github.gszp1.carassistant.ui.components.DrivePopup
import com.github.gszp1.carassistant.ui.components.PanelPadding
import com.github.gszp1.carassistant.ui.components.dismissOnTap
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette

private const val DialogWidthFraction = 0.8f
private const val DialogPanelAlpha = 0.95f
private const val MessageLines = 3

private val DialogOrigin = TransformOrigin(0.5f, 0.5f)
private val ScreenInsetVertical = 48.dp
private val ContentSpacing = 12.dp
private val ConfigurationCorner = 12.dp
private val ConfigurationPadding = 16.dp
private val ConfigurationMinHeight = 96.dp

internal const val AddNotificationTitle = "New notification"
internal const val NotificationTitleLabel = "Title"
internal const val NotificationMessageLabel = "Message"
internal const val NotificationTypeLabel = "Type"
internal const val NoNotificationTypesMessage = "No notification types yet"
internal const val AddNotificationConfirm = "Add"

@Composable
fun AddNotificationDialog(
    visible: Boolean,
    template: AppNotification,
    onDismiss: () -> Unit,
    onAdd: (AppNotification, NotificationSettings) -> Unit,
    types: List<NotificationType>,
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
) {
    DrivePopup(
        visible = visible,
        onDismiss = onDismiss,
        label = "AddNotificationDialog",
        modifier = Modifier.fillMaxSize(),
        alignment = Alignment.Center,
        transformOrigin = DialogOrigin,
    ) {
        var title by rememberSaveable(template) { mutableStateOf(template.title) }
        var message by rememberSaveable(template) { mutableStateOf(template.message) }
        var type by remember(template) { mutableStateOf<NotificationType?>(null) }
        val settings = type?.let { picked -> remember(picked) { picked.newSettings() } }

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
                        text = AddNotificationTitle,
                        modifier = Modifier.fillMaxWidth(),
                        color = palette.barLabel,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(ContentSpacing),
                    ) {
                        NotificationField(
                            value = title,
                            onValueChange = { title = it },
                            label = NotificationTitleLabel,
                            palette = palette,
                        )
                        NotificationField(
                            value = message,
                            onValueChange = { message = it },
                            label = NotificationMessageLabel,
                            palette = palette,
                            maxLines = MessageLines,
                        )
                        NotificationTypeField(
                            types = types,
                            selected = type,
                            onSelect = { type = it },
                            palette = palette,
                        )
                        settings?.let { picked ->
                            NotificationConfiguration(settings = picked, palette = palette)
                        }
                    }
                    Button(
                        onClick = {
                            onAdd(
                                template.copy(
                                    title = title.trim(),
                                    message = message.trim(),
                                    longMessage = null,
                                ),
                                settings ?: return@Button,
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = settings?.isComplete == true && title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.iconAccent,
                            contentColor = palette.onAccent,
                        ),
                    ) {
                        Text(text = AddNotificationConfirm)
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    palette: DrivePalette,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    readOnly: Boolean = false,
    placeholder: String? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(text = label) },
        placeholder = placeholder?.let { { Text(text = it) } },
        trailingIcon = trailingIcon,
        readOnly = readOnly,
        singleLine = maxLines == 1,
        maxLines = maxLines,
        textStyle = MaterialTheme.typography.titleMedium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = palette.barLabel,
            unfocusedTextColor = palette.barLabel,
            focusedBorderColor = palette.iconAccent,
            unfocusedBorderColor = palette.barOutline,
            focusedLabelColor = palette.iconAccent,
            unfocusedLabelColor = palette.barLabel,
            focusedPlaceholderColor = palette.barLabel,
            unfocusedPlaceholderColor = palette.barLabel,
            cursorColor = palette.iconAccent,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationTypeField(
    types: List<NotificationType>,
    selected: NotificationType?,
    onSelect: (NotificationType) -> Unit,
    palette: DrivePalette,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        NotificationField(
            value = selected?.label.orEmpty(),
            onValueChange = {},
            label = NotificationTypeLabel,
            palette = palette,
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = palette.contentCenter,
        ) {
            if (types.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(text = NoNotificationTypesMessage) },
                    onClick = {},
                    enabled = false,
                    colors = MenuDefaults.itemColors(disabledTextColor = palette.barLabel),
                )
            } else {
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
}

@Composable
private fun NotificationConfiguration(
    settings: NotificationSettings,
    palette: DrivePalette,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ConfigurationMinHeight)
            .border(1.dp, palette.barOutline, RoundedCornerShape(ConfigurationCorner))
            .padding(ConfigurationPadding),
        contentAlignment = Alignment.Center,
    ) {
        settings.Controls(Modifier.fillMaxWidth())
    }
}
