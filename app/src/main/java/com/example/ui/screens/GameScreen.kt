package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PlayerPreferences
import com.example.data.RewardedPlacement
import com.example.engine.PuzzleEngine
import com.example.model.AppStrings
import com.example.model.GameMode
import com.example.ui.components.CoinCounterPill
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.GlassTestTube
import com.example.ui.components.MidnightBackdrop
import com.example.ui.components.PauseDialog
import com.example.ui.components.PourStreamOverlay
import com.example.ui.components.VictoryDialog
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AquaGlow
import com.example.ui.theme.CoralPop
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.SlateGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletNeon
import com.example.ui.viewmodel.ActiveGameUiState

@Composable
fun GameScreen(
    state: ActiveGameUiState,
    prefs: PlayerPreferences,
    onTubeTapped: (Int) -> Unit,
    onUndo: () -> Unit,
    onRestart: () -> Unit,
    onHint: () -> Unit,
    onAddExtraTubeCoins: () -> Unit,
    onWatchRewardedAd: (RewardedPlacement) -> Unit,
    onToggleDualPour: () -> Unit,
    onExecuteSingleQueuedDualMove: () -> Unit,
    onCancelQueuedDualMove: () -> Unit,
    onNextLevel: () -> Unit,
    onTryShowInterstitial: () -> Unit,
    onSetPaused: (Boolean) -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onOpenSettings: () -> Unit,
    onBackHome: () -> Unit
) {
    val strings = AppStrings.forLanguage(prefs.language)
    val tubeBounds = remember { mutableStateMapOf<Int, Rect>() }
    var showExtraTubeDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (state.showPauseDialog) {
            onSetPaused(false)
        } else if (!state.isLevelCompleted) {
            onSetPaused(true)
        } else {
            onBackHome()
        }
    }

    val pourProgressAnim = remember { Animatable(0f) }
    LaunchedEffect(state.activeAnimations) {
        if (state.activeAnimations.isNotEmpty()) {
            pourProgressAnim.snapTo(0f)
            pourProgressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
            )
        } else {
            pourProgressAnim.snapTo(0f)
        }
    }

    val totalColorCount = remember(state.tubes) {
        val totalNuts = state.tubes.sumOf { it.layers.size }
        (totalNuts / 4).coerceAtLeast(1)
    }
    val solvedBoltsCount = remember(state.tubes) { PuzzleEngine.countSolvedTubes(state.tubes) }
    val levelProgressFraction = (solvedBoltsCount.toFloat() / totalColorCount.toFloat()).coerceIn(0f, 1f)

    MidnightBackdrop {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .widthIn(max = 720.dp)
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // TOP BAR: Home, Undo, Level Number, Pause & Settings
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = onBackHome,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("game_home_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = strings.backToHome,
                                tint = TextPrimary
                            )
                        }
                        IconButton(
                            onClick = onUndo,
                            enabled = state.history.isNotEmpty(),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("top_undo_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = strings.undo,
                                tint = if (state.history.isNotEmpty()) AquaGlow else TextSecondary.copy(alpha = 0.4f)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val titleText = when (state.mode) {
                            GameMode.STANDARD -> "${strings.levelLabel} ${state.levelNumber}"
                            GameMode.DUAL_POUR -> "${strings.dualPourMode} #${state.levelNumber}"
                            GameMode.DAILY_CHALLENGE -> strings.dailyChallenge
                            GameMode.FREE_PRACTICE -> "Practice ${state.levelNumber}"
                        }
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${state.category.title} • ${strings.movesLabel}: ${state.movesCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = state.category.accentColor
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = { onSetPaused(true) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("top_pause_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = strings.pause,
                                tint = AmberGold
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("top_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = strings.settings,
                                tint = TextPrimary
                            )
                        }
                    }
                }

                // Dual Bolt Mode Active Banner
                AnimatedVisibility(visible = state.isDualPourActive) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VioletNeon.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, VioletNeon.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = VioletNeon)
                                val status = when {
                                    state.pendingDualMove.firstMove == null && state.pendingDualMove.firstFromIndex == null ->
                                        "Dual Bolt: Select Move 1 bolt"
                                    state.pendingDualMove.firstMove == null ->
                                        "Dual Bolt: Select Move 1 target"
                                    state.pendingDualMove.secondFromIndex == null ->
                                        "Move 1 locked! Select Move 2 bolt"
                                    else ->
                                        "Select Move 2 target!"
                                }
                                Text(
                                    text = status,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (state.pendingDualMove.firstMove != null) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = onExecuteSingleQueuedDualMove) {
                                        Text("Move 1", color = AquaGlow)
                                    }
                                    TextButton(onClick = onCancelQueuedDualMove) {
                                        Text("Clear", color = CoralPop)
                                    }
                                }
                            }
                        }
                    }
                }

                // Inline Hint / Validation Feedback Toast
                AnimatedVisibility(
                    visible = state.toastMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    state.toastMessage?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SlateGlass,
                            border = BorderStroke(1.dp, AquaGlow.copy(alpha = 0.5f)),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AquaGlow,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // CENTER SECTION: 3D Metallic Threaded Bolts & Hex Nuts
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(color = AquaGlow)
                    } else {
                        BoxWithConstraints(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            val totalBolts = state.tubes.size
                            val topRowCount = if (totalBolts <= 5) totalBolts else (totalBolts + 1) / 2
                            val rows = if (totalBolts <= 5) {
                                listOf(state.tubes.indices.toList())
                            } else {
                                listOf(
                                    (0 until topRowCount).toList(),
                                    (topRowCount until totalBolts).toList()
                                )
                            }

                            val maxPerRow = rows.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
                            val rowCount = rows.size
                            val horizontalSpacing = if (maxPerRow >= 8) 6.dp else 12.dp
                            val availableW = maxWidth - (horizontalSpacing * (maxPerRow - 1)) - 12.dp
                            val computedWidth = (availableW / maxPerRow).coerceIn(38.dp, 82.dp)
                            val availableH = (maxHeight - (if (rowCount > 1) 46.dp else 20.dp)) / rowCount
                            val computedHeight = (computedWidth * 2.55f).coerceAtMost(availableH).coerceAtLeast(118.dp)
                            val finalBoltWidth = (computedHeight / 2.55f).coerceAtMost(computedWidth)

                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(26.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    rows.forEach { rowIndices ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            rowIndices.forEach { boltIdx ->
                                                val bolt = state.tubes[boltIdx]
                                                val outAnim = state.activeAnimations.firstOrNull { it.action.fromIndex == boltIdx }
                                                val inAnims = state.activeAnimations.filter { it.action.toIndex == boltIdx }
                                                val tiltDir = if (outAnim != null) {
                                                    val fromRect = tubeBounds[outAnim.action.fromIndex]
                                                    val toRect = tubeBounds[outAnim.action.toIndex]
                                                    if (fromRect != null && toRect != null && toRect.center.x < fromRect.center.x) -1f else 1f
                                                } else 1f

                                                GlassTestTube(
                                                    tube = bolt,
                                                    index = boltIdx,
                                                    tubeWidth = finalBoltWidth,
                                                    tubeHeight = computedHeight,
                                                    isSelected = state.selectedTubeIndex == boltIdx,
                                                    isQueuedSource = state.pendingDualMove.firstMove?.fromIndex == boltIdx,
                                                    isQueuedDest = state.pendingDualMove.firstMove?.toIndex == boltIdx,
                                                    isHintSource = state.hintSuggestion?.fromIndex == boltIdx,
                                                    isHintDest = state.hintSuggestion?.toIndex == boltIdx,
                                                    isShaking = state.invalidShakeIndex == boltIdx,
                                                    pouringOutAction = outAnim,
                                                    pouringInActions = inAnims,
                                                    pourProgress = pourProgressAnim.value,
                                                    tiltDirection = tiltDir,
                                                    showColorLabels = prefs.colorblindLabels,
                                                    onBoundsChanged = { rect -> tubeBounds[boltIdx] = rect },
                                                    onClick = { onTubeTapped(boltIdx) }
                                                )
                                            }
                                        }
                                    }
                                }

                                PourStreamOverlay(
                                    activeAnimations = state.activeAnimations,
                                    pourProgress = pourProgressAnim.value,
                                    tubeBounds = tubeBounds
                                )
                            }
                        }
                    }
                }

                // BOTTOM BAR: Progress Indicator + Coins + Hint, Restart, +Bolt, Dual Bolt
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Sorted Bolts",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "$solvedBoltsCount / $totalColorCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AquaGlow
                                )
                            }
                            LinearProgressIndicator(
                                progress = { levelProgressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = EmeraldMint,
                                trackColor = SlateGlass
                            )
                        }

                        CoinCounterPill(
                            coins = prefs.coins,
                            onClick = { onWatchRewardedAd(RewardedPlacement.BONUS_COINS) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GameBottomToolButton(
                            label = strings.hint,
                            badge = if (state.mode == GameMode.FREE_PRACTICE) "FREE" else if (prefs.hintCharges > 0) "x${prefs.hintCharges}" else "25",
                            icon = Icons.Rounded.Lightbulb,
                            accent = AmberGold,
                            enabled = true,
                            onClick = onHint,
                            modifier = Modifier.weight(1f),
                            testTagName = "bottom_hint_button"
                        )
                        GameBottomToolButton(
                            label = strings.restart,
                            badge = "RESET",
                            icon = Icons.Rounded.Refresh,
                            accent = AquaGlow,
                            enabled = true,
                            onClick = onRestart,
                            modifier = Modifier.weight(1f),
                            testTagName = "bottom_restart_button"
                        )
                        GameBottomToolButton(
                            label = strings.extraTube,
                            badge = if (state.extraTubeAddedInLevel) "USED" else if (prefs.extraTubeCharges > 0) "x${prefs.extraTubeCharges}" else "50",
                            icon = Icons.Rounded.AddCircleOutline,
                            accent = EmeraldMint,
                            enabled = !state.extraTubeAddedInLevel,
                            onClick = { showExtraTubeDialog = true },
                            modifier = Modifier.weight(1f),
                            testTagName = "bottom_extra_bolt_button"
                        )
                        GameBottomToolButton(
                            label = strings.dualPourPower,
                            badge = when {
                                state.isDualPourActive -> "ON"
                                state.dualPourPowerUnlockedForLevel -> "READY"
                                prefs.dualPourCharges > 0 -> "x${prefs.dualPourCharges}"
                                else -> "35"
                            },
                            icon = Icons.Rounded.SwapHoriz,
                            accent = VioletNeon,
                            enabled = true,
                            onClick = onToggleDualPour,
                            modifier = Modifier.weight(1f),
                            testTagName = "bottom_dual_bolt_button"
                        )
                    }
                }
            }

            ConfettiOverlay(active = state.isLevelCompleted)
        }
    }

    if (state.showPauseDialog) {
        PauseDialog(
            levelNumber = state.levelNumber,
            soundEnabled = prefs.soundEnabled,
            musicEnabled = prefs.musicEnabled,
            strings = strings,
            onResume = { onSetPaused(false) },
            onRestart = onRestart,
            onToggleSound = onToggleSound,
            onToggleMusic = onToggleMusic,
            onOpenSettings = {
                onSetPaused(false)
                onOpenSettings()
            },
            onHome = {
                onSetPaused(false)
                onBackHome()
            }
        )
    }

    if (showExtraTubeDialog) {
        AlertDialog(
            onDismissRequest = { showExtraTubeDialog = false },
            containerColor = DeepIndigo,
            title = { Text("Add Extra Empty Bolt", color = TextPrimary) },
            text = {
                Text(
                    "Add 1 empty silver bolt to make sorting easier! Unlock using coins/charges or watch an optional Unity rewarded ad.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExtraTubeDialog = false
                        onAddExtraTubeCoins()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = MidnightAbyss)
                ) {
                    Text(if (prefs.extraTubeCharges > 0) "Use Charge (Free)" else "Use 50 Coins")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            showExtraTubeDialog = false
                            onWatchRewardedAd(RewardedPlacement.EXTRA_TUBE)
                        }
                    ) {
                        Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("Watch Ad")
                    }
                    TextButton(onClick = { showExtraTubeDialog = false }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    LaunchedEffect(state.isLevelCompleted, state.showInterstitialOverlay) {
        if (state.isLevelCompleted && state.showInterstitialOverlay) {
            onTryShowInterstitial()
        }
    }

    if (state.isLevelCompleted && !state.showInterstitialOverlay) {
        VictoryDialog(
            levelNumber = state.levelNumber,
            movesCount = state.movesCount,
            earnedStars = state.earnedStars,
            earnedCoins = state.earnedCoins,
            noHintBonusCoins = state.noHintBonusCoins,
            strings = strings,
            onNextLevel = onNextLevel,
            onReplay = onRestart,
            onHome = onBackHome
        )
    }
}

@Composable
private fun GameBottomToolButton(
    label: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String
) {
    Surface(
        modifier = modifier
            .height(62.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTagName),
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) SlateGlass else DeepIndigo.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, if (enabled) accent.copy(alpha = 0.55f) else GlassBorder.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (enabled) accent else TextSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accent.copy(alpha = if (enabled) 0.22f else 0.08f)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (enabled) accent else TextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        maxLines = 1
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) TextPrimary else TextSecondary.copy(alpha = 0.4f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
