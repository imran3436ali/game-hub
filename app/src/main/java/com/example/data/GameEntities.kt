package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelNumber: Int,
    val completed: Boolean = false,
    val stars: Int = 0,
    val bestMoves: Int = Int.MAX_VALUE,
    val completedAtMillis: Long = 0L
)

@Entity(tableName = "daily_challenge_progress")
data class DailyChallengeEntity(
    @PrimaryKey val dateKey: String,
    val completed: Boolean = false,
    val moves: Int = 0,
    val rewardClaimed: Boolean = false
)

@Entity(tableName = "achievement_progress")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlocked: Boolean = false,
    val claimed: Boolean = false,
    val unlockedAtMillis: Long = 0L
)
