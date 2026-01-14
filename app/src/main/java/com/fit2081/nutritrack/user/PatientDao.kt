package com.fit2081.nutritrack.user

import androidx.lifecycle.LiveData
import androidx.room.*

/**
 * A DAO object for the patient entity.
 * **/
@Dao
interface PatientDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(patient: Patient)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(patients: List<Patient>)

    @Update
    suspend fun update(patient: Patient)

    @Query("SELECT * FROM patients WHERE userId = :userId LIMIT 1")
    suspend fun getPatientById(userId: String): Patient?

    @Query("SELECT * FROM patients WHERE userId = :userId AND password = :password LIMIT 1")
    suspend fun login(userId: String, password: String): Patient?

    @Query("SELECT * FROM patients WHERE userId = :userId AND phoneNumber = :phoneNumber LIMIT 1")
    suspend fun validateUserForClaim(userId: String, phoneNumber: String): Patient?

    @Query("SELECT AVG(totalHeifaScore) FROM patients WHERE sex = :sex")
    suspend fun getAverageHeifaScoreBySex(sex: String): Double

    @Query("SELECT AVG(fruitScore) FROM patients WHERE sex = :sex")
    suspend fun getAverageFruitScoreBySex(sex: String): Double

    @Query("SELECT AVG(vegetableScore) FROM patients WHERE sex = :sex")
    suspend fun getAverageVegetableScoreBySex(sex: String): Double

    @Query("SELECT * FROM patients")
    fun getAllPatientsLiveData(): LiveData<List<Patient>>

    @Query("SELECT * FROM patients")
    suspend fun getAllPatients(): List<Patient>
}