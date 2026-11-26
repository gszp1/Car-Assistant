package com.github.gszp1.carassistant.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.github.gszp1.carassistant.data.StylePreferences

private val DefaultStyle = Styles.AQUAMARINE

interface StyleStore {

    fun readStyle(): Styles?

    fun writeStyle(style: Styles)

    fun readMode(): DriveMode?

    fun writeMode(mode: DriveMode)
}

@Composable
fun rememberStyleSelection(): StyleSelection {
    val context = LocalContext.current
    val systemMode = systemDriveMode()
    val selection = remember(context) {
        StyleSelection(
            store = StylePreferences.create(context.applicationContext),
            systemMode = systemMode,
        )
    }
    LaunchedEffect(selection, systemMode) { selection.syncSystemMode(systemMode) }
    return selection
}

@Stable
class StyleSelection(private val store: StyleStore, systemMode: DriveMode) {

    private var storedMode: DriveMode? = store.readMode()

    var style: Styles by mutableStateOf(store.readStyle() ?: DefaultStyle)
        private set

    var mode: DriveMode by mutableStateOf(storedMode ?: systemMode)
        private set

    fun selectStyle(style: Styles) {
        if (style == this.style) return
        this.style = style
        store.writeStyle(style)
    }

    fun selectMode(mode: DriveMode) {
        if (mode == this.mode && storedMode != null) return
        this.mode = mode
        storedMode = mode
        store.writeMode(mode)
    }

    fun syncSystemMode(systemMode: DriveMode) {
        if (storedMode == null) mode = systemMode
    }
}
