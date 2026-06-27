package com.memorymatch.engine

import com.memorymatch.domain.model.Difficulty
import com.memorymatch.domain.model.GenerationProfile
import com.memorymatch.domain.model.MemoryMatchLevel
import kotlin.random.Random

object MemoryMatchGenerator {

    fun generate(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        generationProfile: GenerationProfile = GenerationProfile()
    ): MemoryMatchLevel {
        val random = Random(seed)
        val (rows, cols, pairCount) = gridFor(levelNumber, difficulty, generationProfile)
        val totalCells = rows * cols
        val symbols = (0 until pairCount).flatMap { listOf(it, it) }.shuffled(random)
        val padded = if (symbols.size < totalCells) {
            symbols + List(totalCells - symbols.size) { -1 }
        } else {
            symbols
        }
        return MemoryMatchLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            rows = rows,
            cols = cols,
            pairSymbols = padded,
            pairCount = pairCount,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    fun generateForChallenge(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty
    ): MemoryMatchLevel = generate(seed, levelNumber, difficulty)

    fun seedFromLevelNumber(levelNumber: Int, difficulty: Difficulty): Long {
        val difficultyOffset = difficulty.ordinal * 100_000L
        return levelNumber.toLong() * 9973L + difficultyOffset + 77L
    }

    fun formatShareText(seed: Long, levelNumber: Int, difficulty: Difficulty): String =
        "Memory Match • Level $levelNumber • ${difficulty.displayName} • Seed $seed"

    private fun gridFor(
        levelNumber: Int,
        difficulty: Difficulty,
        profile: GenerationProfile
    ): Triple<Int, Int, Int> {
        val pairBonus = profile.colorCountModifier.coerceIn(-1, 2)
        val pairCount = when (difficulty) {
            Difficulty.BEGINNER -> 4 + levelNumber.coerceAtMost(2) + pairBonus
            Difficulty.EASY -> 6 + levelNumber.coerceAtMost(2) + pairBonus
            Difficulty.MEDIUM -> 8 + pairBonus
            Difficulty.HARD -> 10 + pairBonus
            Difficulty.EXPERT, Difficulty.MASTER -> 10 + pairBonus
            Difficulty.ENDLESS -> 8 + (levelNumber % 3) + pairBonus
        }.coerceIn(4, 10)

        val rows = 4
        val cols = if (pairCount <= 8) 4 else 5
        return Triple(rows, cols, pairCount)
    }
}
