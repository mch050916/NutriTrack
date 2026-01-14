package com.fit2081.nutritrack.nutriCoachTips

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.fit2081.nutritrack.HeifaScoreCalculator
import com.fit2081.nutritrack.NutriTrackDatabase
import com.fit2081.nutritrack.fruitviceapi.Fruit
import com.fit2081.nutritrack.fruitviceapi.FruitRepository
import com.fit2081.nutritrack.user.Patient
import com.fit2081.nutritrack.user.PatientRepository
import com.fit2081.nutritrack.user.FoodIntakeRepository
import kotlinx.coroutines.launch
import java.util.Date

/**
 * ViewModel for managing the NutriCoach Tips.
 * **/
class NutriCoachViewModel(application: Application, private val userId: String) : AndroidViewModel(application) {

    private val patientRepository: PatientRepository
    private val nutriCoachTipRepository: NutriCoachTipRepository
    private val fruitRepository: FruitRepository
    private val genAIService: GenAIService
    private val foodIntakeRepository: FoodIntakeRepository

    private val _currentPatient = MutableLiveData<Patient>()
    val currentPatient: LiveData<Patient> = _currentPatient

    private val _isFruitScoreOptimal = MutableLiveData<Boolean>()
    val isFruitScoreOptimal: LiveData<Boolean> = _isFruitScoreOptimal

    private val _selectedFruit = MutableLiveData<Fruit?>()
    val selectedFruit: LiveData<Fruit?> = _selectedFruit

    private val _fruitSearchResults = MutableLiveData<List<Fruit>>()
    val fruitSearchResults: LiveData<List<Fruit>> = _fruitSearchResults

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _generatedTip = MutableLiveData<String>()
    val generatedTip: LiveData<String> = _generatedTip

    val tipHistory: LiveData<List<NutriCoachTip>>

    init {
        val database = NutriTrackDatabase.getDatabase(application)
        patientRepository = PatientRepository(database.patientDao())
        nutriCoachTipRepository = NutriCoachTipRepository(database.nutriCoachTipDao())
        fruitRepository = FruitRepository()
        genAIService = GenAIService()
        foodIntakeRepository = FoodIntakeRepository(database.foodIntakeDao())

        tipHistory = nutriCoachTipRepository.getTipsByPatientId(userId)

        loadCurrentPatient()
    }

    private fun loadCurrentPatient() {
        viewModelScope.launch {
            _isLoading.value = true
            if (userId.isNotEmpty()) {
                val patient = patientRepository.getPatientById(userId)
                patient?.let {
                    _currentPatient.value = it
                    _isFruitScoreOptimal.value =
                        HeifaScoreCalculator.isFruitScoreOptimal(it.fruitScore)


                    if (!HeifaScoreCalculator.isFruitScoreOptimal(it.fruitScore)) {
                        generateAiMessage(it)
                    }
                }
            }
            _isLoading.value = false
        }
    }

    fun clearTip() {
        _generatedTip.value = ""
    }

    fun clearAllTips() {
        viewModelScope.launch {
            nutriCoachTipRepository.deleteAllTips()
        }
    }

    fun getFruitByName(name: String) {
        viewModelScope.launch {
            _isLoading.value = true

                val fruit = fruitRepository.getFruitByName(name)
                _selectedFruit.value = fruit

            _isLoading.value = false
        }
    }

    private fun generateAiMessage(patient: Patient) {
        viewModelScope.launch {
            _isLoading.value = true
                val foodIntakes = foodIntakeRepository.getFoodIntakesByPatientIdSync(patient.userId)
                val tip = genAIService.generateMessage(patient, foodIntakes)
                _generatedTip.value = tip

                // Save tip to database
                val nutriCoachTip = NutriCoachTip(
                    patientId = patient.userId,
                    timestamp = Date().time,
                    tip = tip
                )
                nutriCoachTipRepository.insert(nutriCoachTip)
            _isLoading.value = false
        }
    }

    fun refreshTip() {
        _currentPatient.value?.let { patient ->
            generateAiMessage(patient)
        }
    }
}