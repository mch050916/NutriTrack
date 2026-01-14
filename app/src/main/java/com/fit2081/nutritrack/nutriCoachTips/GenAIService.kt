package com.fit2081.nutritrack.nutriCoachTips

import androidx.lifecycle.ViewModel
import com.fit2081.nutritrack.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.fit2081.nutritrack.user.FoodIntake
import com.fit2081.nutritrack.user.Patient
import com.google.ai.client.generativeai.GenerativeModel

/**
 * This generates message for motivational message in NutriCoach and insights in Clinician dashboard.
 * **/
class GenAIService : ViewModel() {
    private val _uiState = MutableStateFlow<UiState>(UiState.Initial)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.GENAI_API_KEY
    )

    suspend fun generateMessage(patient: Patient, foodIntakes: List<FoodIntake>): String {
        val prompt = "Generate a short, friendly, and encouraging message to help someone improve their fruit intake. Keep it under 30 words."
        val response = generativeModel.generateContent(prompt)
        return response.text ?: "Try adding more fruits to your diet for better health outcomes!"
    }

    suspend fun generateInsights(patients: List<Patient>): List<String> {
        val prompt = """
            
        Analyze the following patient dataset and return three interesting patterns in the data. 
        For each patterns, generate a clear and concise explanation. Keep it under 40 words. 
        Do not include any introduction.
        
        Dataset: $patients
    """.trimIndent()
        val response = generativeModel.generateContent(prompt)

        return response.text?.split("\n")?.filter { it.isNotBlank() } ?: listOf("No insights found.")
    }

}

sealed class UiState {
    object Initial : UiState()
    object Loading : UiState()
    data class Success(val message: String) : UiState()
    data class Error(val error: String) : UiState()
}