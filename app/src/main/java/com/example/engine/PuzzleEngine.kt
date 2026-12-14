package com.example.engine

import com.example.model.PourAction
import com.example.model.TubeState

object PuzzleEngine {

    fun canPour(from: TubeState, to: TubeState): Boolean {
        if (from.id == to.id) return false
        if (from.isEmpty) return false
        if (to.isFull) return false
        val sourceColor = from.topColor ?: return false
        val destColor = to.topColor
        return destColor == null || destColor == sourceColor
    }

    fun computePourAction(
        tubes: List<TubeState>,
        fromIndex: Int,
        toIndex: Int
    ): PourAction? {
        if (fromIndex !in tubes.indices || toIndex !in tubes.indices) return null
        if (fromIndex == toIndex) return null
        val from = tubes[fromIndex]
        val to = tubes[toIndex]
        if (!canPour(from, to)) return null

        val color = from.topColor ?: return null
        val transferable = minOf(from.topGroupCount, to.freeSpace)
        if (transferable <= 0) return null

        return PourAction(
            fromIndex = fromIndex,
            toIndex = toIndex,
            color = color,
            count = transferable
        )
    }

    fun applyPour(tubes: List<TubeState>, action: PourAction): List<TubeState> {
        val from = tubes[action.fromIndex]
        val to = tubes[action.toIndex]
        val movedLayers = from.layers.takeLast(action.count)
        val nextFrom = from.copy(layers = from.layers.dropLast(action.count))
        val nextTo = to.copy(layers = to.layers + movedLayers)

        return tubes.mapIndexed { index, tube ->
            when (index) {
                action.fromIndex -> nextFrom
                action.toIndex -> nextTo
                else -> tube
            }
        }
    }

    fun isLevelSolved(tubes: List<TubeState>): Boolean {
        return tubes.any { !it.isEmpty } && tubes.all { it.isSolvedUniform }
    }

    fun countSolvedTubes(tubes: List<TubeState>): Int {
        return tubes.count { !it.isEmpty && it.isSolvedUniform }
    }

    fun getAllValidMoves(tubes: List<TubeState>): List<PourAction> {
        val moves = mutableListOf<PourAction>()
        for (i in tubes.indices) {
            for (j in tubes.indices) {
                if (i == j) continue
                computePourAction(tubes, i, j)?.let { moves.add(it) }
            }
        }
        return moves
    }

    fun hasAnyValidMove(tubes: List<TubeState>): Boolean {
        for (i in tubes.indices) {
            for (j in tubes.indices) {
                if (i != j && canPour(tubes[i], tubes[j])) return true
            }
        }
        return false
    }

    fun computeStars(movesUsed: Int, parMoves: Int): Int {
        return when {
            movesUsed <= parMoves + 3 -> 3
            movesUsed <= parMoves + 10 -> 2
            else -> 1
        }
    }
}
