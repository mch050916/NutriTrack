package com.fit2081.nutritrack.nutriCoachTips

import androidx.lifecycle.LiveData

class NutriCoachTipRepository(private val nutriCoachTipDao: NutriCoachTipDao) {

    suspend fun insert(tip: NutriCoachTip) {
        nutriCoachTipDao.insert(tip)
    }

    fun getTipsByPatientId(patientId: String): LiveData<List<NutriCoachTip>> {
        return nutriCoachTipDao.getTipsByPatientId(patientId)
    }

    suspend fun getTipsByPatientIdSync(patientId: String): List<NutriCoachTip> {
        return nutriCoachTipDao.getTipsByPatientIdSync(patientId)
    }

    suspend fun deleteAllTips() = nutriCoachTipDao.deleteAllTips()
}