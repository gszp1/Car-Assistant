package com.github.gszp1.carassistant.launcher

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Test

private val Waze = GridApp("com.waze", "Waze")
private val InstalledMaps = GridApp("com.google.android.apps.maps", "Maps")

class DefaultAppsTest {

    private val store = FakeDefaultAppStore()

    private fun defaultApps() = StoredDefaultApps(
        scope = CoroutineScope(Dispatchers.Unconfined),
        store = store,
        installedApps = { listOf(InstalledMaps, Waze) },
    )

    @Test
    fun `starts with the initial apps when nothing was stored`() {
        val defaultApps = defaultApps()

        DefaultAppRole.entries.forEach { role ->
            assertEquals(role.initialApp, defaultApps.selected(role))
        }
    }

    @Test
    fun `the selected app survives a restart`() {
        defaultApps().select(DefaultAppRole.NAVIGATION, Waze)

        assertEquals(Waze, defaultApps().selected(DefaultAppRole.NAVIGATION))
    }

    @Test
    fun `selecting an app leaves the other role alone`() {
        val defaultApps = defaultApps()

        defaultApps.select(DefaultAppRole.NAVIGATION, Waze)

        assertEquals(Waze, defaultApps.selected(DefaultAppRole.NAVIGATION))
        assertEquals(DefaultAppRole.MUSIC.initialApp, defaultApps.selected(DefaultAppRole.MUSIC))
    }

    @Test
    fun `offers the initial app first and only once`() {
        val defaultApps = defaultApps()

        defaultApps.refreshAvailable()

        assertEquals(
            listOf(DefaultAppRole.NAVIGATION.initialApp, Waze),
            defaultApps.available(DefaultAppRole.NAVIGATION),
        )
    }
}

private class FakeDefaultAppStore : DefaultAppStore {

    private val apps = mutableMapOf<DefaultAppRole, GridApp>()

    override fun readApp(role: DefaultAppRole): GridApp? = apps[role]

    override fun writeApp(role: DefaultAppRole, app: GridApp) {
        apps[role] = app
    }
}
