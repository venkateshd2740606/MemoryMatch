package com.memorymatch.multiplayer

import com.memorymatch.domain.model.MemoryMatchGame
import com.memorymatch.domain.model.Difficulty
import com.memorymatch.domain.model.MultiplayerMode
import com.memorymatch.domain.model.MultiplayerSession
import com.memorymatch.engine.MemoryMatchEngine
import com.memorymatch.engine.MemoryMatchGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: MemoryMatchGame? = null
    private var botGame: MemoryMatchGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"
    private val botMemory = mutableSetOf<Int>()

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        botMemory.clear()
        val level = MemoryMatchGenerator.generate(seed, 1, difficulty)
        val game = MemoryMatchEngine.createInitialGame(level)
        playerGame = game
        botGame = game
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerName,
            remotePlayerName = botName,
            activePlayerName = playerName,
            isActive = true,
            seed = seed,
            difficulty = difficulty
        )
    }

    fun getPlayerGame(): MemoryMatchGame? = playerGame

    fun applyPlayerFlip(row: Int, col: Int): MemoryMatchGame? {
        val game = playerGame ?: return null
        val index = MemoryMatchEngine.toIndex(game.level, row, col) ?: return null
        botMemory += index
        val updated = MemoryMatchEngine.flip(game, row, col)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyBotMove(): MemoryMatchGame? {
        val game = botGame ?: return null
        val level = game.level
        val hidden = level.pairSymbols.indices.filter {
            level.pairSymbols[it] >= 0 && it !in game.matchedIndices
        }
        if (hidden.isEmpty()) return game

        val first = hidden.firstOrNull { it !in botMemory } ?: hidden.first()
        botMemory += first
        var updated = MemoryMatchEngine.flip(
            game,
            first / level.cols,
            first % level.cols
        )
        if (updated.pendingIndices.size == 1) {
            val symbol = level.pairSymbols[updated.pendingIndices.first()]
            val partner = hidden.firstOrNull {
                it != updated.pendingIndices.first() &&
                    level.pairSymbols[it] == symbol
            }
            if (partner != null) {
                botMemory += partner
                updated = MemoryMatchEngine.flip(updated, partner / level.cols, partner % level.cols)
            }
        }
        playerGame = updated
        botGame = updated
        if (updated.isCompleted) {
            val session = _session.value
            if (session != null) {
                _session.value = session.copy(
                    remoteScore = session.remoteScore + 1,
                    activePlayerName = playerName
                )
            }
        }
        return updated
    }

    fun onPlayerWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            localScore = session.localScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            remoteScore = session.remoteScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        botMemory.clear()
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = MemoryMatchGenerator.generate(newSeed, session.localScore + session.remoteScore + 1, session.difficulty)
        val game = MemoryMatchEngine.createInitialGame(level)
        playerGame = game
        botGame = game
    }

    fun isBotThinking(): Boolean = false

    fun end() {
        _session.value = null
        playerGame = null
        botGame = null
        botMemory.clear()
    }
}
