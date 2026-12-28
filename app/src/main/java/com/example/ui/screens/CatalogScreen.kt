package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.GameCategory
import com.example.data.GameDifficulty
import com.example.data.GameItem
import com.example.data.OfflineProgress
import com.example.ui.components.GameRowCard
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextSecondary

@Composable
fun CatalogScreen(
    games: List<GameItem>,
    progress: OfflineProgress,
    searchQuery: String,
    selectedCategory: GameCategory?,
    selectedDifficulty: GameDifficulty?,
    favoritesOnly: Boolean,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (GameCategory?) -> Unit,
    onSelectDifficulty: (GameDifficulty?) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onPlayGame: (GameItem) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("مكتبة الألعاب بدون نت", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                Text("${games.size} لعبة", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth().testTag("catalog_search_input"),
                singleLine = true,
                placeholder = { Text("ابحث عن لعبة أو تصنيف...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "بحث") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "مسح البحث")
                        }
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceDark,
                    unfocusedContainerColor = SurfaceDark,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = SurfaceCardBorder
                )
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null && !favoritesOnly,
                        onClick = {
                            onSelectCategory(null)
                            if (favoritesOnly) onToggleFavoritesOnly()
                        },
                        label = { Text("الكل") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyan,
                            selectedLabelColor = MidnightBg
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = onToggleFavoritesOnly,
                        leadingIcon = { Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("المفضلة") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPink,
                            selectedLabelColor = MidnightBg,
                            selectedLeadingIconColor = MidnightBg
                        )
                    )
                }
                items(GameCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                        label = { Text(cat.titleAr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cat.accent,
                            selectedLabelColor = MidnightBg
                        )
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GameDifficulty.entries) { diff ->
                    FilterChip(
                        selected = selectedDifficulty == diff,
                        onClick = { onSelectDifficulty(if (selectedDifficulty == diff) null else diff) },
                        label = { Text(diff.labelAr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = diff.color,
                            selectedLabelColor = MidnightBg
                        )
                    )
                }
            }
        }

        if (games.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(56.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text("لا توجد نتائج مطابقة", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text("جرّب تغيير التصنيف أو البحث باسم آخر", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(games, key = { it.id }) { game ->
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
    }
}
