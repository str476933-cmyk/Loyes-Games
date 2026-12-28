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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class MathQuestion(
    val text: String,
    val answer: Int,
    val options: List<Int>
)

private fun generateQuestion(seed: Int, opMode: Int, round: Int): MathQuestion {
    val rng = Random(seed * 31 + round * 17)
    val op = if (opMode == 4) 1 + rng.nextInt(3) else opMode.coerceIn(1, 3)
    val maxNum = 10 + (round * 2).coerceAtMost(25)
    val a = rng.nextInt(2, maxNum)
    val b = rng.nextInt(2, if (op == 3) 12 else maxNum)
    val (sym, ans) = when (op) {
        1 -> "+" to (a + b)
        2 -> if (a >= b) "-" to (a - b) else "-" to (b - a)
        else -> "×" to (a * b)
    }
    val text = if (op == 2 && a < b) "$b $sym $a" else "$a $sym $b"
    val opts = mutableSetOf(ans)
    while (opts.size < 4) {
        val delta = rng.nextInt(-8, 9)
        if (delta != 0 && ans + delta >= 0) opts.add(ans + delta)
    }
    return MathQuestion(text = "$text = ?", answer = ans, options = opts.shuffled(rng))
}

@Composable
fun SpeedMathGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    if (game.twoPlayer) {
        SpeedMathTwoPlayer(game, resetToken, onScoreChange, onGameFinished)
        return
    }

    var round by remember(game.id, resetToken) { mutableIntStateOf(1) }
    var score by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var timeLeft by remember(game.id, resetToken) { mutableIntStateOf(30) }
    var finished by remember(game.id, resetToken) { mutableStateOf(false) }
    var streak by remember(game.id, resetToken) { mutableIntStateOf(0) }

    val q = remember(game.id, resetToken, round) {
        generateQuestion(game.seed + resetToken, game.speedLevel, round)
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
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("الوقت: ${timeLeft}ث", style = MaterialTheme.typography.titleMedium, color = if (timeLeft <= 7) NeonCoral else NeonCyan)
            Text("سلسلة: $streak", style = MaterialTheme.typography.titleMedium, color = NeonGold)
        }
        Spacer(modifier = Modifier.height(28.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceDark)
                .border(2.dp, SurfaceCardBorder, RoundedCornerShape(24.dp))
                .padding(vertical = 44.dp),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = if (finished) "النتيجة: $score" else q.text,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (finished) NeonGold else Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        if (!finished) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                q.options.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { opt ->
                            Button(
                                onClick = {
                                    if (opt == q.answer) {
                                        streak++
                                        score += 10 + streak * 2
                                    } else {
                                        streak = 0
                                        score = (score - 5).coerceAtLeast(0)
                                    }
                                    onScoreChange(score)
                                    round++
                                },
                                modifier = Modifier.weight(1f).height(64.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = NeonCyan)
                            ) {
                                Text(
                                    text = "$opt",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedMathTwoPlayer(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val target = game.targetValue.coerceIn(5, 10)
    var round by remember(game.id, resetToken) { mutableIntStateOf(1) }
    var p1Score by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var p2Score by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var winner by remember(game.id, resetToken) { mutableIntStateOf(0) }

    val q = remember(game.id, resetToken, round) {
        generateQuestion(game.seed + resetToken, game.speedLevel, round)
    }

    fun answer(player: Int, value: Int) {
        if (winner != 0) return
        if (value == q.answer) {
            if (player == 1) p1Score++ else p2Score++
            onScoreChange(maxOf(p1Score, p2Score) * 20)
            if (p1Score >= target) { winner = 1; onGameFinished(p1Score * 20, 3) }
            else if (p2Score >= target) { winner = 2; onGameFinished(p2Score * 20, 3) }
            else round++
        } else {
            if (player == 1) p1Score = (p1Score - 1).coerceAtLeast(0)
            else p2Score = (p2Score - 1).coerceAtLeast(0)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Player 2 (Top, rotated 180 deg)
        PlayerMathHalf(
            modifier = Modifier.weight(1f).rotate(180f),
            label = "اللاعب 2",
            score = p2Score,
            target = target,
            accent = NeonCoral,
            question = q,
            finishedText = if (winner == 2) "فزت!" else if (winner == 1) "خسرت" else null,
            onAnswer = { answer(2, it) }
        )
        // Player 1 (Bottom)
        PlayerMathHalf(
            modifier = Modifier.weight(1f),
            label = "اللاعب 1",
            score = p1Score,
            target = target,
            accent = NeonCyan,
            question = q,
            finishedText = if (winner == 1) "فزت!" else if (winner == 2) "خسرت" else null,
            onAnswer = { answer(1, it) }
        )
    }
}

@Composable
private fun PlayerMathHalf(
    modifier: Modifier,
    label: String,
    score: Int,
    target: Int,
    accent: Color,
    question: MathQuestion,
    finishedText: String?,
    onAnswer: (Int) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(SurfaceDark)
            .border(2.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = accent)
            Text("$score / $target", style = MaterialTheme.typography.titleMedium, color = NeonGold)
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = finishedText ?: question.text,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = if (finishedText != null) accent else Color.White
            )
        }
        if (finishedText == null) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                question.options.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { opt ->
                            Button(
                                onClick = { onAnswer(opt) },
                                modifier = Modifier.weight(1f).height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = 0.2f), contentColor = accent),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("$opt", fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
