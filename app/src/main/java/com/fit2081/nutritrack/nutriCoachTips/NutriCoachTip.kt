package com.fit2081.nutritrack.nutriCoachTips

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.fit2081.nutritrack.user.Patient

/**
 * Entity for nutriCoach tips. It store the messages generated.
 * **/
@Entity(
    tableName = "nutricoach_tips",
    foreignKeys = [
        ForeignKey(
            entity = Patient::class,
            parentColumns = ["userId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class NutriCoachTip(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val patientId: String,
    val timestamp: Long,
    val tip: String
)