package com.example.ui.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticHelper
import com.example.audio.SoundEngine
import com.example.data.AchievementEntity
import com.example.data.AdManager
import com.example.data.GameRepository
import com.example.data.LevelProgressEntity
import com.example.data.PlayerPreferences
import com.example.data.RewardedPlacement
import com.example.engine.LevelGenerator
import com.example.engine.PuzzleEngine
import com.example.engine.PuzzleSolver
import com.example.model.AppLanguage
import com.example.model.DifficultyCategory
import com.example.model.GameMode
import com.example.model.HintSuggestion
import com.example.model.LiquidColor
import com.example.model.MoveHistoryEntry
import com.example.model.PendingDualMove
import com.example.model.PourAction
import com.example.model.TubeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ActivePourAnimation(
    val action: PourAction,
    val pourOrder: Int = 0
)

data class ActiveGameUiState(
    val isLoading: Boolean = true,
    val mode: GameMode = GameMode.STANDARD,
    val levelNumber: Int = 1,
    val category: DifficultyCategory = DifficultyCategory.EASY,
    val tubes: List<TubeState> = emptyList(),
    val initialTubes: List<TubeState> = emptyList(),
    val selectedTubeIndex: Int? = null,
    val history: List<MoveHistoryEntry> = emptyList(),
    val movesCount: Int = 0,
    val parMoves: Int = 10,
    val hintsUsedInLevel: Int = 0,
    val noHintBonusCoins: Int = 0,
    val showPauseDialog: Boolean = false,
    val activeAnimations: List<ActivePourAnimation> = emptyList(),
    val invalidShakeIndex: Int? = null,
    val hintSuggestion: HintSuggestion? = null,
    val isDualPourActive: Boolean = false,
    val dualPourPowerUnlockedForLevel: Boolean = false,
    val pendingDualMove: PendingDualMove = PendingDualMove(),
    val extraTubeAddedInLevel: Boolean = false,
    val isLevelCompleted: Boolean = false,
    val earnedStars: Int = 0,
    val earnedCoins: Int = 0,
    val showInterstitialOverlay: Boolean = false,
    val toastMessage: String? = null
)

class GameViewModel(
    private val repository: GameRepository,
    private val soundEngine: SoundEngine,
    private val hapticHelper: HapticHelper,
    val adManager: AdManager
) : ViewModel() {

    val preferences: StateFlow<PlayerPreferences> = repository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlayerPreferences()
        )

    val levelProgressMap: StateFlow<Map<Int, LevelProgressEntity>> = repository.levelProgressFlow
        .map { list -> list.associateBy { it.levelNumber } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    val dailyChallengeCompletedToday: StateFlow<Boolean> = repository.dailyChallengesFlow
        .map { list ->
            val today = repository.todayDateKey()
            list.any { it.dateKey == today && it.completed }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val achievements: StateFlow<List<AchievementEntity>> = repository.achievementsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val canClaimDailyBonus: StateFlow<Boolean> = preferences
        .map { prefs -> prefs.lastDailyRewardDate != repository.todayDateKey() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val totalStars: StateFlow<Int> = levelProgressMap
        .map { map -> map.values.sumOf { it.stars } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedLevelsCount: StateFlow<Int> = levelProgressMap
        .map { map -> map.values.count { it.completed } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _gameState = MutableStateFlow(ActiveGameUiState())
    val gameState: StateFlow<ActiveGameUiState> = _gameState.asStateFlow()

    private val _rewardedAdProgress = MutableStateFlow<Float?>(null)
    val rewardedAdProgress: StateFlow<Float?> = _rewardedAdProgress.asStateFlow()

    private val _dailyBonusBanner = MutableStateFlow<Int?>(null)
    val dailyBonusBanner: StateFlow<Int?> = _dailyBonusBanner.asStateFlow()

    private val _adFeedbackMessage = MutableStateFlow<String?>(null)
    val adFeedbackMessage: StateFlow<String?> = _adFeedbackMessage.asStateFlow()

    private fun showAdFeedback(message: String) {
        _adFeedbackMessage.value = message
        viewModelScope.launch {
            delay(4500L)
            if (_adFeedbackMessage.value == message) {
                _adFeedbackMessage.value = null
            }
        }
    }

    init {
        viewModelScope.launch {
            preferences.collect { prefs ->
                soundEngine.soundEnabled = prefs.soundEnabled
                soundEngine.musicEnabled = prefs.musicEnabled
                hapticHelper.enabled = prefs.vibrationEnabled
            }
        }
        viewModelScope.launch {
            val initialPrefs = repository.preferencesFlow.first()
            startLevelInternal(GameMode.STANDARD, initialPrefs.currentLevel)
        }
    }

    fun playButtonClick() {
        soundEngine.playButtonClick()
    }

    fun startStandardLevel(levelNumber: Int) {
        viewModelScope.launch {
            repository.setCurrentLevel(levelNumber)
            startLevelInternal(GameMode.STANDARD, levelNumber)
        }
    }

    fun startFreePractice(levelNumber: Int = preferences.value.currentLevel) {
        viewModelScope.launch {
            startLevelInternal(GameMode.FREE_PRACTICE, levelNumber)
        }
    }

    fun startDualPourChallenge(challengeIndex: Int = preferences.value.dualPourLevel) {
        viewModelScope.launch {
            startLevelInternal(GameMode.DUAL_POUR, challengeIndex)
        }
    }

    fun startDailyChallenge() {
        viewModelScope.launch {
            startLevelInternal(GameMode.DAILY_CHALLENGE, 1)
        }
    }

    private suspend fun startLevelInternal(mode: GameMode, levelNumber: Int) {
        _gameState.update { it.copy(isLoading = true, isLevelCompleted = false, showInterstitialOverlay = false) }
        val spec = withContext(Dispatchers.Default) {
            when (mode) {
                GameMode.STANDARD, GameMode.FREE_PRACTICE -> LevelGenerator.getStandardLevel(levelNumber)
                GameMode.DUAL_POUR -> LevelGenerator.getDualPourLevel(levelNumber)
                GameMode.DAILY_CHALLENGE -> LevelGenerator.getDailyChallengeLevel(repository.todayDateKey())
            }
        }
        _gameState.value = ActiveGameUiState(
            isLoading = false,
            mode = mode,
            levelNumber = spec.levelNumber,
            category = spec.category,
            tubes = spec.tubes,
            initialTubes = spec.tubes,
            parMoves = spec.parMoves,
            isDualPourActive = mode == GameMode.DUAL_POUR,
            dualPourPowerUnlockedForLevel = mode == GameMode.DUAL_POUR
        )
    }

    fun onTubeTapped(index: Int) {
        val state = _gameState.value
        if (state.isLoading || state.isLevelCompleted || state.showPauseDialog || state.activeAnimations.isNotEmpty()) return
        if (index !in state.tubes.indices) return

        if (state.isDualPourActive) {
            handleDualPourTap(state, index)
        } else {
            handleStandardTap(state, index)
        }
    }

    private fun handleStandardTap(state: ActiveGameUiState, index: Int) {
        val selected = state.selectedTubeIndex
        val tappedTube = state.tubes[index]

        if (selected == null) {
            if (tappedTube.isEmpty) {
                triggerInvalidShake(index)
                return
            }
            soundEngine.playTubeSelect()
            hapticHelper.lightTap()
            _gameState.update { it.copy(selectedTubeIndex = index, hintSuggestion = null, toastMessage = null) }
            return
        }

        if (selected == index) {
            soundEngine.playButtonClick()
            _gameState.update { it.copy(selectedTubeIndex = null) }
            return
        }

        val action = PuzzleEngine.computePourAction(state.tubes, selected, index)
        if (action == null) {
            triggerInvalidShake(index)
            _gameState.update { it.copy(selectedTubeIndex = null) }
            return
        }

        executeAnimatedPours(listOf(action))
    }

    private fun handleDualPourTap(state: ActiveGameUiState, index: Int) {
        val pending = state.pendingDualMove
        val tappedTube = state.tubes[index]

        // Stage 1: Picking Move 1 source
        if (pending.firstMove == null) {
            val from1 = pending.firstFromIndex
            if (from1 == null) {
                if (tappedTube.isEmpty) {
                    triggerInvalidShake(index)
                    return
                }
                soundEngine.playTubeSelect()
                hapticHelper.lightTap()
                _gameState.update {
                    it.copy(
                        selectedTubeIndex = index,
                        pendingDualMove = PendingDualMove(firstFromIndex = index),
                        hintSuggestion = null,
                        toastMessage = null
                    )
                }
                return
            }
            if (from1 == index) {
                soundEngine.playButtonClick()
                _gameState.update {
                    it.copy(selectedTubeIndex = null, pendingDualMove = PendingDualMove())
                }
                return
            }
            val move1 = PuzzleEngine.computePourAction(state.tubes, from1, index)
            if (move1 == null) {
                triggerInvalidShake(index)
                _gameState.update {
                    it.copy(selectedTubeIndex = null, pendingDualMove = PendingDualMove())
                }
                return
            }
            soundEngine.playTubeSelect()
            hapticHelper.lightTap()

            // Check if a second independent move exists after Move 1
            val afterFirst = PuzzleEngine.applyPour(state.tubes, move1)
            val hasSecondMove = PuzzleEngine.getAllValidMoves(afterFirst)
                .any { it.fromIndex != move1.fromIndex }

            if (!hasSecondMove) {
                // Only 1 move left on the board; execute immediately so player is never stuck
                executeAnimatedPours(listOf(move1))
                return
            }

            _gameState.update {
                it.copy(
                    selectedTubeIndex = null,
                    pendingDualMove = PendingDualMove(firstMove = move1),
                    toastMessage = "Move 1 locked! Now pick Move 2."
                )
            }
            return
        }

        // Stage 2: Picking Move 2 source & target (validated independently against post-Move-1 state)
        val move1 = pending.firstMove
        val stateAfterFirst = PuzzleEngine.applyPour(state.tubes, move1)
        val from2 = pending.secondFromIndex

        if (from2 == null) {
            if (index == move1.fromIndex || stateAfterFirst[index].isEmpty) {
                triggerInvalidShake(index, "Pick a different source tube for Move 2")
                return
            }
            soundEngine.playTubeSelect()
            hapticHelper.lightTap()
            _gameState.update {
                it.copy(
                    selectedTubeIndex = index,
                    pendingDualMove = pending.copy(secondFromIndex = index)
                )
            }
            return
        }

        if (from2 == index) {
            soundEngine.playButtonClick()
            _gameState.update {
                it.copy(
                    selectedTubeIndex = null,
                    pendingDualMove = pending.copy(secondFromIndex = null)
                )
            }
            return
        }

        val move2 = PuzzleEngine.computePourAction(stateAfterFirst, from2, index)
        if (move2 == null) {
            triggerInvalidShake(index, "Invalid 2nd pour! Choose another target.")
            _gameState.update {
                it.copy(
                    selectedTubeIndex = null,
                    pendingDualMove = pending.copy(secondFromIndex = null)
                )
            }
            return
        }

        // Both moves validated independently — launch synchronized twin pour!
        executeAnimatedPours(listOf(move1, move2))
    }

    fun executeSingleQueuedDualMove() {
        val state = _gameState.value
        val queued = state.pendingDualMove.firstMove ?: return
        executeAnimatedPours(listOf(queued))
    }

    fun cancelQueuedDualMove() {
        soundEngine.playButtonClick()
        _gameState.update {
            it.copy(selectedTubeIndex = null, pendingDualMove = PendingDualMove(), toastMessage = null)
        }
    }

    private fun executeAnimatedPours(actions: List<PourAction>) {
        val startState = _gameState.value
        val anims = actions.mapIndexed { idx, act -> ActivePourAnimation(act, idx) }

        soundEngine.playPourLiquid()
        _gameState.update {
            it.copy(
                selectedTubeIndex = null,
                pendingDualMove = PendingDualMove(),
                hintSuggestion = null,
                activeAnimations = anims,
                toastMessage = null
            )
        }

        viewModelScope.launch {
            delay(520L)
            var updatedTubes = startState.tubes
            for (action in actions) {
                updatedTubes = PuzzleEngine.applyPour(updatedTubes, action)
            }
            val historyEntry = MoveHistoryEntry(
                previousTubes = startState.tubes,
                previousMoveCount = startState.movesCount
            )
            val newMovesCount = startState.movesCount + actions.size
            val solved = PuzzleEngine.isLevelSolved(updatedTubes)

            if (solved) {
                handleLevelVictory(
                    mode = startState.mode,
                    levelNumber = startState.levelNumber,
                    parMoves = startState.parMoves,
                    movesCount = newMovesCount,
                    updatedTubes = updatedTubes,
                    historyEntry = historyEntry
                )
            } else {
                soundEngine.playSuccessMove()
                hapticHelper.lightTap()
                _gameState.update {
                    it.copy(
                        tubes = updatedTubes,
                        history = it.history + historyEntry,
                        movesCount = newMovesCount,
                        activeAnimations = emptyList()
                    )
                }
            }
        }
    }

    private suspend fun handleLevelVictory(
        mode: GameMode,
        levelNumber: Int,
        parMoves: Int,
        movesCount: Int,
        updatedTubes: List<TubeState>,
        historyEntry: MoveHistoryEntry
    ) {
        val hintsUsed = _gameState.value.hintsUsedInLevel
        val stars = PuzzleEngine.computeStars(movesCount, parMoves)
        val noHintBonus = if (hintsUsed == 0 && mode != GameMode.FREE_PRACTICE) 15 else 0
        val baseReward = when (mode) {
            GameMode.STANDARD -> 20 + (stars * 5) + if (levelNumber % 10 == 0) 25 else 0
            GameMode.DUAL_POUR -> 45
            GameMode.DAILY_CHALLENGE -> 80
            GameMode.FREE_PRACTICE -> 10
        }
        val coinsReward = baseReward + noHintBonus

        when (mode) {
            GameMode.STANDARD -> repository.recordStandardLevelWin(levelNumber, movesCount, stars, coinsReward)
            GameMode.DUAL_POUR -> repository.recordDualPourWin(coinsReward)
            GameMode.DAILY_CHALLENGE -> repository.recordDailyChallengeWin(repository.todayDateKey(), movesCount, coinsReward)
            GameMode.FREE_PRACTICE -> repository.updatePreferences { it.copy(coins = it.coins + coinsReward) }
        }

        val prefs = preferences.value
        val showInterstitial = mode == GameMode.STANDARD &&
            adManager.shouldShowInterstitialAfterLevel(prefs.adsEnabled, prefs.interstitialBetweenLevels)

        soundEngine.playLevelComplete()
        soundEngine.playCoinCollect()
        hapticHelper.victoryPulse()

        _gameState.update {
            it.copy(
                tubes = updatedTubes,
                history = it.history + historyEntry,
                movesCount = movesCount,
                activeAnimations = emptyList(),
                isLevelCompleted = true,
                earnedStars = stars,
                earnedCoins = coinsReward,
                noHintBonusCoins = noHintBonus,
                showInterstitialOverlay = showInterstitial
            )
        }
    }

    fun tryShowInterstitial(activity: Activity?) {
        val shown = adManager.showInterstitialIfReady(activity) {
            dismissInterstitialOverlay()
        }
        if (!shown) {
            dismissInterstitialOverlay()
        }
    }

    fun dismissInterstitialOverlay() {
        soundEngine.playButtonClick()
        _gameState.update { it.copy(showInterstitialOverlay = false) }
    }

    private fun triggerInvalidShake(index: Int, customMessage: String? = null) {
        soundEngine.playInvalidMove()
        hapticHelper.errorBump()
        _gameState.update {
            it.copy(
                invalidShakeIndex = index,
                toastMessage = customMessage ?: "Different nut color or bolt is full"
            )
        }
        viewModelScope.launch {
            delay(420L)
            _gameState.update { state ->
                if (state.invalidShakeIndex == index) state.copy(invalidShakeIndex = null) else state
            }
        }
    }

    fun undo() {
        val state = _gameState.value
        if (state.activeAnimations.isNotEmpty() || state.isLevelCompleted) return
        val last = state.history.lastOrNull() ?: return
        soundEngine.playButtonClick()
        hapticHelper.lightTap()
        _gameState.update {
            it.copy(
                tubes = last.previousTubes,
                movesCount = last.previousMoveCount,
                history = it.history.dropLast(1),
                selectedTubeIndex = null,
                pendingDualMove = PendingDualMove(),
                hintSuggestion = null,
                toastMessage = null
            )
        }
    }

    fun restartLevel() {
        val state = _gameState.value
        if (state.activeAnimations.isNotEmpty()) return
        soundEngine.playButtonClick()
        hapticHelper.lightTap()
        _gameState.update {
            it.copy(
                tubes = it.initialTubes,
                history = emptyList(),
                movesCount = 0,
                selectedTubeIndex = null,
                pendingDualMove = PendingDualMove(),
                hintSuggestion = null,
                extraTubeAddedInLevel = false,
                hintsUsedInLevel = 0,
                noHintBonusCoins = 0,
                showPauseDialog = false,
                isLevelCompleted = false,
                isDualPourActive = it.mode == GameMode.DUAL_POUR,
                toastMessage = null
            )
        }
    }

    fun setPaused(paused: Boolean) {
        soundEngine.playButtonClick()
        _gameState.update { it.copy(showPauseDialog = paused) }
    }

    fun requestHint() {
        val state = _gameState.value
        if (state.activeAnimations.isNotEmpty() || state.isLevelCompleted) return

        val prefs = preferences.value
        val isFree = state.mode == GameMode.FREE_PRACTICE
        val canAfford = isFree || prefs.hintCharges > 0 || prefs.coins >= 25

        if (!canAfford) {
            _gameState.update { it.copy(toastMessage = "Need 25 coins or watch a rewarded hint!") }
            return
        }

        viewModelScope.launch {
            val suggestion = withContext(Dispatchers.Default) {
                PuzzleSolver.suggestHint(state.tubes)
            }
            if (suggestion == null) {
                soundEngine.playInvalidMove()
                _gameState.update {
                    it.copy(toastMessage = "No valid moves left! Try Undo, Restart, or +Tube.")
                }
                return@launch
            }

            if (!isFree) {
                repository.updatePreferences { p ->
                    if (p.hintCharges > 0) p.copy(hintCharges = p.hintCharges - 1)
                    else p.copy(coins = (p.coins - 25).coerceAtLeast(0))
                }
            }

            soundEngine.playTubeSelect()
            hapticHelper.lightTap()
            _gameState.update {
                it.copy(
                    hintSuggestion = suggestion,
                    hintsUsedInLevel = it.hintsUsedInLevel + 1,
                    selectedTubeIndex = null,
                    toastMessage = "Hint: Move Bolt ${suggestion.fromIndex + 1} → Bolt ${suggestion.toIndex + 1}"
                )
            }
        }
    }

    fun addExtraTubeWithCoins(cost: Int = 50) {
        val state = _gameState.value
        if (state.extraTubeAddedInLevel || state.isLevelCompleted) return
        val prefs = preferences.value

        if (prefs.extraTubeCharges > 0) {
            viewModelScope.launch {
                repository.updatePreferences { it.copy(extraTubeCharges = it.extraTubeCharges - 1) }
                appendExtraTube()
            }
            return
        }

        if (prefs.coins < cost) {
            soundEngine.playInvalidMove()
            _gameState.update { it.copy(toastMessage = "Need $cost coins for an extra tube!") }
            return
        }

        viewModelScope.launch {
            repository.updatePreferences { it.copy(coins = (it.coins - cost).coerceAtLeast(0)) }
            appendExtraTube()
        }
    }

    fun watchRewardedAdFor(activity: Activity?, placement: RewardedPlacement) {
        if (_rewardedAdProgress.value != null) return
        viewModelScope.launch {
            _rewardedAdProgress.value = 0.1f
            val completed = adManager.showRewardedAd(activity) { progress ->
                _rewardedAdProgress.value = progress
            }
            _rewardedAdProgress.value = null
            if (completed) {
                soundEngine.playCoinCollect()
                hapticHelper.victoryPulse()
                when (placement) {
                    RewardedPlacement.EXTRA_TUBE -> appendExtraTube()
                    RewardedPlacement.EXTRA_HINTS -> {
                        repository.updatePreferences { it.copy(hintCharges = it.hintCharges + 2) }
                        _gameState.update { it.copy(toastMessage = "+2 Hints added!") }
                    }
                    RewardedPlacement.BONUS_COINS -> {
                        repository.updatePreferences { it.copy(coins = it.coins + 60) }
                        _gameState.update { it.copy(toastMessage = "+60 Coins collected!") }
                        showAdFeedback("+60 Coins collected!")
                    }
                }
            } else {
                soundEngine.playInvalidMove()
                val detail = com.example.data.UnityAdsState.rewardedError.value
                    ?: com.example.data.UnityAdsState.lastError.value
                val msg = if (!detail.isNullOrBlank()) {
                    "Ad unavailable ($detail)"
                } else {
                    "Ad unavailable right now — check internet or use coins."
                }
                _gameState.update { it.copy(toastMessage = msg) }
                if (placement == RewardedPlacement.BONUS_COINS) {
                    showAdFeedback(msg)
                }
            }
        }
    }

    private fun appendExtraTube() {
        soundEngine.playSuccessMove()
        hapticHelper.lightTap()
        _gameState.update { state ->
            if (state.extraTubeAddedInLevel) return@update state
            val newTube = TubeState(
                id = state.tubes.size,
                layers = emptyList(),
                capacity = 4,
                isExtraTube = true
            )
            state.copy(
                tubes = state.tubes + newTube,
                extraTubeAddedInLevel = true,
                hintSuggestion = null,
                toastMessage = "Extra empty bolt added!"
            )
        }
    }

    fun toggleDualPourPowerUp() {
        val state = _gameState.value
        if (state.mode == GameMode.DUAL_POUR || state.isLevelCompleted || state.activeAnimations.isNotEmpty()) return

        if (state.isDualPourActive) {
            soundEngine.playButtonClick()
            _gameState.update {
                it.copy(
                    isDualPourActive = false,
                    selectedTubeIndex = null,
                    pendingDualMove = PendingDualMove(),
                    toastMessage = "Standard Pour active"
                )
            }
            return
        }

        if (state.dualPourPowerUnlockedForLevel) {
            soundEngine.playTubeSelect()
            _gameState.update {
                it.copy(
                    isDualPourActive = true,
                    selectedTubeIndex = null,
                    pendingDualMove = PendingDualMove(),
                    toastMessage = "Dual Pour active! Pick two moves."
                )
            }
            return
        }

        val prefs = preferences.value
        if (prefs.dualPourCharges <= 0 && prefs.coins < 35) {
            soundEngine.playInvalidMove()
            _gameState.update { it.copy(toastMessage = "Need 35 coins for Dual Pour!") }
            return
        }

        viewModelScope.launch {
            repository.updatePreferences { p ->
                if (p.dualPourCharges > 0) p.copy(dualPourCharges = p.dualPourCharges - 1)
                else p.copy(coins = (p.coins - 35).coerceAtLeast(0))
            }
            soundEngine.playSuccessMove()
            _gameState.update {
                it.copy(
                    isDualPourActive = true,
                    dualPourPowerUnlockedForLevel = true,
                    selectedTubeIndex = null,
                    pendingDualMove = PendingDualMove(),
                    toastMessage = "Dual Pour unlocked for this level!"
                )
            }
        }
    }

    fun nextStandardOrDualLevel() {
        val state = _gameState.value
        soundEngine.playButtonClick()
        when (state.mode) {
            GameMode.STANDARD -> startStandardLevel(state.levelNumber + 1)
            GameMode.DUAL_POUR -> startDualPourChallenge(state.levelNumber + 1)
            GameMode.FREE_PRACTICE -> startFreePractice(state.levelNumber + 1)
            GameMode.DAILY_CHALLENGE -> startStandardLevel(preferences.value.currentLevel)
        }
    }

    fun claimDailyLoginBonus() {
        viewModelScope.launch {
            val granted = repository.claimDailyLoginBonus()
            if (granted > 0) {
                soundEngine.playCoinCollect()
                hapticHelper.victoryPulse()
                _dailyBonusBanner.value = granted
            }
        }
    }

    fun dismissDailyBonusBanner() {
        _dailyBonusBanner.value = null
    }

    fun claimAchievement(id: String) {
        viewModelScope.launch {
            val coins = repository.claimAchievement(id)
            if (coins > 0) {
                soundEngine.playCoinCollect()
                hapticHelper.victoryPulse()
            }
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(soundEnabled = !it.soundEnabled) }
            soundEngine.playButtonClick()
        }
    }

    fun toggleMusic() {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(musicEnabled = !it.musicEnabled) }
            soundEngine.playButtonClick()
        }
    }

    fun toggleVibration() {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(vibrationEnabled = !it.vibrationEnabled) }
            hapticHelper.lightTap()
        }
    }

    fun toggleColorblindLabels() {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(colorblindLabels = !it.colorblindLabels) }
            soundEngine.playButtonClick()
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(language = language) }
            soundEngine.playButtonClick()
        }
    }

    fun setAdsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(adsEnabled = enabled) }
        }
    }

    fun setInterstitialBetweenLevels(enabled: Boolean) {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(interstitialBetweenLevels = enabled) }
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            soundEngine.playButtonClick()
            repository.resetAllProgress()
            startLevelInternal(GameMode.STANDARD, 1)
        }
    }

    fun clearToast() {
        _gameState.update { it.copy(toastMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.stopMusic()
    }

    class Factory(
        private val repository: GameRepository,
        private val soundEngine: SoundEngine,
        private val hapticHelper: HapticHelper,
        private val adManager: AdManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(repository, soundEngine, hapticHelper, adManager) as T
        }
    }
}
