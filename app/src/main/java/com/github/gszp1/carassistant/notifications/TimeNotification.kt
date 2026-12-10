package com.github.gszp1.carassistant.notifications

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.ui.components.DriveTextField
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val FieldSpacing = 12.dp

private val DateFormat = DateTimeFormatter.ofPattern("d MMM yyyy")
private val TimeFormat = DateTimeFormatter.ofPattern("HH:mm")

internal const val TimeNotificationLabel = "Time notification"
internal const val DateFieldLabel = "Date"
internal const val TimeFieldLabel = "Time"

object TimeNotificationType : NotificationType {

    override val label = TimeNotificationLabel

    override fun newSettings(): NotificationSettings = TimeNotificationSettings()
}

@Stable
class TimeNotificationSettings : NotificationSettings {

    var date: LocalDate? by mutableStateOf(null)

    var time: LocalTime? by mutableStateOf(null)

    override val isComplete: Boolean
        get() = date != null && time != null

    val dueAt: LocalDateTime?
        get() = LocalDateTime.of(date ?: return null, time ?: return null)

    @Composable
    override fun Controls(modifier: Modifier) {
        val context = LocalContext.current
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(FieldSpacing),
        ) {
            DriveTextField(
                value = date?.format(DateFormat).orEmpty(),
                onValueChange = {},
                label = DateFieldLabel,
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                onClick = { context.pickDate(date) { picked -> date = picked } },
            )
            DriveTextField(
                value = time?.format(TimeFormat).orEmpty(),
                onValueChange = {},
                label = TimeFieldLabel,
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                onClick = { context.pickTime(time) { picked -> time = picked } },
            )
        }
    }

    override fun deliver(notifier: Notifier, notification: AppNotification): Boolean {
        val due = dueAt ?: return false
        return notifier.schedule(notification, due)
    }
}

private fun Context.pickDate(current: LocalDate?, onPicked: (LocalDate) -> Unit) {
    val start = current ?: LocalDate.now()
    DatePickerDialog(
        this,
        { _, year, month, dayOfMonth -> onPicked(LocalDate.of(year, month + 1, dayOfMonth)) },
        start.year,
        start.monthValue - 1,
        start.dayOfMonth,
    ).show()
}

private fun Context.pickTime(current: LocalTime?, onPicked: (LocalTime) -> Unit) {
    val start = current ?: LocalTime.now()
    TimePickerDialog(
        this,
        { _, hour, minute -> onPicked(LocalTime.of(hour, minute)) },
        start.hour,
        start.minute,
        true,
    ).show()
}
