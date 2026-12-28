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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameItem
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun TicTacToeGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val n = if (game.gridSize == 4) 4 else 3
    val winLen = if (n == 4) 3 else 3
    val twoPlayer = game.twoPlayer

    var board by remember(game.id, resetToken) { mutableStateOf(List(n * n) { ' ' }) }
    var xTurn by remember(game.id, resetToken) { mutableStateOf(true) }
    var winner by remember(game.id, resetToken) { mutableStateOf<String?>(null) }
    var winningCells by remember(game.id, resetToken) { mutableStateOf(emptySet<Int>()) }
    var reported by remember(game.id, resetToken) { mutableStateOf(false) }

    fun findWinningCells(b: List<Char>, p: Char): Set<Int> {
        val dirs = listOf(1 to 0, 0 to 1, 1 to 1, 1 to -1)
        for (r in 0 until n) {
            for (c in 0 until n) {
                for ((dc, dr) in dirs) {
                    val cells = mutableSetOf<Int>()
                    var ok = true
                    for (k in 0 until winLen) {
                        val nr = r + dr * k
                        val nc = c + dc * k
                        if (nr !in 0 until n || nc !in 0 until n || b[nr * n + nc] != p) {
                            ok = false
                            break
                        }
                        cells.add(nr * n + nc)
                    }
                    if (ok) return cells
                }
            }
        }
        return emptySet()
    }

    fun evaluate(b: List<Char>) {
        val xWin = findWinningCells(b, 'X')
        val oWin = findWinningCells(b, 'O')
        when {
            xWin.isNotEmpty() -> {
                winningCells = xWin
                winner = "X"
                val pts = if (twoPlayer) 100 else 120 + game.speedLevel * 20
                onScoreChange(pts)
                if (!reported) { reported = true; onGameFinished(pts, 3) }
            }
            oWin.isNotEmpty() -> {
                winningCells = oWin
                winner = "O"
                val pts = if (twoPlayer) 100 else 20
                onScoreChange(pts)
                if (!reported) { reported = true; onGameFinished(pts, if (twoPlayer) 3 else 1) }
            }
            b.none { it == ' ' } -> {
                winner = "DRAW"
                onScoreChange(50)
                if (!reported) { reported = true; onGameFinished(50, 2) }
            }
        }
    }

    fun pickAiMove(b: List<Char>): Int {
        val empty = b.indices.filter { b[it] == ' ' }
        if (empty.isEmpty()) return -1
        if (game.speedLevel >= 2) {
            for (idx in empty) {
                val copy = b.toMutableList(); copy[idx] = 'O'
                if (findWinningCells(copy, 'O').isNotEmpty()) return idx
            }
            for (idx in empty) {
                val copy = b.toMutableList(); copy[idx] = 'X'
                if (findWinningCells(copy, 'X').isNotEmpty()) return idx
            }
        }
        val center = (n / 2) * n + (n / 2)
        if (center in empty && game.speedLevel >= 3) return center
        return empty[Random.nextInt(empty.size)]
    }

    LaunchedEffect(board, xTurn, winner) {
        if (!twoPlayer && !xTurn && winner == null) {
            delay(420L)
            val aiIdx = pickAiMove(board)
            if (aiIdx >= 0) {
                val updated = board.toMutableList()
                updated[aiIdx] = 'O'
                board = updated
                xTurn = true
                evaluate(updated)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val statusText = when {
            winner == "X" -> if (twoPlayer) "فاز اللاعب الأول (X)!" else "أحسنت! فزت على الذكاء الاصطناعي!"
            winner == "O" -> if (twoPlayer) "فاز اللاعب الثاني (O)!" else "فاز الخصم الآلي — حاول مجدداً!"
            winner == "DRAW" -> "تعادل مشوّق!"
            xTurn -> if (twoPlayer) "دور اللاعب الأول (X)" else "دورك الآن (X)"
            else -> if (twoPlayer) "دور اللاعب الثاني (O)" else "الذكاء الاصطناعي يفكر..."
        }
        Text(
            text = statusText,
            style = MaterialTheme.typography.headlineSmall,
            color = when (winner) {
                "X" -> NeonCyan
                "O" -> NeonCoral
                "DRAW" -> NeonGold
                else -> if (xTurn) NeonCyan else NeonCoral
            }
        )
        Spacer(modifier = Modifier.height(22.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceDark)
                .border(2.dp, SurfaceCardBorder, RoundedCornerShape(24.dp))
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (r in 0 until n) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (c in 0 until n) {
                            val idx = r * n + c
                            val ch = board[idx]
                            val isWinCell = idx in winningCells
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isWinCell) NeonEmerald.copy(alpha = 0.25f)
                                        else Color(0xFF1A2242)
                                    )
                                    .border(
                                        2.dp,
                                        if (isWinCell) NeonEmerald else SurfaceCardBorder,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable(
                                        enabled = winner == null && ch == ' ' && (twoPlayer || xTurn)
                                    ) {
                                        val updated = board.toMutableList()
                                        updated[idx] = if (xTurn) 'X' else 'O'
                                        board = updated
                                        xTurn = !xTurn
                                        evaluate(updated)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (ch != ' ') {
                                    Text(
                                        text = ch.toString(),
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontSize = if (n == 4) 38.sp else 52.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ch == 'X') NeonCyan else NeonCoral
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
