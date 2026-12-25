package com.github.gszp1.carassistant.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.statistics.formatDay
import com.github.gszp1.carassistant.ui.components.DriveTextField
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

private val FieldSpacing = 12.dp

private val WholeNumberKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)

private val ReminderTime: LocalTime = LocalTime.of(9, 0)

internal const val ServiceIntervalNotificationLabel = "Inspection (months)"
internal const val MonthsFieldLabel = "Every (months)"
internal const val NoMonthsMessage = "Enter how often the inspection is due"

internal fun dueOnHint(day: LocalDate): String = "Due on ${formatDay(day)}"

class ServiceIntervalNotificationType(
    private val lastInspection: LocalDate?,
) : NotificationType {

    override val label = ServiceIntervalNotificationLabel

    override fun newSettings(): NotificationSettings =
        ServiceIntervalNotificationSettings(lastInspection)
}

@Stable
class ServiceIntervalNotificationSettings(
    private val lastInspection: LocalDate?,
    private val today: () -> LocalDate = LocalDate::now,
) : NotificationSettings {

    var months: String by mutableStateOf("")

    val dueOn: LocalDate?
        get() {
            val interval = months.trim().toIntOrNull()?.takeIf { count -> count > 0 } ?: return null
            return (lastInspection ?: today()).plusMonths(interval.toLong())
        }

    override val isComplete: Boolean
        get() = dueOn != null

    @Composable
    override fun Controls(modifier: Modifier) {
        val palette = LocalDrivePalette.current
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(FieldSpacing),
        ) {
            DriveTextField(
                value = months,
                onValueChange = { months = it },
                label = MonthsFieldLabel,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = WholeNumberKeyboard,
            )
            Text(
                text = dueOn?.let(::dueOnHint) ?: NoMonthsMessage,
                modifier = Modifier.fillMaxWidth(),
                color = palette.barLabel,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }

    override fun plan(notification: AppNotification): PendingNotification? = PendingNotification(
        channel = notification.channel,
        title = notification.title,
        message = notification.message,
        dueAt = LocalDateTime.of(dueOn ?: return null, ReminderTime),
    )
}
