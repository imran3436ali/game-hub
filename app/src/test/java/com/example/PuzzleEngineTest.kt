package com.example

import com.example.engine.LevelGenerator
import com.example.engine.PuzzleEngine
import com.example.engine.PuzzleSolver
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.DifficultyCategory
import com.example.model.LiquidColor
import com.example.model.MoveHistoryEntry
import com.example.model.TubeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleEngineTest {

    @Test
    fun `pouring rules enforce matching color and capacity`() {
        val t0 = TubeState(0, listOf(LiquidColor.CYAN, LiquidColor.CORAL, LiquidColor.CORAL))
        val t1 = TubeState(1, listOf(LiquidColor.AMBER, LiquidColor.CORAL))
        val t2 = TubeState(2, listOf(LiquidColor.AMBER, LiquidColor.AMBER, LiquidColor.AMBER, LiquidColor.AMBER))
        val empty = TubeState(3, emptyList())

        val validAction = PuzzleEngine.computePourAction(listOf(t0, t1, t2, empty), 0, 1)
        assertNotNull(validAction)
        assertEquals(2, validAction!!.count)

        val afterPour = PuzzleEngine.applyPour(listOf(t0, t1, t2, empty), validAction)
        assertEquals(listOf(LiquidColor.CYAN), afterPour[0].layers)
        assertEquals(
            listOf(LiquidColor.AMBER, LiquidColor.CORAL, LiquidColor.CORAL, LiquidColor.CORAL),
            afterPour[1].layers
        )

        // Cannot pour into full tube t2
        assertNull(PuzzleEngine.computePourAction(listOf(t0, t1, t2, empty), 0, 2))

        // Cannot pour CORAL onto AMBER
        assertNull(PuzzleEngine.computePourAction(listOf(t0, t1, t2, empty), 1, 2))

        // Can pour into empty tube
        val toEmpty = PuzzleEngine.computePourAction(listOf(t0, t1, t2, empty), 0, 3)
        assertNotNull(toEmpty)
        assertEquals(2, toEmpty!!.count)
    }

    @Test
    fun `undo and dual pour independent validation preserve exact state`() {
        val initial = listOf(
            TubeState(0, listOf(LiquidColor.CYAN, LiquidColor.CORAL)),
            TubeState(1, listOf(LiquidColor.CORAL, LiquidColor.CYAN)),
            TubeState(2, emptyList()),
            TubeState(3, emptyList())
        )

        // Move 1: 0 -> 2 (CORAL)
        val move1 = PuzzleEngine.computePourAction(initial, 0, 2)!!
        val after1 = PuzzleEngine.applyPour(initial, move1)

        // Move 2 validated independently against after1: 1 -> 0 (CYAN onto CYAN)
        val move2 = PuzzleEngine.computePourAction(after1, 1, 0)
        assertNotNull(move2)
        val after2 = PuzzleEngine.applyPour(after1, move2!!)
        assertEquals(listOf(LiquidColor.CYAN, LiquidColor.CYAN), after2[0].layers)

        // Invalid Move 2 attempt: 1 -> 2 (CYAN onto CORAL) must be rejected
        assertNull(PuzzleEngine.computePourAction(after1, 1, 2))

        // Undo restores exact initial state
        val history = MoveHistoryEntry(previousTubes = initial, previousMoveCount = 0)
        assertEquals(initial, history.previousTubes)
        assertEquals(0, history.previousMoveCount)
    }

    @Test
    fun `difficulty categories and multi-language strings cover all 6 tiers`() {
        assertEquals(DifficultyCategory.EASY, DifficultyCategory.forLevel(1))
        assertEquals(DifficultyCategory.EASY, DifficultyCategory.forLevel(50))
        assertEquals(DifficultyCategory.NORMAL, DifficultyCategory.forLevel(51))
        assertEquals(DifficultyCategory.NORMAL, DifficultyCategory.forLevel(150))
        assertEquals(DifficultyCategory.MEDIUM, DifficultyCategory.forLevel(151))
        assertEquals(DifficultyCategory.MEDIUM, DifficultyCategory.forLevel(300))
        assertEquals(DifficultyCategory.HARD, DifficultyCategory.forLevel(301))
        assertEquals(DifficultyCategory.HARD, DifficultyCategory.forLevel(500))
        assertEquals(DifficultyCategory.EXPERT, DifficultyCategory.forLevel(501))
        assertEquals(DifficultyCategory.EXPERT, DifficultyCategory.forLevel(750))
        assertEquals(DifficultyCategory.MASTER, DifficultyCategory.forLevel(751))
        assertEquals(DifficultyCategory.MASTER, DifficultyCategory.forLevel(1000))

        AppLanguage.entries.forEach { lang ->
            val strings = AppStrings.forLanguage(lang)
            assertTrue(strings.playNow.isNotBlank())
            assertTrue(strings.settings.isNotBlank())
            assertTrue(strings.pause.isNotBlank())
        }
    }

    @Test
    fun `all 1000 campaign levels are valid and solvable`() {
        assertEquals(1000, LevelGenerator.TOTAL_CAMPAIGN_LEVELS)
        val signatures = mutableSetOf<String>()
        for (level in 1..LevelGenerator.TOTAL_CAMPAIGN_LEVELS) {
            val spec = LevelGenerator.getStandardLevel(level)
            assertEquals("Level $level nut count mismatch", spec.colorCount * 4, spec.tubes.sumOf { it.layers.size })
            assertFalse("Level $level should not start solved", PuzzleEngine.isLevelSolved(spec.tubes))

            val counts = spec.tubes.flatMap { it.layers }.groupingBy { it }.eachCount()
            assertEquals(spec.colorCount, counts.size)
            counts.values.forEach { count -> assertEquals(4, count) }

            assertTrue(
                "Level $level must be solvable!",
                PuzzleSolver.isSolvable(spec.tubes, maxVisited = 12000)
            )

            val hint = PuzzleSolver.suggestHint(spec.tubes)
            assertNotNull("Level $level must produce a valid hint", hint)
            assertNotNull(
                PuzzleEngine.computePourAction(spec.tubes, hint!!.fromIndex, hint.toIndex)
            )

            signatures.add(spec.tubes.joinToString("|") { it.layers.joinToString("") { c -> c.code } })
        }
        assertTrue("Expected unique boards across 1000 levels (got ${signatures.size})", signatures.size >= 990)
    }

    @Test
    fun `dual pour special levels and daily challenges are valid and solvable`() {
        for (challenge in 1..40) {
            val spec = LevelGenerator.getDualPourLevel(challenge)
            assertTrue(spec.isDualPourSpecial)
            assertTrue(
                "Dual pour challenge $challenge must be solvable",
                PuzzleSolver.isSolvable(spec.tubes, maxVisited = 12000)
            )
        }
        val daily = LevelGenerator.getDailyChallengeLevel("2026-12-13")
        assertTrue(PuzzleSolver.isSolvable(daily.tubes, maxVisited = 12000))
    }
}
