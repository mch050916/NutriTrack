package com.fit2081.nutritrack.nutriCoachTips

import androidx.lifecycle.LiveData
import androidx.room.*

/**
 * DAO object for NutriCoach Tips.
 * **/
@Dao
interface NutriCoachTipDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tip: NutriCoachTip)

    @Query("SELECT * FROM nutricoach_tips WHERE patientId = :patientId ORDER BY timestamp DESC")
    fun getTipsByPatientId(patientId: String): LiveData<List<NutriCoachTip>>

    @Query("SELECT * FROM nutricoach_tips WHERE patientId = :patientId ORDER BY timestamp DESC")
    suspend fun getTipsByPatientIdSync(patientId: String): List<NutriCoachTip>

    @Query("DELETE FROM nutricoach_tips")
    suspend fun deleteAllTips()
}