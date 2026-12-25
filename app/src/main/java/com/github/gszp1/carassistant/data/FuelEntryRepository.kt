package com.github.gszp1.carassistant.data

import android.content.Context
import com.github.gszp1.carassistant.statistics.FuelEntry
import com.github.gszp1.carassistant.statistics.FuelEntryStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FuelEntryRepository(private val dao: FuelEntryDao) : FuelEntryStore {

    override fun observeEntries(): Flow<List<FuelEntry>> =
        dao.observeAll().map { entries -> entries.map(FuelEntryEntity::toFuelEntry) }

    override suspend fun remove(ids: Collection<Int>) = dao.deleteByIds(ids)

    override suspend fun add(entry: FuelEntry) = dao.insert(FuelEntryEntity.from(entry))

    companion object {
        fun create(context: Context): FuelEntryRepository =
            FuelEntryRepository(CarAssistantDatabase.get(context).fuelEntryDao())
    }
}
