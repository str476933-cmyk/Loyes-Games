package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppTab
import com.example.data.GameCatalog
import com.example.data.GameCategory
import com.example.data.GameItem
import com.example.data.OfflineProgress
import com.example.ui.components.GameRowCard
import com.example.ui.components.LocalArtworkImage
import com.example.ui.components.ModeBannerCard
import com.example.ui.components.StatMiniCard
import com.example.ui.components.categoryIcon
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    progress: OfflineProgress,
    onNavigateTab: (AppTab) -> Unit,
    onOpenCategory: (GameCategory) -> Unit,
    onPlayGame: (GameItem) -> Unit,
    onPlayRandom: () -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    val recentGames = progress.recentIds.mapNotNull { id ->
        GameCatalog.allGames.firstOrNull { it.id == id }
    }.take(4)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Arcade Showcase
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.5.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
            ) {
                LocalArtworkImage(
                    resId = R.drawable.img_hero_arcade_1798474667308,
                    contentDescription = "عالم الألعاب",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(MidnightBg.copy(alpha = 0.92f), MidnightBg.copy(alpha = 0.3f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = NeonEmerald.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonEmerald)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${GameCatalog.allGames.size} لعبة بدون نت",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "عالم الألعاب",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Text(
                        text = "أكشن، ذكاء، ألغاز، وتحدي الأصدقاء",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Button(
                        onClick = onPlayRandom,
                        modifier = Modifier.height(48.dp).testTag("random_play_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MidnightBg)
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("العب لعبة عشوائية", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Quick Stats Strip
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMiniCard("إجمالي الألعاب", "${GameCatalog.allGames.size}", NeonCyan, Modifier.weight(1f))
                StatMiniCard("نقاطك", "${progress.totalScore}", NeonGold, Modifier.weight(1f))
                StatMiniCard("المفضلة", "${progress.favorites.size}", NeonCoral, Modifier.weight(1f))
            }
        }

        // Play Modes Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("أوضاع اللعب", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                ModeBannerCard(
                    title = "ألعاب بدون نت",
                    subtitle = "أكثر من 1000 تحدي ومستوى جاهز دائماً",
                    badge = "أوفلاين +1000",
                    accent = NeonEmerald,
                    imageRes = R.drawable.img_mode_offline_1798474666266,
                    onClick = { onNavigateTab(AppTab.LIBRARY) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "mode_offline_card"
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModeBannerCard(
                        title = "نفس الهاتف",
                        subtitle = "لاعبان على شاشة واحدة",
                        badge = "2P محلي",
                        accent = NeonCoral,
                        imageRes = R.drawable.img_mode_local_1798474669318,
                        onClick = { onNavigateTab(AppTab.LOCAL_2P) },
                        modifier = Modifier.weight(1f),
                        testTag = "mode_local_card"
                    )
                    ModeBannerCard(
                        title = "أون لاين",
                        subtitle = "غرفة مباشرة مع صديقك",
                        badge = "مباشر",
                        accent = NeonViolet,
                        imageRes = R.drawable.img_mode_online_1798474666780,
                        onClick = { onNavigateTab(AppTab.ONLINE) },
                        modifier = Modifier.weight(1f),
                        testTag = "mode_online_card"
                    )
                }
            }
        }

        // Categories Horizontal Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("التصنيفات", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(GameCategory.entries) { cat ->
                        Column(
                            modifier = Modifier
                                .width(136.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(SurfaceDark)
                                .border(1.5.dp, cat.accent.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                                .clickable { onOpenCategory(cat) }
                                .padding(14.dp)
                                .testTag("category_card_${cat.name}"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(cat.accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(categoryIcon(cat), contentDescription = cat.titleAr, tint = cat.accent)
                            }
                            Text(cat.titleAr, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1)
                            Text(
                                "${GameCatalog.countByCategory(cat)} لعبة",
                                style = MaterialTheme.typography.labelSmall,
                                color = cat.accent
                            )
                        }
                    }
                }
            }
        }

        // Recently Played
        if (recentGames.isNotEmpty()) {
            item {
                Text("تابِع اللعب", style = MaterialTheme.typography.headlineSmall, color = Color.White)
            }
            items(recentGames, key = { "recent_${it.id}" }) { game ->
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

        // Featured Picks
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ألعاب مختارة لك", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                Text(
                    text = "عرض الكل",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCyan,
                    modifier = Modifier.clickable { onNavigateTab(AppTab.LIBRARY) }.padding(8.dp)
                )
            }
        }
        items(GameCatalog.featuredGames, key = { "feat_${it.id}" }) { game ->
            GameRowCard(
                game = game,
                bestScore = progress.highScores[game.id] ?: 0,
                stars = progress.stars[game.id] ?: 0,
                isFavorite = game.id in progress.favorites,
                onPlay = { onPlayGame(game) },
                onToggleFavorite = { onToggleFavorite(game.id) }
            )
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
