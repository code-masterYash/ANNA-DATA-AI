package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "farmers")
data class FarmerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val age: Int,
    val phone: String,
    val village: String,
    val district: String,
    val state: String,
    val language: String,
    val farmName: String,
    val latitude: Double,
    val longitude: Double,
    val area: Double,
    val crop: String,
    val soilType: String,
    val irrigationType: String,
    val sowingDate: String,
    val weatherHistory: String,
    val waterStatus: String,
    val healthScore: Int,
    val diseaseHistory: String, // Comma-separated
    val communityAlerts: String, // Comma-separated
    val aiRecommendations: String,
    val timelineEventsJson: String, // JSON array string
    val farmPhoto: String,
    val isUserCreated: Boolean = false
)
