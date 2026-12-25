package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.statistics.formatKilometers
import com.github.gszp1.carassistant.statistics.parseKilometers
import com.github.gszp1.carassistant.ui.components.DrivePanel
import com.github.gszp1.carassistant.ui.components.DrivePopup
import com.github.gszp1.carassistant.ui.components.DriveTextField
import com.github.gszp1.carassistant.ui.components.PanelPadding
import com.github.gszp1.carassistant.ui.components.dismissOnTap
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette

private const val DialogWidthFraction = 0.8f
private const val DialogPanelAlpha = 0.95f

private val DialogOrigin = TransformOrigin(0.5f, 0.5f)
private val ScreenInsetVertical = 48.dp
private val ContentSpacing = 12.dp

private val WholeNumberKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)

internal const val AddOdometerReadingTitle = "New odometer reading"
internal const val OdometerLabel = "Odometer (km)"
internal const val AddOdometerReadingConfirm = "Add"

internal fun currentOdometerHint(kilometers: Int): String =
    "Currently ${formatKilometers(kilometers)}"

@Composable
fun AddOdometerReadingDialog(
    visible: Boolean,
    currentKilometers: Int?,
    onDismiss: () -> Unit,
    onAdd: (kilometers: Int) -> Unit,
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
) {
    DrivePopup(
        visible = visible,
        onDismiss = onDismiss,
        label = "AddOdometerReadingDialog",
        modifier = Modifier.fillMaxSize(),
        alignment = Alignment.Center,
        transformOrigin = DialogOrigin,
    ) {
        var kilometers by rememberSaveable(visible) { mutableStateOf("") }

        val reading = parseKilometers(kilometers)
        val isAcceptable = reading != null && reading >= (currentKilometers ?: 0)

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
                        text = AddOdometerReadingTitle,
                        modifier = Modifier.fillMaxWidth(),
                        color = palette.barLabel,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    DriveTextField(
                        value = kilometers,
                        onValueChange = { kilometers = it },
                        label = OdometerLabel,
                        keyboardOptions = WholeNumberKeyboard,
                        palette = palette,
                    )
                    currentKilometers?.let { current ->
                        Text(
                            text = currentOdometerHint(current),
                            modifier = Modifier.fillMaxWidth(),
                            color = palette.barLabel,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Button(
                        onClick = { onAdd(reading ?: return@Button) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = isAcceptable,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.iconAccent,
                            contentColor = palette.onAccent,
                        ),
                    ) {
                        Text(text = AddOdometerReadingConfirm)
                    }
                }
            }
        }
    }
}
