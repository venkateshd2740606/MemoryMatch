package com.memorymatch.engine

import androidx.compose.ui.graphics.Color
import com.memorymatch.domain.model.GameStatus
import com.memorymatch.domain.model.MemoryMatchGame
import com.memorymatch.domain.model.MemoryMatchLevel

object MemoryMatchPalette {
    val symbols: List<String> = listOf(
        "🍎", "🍌", "🍇", "🍒", "🍋", "🍉", "🥝", "🍑",
        "🐶", "🐱", "🐼", "🦊", "🐸", "🐵", "🐯", "🦁"
    )

    val cardColors: List<Color> = listOf(
        Color(0xFFEF5350),
        Color(0xFF42A5F5),
        Color(0xFF66BB6A),
        Color(0xFFFFA726),
        Color(0xFFAB47BC),
        Color(0xFF26A69A),
        Color(0xFF5C6BC0),
        Color(0xFFEC407A),
        Color(0xFF8D6E63),
        Color(0xFF78909C),
        Color(0xFFFF7043),
        Color(0xFF29B6F6),
        Color(0xFF9CCC65),
        Color(0xFFBA68C8),
        Color(0xFF4DB6AC),
        Color(0xFFFFCA28)
    )

    fun symbolFor(id: Int): String = symbols[id % symbols.size]
    fun colorFor(id: Int): Color = cardColors[id % cardColors.size]
}

object MemoryMatchEngine {

    fun createInitialGame(level: MemoryMatchLevel): MemoryMatchGame = MemoryMatchGame(level = level)

    fun flip(game: MemoryMatchGame, row: Int, col: Int): MemoryMatchGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        val index = toIndex(game.level, row, col) ?: return game
        if (index in game.matchedIndices || index in game.pendingIndices) return game
        if (game.level.pairSymbols[index] < 0) return game

        var pending = game.pendingIndices
        if (pending.size == 2) {
            pending = emptyList()
        }
        pending = pending + index
        if (pending.size < 2) {
            return game.copy(pendingIndices = pending, lastPlayedAt = System.currentTimeMillis())
        }

        val first = pending[0]
        val second = pending[1]
        val symbols = game.level.pairSymbols
        return if (symbols[first] == symbols[second]) {
            val matched = game.matchedIndices + first + second
            val completed = matched.size == activeCardCount(game.level)
            game.copy(
                matchedIndices = matched,
                pendingIndices = emptyList(),
                moves = game.moves + 1,
                status = if (completed) GameStatus.COMPLETED else game.status,
                completedAt = if (completed) System.currentTimeMillis() else game.completedAt,
                lastPlayedAt = System.currentTimeMillis()
            )
        } else {
            game.copy(
                pendingIndices = emptyList(),
                moves = game.moves + 1,
                lastPlayedAt = System.currentTimeMillis()
            )
        }
    }

    fun isFaceUp(game: MemoryMatchGame, index: Int): Boolean =
        index in game.matchedIndices || index in game.pendingIndices

    fun isWon(game: MemoryMatchGame): Boolean =
        game.matchedIndices.size == activeCardCount(game.level)

    fun getHintIndex(game: MemoryMatchGame): Int? {
        val symbols = game.level.pairSymbols
        val hidden = symbols.indices.filter { symbols[it] >= 0 && it !in game.matchedIndices }
        val bySymbol = hidden.groupBy { symbols[it] }
        return bySymbol.values.firstOrNull { it.size >= 2 }?.firstOrNull()
    }

    fun applyHint(game: MemoryMatchGame): MemoryMatchGame {
        val index = getHintIndex(game) ?: return game
        val symbol = game.level.pairSymbols[index]
        val partner = game.level.pairSymbols.indices.firstOrNull {
            it != index && game.level.pairSymbols[it] == symbol && it !in game.matchedIndices
        } ?: return game
        val matched = game.matchedIndices + index + partner
        val completed = matched.size == activeCardCount(game.level)
        return game.copy(
            matchedIndices = matched,
            pendingIndices = emptyList(),
            hintsUsed = game.hintsUsed + 1,
            moves = game.moves + 1,
            status = if (completed) GameStatus.COMPLETED else game.status,
            completedAt = if (completed) System.currentTimeMillis() else game.completedAt,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    fun validateLevel(level: MemoryMatchLevel): Boolean {
        if (level.rows < 2 || level.cols < 2) return false
        if (level.pairSymbols.size != level.rows * level.cols) return false
        val active = level.pairSymbols.filter { it >= 0 }
        if (active.isEmpty()) return false
        val counts = active.groupingBy { it }.eachCount()
        return counts.values.all { it == 2 }
    }

    fun optimalMoveCount(game: MemoryMatchGame): Int =
        game.level.pairCount.coerceAtLeast(1)

    fun toIndex(level: MemoryMatchLevel, row: Int, col: Int): Int? {
        if (row !in 0 until level.rows || col !in 0 until level.cols) return null
        return row * level.cols + col
    }

    fun activeCardCount(level: MemoryMatchLevel): Int =
        level.pairSymbols.count { it >= 0 }
}
