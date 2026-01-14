package com.fit2081.nutritrack.user

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Entity for food intakes. It stores the response from the questionnaire.
 * **/
@Entity(
    tableName = "food_intakes",
    foreignKeys = [
        ForeignKey(
            entity = Patient::class,
            parentColumns = ["userId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class FoodIntake(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val patientId: String,
    val date: Long,
    val questionId: String,
    val response: String
)
