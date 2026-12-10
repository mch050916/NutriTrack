package com.chesterman.nutritrack.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class AccountRepositoryTest {
    private lateinit var db: NutriTrackDatabase
    private lateinit var repo: AccountRepository

    @Before fun setUp() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, NutriTrackDatabase::class.java).allowMainThreadQueries().build()
        db.patientDao().insertAll(listOf(Patient("1", "0400", "Male", 50.0, emptyMap())))
        repo = AccountRepository(db.patientDao(), ctx.getSharedPreferences("session", Context.MODE_PRIVATE))
    }

    @After fun tearDown() = db.close()

    @Test fun claimRequiresMatchingPhone() = runBlocking {
        val r = repo.claim("1", "9999", "Sam", "secret1")
        assertTrue(r.isFailure)
        assertEquals("That phone number doesn't match this ID.", r.exceptionOrNull()?.message)
        assertNull(repo.currentUserId.value)
    }

    @Test fun claimThenLoginAndLogout() = runBlocking {
        assertTrue(repo.claim("1", " 0400 ", " Sam ", "secret1").isSuccess)
        assertEquals("1", repo.currentUserId.value)
        assertEquals("Sam", db.patientDao().get("1")!!.name)

        repo.logout()
        assertNull(repo.currentUserId.value)

        val bad = repo.login("1", "wrong")
        assertEquals("Incorrect ID or password.", bad.exceptionOrNull()?.message)
        assertNull(repo.currentUserId.value)

        assertTrue(repo.login("1", "secret1").isSuccess)
        assertEquals("1", repo.currentUserId.value)
    }

    @Test fun claimRejectsAlreadyClaimedAccount() = runBlocking {
        repo.claim("1", "0400", "Sam", "secret1")
        val r = repo.claim("1", "0400", "Eve", "other12")
        assertEquals("This account is already claimed. Log in instead.", r.exceptionOrNull()?.message)
    }
}
