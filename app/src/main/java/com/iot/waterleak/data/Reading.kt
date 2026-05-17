package com.iot.waterleak.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "readings")
data class Reading(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val sensorId: String,
    val moisture: Int,
    val threshold: Int,
    val isLeak: Boolean
)
