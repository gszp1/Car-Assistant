package com.github.gszp1.carassistant.ui.components

import android.widget.TextClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette

@Composable
fun Clock(
    modifier: Modifier = Modifier,
    color: Color = LocalDrivePalette.current.iconAccent,
    textSizeSp: Float = 48f,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TimeText(modifier = Modifier.padding(5.dp), color = color, textSizeSp = textSizeSp)
    }
}

private val DateTimeSpacing = 2.dp
private const val DateFormat = "EEE, d MMM yyyy"

@Composable
fun ClockWithDate(
    modifier: Modifier = Modifier,
    color: Color = LocalDrivePalette.current.iconAccent,
    timeSizeSp: Float = 26f,
    dateSizeSp: Float = 13f,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DateTimeSpacing),
    ) {
        TimeText(color = color, textSizeSp = timeSizeSp)
        TimeText(
            color = color,
            format12Hour = DateFormat,
            format24Hour = DateFormat,
            textSizeSp = dateSizeSp,
        )
    }
}

@Composable
fun TimeText(
    modifier: Modifier = Modifier,
    color: Color = LocalDrivePalette.current.iconAccent,
    format12Hour: String = "hh:mm a",
    format24Hour: String? = null,
    textSizeSp: Float = 48f,
) {
    AndroidView(
        factory = { context -> TextClock(context) },
        update = { clock ->
            clock.format12Hour = format12Hour
            clock.format24Hour = format24Hour
            clock.textSize = textSizeSp
            clock.setTextColor(color.toArgb())
        },
        modifier = modifier,
    )
}
