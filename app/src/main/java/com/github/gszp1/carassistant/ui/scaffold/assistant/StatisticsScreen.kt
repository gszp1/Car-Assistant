package com.github.gszp1.carassistant.ui.scaffold.assistant

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.statistics.FuelStatistics
import com.github.gszp1.carassistant.statistics.OdometerStatistics
import com.github.gszp1.carassistant.statistics.ServiceType
import com.github.gszp1.carassistant.statistics.formatDaysSince
import com.github.gszp1.carassistant.statistics.formatConsumption
import com.github.gszp1.carassistant.statistics.formatCostPer100Kilometers
import com.github.gszp1.carassistant.statistics.formatDistancePerDay
import com.github.gszp1.carassistant.statistics.formatKilometers
import com.github.gszp1.carassistant.statistics.formatLiters
import com.github.gszp1.carassistant.statistics.formatMoney
import com.github.gszp1.carassistant.statistics.formatPricePerLiter
import com.github.gszp1.carassistant.statistics.formatDay
import com.github.gszp1.carassistant.ui.theme.CarAssistantTheme
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette
import com.github.gszp1.carassistant.ui.theme.Styles
import java.time.LocalDate

private val ScreenPadding = 16.dp
private val RowSpacing = 8.dp
private val RowPadding = 16.dp
private val RowCorner = 12.dp
private val ValueSpacing = 16.dp

private const val NightMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
private const val DayMode = Configuration.UI_MODE_NIGHT_NO or Configuration.UI_MODE_TYPE_NORMAL

internal const val OdometerLabelRow = "Odometer"
internal const val DistanceLoggedLabel = "Distance logged"
internal const val SinceLastReadingLabel = "Since last reading"
internal const val AveragePerDayLabel = "Average per day"
internal const val ConsumptionLabel = "Fuel consumption"
internal const val CostPer100KilometersLabel = "Cost per 100 km"
internal const val FuelCostLabel = "Fuel cost"
internal const val FuelBoughtLabel = "Fuel bought"
internal const val AveragePriceLabel = "Average price"
internal const val RefuelCountLabel = "Refuels"
internal const val LastRefuelLabel = "Last refuel"
internal const val NavigationLaunchesLabel = "Navigation starts"
internal const val NoFuelEntriesMessage = "Add a refuel from the menu to see fuel statistics"
internal const val NoOdometerReadingsMessage =
    "Add two odometer readings from the menu to see the distance between them"
internal const val NoConsumptionMessage =
    "Note the mileage on two refuels that filled the tank up to see consumption"

@Composable
fun StatisticsScreen(
    statistics: FuelStatistics,
    odometer: OdometerStatistics,
    navigationLaunches: Int,
    lastServices: Map<ServiceType, LocalDate>,
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(RowSpacing),
    ) {
        StatisticRow(
            label = OdometerLabelRow,
            value = formatKilometers(odometer.currentKilometers),
            palette = palette,
        )
        StatisticRow(
            label = DistanceLoggedLabel,
            value = formatKilometers(odometer.distanceLogged),
            palette = palette,
        )
        StatisticRow(
            label = SinceLastReadingLabel,
            value = formatKilometers(odometer.sinceLastReading),
            palette = palette,
        )
        StatisticRow(
            label = AveragePerDayLabel,
            value = formatDistancePerDay(odometer.averagePerDay),
            palette = palette,
        )
        StatisticRow(
            label = ConsumptionLabel,
            value = formatConsumption(statistics.averageConsumption),
            palette = palette,
        )
        StatisticRow(
            label = CostPer100KilometersLabel,
            value = formatCostPer100Kilometers(statistics.costPer100Kilometers),
            palette = palette,
        )
        StatisticRow(
            label = FuelCostLabel,
            value = formatMoney(statistics.totalCost),
            palette = palette,
        )
        StatisticRow(
            label = FuelBoughtLabel,
            value = formatLiters(statistics.totalLiters),
            palette = palette,
        )
        StatisticRow(
            label = AveragePriceLabel,
            value = formatPricePerLiter(statistics.averagePricePerLiter),
            palette = palette,
        )
        StatisticRow(
            label = RefuelCountLabel,
            value = statistics.refuelCount.toString(),
            palette = palette,
        )
        StatisticRow(
            label = LastRefuelLabel,
            value = formatDaysSince(statistics.daysSinceLastRefuel),
            palette = palette,
        )
        ServiceType.entries.forEach { type ->
            StatisticRow(
                label = type.statisticLabel,
                value = formatDay(lastServices[type]),
                palette = palette,
            )
        }
        StatisticRow(
            label = NavigationLaunchesLabel,
            value = navigationLaunches.toString(),
            palette = palette,
        )
        if (odometer.readingCount < 2) {
            HintMessage(text = NoOdometerReadingsMessage, palette = palette)
        }
        if (statistics.refuelCount == 0) {
            HintMessage(text = NoFuelEntriesMessage, palette = palette)
        } else if (statistics.averageConsumption == null) {
            HintMessage(text = NoConsumptionMessage, palette = palette)
        }
    }
}

@Composable
private fun HintMessage(text: String, palette: DrivePalette) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth(),
        color = palette.barLabel,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun StatisticRow(
    label: String,
    value: String,
    palette: DrivePalette,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(RowCorner),
        color = palette.contentCenter,
        border = BorderStroke(1.dp, palette.barOutline),
    ) {
        Row(
            modifier = Modifier.padding(RowPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ValueSpacing),
        ) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                color = palette.barLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = value,
                color = palette.iconAccent,
                maxLines = 1,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Preview(name = "Statistics – night", widthDp = 960, heightDp = 540, uiMode = NightMode)
@Preview(name = "Statistics – day", widthDp = 960, heightDp = 540, uiMode = DayMode)
@Composable
private fun StatisticsScreenPreview() {
    CarAssistantTheme(style = Styles.AQUAMARINE) {
        StatisticsScreen(
            statistics = FuelStatistics(
                refuelCount = 4,
                totalLiters = 167.4,
                totalCost = 1_042.18,
                averagePricePerLiter = 6.23,
                daysSinceLastRefuel = 6,
                averageConsumption = 7.4,
                costPer100Kilometers = 46.1,
            ),
            odometer = OdometerStatistics(
                readingCount = 5,
                currentKilometers = 184_320,
                distanceLogged = 7_480,
                sinceLastReading = 1_236,
                averagePerDay = 41.7,
            ),
            navigationLaunches = 27,
            lastServices = mapOf(
                ServiceType.OIL_CHANGE to LocalDate.of(2026, 9, 14),
                ServiceType.INSPECTION to LocalDate.of(2026, 4, 2),
            ),
        )
    }
}

@Preview(name = "Statistics – empty", widthDp = 960, heightDp = 540, uiMode = NightMode)
@Composable
private fun StatisticsScreenEmptyPreview() {
    CarAssistantTheme(style = Styles.AQUAMARINE) {
        StatisticsScreen(
            statistics = FuelStatistics.Empty,
            odometer = OdometerStatistics.Empty,
            navigationLaunches = 0,
            lastServices = emptyMap(),
        )
    }
}
