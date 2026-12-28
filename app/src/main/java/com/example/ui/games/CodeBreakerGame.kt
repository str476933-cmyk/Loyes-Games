package com.example.ui.games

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.GameItem
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import kotlin.random.Random

private data class CodeAttempt(val guess: List<Int>, val exact: Int, val partial: Int)

@Composable
fun CodeBreakerGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val len = game.gridSize.coerceIn(3, 4)
    val maxTries = game.speedLevel.coerceIn(7, 10)
    val palette = remember { listOf(NeonCyan, NeonCoral, NeonEmerald, NeonGold, NeonViolet, NeonPink) }

    val secret = remember(game.id, resetToken) {
        val rng = Random(game.seed + resetToken)
        List(len) { rng.nextInt(palette.size) }
    }
    var current by remember(game.id, resetToken) { mutableStateOf(List(len) { 0 }) }
    val attempts = remember(game.id, resetToken) { mutableStateListOf<CodeAttempt>() }
    var status by remember(game.id, resetToken) { mutableStateOf("PLAY") } // PLAY, WIN, LOSE

    fun submit() {
        if (status != "PLAY") return
        val exact = secret.indices.count { secret[it] == current[it] }
        val secretLeft = secret.filterIndexed { i, _ -> secret[i] != current[i] }.toMutableList()
        val guessLeft = current.filterIndexed { i, _ -> secret[i] != current[i] }
        var partial = 0
        for (g in guessLeft) {
            if (secretLeft.remove(g)) partial++
        }
        attempts.add(0, CodeAttempt(current, exact, partial))
        if (exact == len) {
            status = "WIN"
            val score = (260 - attempts.size * 20).coerceAtLeast(60)
            onScoreChange(score)
            val stars = if (attempts.size <= 4) 3 else if (attempts.size <= 7) 2 else 1
            onGameFinished(score, stars)
        } else if (attempts.size >= maxTries) {
            status = "LOSE"
            onScoreChange(20)
            onGameFinished(20, 0)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("المحاولات: ${attempts.size} / $maxTries", style = MaterialTheme.typography.titleMedium, color = NeonGold)
            Text("أخضر: مكان صحيح • أصفر: لون صحيح", style = MaterialTheme.typography.labelMedium, color = NeonEmerald)
        }

        // Current selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceDark)
                .border(2.dp, SurfaceCardBorder, RoundedCornerShape(20.dp))
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            current.forEachIndexed { idx, colorIdx ->
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(palette[colorIdx])
                        .border(3.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                        .clickable(enabled = status == "PLAY") {
                            val next = current.toMutableList()
                            next[idx] = (colorIdx + 1) % palette.size
                            current = next
                        }
                )
            }
        }

        Button(
            onClick = { submit() },
            enabled = status == "PLAY",
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MidnightBg)
        ) {
            Text(
                text = when (status) {
                    "WIN" -> "مذهل! كسرت الشفرة السرية!"
                    "LOSE" -> "انتهت المحاولات!"
                    else -> "تحقق من الشفرة"
                },
                style = MaterialTheme.typography.titleMedium
            )
        }

        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(attempts) { _, a ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceDark)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        a.guess.forEach { cIdx ->
                            Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(palette[cIdx]))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("✓ ${a.exact}", color = NeonEmerald, style = MaterialTheme.typography.titleSmall)
                        Text("● ${a.partial}", color = NeonGold, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
}
