package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.AchievementEntity
import com.example.model.AchievementsCatalog
import com.example.model.LocalizedStrings
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AquaGlow
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.SlateGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletNeon
import kotlinx.coroutines.delay

@Composable
fun VictoryDialog(
    levelNumber: Int,
    movesCount: Int,
    earnedStars: Int,
    earnedCoins: Int,
    noHintBonusCoins: Int = 0,
    strings: LocalizedStrings,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onHome: () -> Unit
) {
    var revealedStars by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        for (i in 1..earnedStars) {
            delay(200L)
            revealedStars = i
        }
    }

    Dialog(onDismissRequest = {}) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = DeepIndigo,
            border = BorderStroke(1.5.dp, AquaGlow.copy(alpha = 0.55f)),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(AquaGlow, EmeraldMint))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MidnightAbyss,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = strings.levelComplete,
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "${strings.levelLabel} $levelNumber",
                    style = MaterialTheme.typography.titleMedium,
                    color = AquaGlow
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (starIndex in 1..3) {
                        val active = starIndex <= revealedStars
                        val scale by animateFloatAsState(
                            targetValue = if (active) 1.18f else 0.9f,
                            animationSpec = spring(dampingRatio = 0.45f),
                            label = "star_$starIndex"
                        )
                        Icon(
                            imageVector = if (active) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "Star $starIndex",
                            tint = if (active) AmberGold else GlassBorder,
                            modifier = Modifier
                                .size(44.dp)
                                .scale(scale)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SlateGlass,
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.movesLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Text(
                                    text = movesCount.toString(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.coinsEarned,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MonetizationOn,
                                        contentDescription = null,
                                        tint = AmberGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "+$earnedCoins",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = AmberGold
                                    )
                                }
                            }
                        }

                        if (noHintBonusCoins > 0) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldMint.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "No-Hint Bonus included: +$noHintBonusCoins Coins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldMint,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onNextLevel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("victory_next_level_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AquaGlow,
                        contentColor = MidnightAbyss
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = strings.nextLevel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onReplay,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("victory_replay_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(strings.replay)
                    }
                    OutlinedButton(
                        onClick = onHome,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("victory_home_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Text(strings.backToHome)
                    }
                }
            }
        }
    }
}

@Composable
fun PauseDialog(
    levelNumber: Int,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    strings: LocalizedStrings,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onOpenSettings: () -> Unit,
    onHome: () -> Unit
) {
    Dialog(onDismissRequest = onResume) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = DeepIndigo,
            border = BorderStroke(1.5.dp, GlassBorder),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(AquaGlow.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = null,
                        tint = AquaGlow,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = strings.pause,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "${strings.levelLabel} $levelNumber",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AquaGlow
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pause_sound_toggle"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (soundEnabled) AquaGlow else GlassBorder)
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = strings.soundEffects,
                            tint = if (soundEnabled) AquaGlow else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(if (soundEnabled) "SFX On" else "SFX Off", color = TextPrimary)
                    }
                    OutlinedButton(
                        onClick = onToggleMusic,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pause_music_toggle"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (musicEnabled) EmeraldMint else GlassBorder)
                    ) {
                        Icon(
                            imageVector = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = strings.backgroundMusic,
                            tint = if (musicEnabled) EmeraldMint else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(if (musicEnabled) "BGM On" else "BGM Off", color = TextPrimary)
                    }
                }

                Button(
                    onClick = onResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pause_resume_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AquaGlow,
                        contentColor = MidnightAbyss
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text(strings.resume, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRestart,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pause_restart_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(strings.restart, color = TextPrimary)
                    }
                    OutlinedButton(
                        onClick = onHome,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pause_home_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(strings.backToHome, color = TextPrimary)
                    }
                }

                TextButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("pause_settings_button")
                ) {
                    Text(strings.settings, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepIndigo,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("How to Play", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("1. Tap any bolt to lift and spin its top matching metal nut group.")
                Text("2. Tap another bolt to move the nut(s) onto an empty bolt or onto the exact same top color.")
                Text("3. Each bolt holds up to 4 nuts. You cannot move nuts onto a full bolt.")
                Text("4. Sort every color into its own bolt to clear the level — win without hints for +15 bonus coins!")
                Text("5. Use Undo, Hint, Restart, or +Bolt anytime if you need help.")
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Got It")
            }
        }
    )
}

@Composable
fun AboutUsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepIndigo,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("About Screw Sort 3D", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Screw Sort 3D features 1,000 mathematically validated solvable nut-and-bolt sorting levels across 6 difficulty tiers (Easy, Normal, Medium, Hard, Expert, Master), Dual Bolt Mode, Daily Challenges, and local progress saving.")
                Text("Version 1.0 • Designed for smooth portrait play on Android phones and tablets.")
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun AchievementsDialog(
    achievementsState: List<AchievementEntity>,
    onClaim: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val map = achievementsState.associateBy { it.achievementId }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = DeepIndigo,
            border = BorderStroke(1.dp, GlassBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberGold)
                    Text("Achievements", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                }
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(AchievementsCatalog.all, key = { it.id }) { def ->
                        val state = map[def.id]
                        val unlocked = state?.unlocked == true
                        val claimed = state?.claimed == true
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SlateGlass,
                            border = BorderStroke(
                                1.dp,
                                if (unlocked && !claimed) AmberGold else GlassBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(def.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(def.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    Text(
                                        text = "+${def.rewardCoins} Coins",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberGold
                                    )
                                }
                                when {
                                    claimed -> Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = "Claimed",
                                        tint = EmeraldMint
                                    )
                                    unlocked -> Button(
                                        onClick = { onClaim(def.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = MidnightAbyss)
                                    ) {
                                        Text("Claim")
                                    }
                                    else -> Text(
                                        text = "Locked",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
fun RewardedAdDialog(progress: Float) {
    Dialog(onDismissRequest = {}) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = DeepIndigo,
            border = BorderStroke(1.dp, VioletNeon.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Loading Unity Ad Reward",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Preparing your rewarded video...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = AquaGlow,
                    trackColor = SlateGlass
                )
            }
        }
    }
}
