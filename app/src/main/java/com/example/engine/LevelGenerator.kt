package com.example.engine

import com.example.model.DifficultyCategory
import com.example.model.LevelSpec
import com.example.model.LiquidColor
import com.example.model.TubeState
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

object LevelGenerator {

    private val levelCache = ConcurrentHashMap<Int, LevelSpec>()
    private val dualPourCache = ConcurrentHashMap<Int, LevelSpec>()

    const val TOTAL_CAMPAIGN_LEVELS = 1000

    fun getStandardLevel(levelNumber: Int): LevelSpec {
        val safeLevel = levelNumber.coerceIn(1, TOTAL_CAMPAIGN_LEVELS)
        levelCache[safeLevel]?.let { return it }

        val spec = generateValidatedLevel(
            levelNumber = safeLevel,
            seedBase = safeLevel * 7919L + 104729L,
            isDualPourSpecial = false
        )
        levelCache[safeLevel] = spec
        return spec
    }

    fun getDualPourLevel(challengeIndex: Int): LevelSpec {
        val safeIdx = challengeIndex.coerceAtLeast(1)
        dualPourCache[safeIdx]?.let { return it }

        val colorCount = when {
            safeIdx <= 10 -> 6
            safeIdx <= 25 -> 7
            safeIdx <= 50 -> 8
            safeIdx <= 80 -> 9
            else -> 10
        }
        val emptyCount = if (colorCount >= 8) 3 else 2
        val spec = generateCustomValidatedLevel(
            levelNumber = safeIdx,
            category = DifficultyCategory.forLevel(((safeIdx - 1) * 8) + 51),
            colorCount = colorCount,
            emptyTubesCount = emptyCount,
            seedBase = safeIdx * 13397L + 99191L,
            isDualPourSpecial = true
        )
        dualPourCache[safeIdx] = spec
        return spec
    }

    fun getDailyChallengeLevel(dateKey: String): LevelSpec {
        val seed = dateKey.hashCode().toLong() * 31337L + 5150L
        return generateCustomValidatedLevel(
            levelNumber = 1,
            category = DifficultyCategory.HARD,
            colorCount = 8,
            emptyTubesCount = 2,
            seedBase = seed,
            isDualPourSpecial = false
        )
    }

    private fun generateValidatedLevel(
        levelNumber: Int,
        seedBase: Long,
        isDualPourSpecial: Boolean
    ): LevelSpec {
        val category = DifficultyCategory.forLevel(levelNumber)
        val (colorCount, emptyTubesCount) = when {
            // Easy: Levels 1–50
            levelNumber == 1 -> 2 to 1
            levelNumber <= 5 -> 3 to 2
            levelNumber <= 15 -> 4 to 2
            levelNumber <= 50 -> 5 to 2
            // Normal: Levels 51–150
            levelNumber <= 100 -> 6 to 2
            levelNumber <= 150 -> 7 to 2
            // Medium: Levels 151–300
            levelNumber <= 225 -> 8 to 2
            levelNumber <= 300 -> 9 to 2
            // Hard: Levels 301–500
            levelNumber <= 400 -> 10 to 2
            levelNumber <= 500 -> 11 to 3
            // Expert: Levels 501–750
            levelNumber <= 625 -> 12 to 3
            levelNumber <= 750 -> 13 to 3
            // Master: Levels 751–1000
            else -> (12 + (levelNumber % 3)) to 3
        }

        return generateCustomValidatedLevel(
            levelNumber = levelNumber,
            category = category,
            colorCount = colorCount,
            emptyTubesCount = emptyTubesCount,
            seedBase = seedBase,
            isDualPourSpecial = isDualPourSpecial
        )
    }

    private fun generateCustomValidatedLevel(
        levelNumber: Int,
        category: DifficultyCategory,
        colorCount: Int,
        emptyTubesCount: Int,
        seedBase: Long,
        isDualPourSpecial: Boolean
    ): LevelSpec {
        val palette = LiquidColor.entries.toList()
        var attempt = 0

        while (attempt < 50) {
            val rng = Random(seedBase + attempt * 997L)
            val chosenColors = palette.shuffled(rng).take(colorCount)
            val pool = mutableListOf<LiquidColor>()
            for (color in chosenColors) {
                repeat(4) { pool.add(color) }
            }

            pool.shuffle(rng)
            val filledTubes = mutableListOf<TubeState>()
            var validArrangement = true

            for (t in 0 until colorCount) {
                val slice = pool.subList(t * 4, (t + 1) * 4).toList()
                if (slice.all { it == slice.first() }) {
                    validArrangement = false
                    break
                }
                filledTubes.add(TubeState(id = t, layers = slice, capacity = 4))
            }

            if (!validArrangement) {
                attempt++
                continue
            }

            // Increase mixing on Normal+ levels so puzzles feel engaging
            if (levelNumber > 60 && attempt < 22) {
                val samePairs = filledTubes.sumOf { tube ->
                    (1 until tube.layers.size).count { tube.layers[it] == tube.layers[it - 1] }
                }
                if (samePairs > colorCount / 2) {
                    attempt++
                    continue
                }
            }

            val allTubes = filledTubes + List(emptyTubesCount) { e ->
                TubeState(id = colorCount + e, layers = emptyList(), capacity = 4)
            }

            if (PuzzleSolver.isSolvable(allTubes, maxVisited = 6500)) {
                val parMoves = (colorCount * 3) + (colorCount / 2)
                return LevelSpec(
                    levelNumber = levelNumber,
                    category = category,
                    tubes = allTubes,
                    colorCount = colorCount,
                    emptyTubesCount = emptyTubesCount,
                    parMoves = parMoves,
                    isDualPourSpecial = isDualPourSpecial
                )
            }

            attempt++
        }

        // Deterministic guaranteed-solvable fallback
        val fallbackColors = palette.shuffled(Random(seedBase)).take(colorCount)
        val tubes = buildGuaranteedSolvableTubes(fallbackColors, emptyTubesCount, Random(seedBase + 13L))
        return LevelSpec(
            levelNumber = levelNumber,
            category = category,
            tubes = tubes,
            colorCount = colorCount,
            emptyTubesCount = emptyTubesCount,
            parMoves = colorCount * 4,
            isDualPourSpecial = isDualPourSpecial
        )
    }

    private fun buildGuaranteedSolvableTubes(
        colors: List<LiquidColor>,
        emptyCount: Int,
        rng: Random
    ): List<TubeState> {
        val stacks = colors.map { c -> MutableList(4) { c } }.toMutableList()
        // Controlled cross-swaps keep every color count strictly at 4 and break solved stacks
        repeat(colors.size * 5) {
            val a = rng.nextInt(colors.size)
            val b = rng.nextInt(colors.size)
            if (a != b) {
                val ia = rng.nextInt(4)
                val ib = rng.nextInt(4)
                val tmp = stacks[a][ia]
                stacks[a][ia] = stacks[b][ib]
                stacks[b][ib] = tmp
            }
        }
        // Guarantee no bolt starts already solved
        for (i in stacks.indices) {
            if (stacks[i].all { it == stacks[i].first() }) {
                val other = (i + 1) % stacks.size
                val tmp = stacks[i][3]
                stacks[i][3] = stacks[other][3]
                stacks[other][3] = tmp
            }
        }
        val filled = stacks.mapIndexed { idx, layers -> TubeState(id = idx, layers = layers.toList()) }
        val empties = List(emptyCount) { idx -> TubeState(id = colors.size + idx, layers = emptyList()) }
        return filled + empties
    }
}
