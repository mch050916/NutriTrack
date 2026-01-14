package com.fit2081.nutritrack.user

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.fit2081.nutritrack.NutriTrackDatabase
import com.fit2081.nutritrack.SessionManager
import kotlinx.coroutines.launch
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fit2081.nutritrack.nutriCoachTips.GenAIService

/**
 * ViewModel for managing patient data
 * Access to patient details.
 * **/
class PatientViewModel(application: Application) : AndroidViewModel(application) {
    private val patientRepository: PatientRepository
    private val sessionManager: SessionManager

    // Expose all patients as LiveData
    val allPatients: LiveData<List<Patient>>

    val userIds = MediatorLiveData<List<String>>()
    private val _avgHeifaMale = MutableLiveData<Double>()
    val avgHeifaMale: LiveData<Double> = _avgHeifaMale

    private val _avgHeifaFemale = MutableLiveData<Double>()
    val avgHeifaFemale: LiveData<Double> = _avgHeifaFemale

    private val _currentPatient = MutableLiveData<Patient>()
    val currentPatient: LiveData<Patient> = _currentPatient

    init {
        val patientDao = NutriTrackDatabase.getDatabase(application).patientDao()
        patientRepository = PatientRepository(patientDao)
        sessionManager = SessionManager(application)

        // Load current patient data
        loadCurrentPatient()

        allPatients = patientRepository.allPatients

        // Observe allPatients and update userIds
        userIds.addSource(allPatients) { patients ->
            userIds.value = patients.map { it.userId }
        }

        loadAverageHeifaScores()
    }

    private fun loadCurrentPatient() {
        viewModelScope.launch {
            val userId = sessionManager.getUserId()
            if (userId.isNotEmpty()) {
                val patient = patientRepository.getPatientById(userId)
                patient?.let {
                    _currentPatient.value = it
                }
            }
        }
    }

    private fun loadAverageHeifaScores() {
        viewModelScope.launch {
            _avgHeifaMale.value = patientRepository.getAverageHeifaScoreBySex("Male")
            _avgHeifaFemale.value = patientRepository.getAverageHeifaScoreBySex("Female")
        }
    }

    private val _insights = MutableLiveData<List<String>>()
    val insights: LiveData<List<String>> = _insights

    private val _isLoadingInsights = MutableLiveData<Boolean>()

    fun findDataPatterns() {
        viewModelScope.launch {
            _isLoadingInsights.value = true
            val patients = patientRepository.getAllPatientsSync()
            val genAIService = GenAIService()
            _insights.value = genAIService.generateInsights(patients)
            _isLoadingInsights.value = false
        }
    }
}

class PatientViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        PatientViewModel(application) as T
}