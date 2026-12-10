package com.chesterman.nutritrack.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Database(entities = [Patient::class, Questionnaire::class, CoachTip::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class NutriTrackDatabase : RoomDatabase() {
    abstract fun patientDao(): PatientDao
    abstract fun questionnaireDao(): QuestionnaireDao
    abstract fun coachTipDao(): CoachTipDao
}

@Dao
interface PatientDao {
    /** IGNORE so re-seeding can never overwrite a claimed account. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(patients: List<Patient>)

    @Update
    suspend fun update(patient: Patient)

    @Query("SELECT COUNT(*) FROM patients")
    suspend fun count(): Int

    @Query("SELECT * FROM patients WHERE userId = :userId")
    suspend fun get(userId: String): Patient?

    @Query("SELECT * FROM patients WHERE userId = :userId")
    fun observe(userId: String): Flow<Patient?>

    @Query("SELECT userId FROM patients ORDER BY CAST(userId AS INTEGER)")
    fun observeIds(): Flow<List<String>>

    @Query("SELECT * FROM patients")
    suspend fun all(): List<Patient>

    @Query("SELECT AVG(totalScore) FROM patients WHERE sex = :sex")
    suspend fun averageTotalScore(sex: String): Double?
}

@Dao
interface QuestionnaireDao {
    @Upsert
    suspend fun save(questionnaire: Questionnaire)

    @Query("SELECT * FROM questionnaires WHERE patientId = :patientId")
    suspend fun get(patientId: String): Questionnaire?
}

@Dao
interface CoachTipDao {
    @Insert
    suspend fun insert(tip: CoachTip)

    @Query("SELECT * FROM coach_tips WHERE patientId = :patientId ORDER BY timestamp DESC")
    fun observe(patientId: String): Flow<List<CoachTip>>

    @Query("DELETE FROM coach_tips WHERE patientId = :patientId")
    suspend fun clear(patientId: String)
}
