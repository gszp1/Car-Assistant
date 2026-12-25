package com.github.gszp1.carassistant.notifications

import android.content.BroadcastReceiver
import android.content.Context
import com.github.gszp1.carassistant.data.PendingNotificationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

internal fun BroadcastReceiver.awaitOutsideScreen(
    context: Context,
    work: suspend (PendingNotificationStore) -> Unit,
) {
    val store = PendingNotificationRepository.create(context.applicationContext)
    val result = goAsync()
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        try {
            work(store)
        } finally {
            result.finish()
        }
    }
}
