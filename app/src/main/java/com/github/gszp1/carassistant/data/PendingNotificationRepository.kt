package com.github.gszp1.carassistant.data

import android.content.Context
import com.github.gszp1.carassistant.notifications.PendingNotification
import com.github.gszp1.carassistant.notifications.PendingNotificationStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PendingNotificationRepository(
    private val dao: PendingNotificationDao,
) : PendingNotificationStore {

    override fun observePending(): Flow<List<PendingNotification>> = dao.observeAll()
        .map { stored -> stored.mapNotNull(PendingNotificationEntity::toPendingNotification) }

    override suspend fun add(pending: PendingNotification): Int =
        dao.insert(PendingNotificationEntity.from(pending)).toInt()

    override suspend fun remove(ids: Collection<Int>) = dao.deleteByIds(ids)

    override suspend fun pendingNow(): List<PendingNotification> =
        dao.loadAll().mapNotNull(PendingNotificationEntity::toPendingNotification)

    companion object {
        fun create(context: Context): PendingNotificationRepository =
            PendingNotificationRepository(
                CarAssistantDatabase.get(context).pendingNotificationDao(),
            )
    }
}
