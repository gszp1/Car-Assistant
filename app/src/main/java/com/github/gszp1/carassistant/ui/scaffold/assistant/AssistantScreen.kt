package com.github.gszp1.carassistant.ui.scaffold.assistant

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.github.gszp1.carassistant.notifications.AppNotification
import com.github.gszp1.carassistant.notifications.NotificationChannels
import com.github.gszp1.carassistant.notifications.NotificationFeed
import com.github.gszp1.carassistant.notifications.PendingNotification
import com.github.gszp1.carassistant.notifications.notificationTypes
import com.github.gszp1.carassistant.notifications.rememberNotificationFeed
import com.github.gszp1.carassistant.statistics.FuelLog
import com.github.gszp1.carassistant.statistics.OdometerLog
import com.github.gszp1.carassistant.statistics.ServiceLog
import com.github.gszp1.carassistant.statistics.ServiceType
import com.github.gszp1.carassistant.statistics.UsageEventType
import com.github.gszp1.carassistant.statistics.latestByType
import com.github.gszp1.carassistant.statistics.odometerReadings
import com.github.gszp1.carassistant.statistics.odometerStatistics
import com.github.gszp1.carassistant.statistics.rememberFuelLog
import com.github.gszp1.carassistant.statistics.rememberOdometerLog
import com.github.gszp1.carassistant.statistics.rememberServiceLog
import com.github.gszp1.carassistant.statistics.rememberUsageCount
import com.github.gszp1.carassistant.statistics.statistics

@Composable
fun AssistantScreen(
    modifier: Modifier = Modifier,
    notifications: NotificationFeed = rememberNotificationFeed(),
    fuelLog: FuelLog = rememberFuelLog(),
    serviceLog: ServiceLog = rememberServiceLog(),
    odometerLog: OdometerLog = rememberOdometerLog(),
    onBack: (() -> Unit)? = null,
) {
    var addingNotification by rememberSaveable { mutableStateOf(false) }
    var addingFuelEntry by rememberSaveable { mutableStateOf(false) }
    var addingServiceRecord by rememberSaveable { mutableStateOf(false) }
    var addingOdometerReading by rememberSaveable { mutableStateOf(false) }
    var selectingToRemove by rememberSaveable { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(emptySet<Int>()) }
    var selectingEntries by rememberSaveable { mutableStateOf(false) }
    var selectedEntries by remember { mutableStateOf(emptySet<EntryKey>()) }
    val template = remember(addingNotification) { blankNotification() }
    val fuelStatistics = remember(fuelLog.entries) { fuelLog.entries.statistics() }
    val navigationLaunches = rememberUsageCount(UsageEventType.NAVIGATION)
    val lastServices = remember(serviceLog.records) { serviceLog.records.latestByType() }
    // A refuel with a mileage reading counts towards the odometer statistics too, so both ways
    // of noting the mileage down end up in the same figures.
    val odometer = remember(odometerLog.readings, fuelLog.entries) {
        (odometerLog.readings + fuelLog.entries.odometerReadings()).odometerStatistics()
    }
    val types = notificationTypes(
        currentKilometers = odometer.currentKilometers,
        lastInspection = lastServices[ServiceType.INSPECTION],
    )

    LaunchedEffect(odometer.currentKilometers, notifications.pending) {
        odometer.currentKilometers?.let(notifications::deliverReached)
    }

    AssistantScaffold(
        modifier = modifier,
        onBack = onBack,
        menuItems = { tab ->
            assistantMenuItems(
                tab = tab,
                onAddOdometerReading = { addingOdometerReading = true },
                onAddFuelEntry = { addingFuelEntry = true },
                onAddServiceRecord = { addingServiceRecord = true },
                onRemoveEntries = {
                    selectingEntries = !selectingEntries
                    selectedEntries = emptySet()
                },
                onAddNotification = { addingNotification = true },
                onRemoveNotifications = {
                    selectingToRemove = !selectingToRemove
                    selectedIds = emptySet()
                },
            )
        },
        content = { tab ->
            when (tab) {
                AssistantTab.ENTRIES -> EntriesScreen(
                    refuels = fuelLog.entries,
                    services = serviceLog.records,
                    readings = odometerLog.readings,
                    selecting = selectingEntries,
                    selectedKeys = selectedEntries,
                    onToggleSelection = { key ->
                        selectedEntries = if (key in selectedEntries) {
                            selectedEntries - key
                        } else {
                            selectedEntries + key
                        }
                    },
                    onRemoveSelected = {
                        fuelLog.remove(selectedEntries.idsOf(EntryKind.REFUEL))
                        serviceLog.remove(selectedEntries.idsOf(EntryKind.SERVICE))
                        odometerLog.remove(selectedEntries.idsOf(EntryKind.READING))
                        selectedEntries = emptySet()
                        selectingEntries = false
                    },
                    onCancelSelection = {
                        selectedEntries = emptySet()
                        selectingEntries = false
                    },
                )
                AssistantTab.NOTIFICATIONS -> NotificationList(
                    notifications = notifications.pending,
                    selecting = selectingToRemove,
                    selectedIds = selectedIds,
                    onToggleSelection = { notification ->
                        selectedIds = if (notification.id in selectedIds) {
                            selectedIds - notification.id
                        } else {
                            selectedIds + notification.id
                        }
                    },
                    onRemoveSelected = {
                        notifications.remove(
                            notifications.pending.filter { it.id in selectedIds },
                        )
                        selectedIds = emptySet()
                        selectingToRemove = false
                    },
                    onCancelSelection = {
                        selectedIds = emptySet()
                        selectingToRemove = false
                    },
                )
                AssistantTab.STATISTICS -> StatisticsScreen(
                    statistics = fuelStatistics,
                    odometer = odometer,
                    navigationLaunches = navigationLaunches,
                    lastServices = lastServices,
                )
            }
        },
    )

    AddOdometerReadingDialog(
        visible = addingOdometerReading,
        currentKilometers = odometer.currentKilometers,
        onDismiss = { addingOdometerReading = false },
        onAdd = { kilometers ->
            odometerLog.add(kilometers)
            addingOdometerReading = false
        },
    )

    AddFuelEntryDialog(
        visible = addingFuelEntry,
        currentKilometers = odometer.currentKilometers,
        onDismiss = { addingFuelEntry = false },
        onAdd = { liters, pricePerLiter, reading, filledUp ->
            fuelLog.add(liters, pricePerLiter, reading, filledUp)
            addingFuelEntry = false
        },
    )

    AddServiceRecordDialog(
        visible = addingServiceRecord,
        onDismiss = { addingServiceRecord = false },
        onAdd = { type, performedOn ->
            serviceLog.add(type, performedOn)
            addingServiceRecord = false
        },
    )

    AddNotificationDialog(
        visible = addingNotification,
        template = template,
        types = types,
        onDismiss = { addingNotification = false },
        onAdd = { notification, settings ->
            notifications.add(notification, settings)
            addingNotification = false
        },
    )
}

private fun blankNotification() = AppNotification(
    channel = NotificationChannels.UPDATES,
    title = "",
    message = "",
)
