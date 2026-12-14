package com.example.data

import com.example.model.AchievementsCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

class GameRepository(
    private val gameDao: GameDao,
    private val settingsDataStore: SettingsDataStore
) {
    val preferencesFlow: Flow<PlayerPreferences> = settingsDataStore.preferencesFlow
    val levelProgressFlow: Flow<List<LevelProgressEntity>> = gameDao.observeAllLevelProgress()
    val dailyChallengesFlow: Flow<List<DailyChallengeEntity>> = gameDao.observeDailyChallenges()
    val achievementsFlow: Flow<List<AchievementEntity>> = gameDao.observeAchievements()

    fun todayDateKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date())
    }

    suspend fun recordStandardLevelWin(levelNumber: Int, moves: Int, stars: Int, coinsReward: Int) {
        val existing = gameDao.getLevelProgress(levelNumber)
        val bestStars = maxOf(existing?.stars ?: 0, stars)
        val bestMoves = min(existing?.bestMoves ?: Int.MAX_VALUE, moves)
        gameDao.upsertLevelProgress(
            LevelProgressEntity(
                levelNumber = levelNumber,
                completed = true,
                stars = bestStars,
                bestMoves = bestMoves,
                completedAtMillis = System.currentTimeMillis()
            )
        )
        settingsDataStore.update { prefs ->
            val nextLevel = levelNumber + 1
            prefs.copy(
                currentLevel = nextLevel,
                highestUnlockedLevel = maxOf(prefs.highestUnlockedLevel, nextLevel),
                coins = prefs.coins + coinsReward
            )
        }
        evaluateAchievements()
    }

    suspend fun recordDualPourWin(coinsReward: Int) {
        settingsDataStore.update { prefs ->
            prefs.copy(
                dualPourLevel = prefs.dualPourLevel + 1,
                dualPourWins = prefs.dualPourWins + 1,
                coins = prefs.coins + coinsReward
            )
        }
        evaluateAchievements()
    }

    suspend fun recordDailyChallengeWin(dateKey: String, moves: Int, coinsReward: Int) {
        val existing = gameDao.getDailyChallenge(dateKey)
        val alreadyClaimed = existing?.rewardClaimed == true
        gameDao.upsertDailyChallenge(
            DailyChallengeEntity(
                dateKey = dateKey,
                completed = true,
                moves = if (existing != null && existing.moves > 0) min(existing.moves, moves) else moves,
                rewardClaimed = true
            )
        )
        if (!alreadyClaimed) {
            settingsDataStore.update { it.copy(coins = it.coins + coinsReward) }
        }
        evaluateAchievements()
    }

    suspend fun claimDailyLoginBonus(): Int {
        val today = todayDateKey()
        var granted = 0
        settingsDataStore.update { prefs ->
            if (prefs.lastDailyRewardDate == today) {
                prefs
            } else {
                val nextStreak = (prefs.dailyLoginStreak % 7) + 1
                granted = 40 + (nextStreak * 10)
                prefs.copy(
                    coins = prefs.coins + granted,
                    lastDailyRewardDate = today,
                    dailyLoginStreak = nextStreak
                )
            }
        }
        if (granted > 0) evaluateAchievements()
        return granted
    }

    suspend fun claimAchievement(achievementId: String): Int {
        val def = AchievementsCatalog.all.firstOrNull { it.id == achievementId } ?: return 0
        val current = gameDao.observeAchievements().first().firstOrNull { it.achievementId == achievementId }
        if (current?.unlocked == true && !current.claimed) {
            gameDao.upsertAchievement(current.copy(claimed = true))
            settingsDataStore.update { it.copy(coins = it.coins + def.rewardCoins) }
            evaluateAchievements()
            return def.rewardCoins
        }
        return 0
    }

    suspend fun evaluateAchievements() {
        val levels = gameDao.observeAllLevelProgress().first()
        val daily = gameDao.observeDailyChallenges().first()
        val prefs = settingsDataStore.preferencesFlow.first()
        val existingMap = gameDao.observeAchievements().first().associateBy { it.achievementId }

        val completedCount = levels.count { it.completed }
        val totalStars = levels.sumOf { it.stars }
        val dailyCompletedCount = daily.count { it.completed }

        val progressMap = mapOf(
            "first_win" to if (levels.any { it.levelNumber == 1 && it.completed }) 1 else 0,
            "beginner_grad" to completedCount,
            "century_sorter" to completedCount,
            "dual_tactician" to prefs.dualPourWins,
            "daily_devotee" to dailyCompletedCount,
            "star_collector" to totalStars,
            "rich_alchemist" to prefs.coins
        )

        AchievementsCatalog.all.forEach { def ->
            val progress = progressMap[def.id] ?: 0
            val existing = existingMap[def.id]
            val shouldUnlock = progress >= def.targetProgress || existing?.unlocked == true
            if (shouldUnlock && existing?.unlocked != true) {
                gameDao.upsertAchievement(
                    AchievementEntity(
                        achievementId = def.id,
                        unlocked = true,
                        claimed = existing?.claimed == true,
                        unlockedAtMillis = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    suspend fun updatePreferences(transform: (PlayerPreferences) -> PlayerPreferences) {
        settingsDataStore.update(transform)
    }

    suspend fun setCurrentLevel(level: Int) {
        settingsDataStore.update { prefs ->
            prefs.copy(currentLevel = level.coerceIn(1, maxOf(1, prefs.highestUnlockedLevel)))
        }
    }

    suspend fun resetAllProgress() {
        gameDao.clearAllLevelProgress()
        gameDao.clearDailyChallenges()
        gameDao.clearAchievements()
        settingsDataStore.resetGameProgressKeepSettings()
    }
}
