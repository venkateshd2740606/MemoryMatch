package com.memorymatch.engine

import com.memorymatch.domain.model.Difficulty
import com.memorymatch.domain.model.MemoryMatchLevel

object TutorialLevels {

    val all: List<MemoryMatchLevel> = listOf(
        level1Small(),
        level2Medium(),
        level3Large()
    )

    fun getTutorialLevel(index: Int): MemoryMatchLevel? = all.getOrNull(index)

    private fun level1Small(): MemoryMatchLevel = MemoryMatchLevel(
        seed = 1,
        levelNumber = 1,
        difficulty = Difficulty.BEGINNER,
        isTutorial = true,
        rows = 4,
        cols = 4,
        pairCount = 4,
        pairSymbols = listOf(0, 0, 1, 1, 2, 2, 3, 3, -1, -1, -1, -1, -1, -1, -1, -1)
    )

    private fun level2Medium(): MemoryMatchLevel = MemoryMatchLevel(
        seed = 2,
        levelNumber = 2,
        difficulty = Difficulty.EASY,
        isTutorial = true,
        rows = 4,
        cols = 4,
        pairCount = 6,
        pairSymbols = listOf(0, 1, 0, 2, 1, 3, 2, 4, 3, 5, 4, 5, -1, -1, -1, -1)
    )

    private fun level3Large(): MemoryMatchLevel = MemoryMatchLevel(
        seed = 3,
        levelNumber = 3,
        difficulty = Difficulty.MEDIUM,
        isTutorial = true,
        rows = 4,
        cols = 5,
        pairCount = 8,
        pairSymbols = listOf(0, 1, 2, 3, 0, 4, 1, 5, 2, 6, 3, 7, 4, 5, 6, 7, -1, -1, -1, -1)
    )
}
