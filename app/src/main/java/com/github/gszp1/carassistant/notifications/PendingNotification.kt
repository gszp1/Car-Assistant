package com.github.gszp1.carassistant.notifications

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

@Immutable
data class PendingNotification(
    val id: Int = 0,
    val channel: NotificationChannels,
    val title: String,
    val message: String,
    val dueAt: LocalDateTime? = null,
    val dueKilometers: Int? = null,
) {
    val isImmediate: Boolean get() = dueAt == null && dueKilometers == null

    fun toNotification(): AppNotification = AppNotification(
        channel = channel,
        title = title,
        message = message,
        id = id,
    )
}

fun List<PendingNotification>.dueAtKilometers(kilometers: Int): List<PendingNotification> =
    filter { pending -> pending.dueKilometers?.let { due -> due <= kilometers } == true }
        .sortedBy(PendingNotification::dueKilometers)

fun List<PendingNotification>.dueByTime(now: LocalDateTime): List<PendingNotification> =
    filter { pending -> pending.dueAt?.isAfter(now) == false }
        .sortedBy(PendingNotification::dueAt)

fun List<PendingNotification>.scheduledAfter(now: LocalDateTime): List<PendingNotification> =
    filter { pending -> pending.dueAt?.isAfter(now) == true }

interface PendingNotificationStore {

    fun observePending(): Flow<List<PendingNotification>>

    suspend fun add(pending: PendingNotification): Int

    suspend fun remove(ids: Collection<Int>)

    suspend fun pendingNow(): List<PendingNotification>
}
