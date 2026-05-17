package com.iot.waterleak.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leak_events")
data class LeakEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val moistureLevel: Int,
    val severity: String,
    val sensorId: String,
    val note: String? = null
)
