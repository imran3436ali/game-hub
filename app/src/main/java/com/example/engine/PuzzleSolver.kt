package com.example.engine

import com.example.model.HintSuggestion
import com.example.model.PourAction
import com.example.model.TubeState
import java.util.PriorityQueue

object PuzzleSolver {

    private data class SearchNode(
        val tubes: List<TubeState>,
        val firstAction: PourAction?,
        val depth: Int,
        val priorityScore: Int
    ) : Comparable<SearchNode> {
        override fun compareTo(other: SearchNode): Int {
            // Higher priorityScore first, break ties with lower depth
            val cmp = other.priorityScore.compareTo(this.priorityScore)
            return if (cmp != 0) cmp else this.depth.compareTo(other.depth)
        }
    }

    fun isSolvable(initialTubes: List<TubeState>, maxVisited: Int = 8000): Boolean {
        return findFirstWinningMove(initialTubes, maxVisited) != null ||
            PuzzleEngine.isLevelSolved(initialTubes)
    }

    fun suggestHint(tubes: List<TubeState>): HintSuggestion? {
        if (PuzzleEngine.isLevelSolved(tubes)) return null
        val winningFirstMove = findFirstWinningMove(tubes, maxVisited = 6000)
        if (winningFirstMove != null) {
            return HintSuggestion(
                fromIndex = winningFirstMove.fromIndex,
                toIndex = winningFirstMove.toIndex,
                color = winningFirstMove.color
            )
        }

        // Fallback: pick highest-scoring strictly valid non-trivial move if board is huge
        val validMoves = orderedCandidateMoves(tubes)
        val best = validMoves.firstOrNull() ?: return null
        return HintSuggestion(
            fromIndex = best.first.fromIndex,
            toIndex = best.first.toIndex,
            color = best.first.color
        )
    }

    private fun findFirstWinningMove(
        initialTubes: List<TubeState>,
        maxVisited: Int
    ): PourAction? {
        if (PuzzleEngine.isLevelSolved(initialTubes)) return null

        val visited = HashSet<String>(minOf(maxVisited, 4096))
        val queue = PriorityQueue<SearchNode>()

        val startKey = canonicalKey(initialTubes)
        visited.add(startKey)
        queue.add(
            SearchNode(
                tubes = initialTubes,
                firstAction = null,
                depth = 0,
                priorityScore = heuristicScore(initialTubes)
            )
        )

        while (queue.isNotEmpty() && visited.size < maxVisited) {
            val current = queue.poll() ?: break
            val candidates = orderedCandidateMoves(current.tubes)

            for ((action, moveBonus) in candidates) {
                val nextTubes = PuzzleEngine.applyPour(current.tubes, action)
                val firstStep = current.firstAction ?: action

                if (PuzzleEngine.isLevelSolved(nextTubes)) {
                    return firstStep
                }

                val key = canonicalKey(nextTubes)
                if (visited.add(key)) {
                    val nextDepth = current.depth + 1
                    val score = heuristicScore(nextTubes) + moveBonus - (nextDepth * 4)
                    queue.add(
                        SearchNode(
                            tubes = nextTubes,
                            firstAction = firstStep,
                            depth = nextDepth,
                            priorityScore = score
                        )
                    )
                }
            }
        }
        return null
    }

    private fun orderedCandidateMoves(tubes: List<TubeState>): List<Pair<PourAction, Int>> {
        val candidates = mutableListOf<Pair<PourAction, Int>>()
        var usedEmptyDestination = false

        for (i in tubes.indices) {
            val from = tubes[i]
            if (from.isEmpty) continue
            // Never break apart a fully solved tube
            if (from.isSolvedUniform) continue

            val fromUniform = from.layers.all { it == from.topColor }

            for (j in tubes.indices) {
                if (i == j) continue
                val to = tubes[j]
                val action = PuzzleEngine.computePourAction(tubes, i, j) ?: continue

                // Prune pointless move: pouring a uniform tube into an empty tube
                if (fromUniform && to.isEmpty) continue

                // Deduplicate pouring into multiple identical empty tubes
                if (to.isEmpty) {
                    if (usedEmptyDestination) continue
                    usedEmptyDestination = true
                }

                // Prefer pouring full top group (doesn't leave same color behind unless dest full)
                val leavesSameColorBehind = from.topGroupCount > action.count
                var bonus = 0
                if (!to.isEmpty) {
                    bonus += 35
                    if (to.layers.size + action.count == to.capacity && to.layers.all { it == action.color }) {
                        bonus += 80
                    }
                } else {
                    bonus += 5
                }
                if (!leavesSameColorBehind) bonus += 20
                if (from.layers.size == action.count) bonus += 15

                candidates.add(action to bonus)
            }
            usedEmptyDestination = false
        }

        candidates.sortByDescending { it.second }
        return candidates
    }

    private fun heuristicScore(tubes: List<TubeState>): Int {
        var score = 0
        for (tube in tubes) {
            if (tube.isEmpty) {
                score += 18
                continue
            }
            if (tube.isSolvedUniform) {
                score += 140
                continue
            }
            val layers = tube.layers
            // Count contiguous same-color runs from bottom
            var bottomRun = 1
            for (idx in 1 until layers.size) {
                if (layers[idx] == layers[0]) bottomRun++ else break
            }
            score += bottomRun * 14

            var transitions = 0
            for (idx in 1 until layers.size) {
                if (layers[idx] != layers[idx - 1]) transitions++
            }
            score -= transitions * 12
        }
        return score
    }

    private fun canonicalKey(tubes: List<TubeState>): String {
        return tubes.map { tube ->
            if (tube.layers.isEmpty()) "_"
            else tube.layers.joinToString("") { it.code }
        }.sorted().joinToString("|")
    }
}
