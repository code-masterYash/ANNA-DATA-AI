package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmerDao {
    @Query("SELECT * FROM farmers ORDER BY id ASC")
    fun getAllFarmers(): Flow<List<FarmerEntity>>

    @Query("SELECT * FROM farmers WHERE id = :id LIMIT 1")
    fun getFarmerById(id: Int): Flow<FarmerEntity?>

    @Query("SELECT COUNT(*) FROM farmers")
    suspend fun getFarmersCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmer(farmer: FarmerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmers(farmers: List<FarmerEntity>)

    @Update
    suspend fun updateFarmer(farmer: FarmerEntity)

    @Query("DELETE FROM farmers WHERE id = :id")
    suspend fun deleteFarmer(id: Int)

    @Query("SELECT * FROM community_alerts ORDER BY id DESC")
    fun getAllAlerts(): Flow<List<AlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertEntity): Long

    @Query("DELETE FROM community_alerts WHERE id = :id")
    suspend fun deleteAlert(id: Int)
}
