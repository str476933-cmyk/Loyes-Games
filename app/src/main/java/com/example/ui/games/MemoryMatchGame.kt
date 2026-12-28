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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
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
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonSky
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun MemoryMatchGame(
    game: GameItem,
    resetToken: Int,
    onScoreChange: (Int) -> Unit,
    onGameFinished: (Int, Int) -> Unit
) {
    val palette = listOf(
        Icons.Rounded.Star to NeonGold,
        Icons.Rounded.Bolt to NeonCyan,
        Icons.Rounded.Favorite to NeonPink,
        Icons.Rounded.RocketLaunch to NeonCoral,
        Icons.Rounded.Diamond to NeonSky,
        Icons.Rounded.AutoAwesome to NeonViolet,
        Icons.Rounded.LocalFireDepartment to NeonCoral,
        Icons.Rounded.MusicNote to NeonEmerald
    )

    val deck = remember(game.id, resetToken) {
        val pairs = (0 until 8) + (0 until 8)
        pairs.shuffled(Random(game.seed + resetToken))
    }

    var revealed by remember(game.id, resetToken) { mutableStateOf(emptySet<Int>()) }
    var matched by remember(game.id, resetToken) { mutableStateOf(emptySet<Int>()) }
    var moves by remember(game.id, resetToken) { mutableIntStateOf(0) }
    var locking by remember(game.id, resetToken) { mutableStateOf(false) }

    LaunchedEffect(revealed) {
        if (revealed.size == 2) {
            locking = true
            val list = revealed.toList()
            moves++
            if (deck[list[0]] == deck[list[1]]) {
                matched = matched + list
                val pts = (matched.size / 2) * 35
                onScoreChange(pts)
                revealed = emptySet()
                locking = false
                if (matched.size == deck.size) {
                    val bonus = (30 - moves).coerceAtLeast(0) * 10
                    val finalScore = pts + bonus
                    onScoreChange(finalScore)
                    val stars = if (moves <= 14) 3 else if (moves <= 20) 2 else 1
                    onGameFinished(finalScore, stars)
                }
            } else {
                delay(620L)
                revealed = emptySet()
                locking = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("المحاولات: $moves", style = MaterialTheme.typography.titleMedium, color = NeonGold)
            Text("الأزواج: ${matched.size / 2} / 8", style = MaterialTheme.typography.titleMedium, color = NeonEmerald)
        }
        Spacer(modifier = Modifier.height(18.dp))

        Column(
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (r in 0 until 4) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (c in 0 until 4) {
                        val idx = r * 4 + c
                        val isOpen = idx in revealed || idx in matched
                        val (icon, tint) = palette[deck[idx]]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when {
                                        idx in matched -> tint.copy(alpha = 0.2f)
                                        isOpen -> SurfaceElevated
                                        else -> SurfaceDark
                                    }
                                )
                                .border(
                                    2.dp,
                                    if (isOpen) tint else SurfaceCardBorder,
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable(enabled = !locking && !isOpen) {
                                    revealed = revealed + idx
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isOpen) icon else Icons.Rounded.QuestionMark,
                                contentDescription = if (isOpen) "رمز مكشوف" else "بطاقة مخفية",
                                tint = if (isOpen) tint else Color(0xFF47568C),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
