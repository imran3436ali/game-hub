package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class LiquidColor(
    val color: Color,
    val highlightColor: Color,
    val shadowColor: Color,
    val displayName: String,
    val code: String
) {
    CYAN(LiquidCyan, Color(0xFF7DF2FF), Color(0xFF007D8F), "Cyan", "A"),
    CORAL(LiquidCoral, Color(0xFFFF8EA4), Color(0xFFAD1635), "Ruby", "B"),
    AMBER(LiquidAmber, Color(0xFFFFDF73), Color(0xFFB57200), "Amber", "C"),
    EMERALD(LiquidEmerald, Color(0xFF69F5C7), Color(0xFF007853), "Emerald", "D"),
    VIOLET(LiquidViolet, Color(0xFFCBA3FF), Color(0xFF5D29A6), "Violet", "E"),
    COBALT(LiquidCobalt, Color(0xFF82B6FF), Color(0xFF1049B3), "Cobalt", "F"),
    TANGERINE(LiquidTangerine, Color(0xFFFFA761), Color(0xFFAD4100), "Copper", "G"),
    MAGENTA(LiquidMagenta, Color(0xFFFF9BD6), Color(0xFF9F1D69), "Rose", "H"),
    LIME(LiquidLime, Color(0xFFCFFA7A), Color(0xFF4F8E00), "Lime", "I"),
    CRIMSON(LiquidCrimson, Color(0xFFFF6684), Color(0xFF8C001C), "Crimson", "J"),
    TEAL(LiquidTeal, Color(0xFF67D9FF), Color(0xFF005A7A), "Steel Blue", "K"),
    LAVENDER(LiquidLavender, Color(0xFFE3BDFF), Color(0xFF7632AD), "Orchid", "L"),
    GOLD(LiquidGold, Color(0xFFFFEBA1), Color(0xFFB08400), "Brass", "M"),
    MINT(LiquidMint, Color(0xFF9DF7F7), Color(0xFF0B8C8C), "Chrome Mint", "N")
}

enum class DifficultyCategory(
    val title: String,
    val startLevel: Int,
    val endLevel: Int,
    val accentColor: Color
) {
    EASY("Easy", 1, 50, LiquidEmerald),
    NORMAL("Normal", 51, 150, LiquidCyan),
    MEDIUM("Medium", 151, 300, LiquidCobalt),
    HARD("Hard", 301, 500, LiquidAmber),
    EXPERT("Expert", 501, 750, LiquidTangerine),
    MASTER("Master", 751, 1000, LiquidCoral);

    companion object {
        fun forLevel(level: Int): DifficultyCategory {
            return entries.firstOrNull { level in it.startLevel..it.endLevel } ?: MASTER
        }
    }
}

enum class GameMode {
    STANDARD,
    FREE_PRACTICE,
    DUAL_POUR,
    DAILY_CHALLENGE
}

data class TubeState(
    val id: Int,
    val layers: List<LiquidColor>, // bottom nut at index 0, top nut at lastIndex
    val capacity: Int = 4,
    val isExtraTube: Boolean = false
) {
    val isEmpty: Boolean get() = layers.isEmpty()
    val isFull: Boolean get() = layers.size >= capacity
    val topColor: LiquidColor? get() = layers.lastOrNull()
    val freeSpace: Int get() = (capacity - layers.size).coerceAtLeast(0)

    val topGroupCount: Int
        get() {
            val top = topColor ?: return 0
            var count = 0
            for (i in layers.indices.reversed()) {
                if (layers[i] == top) count++ else break
            }
            return count
        }

    val isSolvedUniform: Boolean
        get() = layers.isEmpty() || (layers.size == capacity && layers.all { it == layers.first() })
}

data class PourAction(
    val fromIndex: Int,
    val toIndex: Int,
    val color: LiquidColor,
    val count: Int
)

data class PendingDualMove(
    val firstFromIndex: Int? = null,
    val firstMove: PourAction? = null,
    val secondFromIndex: Int? = null
)

data class MoveHistoryEntry(
    val previousTubes: List<TubeState>,
    val previousMoveCount: Int
)

data class LevelSpec(
    val levelNumber: Int,
    val category: DifficultyCategory,
    val tubes: List<TubeState>,
    val colorCount: Int,
    val emptyTubesCount: Int,
    val parMoves: Int,
    val isDualPourSpecial: Boolean = false
)

data class HintSuggestion(
    val fromIndex: Int,
    val toIndex: Int,
    val color: LiquidColor
)

enum class AppLanguage(val code: String, val nativeName: String) {
    ENGLISH("en", "English"),
    SPANISH("es", "Español"),
    FRENCH("fr", "Français"),
    HINDI("hi", "हिन्दी"),
    ARABIC("ar", "العربية")
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val rewardCoins: Int,
    val targetProgress: Int
)

object AchievementsCatalog {
    val all = listOf(
        AchievementDef("first_win", "First Bolt", "Complete Level 1", 30, 1),
        AchievementDef("beginner_grad", "Nut Apprentice", "Complete 25 levels", 75, 25),
        AchievementDef("century_sorter", "Steel Specialist", "Complete 100 levels", 150, 100),
        AchievementDef("dual_tactician", "Twin Wrench", "Win 5 Dual Bolt games", 100, 5),
        AchievementDef("daily_devotee", "Shop Regular", "Complete 3 Daily Challenges", 120, 3),
        AchievementDef("star_collector", "Three-Star Mechanic", "Earn 30 total stars", 100, 30),
        AchievementDef("rich_alchemist", "Brass Vault", "Hold 500 coins", 80, 500)
    )
}
