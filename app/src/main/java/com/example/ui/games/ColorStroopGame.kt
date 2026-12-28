package com.example.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class NamedColor(val nameAr: String, val color: Color)

@Composable
fun ColorStroopGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val colors = remember {
        listOf(
            NamedColor("أزرق", NeonCyan),
            NamedColor("أحمر", NeonCoral),
            NamedColor("أخضر", NeonEmerald),
            NamedColor("أصفر", NeonGold),
            NamedColor("بنفسجي", NeonViolet)
        )
    }

    var round by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var score by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var timeLeft by remember(game.id, resetToken) { mutableIntStateOf(25) }
    var finished by remember(game.id, resetToken) { mutableStateOf(false) }

    val (wordIdx, inkIdx) = remember(game.id, resetToken, round) {
        val rng = Random(game.seed * 19 + round * 13)
        val w = rng.nextInt(colors.size)
        var ink = rng.nextInt(colors.size)
        if (ink == w && rng.nextInt(3) != 0) ink = (ink + 1) % colors.size
        w to ink
    }

    LaunchedEffect(game.id, resetToken) {
        onScoreChange(0)
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }
        finished = true
        val stars = when {
            score >= 120 -> 3
            score >= 60 -> 2
            score >= 20 -> 1
            else -> 0
        }
        onGameFinished(score, stars)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("اختر لون الحبر وليس الكلمة!", style = MaterialTheme.typography.titleLarge, color = NeonGold)
        Spacer(modifier = Modifier.height(6.dp))
        Text("الوقت المتبقي: ${timeLeft}ث", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
        Spacer(modifier = Modifier.height(26.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceDark)
                .border(2.dp, SurfaceCardBorder, RoundedCornerShape(24.dp))
                .padding(vertical = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (finished) "النتيجة: $score" else colors[wordIdx].nameAr,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                color = if (finished) NeonGold else colors[inkIdx].color
            )
        }
        Spacer(modifier = Modifier.height(24.dp))

        if (!finished) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                colors.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { named ->
                            Button(
                                onClick = {
                                    val chosenIdx = colors.indexOf(named)
                                    score = if (chosenIdx == inkIdx) score + 15 else (score - 5).coerceAtLeast(0)
                                    onScoreChange(score)
                                    round++
                                },
                                modifier = Modifier.weight(1f).height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = named.color,
                                    contentColor = MidnightBg
                                )
                            ) {
                                Text(named.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
