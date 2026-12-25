package com.github.gszp1.carassistant.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OdometerReadingDao {

    @Query("SELECT * FROM odometer_readings ORDER BY read_on DESC, id DESC")
    fun observeAll(): Flow<List<OdometerReadingEntity>>

    @Query("DELETE FROM odometer_readings WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: Collection<Int>)

    @Insert
    suspend fun insert(reading: OdometerReadingEntity)
}
