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
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.SurfaceCardBorder
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun SimonPatternGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val pads = remember { listOf(NeonCyan, NeonCoral, NeonEmerald, NeonGold) }
    val speed = (520L - game.speedLevel * 65L).coerceIn(260L, 480L)
    val maxRounds = game.targetValue.coerceIn(5, 12)

    val fullSequence = remember(game.id, resetToken) {
        val rng = Random(game.seed + resetToken)
        List(maxRounds) { rng.nextInt(4) }
    }

    var level by remember(game.id, resetToken) { mutableIntStateOf(1) }
    var inputIndex by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var showing by remember(game.id, resetToken) { mutableStateOf(true) }
    var activePad by remember(game.id, resetToken) { mutableIntStateOf(-1) }
    var state by remember(game.id, resetToken) { mutableStateOf("SHOW") } // SHOW, INPUT, WIN, LOSE

    LaunchedEffect(level, resetToken) {
        if (state == "WIN" || state == "LOSE") return@LaunchedEffect
        showing = true
        state = "SHOW"
        delay(450L)
        for (i in 0 until level) {
            activePad = fullSequence[i]
            delay(speed)
            activePad = -1
            delay(180L)
        }
        showing = false
        state = "INPUT"
        inputIndex = 0
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val label = when (state) {
            "SHOW" -> "راقب التسلسل جيداً..."
            "INPUT" -> "دورك! كرر التسلسل (${inputIndex + 1} / $level)"
            "WIN" -> "ذاكرة فولاذية! أكملت جميع المراحل!"
            else -> "خطأ! وصلت للمستوى $level"
        }
        Text(
            text = label,
            style = MaterialTheme.typography.headlineSmall,
            color = if (state == "LOSE") NeonCoral else if (state == "WIN") NeonEmerald else NeonCyan
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("المرحلة $level من $maxRounds", style = MaterialTheme.typography.titleMedium, color = NeonGold)
        Spacer(modifier = Modifier.height(26.dp))

        Column(
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            for (r in 0..1) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    for (c in 0..1) {
                        val idx = r * 2 + c
                        val isLit = activePad == idx
                        val base = pads[idx]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(28.dp))
                                .background(if (isLit) base else base.copy(alpha = 0.25f))
                                .border(
                                    width = if (isLit) 4.dp else 2.dp,
                                    color = if (isLit) Color.White else base.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(28.dp)
                                )
                                .clickable(enabled = !showing && state == "INPUT") {
                                    if (idx == fullSequence[inputIndex]) {
                                        inputIndex++
                                        if (inputIndex == level) {
                                            val score = level * 25
                                            onScoreChange(score)
                                            if (level >= maxRounds) {
                                                state = "WIN"
                                                onGameFinished(score, 3)
                                            } else {
                                                level++
                                            }
                                        }
                                    } else {
                                        state = "LOSE"
                                        val score = (level - 1) * 25
                                        onGameFinished(score, if (level >= 4) 2 else if (level >= 2) 1 else 0)
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}
