package com.fit2081.nutritrack.user

import androidx.lifecycle.LiveData

class FoodIntakeRepository(private val foodIntakeDao: FoodIntakeDao) {

    suspend fun insert(foodIntake: FoodIntake) {
        foodIntakeDao.insert(foodIntake)
    }

    suspend fun insertAll(foodIntakes: List<FoodIntake>) {
        foodIntakeDao.insertAll(foodIntakes)
    }

    suspend fun update(foodIntake: FoodIntake) {
        foodIntakeDao.update(foodIntake)
    }

    fun getFoodIntakesByPatientId(patientId: String): LiveData<List<FoodIntake>> {
        return foodIntakeDao.getFoodIntakesByPatientId(patientId)
    }

    suspend fun getFoodIntakesByPatientIdSync(patientId: String): List<FoodIntake> {
        return foodIntakeDao.getFoodIntakesByPatientIdSync(patientId)
    }

    suspend fun getAllFoodIntakes(): List<FoodIntake> {
        return foodIntakeDao.getAllFoodIntakes()
    }
}