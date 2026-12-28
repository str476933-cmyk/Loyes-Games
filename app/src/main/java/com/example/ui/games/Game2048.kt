package com.example.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameItem
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun Game2048(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val n = game.gridSize.coerceIn(3, 5)
    val goal = game.targetValue.coerceAtLeast(64)

    fun addRandom(board: IntArray, rng: Random): IntArray {
        val empty = board.indices.filter { board[it] == 0 }
        if (empty.isEmpty()) return board
        val copy = board.copyOf()
        copy[empty[rng.nextInt(empty.size)]] = if (rng.nextInt(10) == 0) 4 else 2
        return copy
    }

    fun initialBoard(): IntArray {
        val rng = Random(game.seed + resetToken)
        return addRandom(addRandom(IntArray(n * n), rng), rng)
    }

    var board by remember(game.id, resetToken) { mutableStateOf(initialBoard()) }
    var score by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var won by remember(game.id, resetToken) { mutableStateOf(false) }
    var over by remember(game.id, resetToken) { mutableStateOf(false) }
    var reported by remember(game.id, resetToken) { mutableStateOf(false) }

    LaunchedEffect(game.id, resetToken) { onScoreChange(0) }

    fun mergeLine(line: IntArray): Pair<IntArray, Int> {
        val compact = line.filter { it != 0 }.toMutableList()
        val out = MutableList(n) { 0 }
        var gained = 0
        var i = 0
        var k = 0
        while (i < compact.size) {
            if (i + 1 < compact.size && compact[i] == compact[i + 1]) {
                val merged = compact[i] * 2
                out[k++] = merged
                gained += merged
                i += 2
            } else {
                out[k++] = compact[i]
                i++
            }
        }
        return out.toIntArray() to gained
    }

    fun canMove(b: IntArray): Boolean {
        if (b.any { it == 0 }) return true
        for (r in 0 until n) {
            for (c in 0 until n) {
                val v = b[r * n + c]
                if (c + 1 < n && b[r * n + c + 1] == v) return true
                if (r + 1 < n && b[(r + 1) * n + c] == v) return true
            }
        }
        return false
    }

    fun move(dx: Int, dy: Int) {
        if (over) return
        val next = board.copyOf()
        var totalGain = 0
        var changed = false
        for (idx in 0 until n) {
            val line = IntArray(n) { j ->
                when {
                    dx == -1 -> board[idx * n + j]
                    dx == 1 -> board[idx * n + (n - 1 - j)]
                    dy == -1 -> board[j * n + idx]
                    else -> board[(n - 1 - j) * n + idx]
                }
            }
            val (merged, gain) = mergeLine(line)
            totalGain += gain
            for (j in 0 until n) {
                val pos = when {
                    dx == -1 -> idx * n + j
                    dx == 1 -> idx * n + (n - 1 - j)
                    dy == -1 -> j * n + idx
                    else -> (n - 1 - j) * n + idx
                }
                if (next[pos] != merged[j]) changed = true
                next[pos] = merged[j]
            }
        }
        if (!changed) return
        val spawned = addRandom(next, Random(System.nanoTime()))
        board = spawned
        score += totalGain
        onScoreChange(score)

        if (!won && spawned.any { it >= goal }) {
            won = true
            if (!reported) {
                reported = true
                onGameFinished(score, 3)
            }
        } else if (!canMove(spawned)) {
            over = true
            if (!reported) {
                reported = true
                val maxTile = spawned.maxOrNull() ?: 0
                val stars = if (maxTile >= goal / 2) 2 else if (maxTile >= goal / 4) 1 else 0
                onGameFinished(score, stars)
            }
        }
    }

    fun tileColor(v: Int): Color = when (v) {
        0 -> Color(0xFF1A2242)
        2 -> Color(0xFF283768)
        4 -> Color(0xFF334987)
        8 -> NeonCyan.copy(alpha = 0.85f)
        16 -> NeonViolet
        32 -> NeonPink
        64 -> NeonCoral
        128 -> NeonEmerald
        256, 512 -> NeonGold
        else -> Color(0xFFFFF0A5)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("الهدف: $goal", style = MaterialTheme.typography.titleMedium, color = NeonGold)
                Text("لوحة ${n}×${n}", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(SurfaceDark)
                    .border(2.dp, SurfaceCardBorder, RoundedCornerShape(22.dp))
                    .padding(10.dp)
                    .pointerInput(game.id, resetToken) {
                        var sx = 0f
                        var sy = 0f
                        detectDragGestures(
                            onDragStart = { sx = 0f; sy = 0f },
                            onDragEnd = {
                                if (abs(sx) > 36f || abs(sy) > 36f) {
                                    if (abs(sx) > abs(sy)) move(if (sx > 0) 1 else -1, 0)
                                    else move(0, if (sy > 0) 1 else -1)
                                }
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                sx += amount.x
                                sy += amount.y
                            }
                        )
                    }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (r in 0 until n) {
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (c in 0 until n) {
                                val v = board[r * n + c]
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(tileColor(v)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (v > 0) {
                                        Text(
                                            text = "$v",
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = when {
                                                n == 5 && v >= 100 -> 18.sp
                                                v >= 1024 -> 20.sp
                                                v >= 100 -> 24.sp
                                                else -> 28.sp
                                            },
                                            color = if (v >= 8 && v != 16 && v != 32) MidnightBg else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (over || won) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MidnightBg.copy(alpha = 0.72f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (won) "وصلت للهدف $goal!" else "لا توجد حركات!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (won) NeonGold else NeonCoral
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("النقاط: $score", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledIconButton(
                    onClick = { move(0, -1) },
                    modifier = Modifier.size(52.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = SurfaceElevated, contentColor = NeonCyan)
                ) { Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "أعلى") }
                Row(horizontalArrangement = Arrangement.spacedBy(48.dp)) {
                    FilledIconButton(
                        onClick = { move(-1, 0) },
                        modifier = Modifier.size(52.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = SurfaceElevated, contentColor = NeonCyan)
                    ) { Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = "يسار") }
                    FilledIconButton(
                        onClick = { move(1, 0) },
                        modifier = Modifier.size(52.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = SurfaceElevated, contentColor = NeonCyan)
                    ) { Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = "يمين") }
                }
                FilledIconButton(
                    onClick = { move(0, 1) },
                    modifier = Modifier.size(52.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = SurfaceElevated, contentColor = NeonCyan)
                ) { Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "أسفل") }
            }
        }
    }
}
