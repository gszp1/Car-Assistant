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
import com.github.gszp1.carassistant.data.OdometerReadingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate

@Stable
interface OdometerLog {

    val readings: List<OdometerReading>

    fun add(kilometers: Int)

    fun remove(ids: Collection<Int>)

    companion object {
        val Empty: OdometerLog = object : OdometerLog {
            override val readings = emptyList<OdometerReading>()
            override fun add(kilometers: Int) = Unit
            override fun remove(ids: Collection<Int>) = Unit
        }
    }
}

@Composable
fun rememberOdometerLog(): OdometerLog {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val log = remember(context, scope) {
        StoredOdometerLog(
            scope = scope,
            store = OdometerReadingRepository.create(context.applicationContext),
        )
    }
    LaunchedEffect(log) { log.observeReadings() }
    return log
}

@Stable
internal class StoredOdometerLog(

    private val scope: CoroutineScope,

    private val store: OdometerReadingStore,

    private val today: () -> LocalDate = LocalDate::now,

) : OdometerLog {

    override var readings: List<OdometerReading> by mutableStateOf(emptyList())
        private set

    suspend fun observeReadings() {
        store.observeReadings().collect { stored -> readings = stored }
    }

    override fun remove(ids: Collection<Int>) {
        if (ids.isEmpty()) return
        scope.launch { store.remove(ids) }
    }

    override fun add(kilometers: Int) {
        scope.launch {
            store.add(OdometerReading(readOn = today(), kilometers = kilometers))
        }
    }
}
