package com.chesterman.nutritrack

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.room.Room
import com.chesterman.nutritrack.data.AccountRepository
import com.chesterman.nutritrack.data.CoachRepository
import com.chesterman.nutritrack.data.FruityviceApi
import com.chesterman.nutritrack.data.NutriTrackDatabase
import com.chesterman.nutritrack.data.attempt
import com.chesterman.nutritrack.data.parsePatients
import com.chesterman.nutritrack.data.seedDemoAccounts
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NutriTrackApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Manual dependency injection: every app-wide object is created once, here. */
class AppContainer(context: Context) {
    private val db = Room.databaseBuilder(context, NutriTrackDatabase::class.java, "nutritrack.db").build()

    val patients = db.patientDao()
    val questionnaires = db.questionnaireDao()
    val accounts = AccountRepository(patients, context.getSharedPreferences("session", Context.MODE_PRIVATE))
    val coach = CoachRepository(db.coachTipDao(), FruityviceApi.create())

    private val _seedState = MutableStateFlow(SeedState.LOADING)
    /** Whether the bundled patient CSV has been loaded into the database yet. */
    val seedState: StateFlow<SeedState> = _seedState.asStateFlow()

    init {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            _seedState.value = attempt {
                if (patients.count() == 0) {
                    patients.insertAll(context.assets.open("patients.csv").bufferedReader().use(::parsePatients))
                    seedDemoAccounts(patients, questionnaires)
                }
            }.fold(onSuccess = { SeedState.READY }, onFailure = { Log.e("NutriTrack", "Seeding failed", it); SeedState.FAILED })
        }
    }
}

enum class SeedState { LOADING, READY, FAILED }
