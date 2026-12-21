package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AchievementEntity
import com.example.data.PlayerPreferences
import com.example.model.AppStrings
import com.example.ui.components.AboutUsDialog
import com.example.ui.components.AchievementsDialog
import com.example.ui.components.AdBannerSlot
import com.example.ui.components.BouncyGradientButton
import com.example.ui.components.CoinCounterPill
import com.example.ui.components.GlassTileButton
import com.example.ui.components.HowToPlayDialog
import com.example.ui.components.MidnightBackdrop
import com.example.ui.components.StarCounterPill
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AquaDeep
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

@Composable
fun HomeScreen(
    prefs: PlayerPreferences,
    totalStars: Int,
    completedCount: Int,
    dailyCompletedToday: Boolean,
    canClaimDailyBonus: Boolean,
    dailyBonusGranted: Int?,
    achievements: List<AchievementEntity>,
    showBannerAd: Boolean,
    adFeedbackMessage: String? = null,
    onPlayContinue: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenDailyChallenge: () -> Unit,
    onOpenDualPour: () -> Unit,
    onOpenFreePractice: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onDismissDailyBonus: () -> Unit,
    onClaimAchievement: (String) -> Unit,
    onWatchBonusCoinsAd: () -> Unit
) {
    val strings = AppStrings.forLanguage(prefs.language)
    var showHowToPlay by remember { mutableStateOf(false) }
    var showAboutUs by remember { mutableStateOf(false) }
    var showAchievements by remember { mutableStateOf(false) }

    MidnightBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Utility Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoinCounterPill(
                        coins = prefs.coins,
                        onClick = onWatchBonusCoinsAd
                    )
                    StarCounterPill(stars = totalStars)
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_sound_toggle")
                    ) {
                        Icon(
                            imageVector = if (prefs.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = strings.soundEffects,
                            tint = if (prefs.soundEnabled) AquaGlow else TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onToggleMusic,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_music_toggle")
                    ) {
                        Icon(
                            imageVector = if (prefs.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = strings.backgroundMusic,
                            tint = if (prefs.musicEnabled) EmeraldMint else TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = strings.settings,
                            tint = TextPrimary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Banner & Game Logo
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = DeepIndigo,
                    border = BorderStroke(1.dp, GlassBorder),
                    shadowElevation = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_water_sort_1797157356945),
                            contentDescription = "Color Sort Master Hero Art",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MidnightAbyss.copy(alpha = 0.25f),
                                            MidnightAbyss.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AquaGlow.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, AquaGlow.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "$completedCount / 550+ SOLVED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AquaGlow,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.displaySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = strings.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }

                // Daily Login Bonus Banner (when available)
                if (canClaimDailyBonus) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SlateGlass,
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(AmberGold.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.CardGiftcard,
                                        contentDescription = null,
                                        tint = AmberGold
                                    )
                                }
                                Column {
                                    Text(
                                        text = strings.dailyReward,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Streak Day ${prefs.dailyLoginStreak + 1} ready!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AmberGold
                                    )
                                }
                            }
                            Button(
                                onClick = onClaimDailyBonus,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmberGold,
                                    contentColor = MidnightAbyss
                                ),
                                modifier = Modifier.testTag("claim_daily_bonus_button")
                            ) {
                                Text("Claim", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Primary Continue / Play CTA
                BouncyGradientButton(
                    text = if (prefs.currentLevel > 1) "${strings.continueLevel} ${prefs.currentLevel}" else "${strings.playNow} • ${strings.levelLabel} 1",
                    subtitle = "Standard Campaign • Unlocked up to Lv ${prefs.highestUnlockedLevel}",
                    icon = Icons.Rounded.PlayArrow,
                    gradientColors = listOf(AquaGlow, AquaDeep),
                    onClick = onPlayContinue,
                    testTagName = "home_play_continue_button"
                )

                // Dual Pour Mode Highlight CTA
                BouncyGradientButton(
                    text = strings.dualPourMode,
                    subtitle = "Challenge ${prefs.dualPourLevel} • Twin Simultaneous Streams",
                    icon = Icons.Rounded.SwapHoriz,
                    gradientColors = listOf(VioletNeon, CoralPop),
                    onClick = onOpenDualPour,
                    testTagName = "home_dual_pour_button"
                )

                // 2x2 Feature Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassTileButton(
                        title = strings.levelSelection,
                        icon = Icons.Rounded.GridView,
                        accent = AquaGlow,
                        badge = "550+",
                        onClick = onOpenLevels,
                        modifier = Modifier.weight(1f),
                        testTagName = "home_levels_button"
                    )
                    GlassTileButton(
                        title = strings.dailyChallenge,
                        icon = Icons.Rounded.CalendarToday,
                        accent = AmberGold,
                        badge = if (dailyCompletedToday) "DONE" else "+80",
                        onClick = onOpenDailyChallenge,
                        modifier = Modifier.weight(1f),
                        testTagName = "home_daily_challenge_button"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassTileButton(
                        title = strings.freePractice,
                        icon = Icons.Rounded.AllInclusive,
                        accent = EmeraldMint,
                        badge = "∞ UNDO",
                        onClick = onOpenFreePractice,
                        modifier = Modifier.weight(1f),
                        testTagName = "home_free_practice_button"
                    )
                    GlassTileButton(
                        title = strings.achievements,
                        icon = Icons.Rounded.EmojiEvents,
                        accent = CoralPop,
                        badge = "${achievements.count { it.unlocked }}/${com.example.model.AchievementsCatalog.all.size}",
                        onClick = { showAchievements = true },
                        modifier = Modifier.weight(1f),
                        testTagName = "home_achievements_button"
                    )
                }

                // Secondary Actions: How to Play & About Us
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showHowToPlay = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_how_to_play_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = AquaGlow
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(strings.howToPlay, color = TextPrimary)
                    }

                    OutlinedButton(
                        onClick = { showAboutUs = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_about_us_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Icon(
                            Icons.Rounded.Info,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = VioletNeon
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(strings.aboutUs, color = TextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            if (!adFeedbackMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SlateGlass,
                    border = BorderStroke(1.dp, AquaGlow.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = adFeedbackMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = AquaGlow,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            AdBannerSlot(
                visible = showBannerAd,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }

    if (showHowToPlay) {
        HowToPlayDialog(onDismiss = { showHowToPlay = false })
    }
    if (showAboutUs) {
        AboutUsDialog(onDismiss = { showAboutUs = false })
    }
    if (showAchievements) {
        AchievementsDialog(
            achievementsState = achievements,
            onClaim = onClaimAchievement,
            onDismiss = { showAchievements = false }
        )
    }
    if (dailyBonusGranted != null) {
        AlertDialog(
            onDismissRequest = onDismissDailyBonus,
            containerColor = DeepIndigo,
            title = { Text("Daily Bonus Claimed!", color = TextPrimary) },
            text = { Text("You received +$dailyBonusGranted Coins! Come back tomorrow to keep your streak.", color = TextSecondary) },
            confirmButton = {
                Button(onClick = onDismissDailyBonus) {
                    Text("Awesome!")
                }
            }
        )
    }
}
