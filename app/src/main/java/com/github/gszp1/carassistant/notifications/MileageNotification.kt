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
import com.github.gszp1.carassistant.statistics.formatKilometers
import com.github.gszp1.carassistant.statistics.parseKilometers
import com.github.gszp1.carassistant.ui.components.DriveTextField
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette

private val FieldSpacing = 12.dp

private val WholeNumberKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)

internal const val MileageNotificationLabel = "Oil change (km)"
internal const val IntervalFieldLabel = "Every (km)"
internal const val NoMileageMessage = "Log an odometer reading first"
internal const val NoIntervalMessage = "Enter how far ahead to remind you"

internal fun dueAtHint(kilometers: Int): String = "Due at ${formatKilometers(kilometers)}"

class MileageNotificationType(
    private val currentKilometers: Int?,
) : NotificationType {

    override val label = MileageNotificationLabel

    override fun newSettings(): NotificationSettings =
        MileageNotificationSettings(currentKilometers)
}

@Stable
class MileageNotificationSettings(
    private val currentKilometers: Int?,
) : NotificationSettings {

    var interval: String by mutableStateOf("")

    val dueKilometers: Int?
        get() {
            val current = currentKilometers ?: return null
            val every = parseKilometers(interval)?.takeIf { kilometers -> kilometers > 0 }
                ?: return null
            return current + every
        }

    override val isComplete: Boolean
        get() = dueKilometers != null

    internal fun hint(): String {
        if (currentKilometers == null) return NoMileageMessage
        return dueKilometers?.let(::dueAtHint) ?: NoIntervalMessage
    }

    @Composable
    override fun Controls(modifier: Modifier) {
        val palette = LocalDrivePalette.current
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(FieldSpacing),
        ) {
            DriveTextField(
                value = interval,
                onValueChange = { interval = it },
                label = IntervalFieldLabel,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = WholeNumberKeyboard,
            )
            Text(
                text = hint(),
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
        dueKilometers = dueKilometers ?: return null,
    )
}
