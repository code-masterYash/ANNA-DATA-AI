package com.example.data

import kotlinx.coroutines.flow.Flow

class FarmerRepository(private val farmerDao: FarmerDao) {

    val allFarmers: Flow<List<FarmerEntity>> = farmerDao.getAllFarmers()
    val allAlerts: Flow<List<AlertEntity>> = farmerDao.getAllAlerts()

    fun getFarmerById(id: Int): Flow<FarmerEntity?> {
        return farmerDao.getFarmerById(id)
    }

    suspend fun insertFarmer(farmer: FarmerEntity): Long {
        return farmerDao.insertFarmer(farmer)
    }

    suspend fun updateFarmer(farmer: FarmerEntity) {
        return farmerDao.updateFarmer(farmer)
    }

    suspend fun deleteFarmer(id: Int) {
        return farmerDao.deleteFarmer(id)
    }

    suspend fun insertAlert(alert: AlertEntity): Long {
        return farmerDao.insertAlert(alert)
    }

    suspend fun deleteAlert(id: Int) {
        return farmerDao.deleteAlert(id)
    }
}
