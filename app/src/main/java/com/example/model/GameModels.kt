package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class LiquidColor(
    val color: Color,
    val highlightColor: Color,
    val displayName: String,
    val code: String
) {
    CYAN(LiquidCyan, Color(0xFF7AF2F8), "Aqua", "A"),
    CORAL(LiquidCoral, Color(0xFFFF8CA4), "Coral", "B"),
    AMBER(LiquidAmber, Color(0xFFFFDA6B), "Amber", "C"),
    EMERALD(LiquidEmerald, Color(0xFF6EF5CF), "Mint", "D"),
    VIOLET(LiquidViolet, Color(0xFFC49BFF), "Violet", "E"),
    COBALT(LiquidCobalt, Color(0xFF82B3FF), "Cobalt", "F"),
    TANGERINE(LiquidTangerine, Color(0xFFFFA55C), "Orange", "G"),
    MAGENTA(LiquidMagenta, Color(0xFFFF9BD6), "Berry", "H"),
    LIME(LiquidLime, Color(0xFFCEFA7D), "Lime", "I"),
    CRIMSON(LiquidCrimson, Color(0xFFFF5C77), "Ruby", "J"),
    TEAL(LiquidTeal, Color(0xFF5CE1FF), "Ocean", "K"),
    LAVENDER(LiquidLavender, Color(0xFFE4BEFF), "Lilac", "L"),
    GOLD(LiquidGold, Color(0xFFFFE9A8), "Gold", "M"),
    MINT(LiquidMint, Color(0xFFA9F7F7), "Frost", "N")
}

enum class DifficultyCategory(
    val title: String,
    val startLevel: Int,
    val endLevel: Int,
    val accentColor: Color
) {
    BEGINNER("Beginner", 1, 50, LiquidEmerald),
    EASY("Easy", 51, 100, LiquidCyan),
    MEDIUM("Medium", 101, 200, LiquidCobalt),
    HARD("Hard", 201, 300, LiquidAmber),
    EXPERT("Expert", 301, 400, LiquidTangerine),
    MASTER("Master", 401, 500, LiquidCoral),
    ENDLESS("Endless Challenge", 501, 600, LiquidViolet);

    companion object {
        fun forLevel(level: Int): DifficultyCategory {
            return entries.firstOrNull { level in it.startLevel..it.endLevel } ?: ENDLESS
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
    val layers: List<LiquidColor>, // bottom at index 0, top at lastIndex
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
        AchievementDef("first_win", "First Splash", "Complete Level 1", 30, 1),
        AchievementDef("beginner_grad", "Color Apprentice", "Complete 25 levels", 75, 25),
        AchievementDef("century_sorter", "Century Master", "Complete 100 levels", 150, 100),
        AchievementDef("dual_tactician", "Twin Stream", "Win 5 Dual Pour games", 100, 5),
        AchievementDef("daily_devotee", "Daily Ritual", "Complete 3 Daily Challenges", 120, 3),
        AchievementDef("star_collector", "Three-Star Pro", "Earn 30 total stars", 100, 30),
        AchievementDef("rich_alchemist", "Golden Flask", "Hold 500 coins", 80, 500)
    )
}
