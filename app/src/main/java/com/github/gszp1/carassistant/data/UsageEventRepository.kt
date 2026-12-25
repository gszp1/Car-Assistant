package com.github.gszp1.carassistant.data

import android.content.Context
import com.github.gszp1.carassistant.statistics.UsageEventStore
import com.github.gszp1.carassistant.statistics.UsageEventType
import kotlinx.coroutines.flow.Flow

class UsageEventRepository(private val dao: UsageEventDao) : UsageEventStore {

    override fun observeCount(type: UsageEventType): Flow<Int> = dao.observeCount(type.id)

    override suspend fun record(type: UsageEventType) = dao.insert(
        UsageEventEntity(type = type.id, happenedAt = System.currentTimeMillis()),
    )

    companion object {
        fun create(context: Context): UsageEventRepository =
            UsageEventRepository(CarAssistantDatabase.get(context).usageEventDao())
    }
}
