package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameEngine
import com.example.data.GameItem
import com.example.ui.games.CodeBreakerGame
import com.example.ui.games.ColorStroopGame
import com.example.ui.games.ConnectFourGame
import com.example.ui.games.Game2048
import com.example.ui.games.LightsOutGame
import com.example.ui.games.MemoryMatchGame
import com.example.ui.games.MeteorDodgeGame
import com.example.ui.games.ReactionDuelGame
import com.example.ui.games.SimonPatternGame
import com.example.ui.games.SlidingPuzzleGame
import com.example.ui.games.SnakeGame
import com.example.ui.games.SpeedMathGame
import com.example.ui.games.StarCatcherGame
import com.example.ui.games.TapDuelGame
import com.example.ui.games.TicTacToeGame
import com.example.ui.games.TriviaQuizGame
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonPink
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextSecondary

@Composable
fun GameHostScreen(
    game: GameItem,
    bestScore: Int,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRecordResult: (Int, Int) -> Unit
) {
    BackHandler { onBack() }

    var liveScore by remember(game.id) { mutableIntStateOf(0) }
    var resetToken by remember(game.id) { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBg)
            .statusBarsPadding()
    ) {
        // Top HUD
        Surface(color = SurfaceDark, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("game_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "النقاط: $liveScore",
                            fontFamily = SpaceGroteskFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = NeonGold, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${maxOf(bestScore, liveScore)}",
                                fontFamily = SpaceGroteskFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonGold
                            )
                        }
                    }
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "مفضلة",
                        tint = if (isFavorite) NeonPink else TextSecondary
                    )
                }
                IconButton(
                    onClick = {
                        liveScore = 0
                        resetToken++
                    },
                    modifier = Modifier.testTag("game_restart_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "إعادة", tint = NeonCyan)
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val scoreCallback: (Int) -> Unit = { liveScore = it }
            val finishCallback: (Int, Int) -> Unit = { score, stars ->
                liveScore = score
                onRecordResult(score, stars)
            }
            when (game.engine) {
                GameEngine.SNAKE -> SnakeGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.GAME_2048 -> Game2048(game, resetToken, scoreCallback, finishCallback)
                GameEngine.STAR_CATCHER -> StarCatcherGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.METEOR_DODGE -> MeteorDodgeGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.MEMORY_MATCH -> MemoryMatchGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.SLIDING_PUZZLE -> SlidingPuzzleGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.LIGHTS_OUT -> LightsOutGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.SPEED_MATH -> SpeedMathGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.COLOR_STROOP -> ColorStroopGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.TIC_TAC_TOE -> TicTacToeGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.CONNECT_FOUR -> ConnectFourGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.CODE_BREAKER -> CodeBreakerGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.SIMON_PATTERN -> SimonPatternGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.TRIVIA_QUIZ -> TriviaQuizGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.REACTION_DUEL -> ReactionDuelGame(game, resetToken, scoreCallback, finishCallback)
                GameEngine.TAP_DUEL -> TapDuelGame(game, resetToken, scoreCallback, finishCallback)
            }
        }
    }
}
