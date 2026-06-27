package com.memorymatch.presentation.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memorymatch.R
import com.memorymatch.domain.model.MemoryMatchGame
import com.memorymatch.engine.MemoryMatchEngine
import com.memorymatch.engine.MemoryMatchPalette

@Composable
fun MemoryMatchBoard(
    game: MemoryMatchGame,
    reducedMotion: Boolean,
    onCardClick: (row: Int, col: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val boardDescription = stringResource(R.string.memory_match_game)
    val level = game.level
    val cells = (0 until level.rows * level.cols).map { index ->
        val row = index / level.cols
        val col = index % level.cols
        Triple(index, row, col)
    }.filter { (_, _, _) -> true }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
            .semantics { contentDescription = boardDescription },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.pairs_remaining, level.pairCount - game.matchedIndices.size / 2),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(level.cols),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(cells, key = { it.first }) { (index, row, col) ->
                val symbolId = level.pairSymbols[index]
                if (symbolId < 0) {
                    Box(modifier = Modifier.aspectRatio(1f))
                } else {
                    MemoryCard(
                        faceUp = MemoryMatchEngine.isFaceUp(game, index),
                        symbolId = symbolId,
                        reducedMotion = reducedMotion,
                        onClick = { onCardClick(row, col) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MemoryCard(
    faceUp: Boolean,
    symbolId: Int,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (faceUp) 180f else 0f,
        animationSpec = if (reducedMotion) tween(0) else tween(300),
        label = "cardFlip"
    )

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .graphicsLayer { rotationY = rotation }
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (rotation <= 90f) MaterialTheme.colorScheme.primary
                else MemoryMatchPalette.colorFor(symbolId)
            )
            .clickable(enabled = !faceUp, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (rotation > 90f) {
            Text(
                text = MemoryMatchPalette.symbolFor(symbolId),
                fontSize = 28.sp,
                modifier = Modifier.graphicsLayer { rotationY = 180f }
            )
        } else {
            Text(
                text = "?",
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
        }
    }
}

@Composable
fun GameStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
    )
}
