package com.fit2081.nutritrack.user

import androidx.lifecycle.LiveData

class PatientRepository(private val patientDao: PatientDao) {

    val allPatients: LiveData<List<Patient>> = patientDao.getAllPatientsLiveData()

    suspend fun insert(patient: Patient) {
        patientDao.insert(patient)
    }

    suspend fun insertAll(patients: List<Patient>) {
        patientDao.insertAll(patients)
    }

    suspend fun update(patient: Patient) {
        patientDao.update(patient)
    }

    suspend fun getPatientById(userId: String): Patient? {
        return patientDao.getPatientById(userId)
    }

    suspend fun login(userId: String, password: String): Patient? {
        return patientDao.login(userId, password)
    }

    suspend fun validateUserForClaim(userId: String, phoneNumber: String): Patient? {
        return patientDao.validateUserForClaim(userId, phoneNumber)
    }

    suspend fun getAverageHeifaScoreBySex(sex: String): Double {
        return patientDao.getAverageHeifaScoreBySex(sex)
    }

    suspend fun getAverageFruitScoreBySex(sex: String): Double {
        return patientDao.getAverageFruitScoreBySex(sex)
    }

    suspend fun getAverageVegetableScoreBySex(sex: String): Double {
        return patientDao.getAverageVegetableScoreBySex(sex)
    }

    suspend fun getAllPatientsSync(): List<Patient> {
        return patientDao.getAllPatients()
    }
}