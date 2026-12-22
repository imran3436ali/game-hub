package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LevelProgressEntity
import com.example.data.PlayerPreferences
import com.example.model.AppStrings
import com.example.model.DifficultyCategory
import com.example.ui.components.AdBannerSlot
import com.example.ui.components.CoinCounterPill
import com.example.ui.components.MidnightBackdrop
import com.example.ui.components.StarCounterPill
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AquaGlow
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.SlateGlass
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletNeon

@Composable
fun LevelSelectScreen(
    prefs: PlayerPreferences,
    progressMap: Map<Int, LevelProgressEntity>,
    totalStars: Int,
    showBannerAd: Boolean,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    val strings = AppStrings.forLanguage(prefs.language)
    var selectedCategory by remember {
        mutableStateOf(DifficultyCategory.forLevel(prefs.currentLevel))
    }

    val levelsInCategory = remember(selectedCategory) {
        (selectedCategory.startLevel..selectedCategory.endLevel).toList()
    }

    MidnightBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("levels_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Text(
                        text = strings.levelSelection,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StarCounterPill(stars = totalStars)
                    CoinCounterPill(coins = prefs.coins)
                }
            }

            // Difficulty Category Tabs
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                items(DifficultyCategory.entries) { category ->
                    val isSelected = category == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = "${category.title} (${category.startLevel}–${category.endLevel})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = category.accentColor.copy(alpha = 0.25f),
                            selectedLabelColor = category.accentColor,
                            containerColor = SlateGlass,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = GlassBorder,
                            selectedBorderColor = category.accentColor
                        ),
                        modifier = Modifier.testTag("category_tab_${category.name.lowercase()}")
                    )
                }
            }

            if (prefs.currentLevel in selectedCategory.startLevel..selectedCategory.endLevel) {
                Button(
                    onClick = { onSelectLevel(prefs.currentLevel) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = selectedCategory.accentColor.copy(alpha = 0.24f),
                        contentColor = selectedCategory.accentColor
                    ),
                    border = BorderStroke(1.dp, selectedCategory.accentColor.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("jump_current_level_button")
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Play Current Level ${prefs.currentLevel}")
                }
            }

            // Level Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 68.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(levelsInCategory, key = { it }) { level ->
                    val unlocked = level <= prefs.highestUnlockedLevel
                    val progress = progressMap[level]
                    val isCurrent = level == prefs.currentLevel

                    Surface(
                        modifier = Modifier
                            .height(74.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = unlocked) { onSelectLevel(level) }
                            .testTag("level_tile_$level"),
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isCurrent -> selectedCategory.accentColor.copy(alpha = 0.28f)
                            unlocked -> SlateGlass
                            else -> DeepIndigo.copy(alpha = 0.65f)
                        },
                        border = BorderStroke(
                            width = if (isCurrent) 2.dp else 1.dp,
                            color = when {
                                isCurrent -> selectedCategory.accentColor
                                unlocked -> GlassBorder
                                else -> GlassBorder.copy(alpha = 0.35f)
                            }
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!unlocked) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Locked Level $level",
                                        tint = TextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = level.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = level.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isCurrent) AquaGlow else TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val stars = progress?.stars ?: 0
                                    if (stars > 0) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                            repeat(3) { idx ->
                                                Icon(
                                                    imageVector = Icons.Rounded.Star,
                                                    contentDescription = null,
                                                    tint = if (idx < stars) AmberGold else GlassBorder,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = if (isCurrent) "PLAY" else "OPEN",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = selectedCategory.accentColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AdBannerSlot(
                visible = showBannerAd,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
            )
        }
    }
}
