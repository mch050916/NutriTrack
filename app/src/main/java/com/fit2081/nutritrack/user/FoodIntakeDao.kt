package com.fit2081.nutritrack.user

import androidx.lifecycle.LiveData
import androidx.room.*

/**
 * A DAO object for the FoodIntake entity.
 * **/
@Dao
interface FoodIntakeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(foodIntake: FoodIntake)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(foodIntakes: List<FoodIntake>)

    @Update
    suspend fun update(foodIntake: FoodIntake)

    @Query("SELECT * FROM food_intakes WHERE patientId = :patientId")
    fun getFoodIntakesByPatientId(patientId: String): LiveData<List<FoodIntake>>

    @Query("SELECT * FROM food_intakes WHERE patientId = :patientId")
    suspend fun getFoodIntakesByPatientIdSync(patientId: String): List<FoodIntake>

    @Query("SELECT * FROM food_intakes")
    suspend fun getAllFoodIntakes(): List<FoodIntake>
}