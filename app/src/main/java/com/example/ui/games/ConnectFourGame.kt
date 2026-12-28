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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.GameItem
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun ConnectFourGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val rows = 6
    val cols = 7
    val twoPlayer = game.twoPlayer

    var board by remember(game.id, resetToken) { mutableStateOf(IntArray(rows * cols)) } // 0 empty, 1 cyan, 2 coral
    var turn by remember(game.id, resetToken) { mutableStateOf(1) }
    var winner by remember(game.id, resetToken) { mutableStateOf(0) } // 0 none, 1, 2, 3 draw
    var reported by remember(game.id, resetToken) { mutableStateOf(false) }

    fun checkWinner(b: IntArray): Int {
        val dirs = listOf(1 to 0, 0 to 1, 1 to 1, 1 to -1)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val p = b[r * cols + c]
                if (p == 0) continue
                for ((dc, dr) in dirs) {
                    var ok = true
                    for (k in 1..3) {
                        val nr = r + dr * k
                        val nc = c + dc * k
                        if (nr !in 0 until rows || nc !in 0 until cols || b[nr * cols + nc] != p) {
                            ok = false; break
                        }
                    }
                    if (ok) return p
                }
            }
        }
        return if (b.none { it == 0 }) 3 else 0
    }

    fun dropInCol(b: IntArray, col: Int, player: Int): IntArray? {
        for (r in rows - 1 downTo 0) {
            if (b[r * cols + col] == 0) {
                val copy = b.copyOf()
                copy[r * cols + col] = player
                return copy
            }
        }
        return null
    }

    fun makeMove(col: Int) {
        if (winner != 0) return
        val next = dropInCol(board, col, turn) ?: return
        board = next
        val w = checkWinner(next)
        if (w != 0) {
            winner = w
            val pts = when {
                w == 1 -> 150 + game.speedLevel * 20
                w == 2 && twoPlayer -> 150
                w == 3 -> 75
                else -> 25
            }
            onScoreChange(pts)
            if (!reported) {
                reported = true
                onGameFinished(pts, if (w == 1 || (twoPlayer && w == 2)) 3 else if (w == 3) 2 else 1)
            }
        } else {
            turn = if (turn == 1) 2 else 1
        }
    }

    LaunchedEffect(turn, winner, board) {
        if (!twoPlayer && turn == 2 && winner == 0) {
            delay(450L)
            val validCols = (0 until cols).filter { board[it] == 0 }
            if (validCols.isNotEmpty()) {
                val winCol = validCols.firstOrNull { col ->
                    dropInCol(board, col, 2)?.let { checkWinner(it) == 2 } == true
                }
                val blockCol = validCols.firstOrNull { col ->
                    dropInCol(board, col, 1)?.let { checkWinner(it) == 1 } == true
                }
                val choice = winCol ?: blockCol ?: if (3 in validCols && game.speedLevel >= 2) 3 else validCols[Random.nextInt(validCols.size)]
                makeMove(choice)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val status = when {
            winner == 1 -> if (twoPlayer) "فاز الفريق الأزرق!" else "رائع! فزت بالمباراة!"
            winner == 2 -> if (twoPlayer) "فاز الفريق المرجاني!" else "فاز الخصم الآلي!"
            winner == 3 -> "تعادل!"
            turn == 1 -> if (twoPlayer) "دور الأزرق" else "دورك (الأزرق)"
            else -> if (twoPlayer) "دور المرجاني" else "الذكاء الاصطناعي يلعب..."
        }
        Text(
            text = status,
            style = MaterialTheme.typography.headlineSmall,
            color = when {
                winner == 3 -> NeonGold
                winner == 1 || (winner == 0 && turn == 1) -> NeonCyan
                else -> NeonCoral
            }
        )
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(7f / 6f)
                .clip(RoundedCornerShape(22.dp))
                .background(SurfaceDark)
                .border(2.dp, SurfaceCardBorder, RoundedCornerShape(22.dp))
                .padding(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (c in 0 until cols) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = winner == 0 && (twoPlayer || turn == 1)) { makeMove(c) },
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (r in 0 until rows) {
                            val cell = board[r * cols + c]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(CircleShape)
                                    .background(
                                        when (cell) {
                                            1 -> NeonCyan
                                            2 -> NeonCoral
                                            else -> Color(0xFF1A2242)
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}
