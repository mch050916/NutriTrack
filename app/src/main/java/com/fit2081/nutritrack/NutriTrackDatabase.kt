package com.fit2081.nutritrack

import androidx.room.Database
import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fit2081.nutritrack.nutriCoachTips.NutriCoachTip
import com.fit2081.nutritrack.nutriCoachTips.NutriCoachTipDao
import com.fit2081.nutritrack.user.FoodIntake
import com.fit2081.nutritrack.user.FoodIntakeDao
import com.fit2081.nutritrack.user.Patient
import com.fit2081.nutritrack.user.PatientDao

/**
 * This is the database class for the app.
 * It handles database operations and configurations like the entities and DAOs.
 * **/
@Database(
    entities = [Patient::class, FoodIntake::class, NutriCoachTip::class],
    version = 1,
    exportSchema = false
)
abstract class NutriTrackDatabase : RoomDatabase() {

    abstract fun patientDao(): PatientDao
    abstract fun foodIntakeDao(): FoodIntakeDao
    abstract fun nutriCoachTipDao(): NutriCoachTipDao

    companion object {
        @Volatile
        private var INSTANCE: NutriTrackDatabase? = null

        // Gets the singleton database instance, create it if it doesn't exist.
        fun getDatabase(context: Context): NutriTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NutriTrackDatabase::class.java,
                    "nutritrack_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}