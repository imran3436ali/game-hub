package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.PlayerPreferences
import com.example.data.UnityAdsState
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.ui.components.AboutUsDialog
import com.example.ui.components.AdBannerSlot
import com.example.ui.components.MidnightBackdrop
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AquaGlow
import com.example.ui.theme.CoralPop
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.SlateGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletNeon

@Composable
fun SettingsScreen(
    prefs: PlayerPreferences,
    showBannerAd: Boolean,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleVibration: () -> Unit,
    onToggleColorblindLabels: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSetAdsEnabled: (Boolean) -> Unit,
    onSetInterstitialsEnabled: (Boolean) -> Unit,
    onRetryAds: () -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    val strings = AppStrings.forLanguage(prefs.language)
    val adsReady by UnityAdsState.isInitialized.collectAsState()
    val adsStatus by UnityAdsState.statusMessage.collectAsState()
    val bannerError by UnityAdsState.bannerError.collectAsState()
    val interstitialError by UnityAdsState.interstitialError.collectAsState()
    val rewardedError by UnityAdsState.rewardedError.collectAsState()
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    MidnightBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = strings.settings,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingsToggleRow(
                    title = strings.soundEffects,
                    icon = Icons.Rounded.VolumeUp,
                    accent = AquaGlow,
                    checked = prefs.soundEnabled,
                    onCheckedChange = { onToggleSound() },
                    testTagName = "settings_sound_switch"
                )
                SettingsToggleRow(
                    title = strings.backgroundMusic,
                    icon = Icons.Rounded.MusicNote,
                    accent = EmeraldMint,
                    checked = prefs.musicEnabled,
                    onCheckedChange = { onToggleMusic() },
                    testTagName = "settings_music_switch"
                )
                SettingsToggleRow(
                    title = strings.vibration,
                    icon = Icons.Rounded.Vibration,
                    accent = AmberGold,
                    checked = prefs.vibrationEnabled,
                    onCheckedChange = { onToggleVibration() },
                    testTagName = "settings_vibration_switch"
                )
                SettingsToggleRow(
                    title = strings.colorblindLabels,
                    icon = Icons.Rounded.Palette,
                    accent = VioletNeon,
                    checked = prefs.colorblindLabels,
                    onCheckedChange = { onToggleColorblindLabels() },
                    testTagName = "settings_colorblind_switch"
                )

                // Language Selector
                SettingsActionRow(
                    title = strings.language,
                    subtitle = prefs.language.nativeName,
                    icon = Icons.Rounded.Language,
                    accent = AquaGlow,
                    onClick = { showLanguageDialog = true },
                    testTagName = "settings_language_button"
                )

                // Configurable Unity Ads Settings
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SlateGlass,
                    border = BorderStroke(1.dp, GlassBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.adSettings,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Enable Ad Slots", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                            Switch(
                                checked = prefs.adsEnabled,
                                onCheckedChange = onSetAdsEnabled
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Between-Level Interstitials", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                            Switch(
                                checked = prefs.interstitialBetweenLevels,
                                enabled = prefs.adsEnabled,
                                onCheckedChange = onSetInterstitialsEnabled
                            )
                        }
                        Text(
                            text = "Game ID: ${BuildConfig.UNITY_GAME_ID} • ${if (BuildConfig.UNITY_TEST_MODE) "Test Mode" else "Live"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Units: ${BuildConfig.UNITY_BANNER_ID}, ${BuildConfig.UNITY_INTERSTITIAL_ID}, ${BuildConfig.UNITY_REWARDED_ID}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        val hasAnyError = !adsReady ||
                            !bannerError.isNullOrBlank() ||
                            !interstitialError.isNullOrBlank() ||
                            !rewardedError.isNullOrBlank()
                        Text(
                            text = "Status: $adsStatus",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (!hasAnyError) EmeraldMint else AmberGold
                        )
                        if (!bannerError.isNullOrBlank()) {
                            Text(
                                text = "Banner Error: $bannerError",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberGold
                            )
                        }
                        if (!interstitialError.isNullOrBlank()) {
                            Text(
                                text = "Interstitial Error: $interstitialError",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberGold
                            )
                        }
                        if (!rewardedError.isNullOrBlank()) {
                            Text(
                                text = "Rewarded Error: $rewardedError",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberGold
                            )
                        }
                        if (hasAnyError) {
                            TextButton(
                                onClick = onRetryAds,
                                modifier = Modifier.testTag("settings_retry_ads_button")
                            ) {
                                Text("Retry Unity Ads", color = AquaGlow)
                            }
                        }
                    }
                }

                SettingsActionRow(
                    title = strings.privacyPolicy,
                    subtitle = "Offline storage & ad preferences",
                    icon = Icons.Rounded.PrivacyTip,
                    accent = EmeraldMint,
                    onClick = { showPrivacyPolicy = true },
                    testTagName = "settings_privacy_button"
                )

                SettingsActionRow(
                    title = strings.aboutGame,
                    subtitle = "Color Sort Master • v1.0",
                    icon = Icons.Rounded.Info,
                    accent = VioletNeon,
                    onClick = { showAbout = true },
                    testTagName = "settings_about_button"
                )

                SettingsActionRow(
                    title = strings.resetProgress,
                    subtitle = "Clear levels, stars, and coins",
                    icon = Icons.Rounded.DeleteForever,
                    accent = CoralPop,
                    onClick = { showResetConfirm = true },
                    testTagName = "settings_reset_button"
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            AdBannerSlot(
                visible = showBannerAd,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
            )
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = DeepIndigo,
            title = { Text(strings.language, color = TextPrimary) },
            text = {
                Column {
                    AppLanguage.entries.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectLanguage(lang)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = prefs.language == lang,
                                onClick = {
                                    onSelectLanguage(lang)
                                    showLanguageDialog = false
                                }
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(lang.nativeName, color = TextPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("Close") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = DeepIndigo,
            title = { Text("Reset All Progress?", color = CoralPop) },
            text = {
                Text(
                    "This resets unlocked levels, stars, daily challenges, achievements, and coins back to Level 1.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPop)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showPrivacyPolicy) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicy = false },
            containerColor = DeepIndigo,
            title = { Text("Privacy Policy", color = TextPrimary) },
            text = {
                Text(
                    "Color Sort Master works 100% offline. Your level progress, stars, coins, and preferences are stored strictly on your device using Room and DataStore. No personal data is collected or transmitted. Optional Unity Ads slots can be configured or disabled in Settings.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(onClick = { showPrivacyPolicy = false }) { Text("OK") }
            }
        )
    }

    if (showAbout) {
        AboutUsDialog(onDismiss = { showAbout = false })
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    icon: ImageVector,
    accent: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTagName: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SlateGlass,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent)
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTagName)
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTagName: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SlateGlass,
        border = BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTagName)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
    }
}
