package com.example.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameItem
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold

@Composable
fun TapDuelGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val goal = game.targetValue.coerceIn(12, 30)
    var balance by remember(game.id, resetToken) { mutableIntStateOf(0) } // +goal = P1 wins, -goal = P2 wins
    var winner by remember(game.id, resetToken) { mutableStateOf(0) }

    val p2Weight = ((goal - balance).toFloat() / (goal * 2)).coerceIn(0.15f, 0.85f)
    val p1Weight = 1f - p2Weight

    Column(modifier = Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Player 2 Top Zone
        Box(
            modifier = Modifier
                .weight(p2Weight)
                .fillMaxWidth()
                .rotate(180f)
                .clip(RoundedCornerShape(24.dp))
                .background(if (winner == 2) NeonGold else NeonCoral.copy(alpha = 0.28f))
                .border(3.dp, NeonCoral, RoundedCornerShape(24.dp))
                .clickable(enabled = winner == 0) {
                    balance--
                    onScoreChange(kotlin.math.abs(balance) * 10)
                    if (balance <= -goal) {
                        winner = 2
                        onGameFinished(goal * 10, 3)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (winner == 2) "فزت بالمعركة!" else if (winner == 1) "حظ أوفر!" else "انقر بسرعة!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = if (winner == 2) MidnightBg else Color.White
            )
        }

        // Player 1 Bottom Zone
        Box(
            modifier = Modifier
                .weight(p1Weight)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(if (winner == 1) NeonGold else NeonCyan.copy(alpha = 0.28f))
                .border(3.dp, NeonCyan, RoundedCornerShape(24.dp))
                .clickable(enabled = winner == 0) {
                    balance++
                    onScoreChange(kotlin.math.abs(balance) * 10)
                    if (balance >= goal) {
                        winner = 1
                        onGameFinished(goal * 10, 3)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (winner == 1) "فزت بالمعركة!" else if (winner == 2) "حظ أوفر!" else "انقر بسرعة!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = if (winner == 1) MidnightBg else Color.White
            )
        }
    }
}
