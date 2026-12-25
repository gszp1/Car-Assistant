package com.github.gszp1.carassistant.ui.scaffold.drive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.media.MediaControls
import com.github.gszp1.carassistant.media.MediaStatus
import com.github.gszp1.carassistant.ui.components.VolumeMenu
import com.github.gszp1.carassistant.ui.components.VolumePanelHeight
import com.github.gszp1.carassistant.ui.components.isPortrait
import com.github.gszp1.carassistant.ui.components.volumeIcon
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette

private const val TransportWeight = 1.2f
private const val LabelSeparator = " • "

private const val PortraitSafeContentHeight = 0.85f

private val VolumeMenuGap = 8.dp

private const val NoAccessLabel = "Tap play to allow media control"
private const val NoSessionLabel = "Nothing playing"
private const val UnknownTrackLabel = "Playing"

@Composable
fun DriveBottomBar(
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
    accentWidth: Dp = 3.dp,
    media: MediaControls = MediaControls.Inactive,
) {
    val status = media.status
    val portrait = isPortrait()
    val curve = if (portrait) FlatBottomArcCurve else BottomArcCurve
    var volumeVisible by rememberSaveable { mutableStateOf(false) }
    val volumeOffset = with(LocalDensity.current) {
        IntOffset(0, -(VolumePanelHeight + VolumeMenuGap).roundToPx())
    }

    Box(
        modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .arcBarBackground(palette) { size, scale -> bottomArcPath(size, scale, curve) }
            .arcOutline(palette.barCenter, accentWidth) { size ->
                bottomArcOutlinePath(size, curve)
            }
    ) {
        if (portrait) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(PortraitSafeContentHeight)
                    .align(Alignment.BottomCenter),
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TransportButtons(status = status, media = media, buttonModifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box {
                        VolumeButton(
                            status = status,
                            expanded = volumeVisible,
                            onToggle = { volumeVisible = !volumeVisible },
                            media = media,
                            onDismiss = { volumeVisible = false },
                            anchorOffset = volumeOffset,
                            palette = palette,
                        )
                    }
                    DriveBarLabelText(
                        text = status.trackLabel(),
                        modifier = Modifier.weight(1f),
                        color = palette.barLabel,
                    )
                }
            }
            return@Box
        }
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.Bottom,
        ) {
            DriveBarLabelText(
                text = status.trackLabel(),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(BarSafeContentHeight),
                color = palette.barLabel,
            )
            Row(
                modifier = Modifier
                    .weight(TransportWeight)
                    .fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TransportButtons(
                    status = status,
                    media = media,
                    buttonModifier = Modifier.weight(1f),
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                VolumeButton(
                    status = status,
                    expanded = volumeVisible,
                    onToggle = { volumeVisible = !volumeVisible },
                    media = media,
                    onDismiss = { volumeVisible = false },
                    anchorOffset = volumeOffset,
                    palette = palette,
                )
            }
        }
    }
}

@Composable
private fun RowScope.TransportButtons(
    status: MediaStatus,
    media: MediaControls,
    buttonModifier: Modifier,
) {
    DriveBarButton(
        text = "Previous",
        onClick = media::previous,
        modifier = buttonModifier,
        icon = Icons.Default.SkipPrevious,
    )
    DriveBarButton(
        text = if (status.isPlaying) "Pause" else "Play",
        onClick = media::playPause,
        modifier = buttonModifier,
        icon = if (status.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
    )
    DriveBarButton(
        text = "Next",
        onClick = media::next,
        modifier = buttonModifier,
        icon = Icons.Default.SkipNext,
    )
}

@Composable
private fun VolumeButton(
    status: MediaStatus,
    expanded: Boolean,
    onToggle: () -> Unit,
    media: MediaControls,
    onDismiss: () -> Unit,
    anchorOffset: IntOffset,
    palette: DrivePalette,
) {
    DriveBarButton(
        text = if (status.isMuted) "Muted" else "Volume",
        onClick = onToggle,
        icon = volumeIcon(status.isMuted, status.volumeLevel),
    )
    VolumeMenu(
        visible = expanded,
        level = status.volumeLevel,
        muted = status.isMuted,
        onDismiss = onDismiss,
        onLevelChange = media::setVolumeLevel,
        onToggleMute = media::toggleMute,
        anchorOffset = anchorOffset,
        palette = palette,
    )
}

private fun MediaStatus.trackLabel(): String = when {
    !hasAccess -> NoAccessLabel
    !hasSession -> NoSessionLabel
    else -> listOfNotNull(title, artist)
        .joinToString(LabelSeparator)
        .ifBlank { UnknownTrackLabel }
}

@Composable
private fun DriveBarLabelText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            color = color,
            textAlign = TextAlign.Center,
            maxLines = 2,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
