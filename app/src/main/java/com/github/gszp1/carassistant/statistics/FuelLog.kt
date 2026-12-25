package com.github.gszp1.carassistant.statistics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.github.gszp1.carassistant.data.FuelEntryRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate

@Stable
interface FuelLog {

    val entries: List<FuelEntry>

    fun add(liters: Double, pricePerLiter: Double, odometer: Int?, filledUp: Boolean)

    fun remove(ids: Collection<Int>)

    companion object {
        val Empty: FuelLog = object : FuelLog {
            override val entries = emptyList<FuelEntry>()
            override fun add(
                liters: Double,
                pricePerLiter: Double,
                odometer: Int?,
                filledUp: Boolean,
            ) = Unit

            override fun remove(ids: Collection<Int>) = Unit
        }
    }
}

@Composable
fun rememberFuelLog(): FuelLog {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val log = remember(context, scope) {
        StoredFuelLog(
            scope = scope,
            store = FuelEntryRepository.create(context.applicationContext),
        )
    }
    LaunchedEffect(log) { log.observeEntries() }
    return log
}

@Stable
internal class StoredFuelLog(

    private val scope: CoroutineScope,

    private val store: FuelEntryStore,

    private val today: () -> LocalDate = LocalDate::now,

) : FuelLog {

    override var entries: List<FuelEntry> by mutableStateOf(emptyList())
        private set

    suspend fun observeEntries() {
        store.observeEntries().collect { stored -> entries = stored }
    }

    override fun remove(ids: Collection<Int>) {
        if (ids.isEmpty()) return
        scope.launch { store.remove(ids) }
    }

    override fun add(liters: Double, pricePerLiter: Double, odometer: Int?, filledUp: Boolean) {
        scope.launch {
            store.add(
                FuelEntry(
                    filledOn = today(),
                    liters = liters,
                    pricePerLiter = pricePerLiter,
                    odometer = odometer,
                    filledUp = filledUp,
                ),
            )
        }
    }
}
