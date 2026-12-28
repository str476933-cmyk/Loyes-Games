package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.GameCatalog
import com.example.data.OfflineProgress
import com.example.data.signOutFromGoogle
import com.example.ui.components.StatMiniCard
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextSecondary
import com.google.firebase.auth.FirebaseUser

@Composable
fun ProfileScreen(
    currentUser: FirebaseUser?,
    progress: OfflineProgress,
    onToggleHaptics: (Boolean) -> Unit,
    onOpenFavorites: () -> Unit,
    onGoToOnlineSignIn: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val totalStars = progress.stars.values.sum()
    val completedCount = progress.stars.count { it.value > 0 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(SurfaceDark)
                    .border(1.5.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(NeonViolet.copy(alpha = 0.25f))
                        .border(2.dp, NeonCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(34.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentUser?.displayName ?: "لاعب أوفلاين",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = if (currentUser != null) "حساب Google مرتبط — جاهز للأون لاين" else "العب بدون نت أو اربط حسابك للأون لاين",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (currentUser != null) NeonEmerald else TextSecondary
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMiniCard("النقاط", "${progress.totalScore}", NeonGold, Modifier.weight(1f))
                StatMiniCard("النجوم", "$totalStars", NeonCyan, Modifier.weight(1f))
                StatMiniCard("الجولات", "${progress.gamesPlayed}", NeonEmerald, Modifier.weight(1f))
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(SurfaceDark)
                    .border(1.dp, SurfaceCardBorder, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = NeonGold)
                    Text("إنجازاتك", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                AchievementRow("بداية البطل", "أكمل أول لعبة", progress.gamesPlayed >= 1)
                AchievementRow("جامع النجوم", "اجمع 10 نجوم", totalStars >= 10)
                AchievementRow("أسطورة التنوع", "جرّب 5 ألعاب مختلفة", completedCount >= 5)
                AchievementRow("ألف نقطة!", "وصل مجموعك إلى 1000 نقطة", progress.totalScore >= 1000)
            }
        }

        item {
            Button(
                onClick = onOpenFavorites,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonPink.copy(alpha = 0.2f), contentColor = NeonPink)
            ) {
                Icon(Icons.Rounded.Favorite, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("ألعابي المفضلة (${progress.favorites.size} من ${GameCatalog.allGames.size})")
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SurfaceDark)
                    .border(1.dp, SurfaceCardBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Vibration, contentDescription = null, tint = NeonCyan)
                    Text("الاهتزاز والتفاعل اللمسي", style = MaterialTheme.typography.titleSmall, color = Color.White)
                }
                Switch(checked = progress.hapticsEnabled, onCheckedChange = onToggleHaptics)
            }
        }

        item {
            if (currentUser == null) {
                Button(
                    onClick = onGoToOnlineSignIn,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color(0xFF090C1B))
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تفعيل اللعب أون لاين مع الأصدقاء")
                }
            } else {
                Button(
                    onClick = { signOutFromGoogle(credentialManager, scope) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCoral.copy(alpha = 0.18f), contentColor = NeonCoral)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تسجيل الخروج من Google")
                }
            }
        }
    }
}

@Composable
private fun AchievementRow(title: String, subtitle: String, unlocked: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (unlocked) NeonEmerald.copy(alpha = 0.12f) else Color(0xFF1A2242))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = if (unlocked) NeonEmerald else Color.White)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = if (unlocked) NeonGold else Color(0xFF394570)
        )
    }
}
