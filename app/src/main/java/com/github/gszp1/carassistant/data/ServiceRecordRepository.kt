package com.github.gszp1.carassistant.data

import android.content.Context
import com.github.gszp1.carassistant.statistics.ServiceRecord
import com.github.gszp1.carassistant.statistics.ServiceRecordStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ServiceRecordRepository(private val dao: ServiceRecordDao) : ServiceRecordStore {

    override fun observeRecords(): Flow<List<ServiceRecord>> =
        dao.observeAll().map { records -> records.mapNotNull(ServiceRecordEntity::toServiceRecord) }

    override suspend fun remove(ids: Collection<Int>) = dao.deleteByIds(ids)

    override suspend fun add(record: ServiceRecord) = dao.insert(ServiceRecordEntity.from(record))

    companion object {
        fun create(context: Context): ServiceRecordRepository =
            ServiceRecordRepository(CarAssistantDatabase.get(context).serviceRecordDao())
    }
}
