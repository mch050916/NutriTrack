package com.fit2081.nutritrack

import android.content.Context
import android.util.Log
import com.fit2081.nutritrack.user.Patient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * This is use to read the csv file to extract the data into a list of patient object.
 *
 * **/
class CsvReader(private val context: Context) {

    suspend fun parsePatientCsv(): List<Patient> {
        return withContext(Dispatchers.IO) {
            val patients = mutableListOf<Patient>()

                val inputStream = context.assets.open("TestDataFIT2081.csv")
                val reader = BufferedReader(InputStreamReader(inputStream))

                // Skip header line
                reader.readLine()

                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    if (line.isNullOrEmpty()) continue


                    val tokens = parseCSVLine(line!!)

                    if (tokens.size >= 3) {
                            val patient = Patient(
                                userId = tokens[1].trim(),
                                phoneNumber = tokens[0].trim(),
                                name = "",
                                sex = tokens[2].trim(),
                                password = "",

                                fruitScore = tokens.getOrNull(19)?.toDoubleOrNull() ?: 0.0,
                                vegetableScore = tokens.getOrNull(8)?.toDoubleOrNull() ?: 0.0,
                                grainScore = tokens.getOrNull(27)?.toDoubleOrNull() ?: 0.0,
                                proteinScore = tokens.getOrNull(35)?.toDoubleOrNull() ?: 0.0,
                                dairyScore = tokens.getOrNull(39)?.toDoubleOrNull() ?: 0.0,
                                fatScore = tokens.getOrNull(61)?.toDoubleOrNull() ?: 0.0,
                                alcoholScore = tokens.getOrNull(46)?.toDoubleOrNull() ?: 0.0,
                                waterScore = tokens.getOrNull(49)?.toDoubleOrNull() ?: 0.0,
                                sugarScore = tokens.getOrNull(55)?.toDoubleOrNull() ?: 0.0,
                                saltScore = tokens.getOrNull(43)?.toDoubleOrNull() ?: 0.0,

                                totalHeifaScore = when (tokens[2].trim().lowercase()) {
                                    "male" -> tokens[3].toDoubleOrNull() ?: 0.0
                                    "female" -> tokens[4].toDoubleOrNull() ?: 0.0
                                    else -> 0.0
                                }
                            )
                            patients.add(patient)
                    }
                }

                reader.close()
                inputStream.close()

            patients
        }
    }

    // Helper function to parse CSV line handling quoted fields
    private fun parseCSVLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false

        for (char in line) {
            when {
                char == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current = StringBuilder()
                }
                char == '"' -> inQuotes = !inQuotes
                else -> current.append(char)
            }
        }

        // Add the last token
        result.add(current.toString())
        return result
    }
}


object Constants {
    const val SHARED_PREF_NAME = "NutriTrackPrefs"
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_LOGGED_IN = "user_logged_in"
    const val KEY_FIRST_RUN = "first_run"
    const val ADMIN_SECRET_KEY = "dollar-entry-apples"

    const val FRUIT_SCORE_OPTIMAL = 8.0
    const val VEGETABLE_SCORE_OPTIMAL = 10.0
    const val GRAIN_SCORE_OPTIMAL = 8.0
    const val PROTEIN_SCORE_OPTIMAL = 8.0
    const val DAIRY_SCORE_OPTIMAL = 8.0
}
