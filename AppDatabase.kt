package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader

@Database(entities = [FarmerEntity::class, AlertEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun farmerDao(): FarmerDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "annadata_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                
                // Trigger background seeding if needed
                scope.launch(Dispatchers.IO) {
                    seedDatabaseIfEmpty(context.applicationContext, instance)
                }
                
                instance
            }
        }

        private suspend fun seedDatabaseIfEmpty(context: Context, database: AppDatabase) {
            val dao = database.farmerDao()
            if (dao.getFarmersCount() > 0) return // Database already seeded

            try {
                // Read from assets
                val inputStream = context.assets.open("farmers.json")
                val reader = BufferedReader(InputStreamReader(inputStream))
                val jsonString = reader.use { it.readText() }
                
                val jsonArray = JSONArray(jsonString)
                val farmersList = mutableListOf<FarmerEntity>()
                val alertsList = mutableListOf<AlertEntity>()

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    
                    val diseaseHistoryArray = obj.optJSONArray("diseaseHistory")
                    val diseaseHistory = mutableListOf<String>()
                    if (diseaseHistoryArray != null) {
                        for (j in 0 until diseaseHistoryArray.length()) {
                            diseaseHistory.add(diseaseHistoryArray.getString(j))
                        }
                    }

                    val alertsArray = obj.optJSONArray("communityAlerts")
                    val communityAlerts = mutableListOf<String>()
                    if (alertsArray != null) {
                        for (j in 0 until alertsArray.length()) {
                            val alertText = alertsArray.getString(j)
                            communityAlerts.add(alertText)
                            
                            // Generate community alert object
                            alertsList.add(
                                AlertEntity(
                                    title = alertText,
                                    location = "${obj.optString("village")}, ${obj.optString("district")}",
                                    crop = obj.optString("crop"),
                                    status = "CRITICAL",
                                    time = "Recently",
                                    description = "Disease outbreak of ${obj.optString("crop")} reported by ${obj.optString("name")}.",
                                    reporterName = obj.optString("name")
                                )
                            )
                        }
                    }

                    val timelineEvents = obj.optJSONArray("timelineEvents")?.toString() ?: "[]"

                    val farmer = FarmerEntity(
                        name = obj.getString("name"),
                        age = obj.getInt("age"),
                        phone = obj.getString("phone"),
                        village = obj.getString("village"),
                        district = obj.getString("district"),
                        state = obj.getString("state"),
                        language = obj.optString("language", "English"),
                        farmName = obj.getString("farmName"),
                        latitude = obj.getDouble("latitude"),
                        longitude = obj.getDouble("longitude"),
                        area = obj.getDouble("area"),
                        crop = obj.getString("crop"),
                        soilType = obj.getString("soilType"),
                        irrigationType = obj.getString("irrigationType"),
                        sowingDate = obj.getString("sowingDate"),
                        weatherHistory = obj.getString("weatherHistory"),
                        waterStatus = obj.getString("waterStatus"),
                        healthScore = obj.getInt("healthScore"),
                        diseaseHistory = diseaseHistory.joinToString(","),
                        communityAlerts = communityAlerts.joinToString(","),
                        aiRecommendations = obj.optString("aiRecommendations", ""),
                        timelineEventsJson = timelineEvents,
                        farmPhoto = obj.getString("farmPhoto"),
                        isUserCreated = false
                    )
                    farmersList.add(farmer)
                }

                // Insert into database
                dao.insertFarmers(farmersList)
                
                // Add some initial custom alert events if the alerts table is empty
                for (alert in alertsList) {
                    dao.insertAlert(alert)
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
