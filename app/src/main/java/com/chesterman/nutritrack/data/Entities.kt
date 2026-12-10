package com.chesterman.nutritrack.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import java.time.LocalTime

/**
 * The HEIFA food-quality categories. Single source of truth for the CSV columns
 * each category is read from and the maximum score it can reach (maxima sum to 100).
 */
enum class HeifaCategory(val label: String, val max: Double, val csvColumns: List<String>) {
    VEGETABLES("Vegetables", 10.0, listOf("Vegetables")),
    FRUIT("Fruit", 10.0, listOf("Fruit")),
    GRAINS("Grains & cereals", 10.0, listOf("Grainsandcereals", "Wholegrains")),
    MEAT("Meat & alternatives", 10.0, listOf("Meatandalternatives")),
    DAIRY("Dairy & alternatives", 10.0, listOf("Dairyandalternatives")),
    WATER("Water", 5.0, listOf("Water")),
    UNSATURATED_FAT("Unsaturated fat", 5.0, listOf("UnsaturatedFat")),
    SATURATED_FAT("Saturated fat", 5.0, listOf("SaturatedFat")),
    SODIUM("Sodium", 10.0, listOf("Sodium")),
    SUGAR("Sugar", 10.0, listOf("Sugar")),
    ALCOHOL("Alcohol", 5.0, listOf("Alcohol")),
    DISCRETIONARY("Discretionary foods", 10.0, listOf("Discretionary")),
}

/** Fruit score at or above this is treated as optimal by NutriCoach. */
const val OPTIMAL_FRUIT_SCORE = 8.0

@Entity(tableName = "patients")
data class Patient(
    @PrimaryKey val userId: String,
    val phoneNumber: String,
    val sex: String,
    val totalScore: Double,
    val scores: Map<HeifaCategory, Double>,
    val name: String = "",
    /** Empty until the patient claims the account. See [Passwords]. */
    val passwordHash: String = "",
) {
    fun score(category: HeifaCategory) = scores[category] ?: 0.0
}

/** One row per patient: their latest questionnaire answers. */
@Entity(
    tableName = "questionnaires",
    foreignKeys = [ForeignKey(Patient::class, ["userId"], ["patientId"], onDelete = ForeignKey.CASCADE)],
)
data class Questionnaire(
    @PrimaryKey val patientId: String,
    val foodCategories: Set<String>,
    val persona: String,
    val biggestMealTime: LocalTime,
    val sleepTime: LocalTime,
    val wakeTime: LocalTime,
)

@Entity(
    tableName = "coach_tips",
    foreignKeys = [ForeignKey(Patient::class, ["userId"], ["patientId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("patientId")],
)
data class CoachTip(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: String,
    val timestamp: Long,
    val text: String,
)

class Converters {
    @TypeConverter
    fun scoresToString(scores: Map<HeifaCategory, Double>) =
        scores.entries.joinToString(";") { "${it.key.name}=${it.value}" }

    @TypeConverter
    fun stringToScores(value: String): Map<HeifaCategory, Double> =
        value.split(';').filter { it.isNotEmpty() }.associate {
            val (key, score) = it.split('=')
            HeifaCategory.valueOf(key) to score.toDouble()
        }

    @TypeConverter
    fun setToString(set: Set<String>) = set.joinToString("|")

    @TypeConverter
    fun stringToSet(value: String) = value.split('|').filter { it.isNotEmpty() }.toSet()

    @TypeConverter
    fun timeToString(time: LocalTime) = time.toString()

    @TypeConverter
    fun stringToTime(value: String): LocalTime = LocalTime.parse(value)
}
