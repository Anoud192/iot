package com.iot.waterleak.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingDao {

    @Insert
    suspend fun insert(reading: Reading): Long

    @Query("SELECT * FROM readings ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int = 60): Flow<List<Reading>>

    @Query("SELECT COUNT(*) FROM readings")
    suspend fun count(): Int

    @Query("DELETE FROM readings WHERE id NOT IN (SELECT id FROM readings ORDER BY timestamp DESC LIMIT :keep)")
    suspend fun trimToLast(keep: Int)

    @Query("DELETE FROM readings")
    suspend fun clearAll()
}
