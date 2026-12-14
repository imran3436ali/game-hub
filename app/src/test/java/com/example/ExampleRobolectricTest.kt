package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.GameDatabase
import com.example.data.GameRepository
import com.example.data.SettingsDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: GameDatabase
    private lateinit var repository: GameRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, GameDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = GameRepository(db.gameDao(), SettingsDataStore(context))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches Color Sort Master`() {
        assertEquals("Color Sort Master", context.getString(R.string.app_name))
    }

    @Test
    fun `level completion persists stars coins and unlocks next level`() = runTest {
        repository.recordStandardLevelWin(levelNumber = 1, moves = 4, stars = 3, coinsReward = 35)
        val prefs = repository.preferencesFlow.first()
        val progress = repository.levelProgressFlow.first()

        assertEquals(2, prefs.currentLevel)
        assertEquals(2, prefs.highestUnlockedLevel)
        assertTrue(prefs.coins >= 185)
        assertEquals(1, progress.size)
        assertEquals(3, progress.first().stars)
    }
}
