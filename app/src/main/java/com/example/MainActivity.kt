package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.audio.HapticHelper
import com.example.audio.SoundEngine
import com.example.data.AdManager
import com.example.data.GameDatabase
import com.example.data.GameRepository
import com.example.data.RewardedPlacement
import com.example.data.SettingsDataStore
import com.example.ui.components.RewardedAdDialog
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ColorSortMasterTheme
import com.example.ui.viewmodel.GameViewModel

object NavRoutes {
    const val HOME = "home"
    const val LEVELS = "levels"
    const val GAME = "game"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {

    private lateinit var soundEngine: SoundEngine
    private lateinit var adManager: AdManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = GameDatabase.getInstance(applicationContext)
        val settingsDataStore = SettingsDataStore(applicationContext)
        val repository = GameRepository(db.gameDao(), settingsDataStore)
        soundEngine = SoundEngine()
        val hapticHelper = HapticHelper(applicationContext)
        adManager = AdManager().apply { initialize(applicationContext) }
        val factory = GameViewModel.Factory(repository, soundEngine, hapticHelper, adManager)

        setContent {
            ColorSortMasterTheme {
                val viewModel: GameViewModel = viewModel(factory = factory)
                val navController = rememberNavController()

                val prefs by viewModel.preferences.collectAsStateWithLifecycle()
                val progressMap by viewModel.levelProgressMap.collectAsStateWithLifecycle()
                val dailyDone by viewModel.dailyChallengeCompletedToday.collectAsStateWithLifecycle()
                val canClaimDaily by viewModel.canClaimDailyBonus.collectAsStateWithLifecycle()
                val dailyBonusGranted by viewModel.dailyBonusBanner.collectAsStateWithLifecycle()
                val achievements by viewModel.achievements.collectAsStateWithLifecycle()
                val totalStars by viewModel.totalStars.collectAsStateWithLifecycle()
                val completedCount by viewModel.completedLevelsCount.collectAsStateWithLifecycle()
                val gameState by viewModel.gameState.collectAsStateWithLifecycle()
                val rewardedAdProgress by viewModel.rewardedAdProgress.collectAsStateWithLifecycle()
                val adFeedbackMessage by viewModel.adFeedbackMessage.collectAsStateWithLifecycle()

                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.HOME,
                    enterTransition = {
                        slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(260))
                    },
                    exitTransition = {
                        slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(260))
                    },
                    popEnterTransition = {
                        slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(260))
                    },
                    popExitTransition = {
                        slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(260))
                    }
                ) {
                    composable(NavRoutes.HOME) {
                        HomeScreen(
                            prefs = prefs,
                            totalStars = totalStars,
                            completedCount = completedCount,
                            dailyCompletedToday = dailyDone,
                            canClaimDailyBonus = canClaimDaily,
                            dailyBonusGranted = dailyBonusGranted,
                            achievements = achievements,
                            showBannerAd = viewModel.adManager.shouldShowBanner(prefs.adsEnabled, isGameplayActive = false),
                            adFeedbackMessage = adFeedbackMessage,
                            onPlayContinue = {
                                viewModel.playButtonClick()
                                viewModel.startStandardLevel(prefs.currentLevel)
                                navController.navigate(NavRoutes.GAME)
                            },
                            onOpenLevels = {
                                viewModel.playButtonClick()
                                navController.navigate(NavRoutes.LEVELS)
                            },
                            onOpenDailyChallenge = {
                                viewModel.playButtonClick()
                                viewModel.startDailyChallenge()
                                navController.navigate(NavRoutes.GAME)
                            },
                            onOpenDualPour = {
                                viewModel.playButtonClick()
                                viewModel.startDualPourChallenge(prefs.dualPourLevel)
                                navController.navigate(NavRoutes.GAME)
                            },
                            onOpenFreePractice = {
                                viewModel.playButtonClick()
                                viewModel.startFreePractice(prefs.currentLevel)
                                navController.navigate(NavRoutes.GAME)
                            },
                            onOpenSettings = {
                                viewModel.playButtonClick()
                                navController.navigate(NavRoutes.SETTINGS)
                            },
                            onToggleSound = viewModel::toggleSound,
                            onToggleMusic = viewModel::toggleMusic,
                            onClaimDailyBonus = viewModel::claimDailyLoginBonus,
                            onDismissDailyBonus = viewModel::dismissDailyBonusBanner,
                            onClaimAchievement = viewModel::claimAchievement,
                            onWatchBonusCoinsAd = {
                                viewModel.watchRewardedAdFor(this@MainActivity, RewardedPlacement.BONUS_COINS)
                            }
                        )
                    }

                    composable(NavRoutes.LEVELS) {
                        LevelSelectScreen(
                            prefs = prefs,
                            progressMap = progressMap,
                            totalStars = totalStars,
                            showBannerAd = viewModel.adManager.shouldShowBanner(prefs.adsEnabled, isGameplayActive = false),
                            onSelectLevel = { level ->
                                viewModel.playButtonClick()
                                viewModel.startStandardLevel(level)
                                navController.navigate(NavRoutes.GAME)
                            },
                            onBack = {
                                viewModel.playButtonClick()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(NavRoutes.GAME) {
                        GameScreen(
                            state = gameState,
                            prefs = prefs,
                            onTubeTapped = viewModel::onTubeTapped,
                            onUndo = viewModel::undo,
                            onRestart = viewModel::restartLevel,
                            onHint = viewModel::requestHint,
                            onAddExtraTubeCoins = { viewModel.addExtraTubeWithCoins() },
                            onWatchRewardedAd = { placement ->
                                viewModel.watchRewardedAdFor(this@MainActivity, placement)
                            },
                            onToggleDualPour = viewModel::toggleDualPourPowerUp,
                            onExecuteSingleQueuedDualMove = viewModel::executeSingleQueuedDualMove,
                            onCancelQueuedDualMove = viewModel::cancelQueuedDualMove,
                            onNextLevel = viewModel::nextStandardOrDualLevel,
                            onTryShowInterstitial = {
                                viewModel.tryShowInterstitial(this@MainActivity)
                            },
                            onSetPaused = viewModel::setPaused,
                            onToggleSound = viewModel::toggleSound,
                            onToggleMusic = viewModel::toggleMusic,
                            onOpenSettings = {
                                viewModel.playButtonClick()
                                navController.navigate(NavRoutes.SETTINGS)
                            },
                            onBackHome = {
                                viewModel.playButtonClick()
                                navController.popBackStack(NavRoutes.HOME, inclusive = false)
                            }
                        )
                    }

                    composable(NavRoutes.SETTINGS) {
                        SettingsScreen(
                            prefs = prefs,
                            showBannerAd = viewModel.adManager.shouldShowBanner(prefs.adsEnabled, isGameplayActive = false),
                            onToggleSound = viewModel::toggleSound,
                            onToggleMusic = viewModel::toggleMusic,
                            onToggleVibration = viewModel::toggleVibration,
                            onToggleColorblindLabels = viewModel::toggleColorblindLabels,
                            onSelectLanguage = viewModel::setLanguage,
                            onSetAdsEnabled = viewModel::setAdsEnabled,
                            onSetInterstitialsEnabled = viewModel::setInterstitialBetweenLevels,
                            onRetryAds = {
                                com.example.data.UnityAdsState.requestRetry(applicationContext)
                                adManager.ensureInitializedAndPreloaded(applicationContext)
                            },
                            onResetProgress = viewModel::resetAllProgress,
                            onBack = {
                                viewModel.playButtonClick()
                                navController.popBackStack()
                            }
                        )
                    }
                }

                rewardedAdProgress?.let { progress ->
                    RewardedAdDialog(progress = progress)
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (::soundEngine.isInitialized) {
            soundEngine.stopMusic()
        }
    }

    override fun onResume() {
        super.onResume()
        if (::soundEngine.isInitialized && soundEngine.musicEnabled) {
            soundEngine.startMusicIfNeeded()
        }
        if (::adManager.isInitialized) {
            adManager.ensureInitializedAndPreloaded(applicationContext)
        }
    }
}
