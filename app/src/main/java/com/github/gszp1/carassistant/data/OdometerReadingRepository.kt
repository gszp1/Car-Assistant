package com.github.gszp1.carassistant.data

import android.content.Context
import com.github.gszp1.carassistant.statistics.OdometerReading
import com.github.gszp1.carassistant.statistics.OdometerReadingStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OdometerReadingRepository(private val dao: OdometerReadingDao) : OdometerReadingStore {

    override fun observeReadings(): Flow<List<OdometerReading>> =
        dao.observeAll().map { readings -> readings.map(OdometerReadingEntity::toOdometerReading) }

    override suspend fun remove(ids: Collection<Int>) = dao.deleteByIds(ids)

    override suspend fun add(reading: OdometerReading) =
        dao.insert(OdometerReadingEntity.from(reading))

    companion object {
        fun create(context: Context): OdometerReadingRepository =
            OdometerReadingRepository(CarAssistantDatabase.get(context).odometerReadingDao())
    }
}
