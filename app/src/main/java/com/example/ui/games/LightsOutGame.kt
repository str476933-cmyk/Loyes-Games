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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.GameItem
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import kotlin.random.Random

@Composable
fun LightsOutGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val n = game.gridSize.coerceIn(3, 5)

    fun toggleAt(state: BooleanArray, idx: Int): BooleanArray {
        val copy = state.copyOf()
        val r = idx / n
        val c = idx % n
        val points = listOf(r to c, r - 1 to c, r + 1 to c, r to c - 1, r to c + 1)
        for ((nr, nc) in points) {
            if (nr in 0 until n && nc in 0 until n) {
                val p = nr * n + nc
                copy[p] = !copy[p]
            }
        }
        return copy
    }

    fun initialBoard(): BooleanArray {
        val rng = Random(game.seed + resetToken)
        var arr = BooleanArray(n * n) { false }
        val flips = game.speedLevel.coerceIn(3, 10)
        repeat(flips) { arr = toggleAt(arr, rng.nextInt(n * n)) }
        if (arr.none { it }) arr = toggleAt(arr, rng.nextInt(n * n))
        return arr
    }

    var lights by remember(game.id, resetToken) { mutableStateOf(initialBoard()) }
    var moves by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var solved by remember(game.id, resetToken) { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("أطفئ جميع الأنوار المضيئة!", style = MaterialTheme.typography.headlineSmall, color = NeonGold)
        Spacer(modifier = Modifier.height(6.dp))
        Text("النقرات: $moves • المضاءة: ${lights.count { it }}", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
        Spacer(modifier = Modifier.height(22.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(SurfaceDark)
                .border(2.dp, if (solved) NeonEmerald else SurfaceCardBorder, RoundedCornerShape(22.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (r in 0 until n) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (c in 0 until n) {
                        val idx = r * n + c
                        val isOn = lights[idx]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isOn) NeonGold else Color(0xFF1A2242))
                                .border(2.dp, if (isOn) Color(0xFFFFE58F) else SurfaceCardBorder, RoundedCornerShape(16.dp))
                                .clickable(enabled = !solved) {
                                    val next = toggleAt(lights, idx)
                                    lights = next
                                    moves++
                                    val score = (220 - moves * 8).coerceAtLeast(30)
                                    onScoreChange(score)
                                    if (next.none { it }) {
                                        solved = true
                                        val stars = if (moves <= game.speedLevel + 3) 3 else if (moves <= game.speedLevel + 8) 2 else 1
                                        onGameFinished(score, stars)
                                    }
                                }
                        )
                    }
                }
            }
        }
        if (solved) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("رائع! أطفأت جميع الأضواء!", style = MaterialTheme.typography.titleLarge, color = NeonEmerald)
        }
    }
}
