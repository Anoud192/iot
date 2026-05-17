package com.iot.waterleak.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LeakEventDao {

    @Insert
    suspend fun insert(event: LeakEvent): Long

    @Query("SELECT * FROM leak_events ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<LeakEvent>>

    @Query("DELETE FROM leak_events")
    suspend fun clearAll()
}
