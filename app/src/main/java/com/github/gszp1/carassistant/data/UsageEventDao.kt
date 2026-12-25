package com.github.gszp1.carassistant.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageEventDao {

    @Query("SELECT COUNT(*) FROM usage_events WHERE type = :type")
    fun observeCount(type: String): Flow<Int>

    @Insert
    suspend fun insert(event: UsageEventEntity)
}
