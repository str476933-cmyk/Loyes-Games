package com.example.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameItem
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class StarTarget(
    val id: Int,
    val xFrac: Float,
    val yFrac: Float,
    val kind: Int // 0 = star, 1 = golden, 2 = bomb
)

@Composable
fun StarCatcherGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val totalSeconds = 30
    val spawnInterval = (820L - game.speedLevel * 100L).coerceIn(320L, 760L)
    var timeLeft by remember(game.id, resetToken) { mutableIntStateOf(totalSeconds) }
    var score by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var combo by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var finished by remember(game.id, resetToken) { mutableStateOf(false) }
    var nextId by remember(game.id, resetToken) { mutableIntStateOf(1) }
    val targets = remember(game.id, resetToken) { mutableStateListOf<StarTarget>() }

    LaunchedEffect(game.id, resetToken) {
        onScoreChange(0)
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }
        finished = true
        val stars = when {
            score >= game.targetValue -> 3
            score >= game.targetValue * 2 / 3 -> 2
            score >= 40 -> 1
            else -> 0
        }
        onGameFinished(score, stars)
    }

    LaunchedEffect(game.id, resetToken, finished) {
        val rng = Random(game.seed + resetToken)
        while (!finished) {
            val roll = rng.nextInt(10)
            val kind = when {
                roll < 2 -> 2 // bomb
                roll == 2 -> 1 // golden
                else -> 0
            }
            targets.add(
                StarTarget(
                    id = nextId++,
                    xFrac = rng.nextFloat().coerceIn(0.08f, 0.84f),
                    yFrac = rng.nextFloat().coerceIn(0.08f, 0.84f),
                    kind = kind
                )
            )
            if (targets.size > 6) targets.removeAt(0)
            delay(spawnInterval)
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("الوقت: ${timeLeft}ث", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
            Text("سلسلة: ×${combo.coerceAtLeast(1)}", style = MaterialTheme.typography.titleMedium, color = NeonGold)
            Text("الهدف: ${game.targetValue}", style = MaterialTheme.typography.titleMedium, color = NeonCoral)
        }
        LinearProgressIndicator(
            progress = { timeLeft / totalSeconds.toFloat() },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
            color = if (timeLeft <= 8) NeonCoral else NeonCyan,
            trackColor = SurfaceDark
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceDark)
                .border(2.dp, SurfaceCardBorder, RoundedCornerShape(24.dp))
        ) {
            val w = maxWidth
            val h = maxHeight

            targets.forEach { t ->
                val bgColor = when (t.kind) {
                    1 -> NeonGold
                    2 -> NeonCoral
                    else -> NeonCyan
                }
                val icon = when (t.kind) {
                    1 -> Icons.Rounded.AutoAwesome
                    2 -> Icons.Rounded.LocalFireDepartment
                    else -> Icons.Rounded.Star
                }
                Box(
                    modifier = Modifier
                        .offset(x = (w - 64.dp) * t.xFrac, y = (h - 64.dp) * t.yFrac)
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(bgColor.copy(alpha = 0.22f))
                        .border(2.dp, bgColor, CircleShape)
                        .clickable(enabled = !finished) {
                            targets.remove(t)
                            when (t.kind) {
                                2 -> {
                                    combo = 0
                                    score = (score - 20).coerceAtLeast(0)
                                }
                                1 -> {
                                    combo++
                                    score += 30 + combo * 2
                                }
                                else -> {
                                    combo++
                                    score += 10 + combo
                                }
                            }
                            onScoreChange(score)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = if (t.kind == 2) "قنبلة" else "نجمة",
                        tint = bgColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            if (finished) {
                Box(
                    modifier = Modifier.fillMaxSize().background(MidnightBg.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("انتهى الوقت!", style = MaterialTheme.typography.headlineMedium, color = NeonGold, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("جمعت $score نقطة", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    }
                }
            }
        }
    }
}
