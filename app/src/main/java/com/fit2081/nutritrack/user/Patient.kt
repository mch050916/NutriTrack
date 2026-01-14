package com.fit2081.nutritrack.user

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity for Patient. It stores the patient details.
 * **/
@Entity(tableName = "patients")
data class Patient(
    @PrimaryKey
    val userId: String,
    val phoneNumber: String,
    val name: String,
    val sex: String,
    val password: String,
    val fruitScore: Double,
    val vegetableScore: Double,
    val grainScore: Double,
    val proteinScore: Double,
    val dairyScore: Double,
    val fatScore: Double,
    val alcoholScore: Double,
    val waterScore: Double,
    val sugarScore: Double,
    val saltScore: Double,
    val totalHeifaScore: Double
)
