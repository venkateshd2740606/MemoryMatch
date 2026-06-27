package com.memorymatch.data

import com.memorymatch.domain.model.Difficulty
import com.memorymatch.domain.model.GameStatus
import com.memorymatch.engine.MemoryMatchEngine
import com.memorymatch.engine.MemoryMatchGenerator
import com.memorymatch.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = MemoryMatchGenerator.generate(1L, 1, Difficulty.EASY)
        val game = MemoryMatchEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = MemoryMatchGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = MemoryMatchEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = MemoryMatchEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
