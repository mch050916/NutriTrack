package com.fit2081.nutritrack

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.fit2081.nutritrack.user.Patient
import com.fit2081.nutritrack.user.PatientRepository
import kotlinx.coroutines.launch

/**
 *  This view model handles the user authentication and data management for the app.
 *  On the first run of the app, it loads the patient data using CsvReader.
 * **/
class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val patientRepository: PatientRepository
    private val sessionManager: SessionManager
    private val csvReader: CsvReader

    private val _loginResult = MutableLiveData<LoginResult>()
    val loginResult: LiveData<LoginResult> = _loginResult

    private val _claimAccountResult = MutableLiveData<ClaimAccountResult>()
    val claimAccountResult: LiveData<ClaimAccountResult> = _claimAccountResult

    private val _dataLoadingStatus = MutableLiveData<Boolean>()
    val dataLoadingStatus: LiveData<Boolean> = _dataLoadingStatus

    private val _userIds = MutableLiveData<List<String>>()
    val userIds: LiveData<List<String>> = _userIds

    private val _currentUser = MutableLiveData<Patient?>()
    val currentUser: LiveData<Patient?> = _currentUser

    private val _totalUsers = MutableLiveData<Int>()
    val totalUsers: LiveData<Int> = _totalUsers
    private val _averageHeifaScore = MutableLiveData<Double>()
    val averageHeifaScore: LiveData<Double> = _averageHeifaScore

    init {
        val patientDao = NutriTrackDatabase.getDatabase(application).patientDao()
        patientRepository = PatientRepository(patientDao)
        sessionManager = SessionManager(application)
        csvReader = CsvReader(application)

        patientRepository.allPatients.observeForever { patients ->
            _userIds.value = patients.map { it.userId }
            updateAdminStats()
        }

        // Check if its first run to load CSV data
        if (sessionManager.isFirstRun()) {
            loadCSVData()
        } else {
            updateCurrentUser()
        }
    }

    // load and save the data into the db
    private fun loadCSVData() {
        viewModelScope.launch {
            _dataLoadingStatus.value = true
            val patients = csvReader.parsePatientCsv()
            patientRepository.insertAll(patients)
            sessionManager.setFirstRunCompleted()
            _dataLoadingStatus.value = false
        }
    }

    // update current user details based on the user ID.
    private fun updateCurrentUser() {
        val userId = getUserId()
        if (userId.isNotEmpty()) {
            viewModelScope.launch {
                _currentUser.value = patientRepository.getPatientById(userId)
            }
        } else {
            _currentUser.value = null
        }
    }

    // calculates and updates the admin stats like total users and average Heifa Score.
    private fun updateAdminStats() {
        viewModelScope.launch {
            _totalUsers.value = patientRepository.allPatients.value?.size ?: 0
            _averageHeifaScore.value = patientRepository.allPatients.value?.map { it.totalHeifaScore }?.average() ?: 0.0
        }
    }

    override fun onCleared() {
        super.onCleared()
        patientRepository.allPatients.removeObserver { }
    }

    // login with the provided credentials.
    fun login(userId: String, password: String) {
        viewModelScope.launch {
            val patient = patientRepository.login(userId, password)
            if (patient != null) {
                sessionManager.saveUserLoginState(userId, true)
                _loginResult.value = LoginResult(success = patient)
                updateCurrentUser()
            } else {
                _loginResult.value = LoginResult(error = "Invalid credentials")
            }
        }
    }

    // validate and update user acc details
    fun validateAndClaimAccount(userId: String, phoneNumber: String, name: String, password: String) {
        viewModelScope.launch {
            val patient = patientRepository.validateUserForClaim(userId, phoneNumber)
            if (patient != null) {
                val updatedPatient = patient.copy(name = name, password = password)
                patientRepository.update(updatedPatient)
                sessionManager.saveUserLoginState(userId, true)
                _claimAccountResult.value = ClaimAccountResult(success = updatedPatient)
                updateCurrentUser()
            } else {
                _claimAccountResult.value = ClaimAccountResult(error = "Invalid user ID or phone number")
            }
        }
    }

    fun checkLoggedInStatus(): Boolean {
        return sessionManager.isUserLoggedIn()
    }

    fun getUserId(): String {
        return sessionManager.getUserId()
    }

    fun logout() {
        sessionManager.logoutUser()
        _currentUser.value = null
    }

    data class LoginResult(
        val success: Patient? = null,
        val error: String? = null
    )

    data class ClaimAccountResult(
        val success: Patient? = null,
        val error: String? = null
    )
}