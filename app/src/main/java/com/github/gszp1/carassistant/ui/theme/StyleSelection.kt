package com.github.gszp1.carassistant.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.github.gszp1.carassistant.data.StylePreferences
import com.github.gszp1.carassistant.sensors.darkSurroundings

private val DefaultStyle = Styles.AQUAMARINE

interface StyleStore {

    fun readStyle(): Styles?

    fun writeStyle(style: Styles)

    fun readMode(): DriveMode?

    fun writeMode(mode: DriveMode)

    fun clearMode()

    fun readAutomaticModeEnabled(): Boolean?

    fun writeAutomaticModeEnabled(enabled: Boolean)
}

@Composable
fun rememberStyleSelection(): StyleSelection {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val systemMode = systemDriveMode()
    var surroundingsDark by rememberSaveable { mutableStateOf(false) }
    val selection = remember(context) {
        StyleSelection(
            store = StylePreferences.create(context.applicationContext),
            systemMode = systemMode,
            surroundingsDark = surroundingsDark,
        )
    }
    LaunchedEffect(selection, systemMode) { selection.syncSystemMode(systemMode) }
    LaunchedEffect(selection, surroundingsDark) { selection.syncSurroundings(surroundingsDark) }
    LaunchedEffect(lifecycleOwner, selection.automaticModeEnabled) {
        if (!selection.automaticModeEnabled) return@LaunchedEffect
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            darkSurroundings(context).collect { dark -> surroundingsDark = dark }
        }
    }
    return selection
}

@Stable
class StyleSelection(
    private val store: StyleStore,
    systemMode: DriveMode,
    surroundingsDark: Boolean = false,
) {

    private var storedMode: DriveMode? by mutableStateOf(store.readMode())

    private var systemMode: DriveMode by mutableStateOf(systemMode)

    private var surroundingsDark: Boolean by mutableStateOf(surroundingsDark)

    var style: Styles by mutableStateOf(store.readStyle() ?: DefaultStyle)
        private set

    var automaticModeEnabled: Boolean by mutableStateOf(
        store.readAutomaticModeEnabled() ?: (storedMode == null),
    )
        private set

    val mode: DriveMode
        get() = storedMode ?: if (automaticModeEnabled && surroundingsDark) DriveMode.NIGHT else systemMode

    fun selectStyle(style: Styles) {
        if (style == this.style) return
        this.style = style
        store.writeStyle(style)
    }

    fun selectMode(mode: DriveMode) {
        if (mode == storedMode) return
        storedMode = mode
        store.writeMode(mode)
        updateAutomaticMode(enabled = false)
    }

    fun toggleAutomaticMode() {
        storedMode = null
        store.clearMode()
        updateAutomaticMode(enabled = !automaticModeEnabled)
    }

    fun syncSystemMode(systemMode: DriveMode) {
        this.systemMode = systemMode
    }

    fun syncSurroundings(surroundingsDark: Boolean) {
        this.surroundingsDark = surroundingsDark
    }

    private fun updateAutomaticMode(enabled: Boolean) {
        automaticModeEnabled = enabled
        store.writeAutomaticModeEnabled(enabled)
    }
}
