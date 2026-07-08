package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "community_alerts")
data class AlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val location: String,
    val crop: String,
    val status: String, // e.g. "CRITICAL", "WARNING", "INFO"
    val time: String,
    val description: String,
    val reporterName: String = "System Alert"
)
