package com.example.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameItem
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun SlidingPuzzleGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val n = game.gridSize.coerceIn(3, 5)
    val total = n * n

    fun createSolvable(): List<Int> {
        val rng = Random(game.seed + resetToken)
        val arr = (1 until total).toMutableList() + 0
        val board = arr.toMutableList()
        var emptyIdx = total - 1
        val shuffleMoves = game.speedLevel.coerceIn(18, 80)
        repeat(shuffleMoves) {
            val er = emptyIdx / n
            val ec = emptyIdx % n
            val neighbors = buildList {
                if (er > 0) add((er - 1) * n + ec)
                if (er + 1 < n) add((er + 1) * n + ec)
                if (ec > 0) add(er * n + (ec - 1))
                if (ec + 1 < n) add(er * n + (ec + 1))
            }
            val swap = neighbors[rng.nextInt(neighbors.size)]
            val tmp = board[swap]
            board[swap] = 0
            board[emptyIdx] = tmp
            emptyIdx = swap
        }
        return board
    }

    var board by remember(game.id, resetToken) { mutableStateOf(createSolvable()) }
    var moves by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var solved by remember(game.id, resetToken) { mutableStateOf(false) }

    fun tapTile(idx: Int) {
        if (solved) return
        val emptyIdx = board.indexOf(0)
        val r1 = idx / n; val c1 = idx % n
        val r2 = emptyIdx / n; val c2 = emptyIdx % n
        if (abs(r1 - r2) + abs(c1 - c2) != 1) return

        val copy = board.toMutableList()
        copy[emptyIdx] = copy[idx]
        copy[idx] = 0
        board = copy
        moves++
        val score = (250 - moves * 2).coerceAtLeast(30)
        onScoreChange(score)

        val isDone = (0 until total - 1).all { copy[it] == it + 1 }
        if (isDone) {
            solved = true
            val stars = if (moves <= game.speedLevel + 10) 3 else if (moves <= game.speedLevel + 28) 2 else 1
            onGameFinished(score, stars)
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = Modifier.fillMaxSize().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("الحركات: $moves", style = MaterialTheme.typography.titleMedium, color = NeonGold)
                Text("ترتيب ${n}×${n}", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
            }
            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(SurfaceDark)
                    .border(2.dp, if (solved) NeonEmerald else SurfaceCardBorder, RoundedCornerShape(22.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (r in 0 until n) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in 0 until n) {
                            val idx = r * n + c
                            val v = board[idx]
                            val rightSpot = v != 0 && v == idx + 1
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            v == 0 -> Color.Transparent
                                            rightSpot -> NeonEmerald.copy(alpha = 0.25f)
                                            else -> SurfaceElevated
                                        }
                                    )
                                    .border(
                                        width = if (v == 0) 0.dp else 1.5.dp,
                                        color = if (v == 0) Color.Transparent else if (rightSpot) NeonEmerald else SurfaceCardBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable(enabled = v != 0 && !solved) { tapTile(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (v != 0) {
                                    Text(
                                        text = "$v",
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (n == 5) 20.sp else 28.sp,
                                        color = if (rightSpot) NeonEmerald else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (solved) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("ممتاز! حللت اللغز في $moves حركة", style = MaterialTheme.typography.titleLarge, color = NeonEmerald)
            }
        }
    }
}
