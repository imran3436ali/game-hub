package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "color_sort_prefs")

data class PlayerPreferences(
    val currentLevel: Int = 1,
    val highestUnlockedLevel: Int = 1,
    val dualPourLevel: Int = 1,
    val dualPourWins: Int = 0,
    val coins: Int = 150,
    val extraTubeCharges: Int = 1,
    val dualPourCharges: Int = 2,
    val hintCharges: Int = 3,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val colorblindLabels: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val lastDailyRewardDate: String = "",
    val dailyLoginStreak: Int = 0,
    val adsEnabled: Boolean = true,
    val interstitialBetweenLevels: Boolean = true
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val CURRENT_LEVEL = intPreferencesKey("current_level")
        val HIGHEST_UNLOCKED = intPreferencesKey("highest_unlocked_level")
        val DUAL_POUR_LEVEL = intPreferencesKey("dual_pour_level")
        val DUAL_POUR_WINS = intPreferencesKey("dual_pour_wins")
        val COINS = intPreferencesKey("coins")
        val EXTRA_TUBE_CHARGES = intPreferencesKey("extra_tube_charges")
        val DUAL_POUR_CHARGES = intPreferencesKey("dual_pour_charges")
        val HINT_CHARGES = intPreferencesKey("hint_charges")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val COLORBLIND_LABELS = booleanPreferencesKey("colorblind_labels")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val LAST_DAILY_REWARD_DATE = stringPreferencesKey("last_daily_reward_date")
        val DAILY_LOGIN_STREAK = intPreferencesKey("daily_login_streak")
        val ADS_ENABLED = booleanPreferencesKey("ads_enabled")
        val INTERSTITIAL_BETWEEN_LEVELS = booleanPreferencesKey("interstitial_between_levels")
    }

    val preferencesFlow: Flow<PlayerPreferences> = context.dataStore.data.map { prefs ->
        val langCode = prefs[Keys.LANGUAGE_CODE] ?: AppLanguage.ENGLISH.code
        PlayerPreferences(
            currentLevel = prefs[Keys.CURRENT_LEVEL] ?: 1,
            highestUnlockedLevel = prefs[Keys.HIGHEST_UNLOCKED] ?: 1,
            dualPourLevel = prefs[Keys.DUAL_POUR_LEVEL] ?: 1,
            dualPourWins = prefs[Keys.DUAL_POUR_WINS] ?: 0,
            coins = prefs[Keys.COINS] ?: 150,
            extraTubeCharges = prefs[Keys.EXTRA_TUBE_CHARGES] ?: 1,
            dualPourCharges = prefs[Keys.DUAL_POUR_CHARGES] ?: 2,
            hintCharges = prefs[Keys.HINT_CHARGES] ?: 3,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            colorblindLabels = prefs[Keys.COLORBLIND_LABELS] ?: false,
            language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.ENGLISH,
            lastDailyRewardDate = prefs[Keys.LAST_DAILY_REWARD_DATE] ?: "",
            dailyLoginStreak = prefs[Keys.DAILY_LOGIN_STREAK] ?: 0,
            adsEnabled = prefs[Keys.ADS_ENABLED] ?: true,
            interstitialBetweenLevels = prefs[Keys.INTERSTITIAL_BETWEEN_LEVELS] ?: true
        )
    }

    suspend fun update(transform: (PlayerPreferences) -> PlayerPreferences) {
        context.dataStore.edit { prefs ->
            val current = PlayerPreferences(
                currentLevel = prefs[Keys.CURRENT_LEVEL] ?: 1,
                highestUnlockedLevel = prefs[Keys.HIGHEST_UNLOCKED] ?: 1,
                dualPourLevel = prefs[Keys.DUAL_POUR_LEVEL] ?: 1,
                dualPourWins = prefs[Keys.DUAL_POUR_WINS] ?: 0,
                coins = prefs[Keys.COINS] ?: 150,
                extraTubeCharges = prefs[Keys.EXTRA_TUBE_CHARGES] ?: 1,
                dualPourCharges = prefs[Keys.DUAL_POUR_CHARGES] ?: 2,
                hintCharges = prefs[Keys.HINT_CHARGES] ?: 3,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
                vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
                colorblindLabels = prefs[Keys.COLORBLIND_LABELS] ?: false,
                language = AppLanguage.entries.firstOrNull { it.code == (prefs[Keys.LANGUAGE_CODE] ?: "en") } ?: AppLanguage.ENGLISH,
                lastDailyRewardDate = prefs[Keys.LAST_DAILY_REWARD_DATE] ?: "",
                dailyLoginStreak = prefs[Keys.DAILY_LOGIN_STREAK] ?: 0,
                adsEnabled = prefs[Keys.ADS_ENABLED] ?: true,
                interstitialBetweenLevels = prefs[Keys.INTERSTITIAL_BETWEEN_LEVELS] ?: true
            )
            val next = transform(current)
            prefs[Keys.CURRENT_LEVEL] = next.currentLevel
            prefs[Keys.HIGHEST_UNLOCKED] = next.highestUnlockedLevel
            prefs[Keys.DUAL_POUR_LEVEL] = next.dualPourLevel
            prefs[Keys.DUAL_POUR_WINS] = next.dualPourWins
            prefs[Keys.COINS] = next.coins
            prefs[Keys.EXTRA_TUBE_CHARGES] = next.extraTubeCharges
            prefs[Keys.DUAL_POUR_CHARGES] = next.dualPourCharges
            prefs[Keys.HINT_CHARGES] = next.hintCharges
            prefs[Keys.SOUND_ENABLED] = next.soundEnabled
            prefs[Keys.MUSIC_ENABLED] = next.musicEnabled
            prefs[Keys.VIBRATION_ENABLED] = next.vibrationEnabled
            prefs[Keys.COLORBLIND_LABELS] = next.colorblindLabels
            prefs[Keys.LANGUAGE_CODE] = next.language.code
            prefs[Keys.LAST_DAILY_REWARD_DATE] = next.lastDailyRewardDate
            prefs[Keys.DAILY_LOGIN_STREAK] = next.dailyLoginStreak
            prefs[Keys.ADS_ENABLED] = next.adsEnabled
            prefs[Keys.INTERSTITIAL_BETWEEN_LEVELS] = next.interstitialBetweenLevels
        }
    }

    suspend fun resetGameProgressKeepSettings() {
        update { current ->
            current.copy(
                currentLevel = 1,
                highestUnlockedLevel = 1,
                dualPourLevel = 1,
                dualPourWins = 0,
                coins = 150,
                extraTubeCharges = 1,
                dualPourCharges = 2,
                hintCharges = 3,
                lastDailyRewardDate = "",
                dailyLoginStreak = 0
            )
        }
    }
}
