package com.github.gszp1.carassistant.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceRecordDao {

    @Query("SELECT * FROM service_records ORDER BY performed_on DESC, id DESC")
    fun observeAll(): Flow<List<ServiceRecordEntity>>

    @Query("DELETE FROM service_records WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: Collection<Int>)

    @Insert
    suspend fun insert(record: ServiceRecordEntity)
}
