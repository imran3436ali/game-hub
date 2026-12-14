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
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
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
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.CoralPop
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
    strings: LocalizedStrings,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onHome: () -> Unit
) {
    var revealedStars by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        for (i in 1..earnedStars) {
            delay(210L)
            revealedStars = i
        }
    }

    Dialog(onDismissRequest = {}) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = DeepIndigo,
            border = BorderStroke(1.5.dp, AquaGlow.copy(alpha = 0.5f)),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 16.dp),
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
fun HowToPlayDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepIndigo,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("How to Play", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("1. Tap any tube to lift and select its top liquid layer.")
                Text("2. Tap another tube to pour the matching top color group.")
                Text("3. You can only pour into an empty tube or onto the exact same top color, if space permits.")
                Text("4. Dual Pour Mode lets you queue two independent valid pours and watch twin streams pour simultaneously!")
                Text("5. Use Undo, Hint, or +Tube anytime if you get stuck.")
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
        title = { Text("About Color Sort Master", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Color Sort Master – Water Puzzle features 550+ mathematically verified solvable levels across 7 difficulty tiers, Dual Pour Mode, Daily Challenges, and offline progression.")
                Text("Version 1.0 • Built for smooth performance across phones and tablets.")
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
                    text = "Rewarded Ad Preview",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Unlocking your reward...",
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

@Composable
fun InterstitialAdModal(onClose: () -> Unit) {
    Dialog(onDismissRequest = {}) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = DeepIndigo,
            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Interstitial Break",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Optional between-levels AdMob slot. You can toggle interstitials anytime in Settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = AquaGlow, contentColor = MidnightAbyss),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Continue", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
