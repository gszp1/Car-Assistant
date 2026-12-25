package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.statistics.parseAmount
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

private val DecimalKeyboard = KeyboardOptions(keyboardType = KeyboardType.Decimal)
private val WholeNumberKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)

internal const val AddFuelEntryTitle = "New refuel"
internal const val LitersLabel = "Liters"
internal const val PricePerLiterLabel = "Price per liter (zł)"
internal const val FuelOdometerLabel = "Odometer (km, optional)"
internal const val FilledUpLabel = "Filled the tank up"
internal const val AddFuelEntryConfirm = "Add"

@Composable
fun AddFuelEntryDialog(
    visible: Boolean,
    currentKilometers: Int?,
    onDismiss: () -> Unit,
    onAdd: (liters: Double, pricePerLiter: Double, odometer: Int?, filledUp: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
) {
    DrivePopup(
        visible = visible,
        onDismiss = onDismiss,
        label = "AddFuelEntryDialog",
        modifier = Modifier.fillMaxSize(),
        alignment = Alignment.Center,
        transformOrigin = DialogOrigin,
    ) {
        var liters by rememberSaveable(visible) { mutableStateOf("") }
        var pricePerLiter by rememberSaveable(visible) { mutableStateOf("") }
        var odometer by rememberSaveable(visible) { mutableStateOf("") }
        var filledUp by rememberSaveable(visible) { mutableStateOf(true) }

        val amount = parseAmount(liters)
        val price = parseAmount(pricePerLiter)
        val reading = parseKilometers(odometer)
        // An empty field is fine, but a reading below the mileage already logged is a typo that
        // would skew every distance measured after it.
        val isReadingAcceptable = odometer.isBlank() ||
            (reading != null && reading >= (currentKilometers ?: 0))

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
                        text = AddFuelEntryTitle,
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
                        DriveTextField(
                            value = liters,
                            onValueChange = { liters = it },
                            label = LitersLabel,
                            keyboardOptions = DecimalKeyboard,
                            palette = palette,
                        )
                        DriveTextField(
                            value = pricePerLiter,
                            onValueChange = { pricePerLiter = it },
                            label = PricePerLiterLabel,
                            keyboardOptions = DecimalKeyboard,
                            palette = palette,
                        )
                        DriveTextField(
                            value = odometer,
                            onValueChange = { odometer = it },
                            label = FuelOdometerLabel,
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
                        FilledUpToggle(
                            filledUp = filledUp,
                            onToggle = { filledUp = it },
                            palette = palette,
                        )
                    }
                    Button(
                        onClick = {
                            onAdd(
                                amount ?: return@Button,
                                price ?: return@Button,
                                reading,
                                filledUp,
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = amount != null && price != null && isReadingAcceptable,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.iconAccent,
                            contentColor = palette.onAccent,
                        ),
                    ) {
                        Text(text = AddFuelEntryConfirm)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilledUpToggle(
    filledUp: Boolean,
    onToggle: (Boolean) -> Unit,
    palette: DrivePalette,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ContentSpacing),
    ) {
        Text(
            text = FilledUpLabel,
            modifier = Modifier.weight(1f),
            color = palette.barLabel,
            style = MaterialTheme.typography.titleMedium,
        )
        Switch(
            checked = filledUp,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onAccent,
                checkedTrackColor = palette.iconAccent,
                checkedBorderColor = palette.iconAccent,
                uncheckedThumbColor = palette.barLabel,
                uncheckedTrackColor = palette.contentCenter,
                uncheckedBorderColor = palette.barOutline,
            ),
        )
    }
}
