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
import com.github.gszp1.carassistant.data.ServiceRecordRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate

@Stable
interface ServiceLog {

    val records: List<ServiceRecord>

    fun add(type: ServiceType, performedOn: LocalDate)

    fun remove(ids: Collection<Int>)

    companion object {
        val Empty: ServiceLog = object : ServiceLog {
            override val records = emptyList<ServiceRecord>()
            override fun add(type: ServiceType, performedOn: LocalDate) = Unit
            override fun remove(ids: Collection<Int>) = Unit
        }
    }
}

@Composable
fun rememberServiceLog(): ServiceLog {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val log = remember(context, scope) {
        StoredServiceLog(
            scope = scope,
            store = ServiceRecordRepository.create(context.applicationContext),
        )
    }
    LaunchedEffect(log) { log.observeRecords() }
    return log
}

@Stable
internal class StoredServiceLog(

    private val scope: CoroutineScope,

    private val store: ServiceRecordStore,

) : ServiceLog {

    override var records: List<ServiceRecord> by mutableStateOf(emptyList())
        private set

    suspend fun observeRecords() {
        store.observeRecords().collect { stored -> records = stored }
    }

    override fun remove(ids: Collection<Int>) {
        if (ids.isEmpty()) return
        scope.launch { store.remove(ids) }
    }

    override fun add(type: ServiceType, performedOn: LocalDate) {
        scope.launch { store.add(ServiceRecord(type = type, performedOn = performedOn)) }
    }
}
