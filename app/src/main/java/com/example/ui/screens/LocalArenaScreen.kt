package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.data.GameItem
import com.example.data.OfflineProgress
import com.example.ui.components.GameRowCard
import com.example.ui.components.LocalArtworkImage
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextSecondary

@Composable
fun LocalArenaScreen(
    progress: OfflineProgress,
    onPlayGame: (GameItem) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.5.dp, NeonCoral.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
            ) {
                LocalArtworkImage(
                    resId = R.drawable.img_mode_local_1798474669318,
                    contentDescription = "تحدي نفس الهاتف لشخصين",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(MidnightBg.copy(alpha = 0.15f), MidnightBg.copy(alpha = 0.9f))
                            )
                        )
                )
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                    Text("مواجهة على نفس الهاتف", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text(
                        "شاشة مقسومة وتبادل أدوار — بدون نت وبدون جهاز ثانٍ!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
        item {
            Text(
                "50 تحدياً وجولة جاهزة لشخصين",
                style = MaterialTheme.typography.titleMedium,
                color = NeonCyan
            )
        }
        items(GameCatalog.localTwoPlayerGames, key = { it.id }) { game ->
            GameRowCard(
                game = game,
                bestScore = progress.highScores[game.id] ?: 0,
                stars = progress.stars[game.id] ?: 0,
                isFavorite = game.id in progress.favorites,
                onPlay = { onPlayGame(game) },
                onToggleFavorite = { onToggleFavorite(game.id) }
            )
        }
    }
}
