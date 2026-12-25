package com.github.gszp1.carassistant.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FuelEntryDao {

    @Query("SELECT * FROM fuel_entries ORDER BY filled_on DESC, id DESC")
    fun observeAll(): Flow<List<FuelEntryEntity>>

    @Query("DELETE FROM fuel_entries WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: Collection<Int>)

    @Insert
    suspend fun insert(entry: FuelEntryEntity)
}
