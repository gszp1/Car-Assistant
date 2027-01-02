package com.github.gszp1.carassistant.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StyleSelectionTest {

    private val store = FakeStyleStore()

    private fun selection(systemMode: DriveMode = DriveMode.DAY) =
        StyleSelection(store = store, systemMode = systemMode)

    @Test
    fun `starts with the default style when nothing was stored`() {
        assertEquals(Styles.AQUAMARINE, selection().style)
    }

    @Test
    fun `restores the stored style`() {
        store.style = Styles.RUBY_DYNAMIC

        assertEquals(Styles.RUBY_DYNAMIC, selection().style)
    }

    @Test
    fun `selecting a style stores it`() {
        val selection = selection()

        selection.selectStyle(Styles.EMERALD_CORE)

        assertEquals(Styles.EMERALD_CORE, selection.style)
        assertEquals(Styles.EMERALD_CORE, store.style)
    }

    @Test
    fun `the selected style survives a restart`() {
        selection().selectStyle(Styles.AMBER_SHIFT)

        assertEquals(Styles.AMBER_SHIFT, selection().style)
    }

    @Test
    fun `selecting the current style writes nothing`() {
        selection().selectStyle(Styles.AQUAMARINE)

        assertNull(store.style)
    }

    @Test
    fun `falls back to the default style when the stored name is unknown`() {
        store.storedStyle = "MIDNIGHT_PURPLE"

        assertEquals(Styles.AQUAMARINE, selection().style)
    }

    @Test
    fun `starts in the system mode when nothing was stored`() {
        assertEquals(DriveMode.NIGHT, selection(systemMode = DriveMode.NIGHT).mode)
    }

    @Test
    fun `selecting a mode stores it`() {
        val selection = selection(systemMode = DriveMode.DAY)

        selection.selectMode(DriveMode.NIGHT)

        assertEquals(DriveMode.NIGHT, selection.mode)
        assertEquals(DriveMode.NIGHT, store.mode)
    }

    @Test
    fun `the selected mode survives a restart and outranks the system mode`() {
        selection(systemMode = DriveMode.DAY).selectMode(DriveMode.NIGHT)

        assertEquals(DriveMode.NIGHT, selection(systemMode = DriveMode.DAY).mode)
    }

    @Test
    fun `stores a mode that matches the system mode so it stops following it`() {
        val selection = selection(systemMode = DriveMode.DAY)

        selection.selectMode(DriveMode.DAY)

        assertEquals(DriveMode.DAY, store.mode)
    }

    @Test
    fun `follows the system mode until one is picked by hand`() {
        val selection = selection(systemMode = DriveMode.DAY)

        selection.syncSystemMode(DriveMode.NIGHT)

        assertEquals(DriveMode.NIGHT, selection.mode)
        assertNull(store.mode)
    }

    @Test
    fun `keeps the picked mode when the system theme flips`() {
        val selection = selection(systemMode = DriveMode.DAY)
        selection.selectMode(DriveMode.NIGHT)

        selection.syncSystemMode(DriveMode.DAY)

        assertEquals(DriveMode.NIGHT, selection.mode)
    }

    @Test
    fun `falls back to the system mode when the stored name is unknown`() {
        store.storedMode = "TWILIGHT"

        assertEquals(DriveMode.NIGHT, selection(systemMode = DriveMode.NIGHT).mode)
    }

    @Test
    fun `follows the surroundings by default`() {
        val selection = selection(systemMode = DriveMode.DAY)

        selection.syncSurroundings(surroundingsDark = true)
        assertEquals(DriveMode.NIGHT, selection.mode)

        selection.syncSurroundings(surroundingsDark = false)
        assertEquals(DriveMode.DAY, selection.mode)
        assertNull(store.mode)
    }

    @Test
    fun `keeps the system night mode in bright surroundings`() {
        val selection = selection(systemMode = DriveMode.NIGHT)

        selection.syncSurroundings(surroundingsDark = false)

        assertEquals(DriveMode.NIGHT, selection.mode)
    }

    @Test
    fun `a mode picked by hand outranks the surroundings`() {
        val selection = selection()
        selection.syncSurroundings(surroundingsDark = true)

        selection.selectMode(DriveMode.DAY)
        assertEquals(DriveMode.DAY, selection.mode)

        selection.selectMode(DriveMode.NIGHT)
        selection.syncSurroundings(surroundingsDark = false)
        assertEquals(DriveMode.NIGHT, selection.mode)
        assertFalse(selection.automaticModeEnabled)
    }

    @Test
    fun `ignores the surroundings once the automatic mode is off`() {
        selection().toggleAutomaticMode()

        val restartedSelection = selection(systemMode = DriveMode.DAY)
        restartedSelection.syncSurroundings(surroundingsDark = true)

        assertFalse(restartedSelection.automaticModeEnabled)
        assertEquals(DriveMode.DAY, restartedSelection.mode)
    }

    @Test
    fun `turning the automatic mode on clears the picked mode`() {
        val selection = selection(systemMode = DriveMode.DAY)
        selection.selectMode(DriveMode.DAY)
        selection.syncSurroundings(surroundingsDark = true)

        selection.toggleAutomaticMode()

        assertTrue(selection.automaticModeEnabled)
        assertEquals(DriveMode.NIGHT, selection.mode)
        assertNull(store.mode)
    }

    @Test
    fun `leaves the automatic mode off when a mode was picked before it existed`() {
        store.mode = DriveMode.DAY

        assertFalse(selection().automaticModeEnabled)
    }
}

private class FakeStyleStore : StyleStore {

    var storedStyle: String? = null
    var storedMode: String? = null
    var automaticModeEnabled: Boolean? = null

    var style: Styles?
        get() = Styles.entries.firstOrNull { it.name == storedStyle }
        set(value) {
            storedStyle = value?.name
        }

    var mode: DriveMode?
        get() = DriveMode.entries.firstOrNull { it.name == storedMode }
        set(value) {
            storedMode = value?.name
        }

    override fun readStyle(): Styles? = style

    override fun writeStyle(style: Styles) {
        this.style = style
    }

    override fun readMode(): DriveMode? = mode

    override fun writeMode(mode: DriveMode) {
        this.mode = mode
    }

    override fun clearMode() {
        mode = null
    }

    override fun readAutomaticModeEnabled(): Boolean? = automaticModeEnabled

    override fun writeAutomaticModeEnabled(enabled: Boolean) {
        automaticModeEnabled = enabled
    }
}
