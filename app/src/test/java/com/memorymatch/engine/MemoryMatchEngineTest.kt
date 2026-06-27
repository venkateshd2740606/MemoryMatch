package com.memorymatch.engine

import com.memorymatch.domain.model.Difficulty
import com.memorymatch.domain.model.GameStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoryMatchEngineTest {

    @Test
    fun matchingPair_staysMatched() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = MemoryMatchEngine.createInitialGame(level)
        game = MemoryMatchEngine.flip(game, 0, 0)
        game = MemoryMatchEngine.flip(game, 0, 1)
        assertEquals(2, game.matchedIndices.size)
        assertEquals(1, game.moves)
    }

    @Test
    fun win_whenAllPairsMatched() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = MemoryMatchEngine.createInitialGame(level)
        val flips = listOf(
            0 to 0, 0 to 1,
            0 to 2, 0 to 3,
            1 to 0, 1 to 1,
            1 to 2, 1 to 3
        )
        flips.forEach { (row, col) ->
            game = MemoryMatchEngine.flip(game, row, col)
        }
        assertTrue(MemoryMatchEngine.isWon(game))
        assertEquals(GameStatus.COMPLETED, game.status)
    }

    @Test
    fun generator_sameSeed_producesSameGrid() {
        val a = MemoryMatchGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = MemoryMatchGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.pairSymbols, b.pairSymbols)
        assertEquals(a.rows, b.rows)
        assertEquals(a.cols, b.cols)
    }
}
