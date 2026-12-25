package com.github.gszp1.carassistant.statistics

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.github.gszp1.carassistant.data.UsageEventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object UsageCounter {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun record(context: Context, type: UsageEventType) {
        val store = UsageEventRepository.create(context.applicationContext)
        scope.launch { store.record(type) }
    }
}

@Composable
fun rememberUsageCount(type: UsageEventType): Int {
    val context = LocalContext.current
    val store = remember(context) { UsageEventRepository.create(context.applicationContext) }
    var count by remember(store, type) { mutableIntStateOf(0) }
    LaunchedEffect(store, type) {
        store.observeCount(type).collect { recorded -> count = recorded }
    }
    return count
}
