package com.github.gszp1.carassistant.launcher

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.github.gszp1.carassistant.data.DefaultAppPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Stable
interface DefaultApps {

    fun selected(role: DefaultAppRole): GridApp

    fun available(role: DefaultAppRole): List<GridApp>

    fun select(role: DefaultAppRole, app: GridApp)

    fun refreshAvailable()

    companion object {
        val Initial: DefaultApps = object : DefaultApps {
            override fun selected(role: DefaultAppRole) = role.initialApp
            override fun available(role: DefaultAppRole) = listOf(role.initialApp)
            override fun select(role: DefaultAppRole, app: GridApp) = Unit
            override fun refreshAvailable() = Unit
        }
    }
}

@Composable
fun rememberDefaultApps(): DefaultApps {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    return remember(context, scope) {
        StoredDefaultApps(
            scope = scope,
            store = DefaultAppPreferences.create(context.applicationContext),
            installedApps = { withContext(Dispatchers.IO) { context.installedApps() } },
        )
    }
}

@Stable
internal class StoredDefaultApps(
    private val scope: CoroutineScope,
    private val store: DefaultAppStore,
    private val installedApps: suspend () -> List<GridApp>,
) : DefaultApps {

    private val selectedApps = mutableStateMapOf<DefaultAppRole, GridApp>().apply {
        DefaultAppRole.entries.forEach { role -> put(role, store.readApp(role) ?: role.initialApp) }
    }

    private var installed: List<GridApp> by mutableStateOf(emptyList())

    override fun selected(role: DefaultAppRole): GridApp = selectedApps.getValue(role)

    override fun available(role: DefaultAppRole): List<GridApp> =
        listOf(role.initialApp) + installed.notPinnedIn(listOf(role.initialApp))

    override fun select(role: DefaultAppRole, app: GridApp) {
        selectedApps[role] = app
        store.writeApp(role, app)
    }

    override fun refreshAvailable() {
        scope.launch { installed = installedApps() }
    }
}
