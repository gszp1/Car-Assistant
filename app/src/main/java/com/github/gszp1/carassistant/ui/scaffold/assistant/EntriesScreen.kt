package com.github.gszp1.carassistant.ui.scaffold.assistant

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.statistics.FuelEntry
import com.github.gszp1.carassistant.statistics.OdometerReading
import com.github.gszp1.carassistant.statistics.ServiceRecord
import com.github.gszp1.carassistant.statistics.ServiceType
import com.github.gszp1.carassistant.statistics.formatDay
import com.github.gszp1.carassistant.statistics.formatKilometers
import com.github.gszp1.carassistant.statistics.formatLiters
import com.github.gszp1.carassistant.statistics.formatPricePerLiter
import com.github.gszp1.carassistant.ui.theme.CarAssistantTheme
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette
import com.github.gszp1.carassistant.ui.theme.Styles
import java.time.LocalDate

private val ListPadding = 16.dp
private val RowSpacing = 8.dp
private val RowPadding = 16.dp
private val RowCorner = 12.dp
private val SelectIconSize = 26.dp
private val SelectIconSpacing = 12.dp
private val HeaderPadding = 4.dp
private val DetailSpacing = 2.dp

private const val NightMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
private const val DayMode = Configuration.UI_MODE_NIGHT_NO or Configuration.UI_MODE_TYPE_NORMAL

private const val DetailSeparator = " · "

internal const val RefuelsHeader = "Refuels"
internal const val ServicesHeader = "Services"
internal const val ReadingsHeader = "Odometer readings"
internal const val PartialFillNote = "partial fill"
internal const val NoEntriesMessage = "Nothing logged yet"

enum class EntryKind {
    REFUEL,
    SERVICE,
    READING,
}

data class EntryKey(val kind: EntryKind, val id: Int)

fun Set<EntryKey>.idsOf(kind: EntryKind): List<Int> =
    filter { key -> key.kind == kind }.map(EntryKey::id)

@Composable
fun EntriesScreen(
    refuels: List<FuelEntry>,
    services: List<ServiceRecord>,
    readings: List<OdometerReading>,
    modifier: Modifier = Modifier,
    selecting: Boolean = false,
    selectedKeys: Set<EntryKey> = emptySet(),
    onToggleSelection: (EntryKey) -> Unit = {},
    onRemoveSelected: () -> Unit = {},
    onCancelSelection: () -> Unit = {},
    palette: DrivePalette = LocalDrivePalette.current,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(ListPadding),
        verticalArrangement = Arrangement.spacedBy(RowSpacing),
    ) {
        if (refuels.isEmpty() && services.isEmpty() && readings.isEmpty()) {
            EmptyMessage(palette)
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(RowSpacing),
            ) {
                section(
                    header = RefuelsHeader,
                    items = refuels,
                    kind = EntryKind.REFUEL,
                    id = FuelEntry::id,
                    title = { entry -> entry.amountAndPrice() },
                    detail = { entry -> entry.dayAndMileage() },
                    selecting = selecting,
                    selectedKeys = selectedKeys,
                    onToggleSelection = onToggleSelection,
                    palette = palette,
                )
                section(
                    header = ServicesHeader,
                    items = services,
                    kind = EntryKind.SERVICE,
                    id = ServiceRecord::id,
                    title = { record -> record.type.label },
                    detail = { record -> formatDay(record.performedOn) },
                    selecting = selecting,
                    selectedKeys = selectedKeys,
                    onToggleSelection = onToggleSelection,
                    palette = palette,
                )
                section(
                    header = ReadingsHeader,
                    items = readings,
                    kind = EntryKind.READING,
                    id = OdometerReading::id,
                    title = { reading -> formatKilometers(reading.kilometers) },
                    detail = { reading -> formatDay(reading.readOn) },
                    selecting = selecting,
                    selectedKeys = selectedKeys,
                    onToggleSelection = onToggleSelection,
                    palette = palette,
                )
            }
        }

        if (selecting) {
            SelectionActions(
                canRemove = selectedKeys.isNotEmpty(),
                onRemoveSelected = onRemoveSelected,
                onCancelSelection = onCancelSelection,
                palette = palette,
            )
        }
    }
}

private fun <T> LazyListScope.section(
    header: String,
    items: List<T>,
    kind: EntryKind,
    id: (T) -> Int,
    title: (T) -> String,
    detail: (T) -> String,
    selecting: Boolean,
    selectedKeys: Set<EntryKey>,
    onToggleSelection: (EntryKey) -> Unit,
    palette: DrivePalette,
) {
    if (items.isEmpty()) return

    item(key = header) { SectionHeader(text = header, palette = palette) }
    items(items, key = { item -> "$kind-${id(item)}" }) { item ->
        val key = EntryKey(kind = kind, id = id(item))
        EntryRow(
            title = title(item),
            detail = detail(item),
            selecting = selecting,
            selected = key in selectedKeys,
            onToggleSelection = { onToggleSelection(key) },
            palette = palette,
        )
    }
}

@Composable
private fun SectionHeader(text: String, palette: DrivePalette) {
    Text(
        text = text,
        modifier = Modifier.padding(horizontal = HeaderPadding),
        color = palette.barLabel,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
private fun EntryRow(
    title: String,
    detail: String,
    selecting: Boolean,
    selected: Boolean,
    onToggleSelection: () -> Unit,
    palette: DrivePalette,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (selecting) Modifier.clickable(onClick = onToggleSelection) else Modifier),
        shape = RoundedCornerShape(RowCorner),
        color = palette.contentCenter,
        border = BorderStroke(1.dp, palette.barOutline),
    ) {
        Row(
            modifier = Modifier.padding(RowPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SelectIconSpacing),
        ) {
            if (selecting) {
                Icon(
                    imageVector = if (selected) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.RadioButtonUnchecked
                    },
                    contentDescription = null,
                    tint = if (selected) palette.iconAccent else palette.barLabel,
                    modifier = Modifier.size(SelectIconSize),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(DetailSpacing)) {
                Text(
                    text = title,
                    color = palette.iconAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = detail,
                    color = palette.barLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.EmptyMessage(palette: DrivePalette) {
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = NoEntriesMessage,
            color = palette.barLabel,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

private fun FuelEntry.amountAndPrice(): String =
    formatLiters(liters) + DetailSeparator + formatPricePerLiter(pricePerLiter)

private fun FuelEntry.dayAndMileage(): String = buildList {
    add(formatDay(filledOn))
    odometer?.let { reading -> add(formatKilometers(reading)) }
    if (!filledUp) add(PartialFillNote)
}.joinToString(DetailSeparator)

private val PreviewRefuels = listOf(
    FuelEntry(
        id = 2,
        filledOn = LocalDate.of(2026, 12, 20),
        liters = 37.0,
        pricePerLiter = 6.19,
        odometer = 184_320,
    ),
    FuelEntry(
        id = 1,
        filledOn = LocalDate.of(2026, 12, 6),
        liters = 12.4,
        pricePerLiter = 6.45,
        filledUp = false,
    ),
)

private val PreviewServices = listOf(
    ServiceRecord(id = 1, type = ServiceType.OIL_CHANGE, performedOn = LocalDate.of(2026, 9, 14)),
)

private val PreviewReadings = listOf(
    OdometerReading(id = 1, readOn = LocalDate.of(2026, 11, 2), kilometers = 183_084),
)

@Preview(name = "Entries – night", widthDp = 960, heightDp = 540, uiMode = NightMode)
@Preview(name = "Entries – day", widthDp = 960, heightDp = 540, uiMode = DayMode)
@Composable
private fun EntriesScreenPreview() {
    CarAssistantTheme(style = Styles.AQUAMARINE) {
        EntriesScreen(
            refuels = PreviewRefuels,
            services = PreviewServices,
            readings = PreviewReadings,
        )
    }
}

@Preview(name = "Entries – selecting", widthDp = 960, heightDp = 540, uiMode = NightMode)
@Composable
private fun EntriesScreenSelectingPreview() {
    CarAssistantTheme(style = Styles.AQUAMARINE) {
        EntriesScreen(
            refuels = PreviewRefuels,
            services = PreviewServices,
            readings = PreviewReadings,
            selecting = true,
            selectedKeys = setOf(EntryKey(EntryKind.REFUEL, 1)),
        )
    }
}

@Preview(name = "Entries – empty", widthDp = 960, heightDp = 540, uiMode = NightMode)
@Composable
private fun EntriesScreenEmptyPreview() {
    CarAssistantTheme(style = Styles.AQUAMARINE) {
        EntriesScreen(refuels = emptyList(), services = emptyList(), readings = emptyList())
    }
}
