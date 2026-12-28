package com.example.ui.games

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameItem
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private data class Cell(val x: Int, val y: Int)
private enum class Dir(val dx: Int, val dy: Int) { UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0) }

@Composable
fun SnakeGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val grid = game.gridSize.coerceIn(12, 18)
    val wrapWalls = game.seed % 3 == 0
    val stepDelayMs = (210L - game.speedLevel * 24L).coerceIn(85L, 195L)

    val walls = remember(game.id) {
        if (wrapWalls) emptySet() else {
            val rng = Random(game.seed)
            val count = 3 + (game.seed % 5)
            buildSet {
                while (size < count) {
                    val c = Cell(rng.nextInt(2, grid - 2), rng.nextInt(2, grid - 2))
                    if (abs(c.x - grid / 2) > 2 || abs(c.y - grid / 2) > 2) add(c)
                }
            }
        }
    }

    var snake by remember(game.id, resetToken) {
        mutableStateOf(listOf(Cell(grid / 2, grid / 2), Cell(grid / 2 - 1, grid / 2), Cell(grid / 2 - 2, grid / 2)))
    }
    var dir by remember(game.id, resetToken) { mutableStateOf(Dir.RIGHT) }
    var pendingDir by remember(game.id, resetToken) { mutableStateOf(Dir.RIGHT) }
    var food by remember(game.id, resetToken) { mutableStateOf(Cell(grid / 2 + 3, grid / 2)) }
    var isGolden by remember(game.id, resetToken) { mutableStateOf(false) }
    var score by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var gameOver by remember(game.id, resetToken) { mutableStateOf(false) }
    var reported by remember(game.id, resetToken) { mutableStateOf(false) }

    fun spawnFood(currentSnake: List<Cell>): Cell {
        val rng = Random(System.nanoTime())
        repeat(100) {
            val c = Cell(rng.nextInt(grid), rng.nextInt(grid))
            if (c !in currentSnake && c !in walls) return c
        }
        return Cell(0, 0)
    }

    fun requestDir(next: Dir) {
        val opposite = (dir == Dir.UP && next == Dir.DOWN) ||
            (dir == Dir.DOWN && next == Dir.UP) ||
            (dir == Dir.LEFT && next == Dir.RIGHT) ||
            (dir == Dir.RIGHT && next == Dir.LEFT)
        if (!opposite) pendingDir = next
    }

    LaunchedEffect(game.id, resetToken, gameOver) {
        if (gameOver) {
            if (!reported) {
                reported = true
                val stars = when {
                    score >= game.targetValue -> 3
                    score >= game.targetValue / 2 -> 2
                    score >= 20 -> 1
                    else -> 0
                }
                onGameFinished(score, stars)
            }
            return@LaunchedEffect
        }
        onScoreChange(0)
        while (!gameOver) {
            delay(stepDelayMs)
            dir = pendingDir
            val head = snake.first()
            var nx = head.x + dir.dx
            var ny = head.y + dir.dy
            if (wrapWalls) {
                nx = (nx + grid) % grid
                ny = (ny + grid) % grid
            } else if (nx < 0 || ny < 0 || nx >= grid || ny >= grid) {
                gameOver = true
                break
            }
            val nextHead = Cell(nx, ny)
            if (nextHead in snake || nextHead in walls) {
                gameOver = true
                break
            }
            val ate = nextHead == food
            val updated = if (ate) listOf(nextHead) + snake else listOf(nextHead) + snake.dropLast(1)
            snake = updated
            if (ate) {
                score += if (isGolden) 25 else 10
                onScoreChange(score)
                isGolden = Random.nextInt(5) == 0
                food = spawnFood(updated)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (wrapWalls) "حواف مفتوحة" else "متاهة حواجز (${walls.size})",
                style = MaterialTheme.typography.labelLarge,
                color = NeonCyan
            )
            Text(
                text = "الهدف: ${game.targetValue}",
                style = MaterialTheme.typography.labelLarge,
                color = NeonGold
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceDark)
                .border(2.dp, if (gameOver) NeonCoral else SurfaceCardBorder, RoundedCornerShape(20.dp))
                .pointerInput(game.id, resetToken) {
                    var dragX = 0f
                    var dragY = 0f
                    detectDragGestures(
                        onDragStart = { dragX = 0f; dragY = 0f },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragX += dragAmount.x
                            dragY += dragAmount.y
                            if (abs(dragX) > 28f || abs(dragY) > 28f) {
                                if (abs(dragX) > abs(dragY)) {
                                    requestDir(if (dragX > 0) Dir.RIGHT else Dir.LEFT)
                                } else {
                                    requestDir(if (dragY > 0) Dir.DOWN else Dir.UP)
                                }
                                dragX = 0f
                                dragY = 0f
                            }
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val cellW = size.width / grid
                val cellH = size.height / grid
                // Subtle grid lines
                for (i in 0..grid) {
                    drawLine(Color(0xFF1B2345), Offset(i * cellW, 0f), Offset(i * cellW, size.height), 1f)
                    drawLine(Color(0xFF1B2345), Offset(0f, i * cellH), Offset(size.width, i * cellH), 1f)
                }
                // Walls
                walls.forEach { w ->
                    drawRoundRect(
                        color = Color(0xFF3E4C80),
                        topLeft = Offset(w.x * cellW + 2f, w.y * cellH + 2f),
                        size = Size(cellW - 4f, cellH - 4f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
                // Food
                val fCenter = Offset((food.x + 0.5f) * cellW, (food.y + 0.5f) * cellH)
                drawCircle(
                    color = if (isGolden) NeonGold else NeonCoral,
                    radius = cellW * 0.4f,
                    center = fCenter
                )
                // Snake
                snake.forEachIndexed { idx, c ->
                    val isHead = idx == 0
                    drawRoundRect(
                        color = if (isHead) NeonCyan else NeonEmerald.copy(alpha = (1f - idx * 0.03f).coerceAtLeast(0.45f)),
                        topLeft = Offset(c.x * cellW + 2f, c.y * cellH + 2f),
                        size = Size(cellW - 4f, cellH - 4f),
                        cornerRadius = CornerRadius(if (isHead) 10f else 6f, if (isHead) 10f else 6f)
                    )
                }
            }

            if (gameOver) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MidnightBg.copy(alpha = 0.78f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "انتهت الجولة!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = NeonCoral,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "النتيجة: $score نقطة",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Tactile D-Pad Controls
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledIconButton(
                onClick = { requestDir(Dir.UP) },
                modifier = Modifier.size(56.dp).testTag("snake_up"),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = SurfaceElevated, contentColor = NeonCyan)
            ) {
                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "أعلى", modifier = Modifier.size(32.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(52.dp)) {
                FilledIconButton(
                    onClick = { requestDir(Dir.RIGHT) }, // RTL visual right
                    modifier = Modifier.size(56.dp).testTag("snake_right"),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = SurfaceElevated, contentColor = NeonCyan)
                ) {
                    Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = "يمين", modifier = Modifier.size(32.dp))
                }
                FilledIconButton(
                    onClick = { requestDir(Dir.LEFT) }, // RTL visual left
                    modifier = Modifier.size(56.dp).testTag("snake_left"),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = SurfaceElevated, contentColor = NeonCyan)
                ) {
                    Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = "يسار", modifier = Modifier.size(32.dp))
                }
            }
            FilledIconButton(
                onClick = { requestDir(Dir.DOWN) },
                modifier = Modifier.size(56.dp).testTag("snake_down"),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = SurfaceElevated, contentColor = NeonCyan)
            ) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "أسفل", modifier = Modifier.size(32.dp))
            }
        }
    }
}
