package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM level_progress ORDER BY levelNumber ASC")
    fun observeAllLevelProgress(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE levelNumber = :levelNumber LIMIT 1")
    suspend fun getLevelProgress(levelNumber: Int): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevelProgress(entity: LevelProgressEntity)

    @Query("DELETE FROM level_progress")
    suspend fun clearAllLevelProgress()

    @Query("SELECT * FROM daily_challenge_progress ORDER BY dateKey DESC")
    fun observeDailyChallenges(): Flow<List<DailyChallengeEntity>>

    @Query("SELECT * FROM daily_challenge_progress WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyChallenge(dateKey: String): DailyChallengeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyChallenge(entity: DailyChallengeEntity)

    @Query("DELETE FROM daily_challenge_progress")
    suspend fun clearDailyChallenges()

    @Query("SELECT * FROM achievement_progress")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(entity: AchievementEntity)

    @Query("DELETE FROM achievement_progress")
    suspend fun clearAchievements()
}
