package com.github.gszp1.carassistant.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingNotificationDao {

    @Query("SELECT * FROM notifications ORDER BY id ASC")
    fun observeAll(): Flow<List<PendingNotificationEntity>>

    @Query("SELECT * FROM notifications ORDER BY id ASC")
    suspend fun loadAll(): List<PendingNotificationEntity>

    @Query("DELETE FROM notifications WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: Collection<Int>)

    @Insert
    suspend fun insert(notification: PendingNotificationEntity): Long
}
