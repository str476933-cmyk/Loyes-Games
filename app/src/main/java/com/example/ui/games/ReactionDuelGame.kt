package com.example.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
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
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceDark
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun ReactionDuelGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    if (game.twoPlayer) {
        ReactionTwoPlayer(game, resetToken, onScoreChange, onGameFinished)
        return
    }

    var phase by remember(game.id, resetToken) { mutableStateOf("WAIT") } // WAIT, GO, DONE, EARLY
    var startMs by remember(game.id, resetToken) { mutableLongStateOf(0L) }
    var reactionMs by remember(game.id, resetToken) { mutableLongStateOf(0L) }
    var roundKey by remember(game.id, resetToken) { mutableIntStateOf(0) }

    LaunchedEffect(game.id, resetToken, roundKey) {
        phase = "WAIT"
        val waitMs = Random(game.seed + roundKey * 37 + resetToken).nextLong(1400L, 3800L)
        delay(waitMs)
        if (phase == "WAIT") {
            startMs = System.currentTimeMillis()
            phase = "GO"
        }
    }

    val bgColor = when (phase) {
        "GO" -> NeonEmerald
        "EARLY" -> NeonCoral
        "DONE" -> NeonCyan.copy(alpha = 0.25f)
        else -> SurfaceDark
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(bgColor)
            .border(3.dp, if (phase == "GO") Color.White else NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(28.dp))
            .clickable {
                when (phase) {
                    "WAIT" -> phase = "EARLY"
                    "GO" -> {
                        val ms = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
                        reactionMs = ms
                        phase = "DONE"
                        val score = (600 - ms.toInt()).coerceIn(20, 500)
                        onScoreChange(score)
                        val stars = if (ms <= 260) 3 else if (ms <= 380) 2 else 1
                        onGameFinished(score, stars)
                    }
                    else -> roundKey++
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = when (phase) {
                    "WAIT" -> "استعد...\nانتظر اللون الأخضر"
                    "GO" -> "انقر الآن!"
                    "EARLY" -> "مبكراً جداً! انقر للمحاولة مجدداً"
                    else -> "$reactionMs ms"
                },
                fontFamily = if (phase == "DONE") SpaceGroteskFontFamily else MaterialTheme.typography.headlineMedium.fontFamily,
                fontSize = if (phase == "DONE") 48.sp else 28.sp,
                fontWeight = FontWeight.Bold,
                color = if (phase == "GO" || phase == "EARLY") MidnightBg else Color.White
            )
            if (phase == "DONE") {
                Spacer(modifier = Modifier.height(10.dp))
                Text("انقر لإعادة الاختبار", style = MaterialTheme.typography.titleMedium, color = NeonGold)
            }
        }
    }
}

@Composable
private fun ReactionTwoPlayer(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val target = game.targetValue.coerceIn(3, 7)
    var p1Score by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var p2Score by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var round by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var isGreen by remember(game.id, resetToken) { mutableStateOf(false) }
    var roundMsg by remember(game.id, resetToken) { mutableStateOf("انتظر الوميض الأخضر!") }
    var locked by remember(game.id, resetToken) { mutableStateOf(false) }
    var finished by remember(game.id, resetToken) { mutableStateOf(false) }

    LaunchedEffect(game.id, resetToken, round, finished) {
        if (finished) return@LaunchedEffect
        isGreen = false
        locked = false
        roundMsg = "استعد..."
        delay(Random(game.seed + round * 41 + resetToken).nextLong(1400L, 3800L))
        if (!locked && !finished) {
            isGreen = true
            roundMsg = "انقر الآن!"
        }
    }

    fun tap(player: Int) {
        if (finished || locked) return
        locked = true
        if (isGreen) {
            if (player == 1) p1Score++ else p2Score++
            roundMsg = "نقطة للاعب $player!"
        } else {
            if (player == 1) p2Score++ else p1Score++
            roundMsg = "انطلق اللاعب $player مبكراً!"
        }
        onScoreChange(maxOf(p1Score, p2Score) * 25)
        if (p1Score >= target || p2Score >= target) {
            finished = true
            onGameFinished(maxOf(p1Score, p2Score) * 25, 3)
        } else {
            round++
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .rotate(180f)
                .clip(RoundedCornerShape(24.dp))
                .background(if (isGreen) NeonEmerald else NeonCoral.copy(alpha = 0.25f))
                .border(2.dp, NeonCoral, RoundedCornerShape(24.dp))
                .clickable { tap(2) },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("اللاعب 2 — $p2Score / $target", style = MaterialTheme.typography.titleLarge, color = if (isGreen) MidnightBg else NeonCoral)
                Spacer(modifier = Modifier.height(6.dp))
                Text(roundMsg, style = MaterialTheme.typography.headlineSmall, color = if (isGreen) MidnightBg else Color.White)
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(if (isGreen) NeonEmerald else NeonCyan.copy(alpha = 0.25f))
                .border(2.dp, NeonCyan, RoundedCornerShape(24.dp))
                .clickable { tap(1) },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("اللاعب 1 — $p1Score / $target", style = MaterialTheme.typography.titleLarge, color = if (isGreen) MidnightBg else NeonCyan)
                Spacer(modifier = Modifier.height(6.dp))
                Text(roundMsg, style = MaterialTheme.typography.headlineSmall, color = if (isGreen) MidnightBg else Color.White)
            }
        }
    }
}
