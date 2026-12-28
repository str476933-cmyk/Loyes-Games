package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import kotlin.random.Random

private data class FallingObj(
    val lane: Int,
    var y: Float,
    val isGem: Boolean
)

@Composable
fun MeteorDodgeGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val lanes = game.gridSize.coerceIn(3, 4)
    val speed = 0.022f + game.speedLevel * 0.005f

    var playerLane by remember(game.id, resetToken) { mutableIntStateOf(lanes / 2) }
    val objs = remember(game.id, resetToken) { mutableStateListOf<FallingObj>() }
    var score by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var shield by remember(game.id, resetToken) { mutableIntStateOf(1) }
    var gameOver by remember(game.id, resetToken) { mutableStateOf(false) }
    var tick by remember(game.id, resetToken) { mutableIntStateOf(0) }

    LaunchedEffect(game.id, resetToken, gameOver) {
        if (gameOver) return@LaunchedEffect
        onScoreChange(0)
        val rng = Random(game.seed + resetToken)
        while (!gameOver) {
            delay(32L)
            tick++
            if (tick % (18 - game.speedLevel.coerceAtMost(8)) == 0) {
                val lane = rng.nextInt(lanes)
                objs.add(FallingObj(lane = lane, y = -0.05f, isGem = rng.nextInt(4) == 0))
            }
            var hitMeteor = false
            val iter = objs.listIterator()
            while (iter.hasNext()) {
                val o = iter.next()
                val nextY = o.y + speed
                if (nextY in 0.78f..0.93f && o.lane == playerLane) {
                    if (o.isGem) {
                        score += 20
                        onScoreChange(score)
                    } else if (shield > 0) {
                        shield--
                    } else {
                        hitMeteor = true
                    }
                    iter.remove()
                } else if (nextY > 1.05f) {
                    if (!o.isGem) {
                        score += 5
                        onScoreChange(score)
                    }
                    iter.remove()
                } else {
                    iter.set(o.copy(y = nextY))
                }
            }
            if (hitMeteor) {
                gameOver = true
                val stars = when {
                    score >= game.targetValue -> 3
                    score >= game.targetValue / 2 -> 2
                    score >= 25 -> 1
                    else -> 0
                }
                onGameFinished(score, stars)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("الدروع: $shield", style = MaterialTheme.typography.titleMedium, color = NeonEmerald)
            Text("الهدف: ${game.targetValue}", style = MaterialTheme.typography.titleMedium, color = NeonGold)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(SurfaceDark)
                .border(2.dp, if (gameOver) NeonCoral else SurfaceCardBorder, RoundedCornerShape(22.dp))
        ) {
            // Direct tap zones for lanes
            Row(modifier = Modifier.fillMaxSize()) {
                for (lane in 0 until lanes) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable(enabled = !gameOver) { playerLane = lane }
                    )
                }
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val laneW = size.width / lanes
                for (i in 1 until lanes) {
                    drawLine(Color(0xFF202B54), Offset(i * laneW, 0f), Offset(i * laneW, size.height), 3f)
                }
                // Falling objects
                objs.forEach { o ->
                    val cx = (o.lane + 0.5f) * laneW
                    val cy = o.y * size.height
                    if (o.isGem) {
                        drawCircle(NeonGold, radius = laneW * 0.2f, center = Offset(cx, cy))
                    } else {
                        drawCircle(NeonCoral, radius = laneW * 0.28f, center = Offset(cx, cy))
                        drawCircle(Color(0xFFFFB4A2), radius = laneW * 0.14f, center = Offset(cx - 6f, cy - 6f))
                    }
                }
                // Player spaceship
                val px = (playerLane + 0.5f) * laneW
                val py = size.height * 0.86f
                val ship = Path().apply {
                    moveTo(px, py - 34f)
                    lineTo(px - 28f, py + 24f)
                    lineTo(px + 28f, py + 24f)
                    close()
                }
                drawPath(ship, color = NeonCyan)
                if (shield > 0) {
                    drawCircle(
                        color = NeonEmerald.copy(alpha = 0.25f),
                        radius = 44f,
                        center = Offset(px, py)
                    )
                }
            }

            if (gameOver) {
                Box(
                    modifier = Modifier.fillMaxSize().background(MidnightBg.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("اصطدمت بالنيزك!", style = MaterialTheme.typography.headlineMedium, color = NeonCoral)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("النتيجة: $score نقطة", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { playerLane = (playerLane - 1).coerceAtLeast(0) },
                modifier = Modifier.weight(1f).height(52.dp),
                enabled = !gameOver,
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = NeonCyan),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("تحرك يميناً", style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = { playerLane = (playerLane + 1).coerceAtMost(lanes - 1) },
                modifier = Modifier.weight(1f).height(52.dp),
                enabled = !gameOver,
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = NeonCyan),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("تحرك يساراً", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
