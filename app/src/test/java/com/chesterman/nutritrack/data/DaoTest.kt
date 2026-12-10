package com.chesterman.nutritrack.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class DaoTest {
    private lateinit var db: NutriTrackDatabase

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), NutriTrackDatabase::class.java)
            .allowMainThreadQueries().build()
    }

    @After fun tearDown() = db.close()

    private fun patient(id: String, sex: String = "Male", score: Double = 50.0) =
        Patient(id, "04$id", sex, score, mapOf(HeifaCategory.FRUIT to 7.5, HeifaCategory.WATER to 2.0))

    @Test fun patientInsertGetCountAndScoresRoundTrip() = runBlocking {
        db.patientDao().insertAll(listOf(patient("1"), patient("2")))
        assertEquals(2, db.patientDao().count())
        assertEquals(patient("1"), db.patientDao().get("1"))
        assertNull(db.patientDao().get("99"))
    }

    @Test fun insertIgnoresExistingPatient() = runBlocking {
        db.patientDao().insertAll(listOf(patient("1")))
        db.patientDao().insertAll(listOf(patient("1", score = 10.0)))
        assertEquals(50.0, db.patientDao().get("1")!!.totalScore, 0.0)
    }

    @Test fun averageTotalScoreFiltersBySex() = runBlocking {
        db.patientDao().insertAll(listOf(patient("1", "Male", 40.0), patient("2", "Male", 60.0), patient("3", "Female", 90.0)))
        assertEquals(50.0, db.patientDao().averageTotalScore("Male")!!, 0.0)
        assertEquals(90.0, db.patientDao().averageTotalScore("Female")!!, 0.0)
        assertNull(db.patientDao().averageTotalScore("Other"))
    }

    @Test fun observeIdsOrdersNumerically() = runBlocking {
        db.patientDao().insertAll(listOf(patient("10"), patient("9"), patient("100")))
        assertEquals(listOf("9", "10", "100"), db.patientDao().observeIds().first())
    }

    @Test fun questionnaireUpsertRoundTripsConverters() = runBlocking {
        db.patientDao().insertAll(listOf(patient("1")))
        val q = Questionnaire("1", setOf("Fruit", "Fish"), "Health Devotee", LocalTime.of(18, 30), LocalTime.of(22, 0), LocalTime.of(6, 45))
        db.questionnaireDao().save(q)
        assertEquals(q, db.questionnaireDao().get("1"))
        val updated = q.copy(persona = "Balance Seeker", foodCategories = emptySet())
        db.questionnaireDao().save(updated)
        assertEquals(updated, db.questionnaireDao().get("1"))
    }

    @Test fun coachTipsObserveNewestFirstClearAndCascade() = runBlocking {
        db.patientDao().insertAll(listOf(patient("1"), patient("2")))
        val dao = db.coachTipDao()
        dao.insert(CoachTip(patientId = "1", timestamp = 1, text = "old"))
        dao.insert(CoachTip(patientId = "1", timestamp = 2, text = "new"))
        dao.insert(CoachTip(patientId = "2", timestamp = 3, text = "other"))
        assertEquals(listOf("new", "old"), dao.observe("1").first().map { it.text })
        dao.clear("1")
        assertEquals(emptyList<CoachTip>(), dao.observe("1").first())
        assertNotNull(dao.observe("2").first().singleOrNull())

        db.openHelper.writableDatabase.execSQL("PRAGMA foreign_keys=ON")
        db.openHelper.writableDatabase.execSQL("DELETE FROM patients WHERE userId = '2'")
        assertEquals(emptyList<CoachTip>(), dao.observe("2").first())
    }
}
