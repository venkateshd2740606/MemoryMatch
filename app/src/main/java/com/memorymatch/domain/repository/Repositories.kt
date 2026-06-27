package com.memorymatch.domain.repository

import com.memorymatch.domain.model.Achievement
import com.memorymatch.domain.model.ChallengeRecord
import com.memorymatch.domain.model.ChallengeType
import com.memorymatch.domain.model.MemoryMatchGame
import com.memorymatch.domain.model.MemoryMatchLevel
import com.memorymatch.domain.model.Difficulty
import com.memorymatch.domain.model.EconomyState
import com.memorymatch.domain.model.PuzzleProfile
import com.memorymatch.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): MemoryMatchGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): MemoryMatchGame
    suspend fun createTutorialGame(tutorialIndex: Int): MemoryMatchGame?
    suspend fun createEndlessGame(wave: Int): MemoryMatchGame
    suspend fun saveGame(game: MemoryMatchGame): Long
    suspend fun getGame(gameId: Long): MemoryMatchGame?
    suspend fun getInProgressGame(): MemoryMatchGame?
    fun observeInProgressGame(): Flow<MemoryMatchGame?>
    suspend fun completeGame(game: MemoryMatchGame): MemoryMatchGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): MemoryMatchLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): MemoryMatchGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: MemoryMatchGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: MemoryMatchGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.memorymatch.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.memorymatch.domain.model.UserPreferences) -> com.memorymatch.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
