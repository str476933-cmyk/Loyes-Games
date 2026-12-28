package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OnlineGameType
import com.example.data.OnlineRoom
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.OnlineUiState
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun OnlineRoomScreen(
    roomState: OnlineUiState<OnlineRoom?>,
    currentUserId: String,
    onBack: () -> Unit,
    onSubmitBoardMove: (OnlineRoom, String, String, String, String) -> Unit,
    onSubmitReaction: (OnlineRoom, Int) -> Unit,
    onRematch: (OnlineRoom) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBg)
            .statusBarsPadding()
    ) {
        Surface(color = SurfaceDark, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("online_room_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                }
                val room = (roomState as? OnlineUiState.Success)?.data
                Text(
                    text = room?.resolvedGameType()?.labelAr ?: "غرفة أون لاين",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                if (room != null) {
                    IconButton(onClick = {
                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cb.setPrimaryClip(ClipData.newPlainText("roomCode", room.roomCode))
                        Toast.makeText(context, "تم نسخ كود الغرفة: ${room.roomCode}", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ كود الغرفة", tint = NeonCyan)
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }
            }
        }

        when (roomState) {
            OnlineUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NeonCyan)
            }
            is OnlineUiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(roomState.message, color = NeonCoral, style = MaterialTheme.typography.titleMedium)
            }
            is OnlineUiState.Success -> {
                val room = roomState.data
                if (room == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("الغرفة غير موجودة أو تم إغلاقها", color = TextSecondary, style = MaterialTheme.typography.titleMedium)
                    }
                } else {
                    OnlineRoomBody(
                        room = room,
                        currentUserId = currentUserId,
                        onSubmitBoardMove = onSubmitBoardMove,
                        onSubmitReaction = onSubmitReaction,
                        onRematch = onRematch
                    )
                }
            }
        }
    }
}

@Composable
private fun OnlineRoomBody(
    room: OnlineRoom,
    currentUserId: String,
    onSubmitBoardMove: (OnlineRoom, String, String, String, String) -> Unit,
    onSubmitReaction: (OnlineRoom, Int) -> Unit,
    onRematch: (OnlineRoom) -> Unit
) {
    val context = LocalContext.current
    val isHost = currentUserId == room.hostUid

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Room Code Header Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceDark)
                .border(1.5.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("كود الغرفة (أرسله لصديقك)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = room.roomCode,
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonCyan,
                        letterSpacing = 4.sp
                    )
                }
            }
            Button(
                onClick = {
                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cb.setPrimaryClip(ClipData.newPlainText("roomCode", room.roomCode))
                    Toast.makeText(context, "تم النسخ!", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = NeonCyan),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("نسخ")
            }
        }

        // Players Versus Strip
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PlayerBadge(room.hostName.ifBlank { "المضيف" }, if (isHost) "أنت" else "المضيف", NeonCyan, Modifier.weight(1f))
            PlayerBadge(room.guestName.ifBlank { "بانتظار صديق..." }, if (!isHost) "أنت" else "الصديق", NeonCoral, Modifier.weight(1f))
        }

        if (room.status == "waiting") {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = NeonCyan)
                Spacer(modifier = Modifier.height(16.dp))
                Text("بانتظار انضمام صديقك...", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                Text("شارك الكود ${room.roomCode} معه ليبدأ التحدي فوراً!", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        } else {
            // Game area
            val statusLine = when {
                room.status == "finished" && room.winnerUid == "DRAW" -> "تعادل رائع!"
                room.status == "finished" && room.winnerUid == currentUserId -> "مبروك! فزت بالمباراة!"
                room.status == "finished" -> "فاز صديقك بهذه الجولة!"
                room.resolvedGameType() == OnlineGameType.REACTION_DUEL -> "اضغط عند تحول المربع للأخضر!"
                room.turnUid == currentUserId -> "دورك الآن!"
                else -> "دور صديقك..."
            }
            Text(
                text = statusLine,
                style = MaterialTheme.typography.headlineSmall,
                color = when {
                    room.status == "finished" && room.winnerUid == currentUserId -> NeonEmerald
                    room.status == "finished" && room.winnerUid == "DRAW" -> NeonGold
                    room.status == "finished" -> NeonCoral
                    room.turnUid == currentUserId -> NeonCyan
                    else -> TextSecondary
                }
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                when (room.resolvedGameType()) {
                    OnlineGameType.TIC_TAC_TOE -> OnlineTicTacToeBoard(room, currentUserId, onSubmitBoardMove)
                    OnlineGameType.CONNECT_FOUR -> OnlineConnectFourBoard(room, currentUserId, onSubmitBoardMove)
                    OnlineGameType.REACTION_DUEL -> OnlineReactionBoard(room, currentUserId, onSubmitReaction)
                }
            }

            if (room.status == "finished") {
                Button(
                    onClick = { onRematch(room) },
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("online_rematch_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MidnightBg)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("جولة جديدة (مباراة إعادة)", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun PlayerBadge(name: String, role: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .border(1.5.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(role, style = MaterialTheme.typography.labelSmall, color = accent)
        Text(name, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1)
    }
}

@Composable
private fun OnlineTicTacToeBoard(
    room: OnlineRoom,
    currentUserId: String,
    onMove: (OnlineRoom, String, String, String, String) -> Unit
) {
    val board = room.boardState.padEnd(9, '.').take(9)
    val mySymbol = if (currentUserId == room.hostUid) 'X' else 'O'
    val isMyTurn = room.status == "playing" && room.turnUid == currentUserId

    fun checkWin(s: String, c: Char): Boolean {
        val lines = listOf(
            intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8),
            intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8),
            intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)
        )
        return lines.any { it.all { idx -> s[idx] == c } }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceDark)
            .border(2.dp, SurfaceCardBorder, RoundedCornerShape(24.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        for (r in 0..2) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (c in 0..2) {
                    val idx = r * 3 + c
                    val ch = board[idx]
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF1A2242))
                            .border(1.5.dp, SurfaceCardBorder, RoundedCornerShape(16.dp))
                            .clickable(enabled = isMyTurn && ch == '.') {
                                val chars = board.toCharArray()
                                chars[idx] = mySymbol
                                val next = String(chars)
                                val won = checkWin(next, mySymbol)
                                val draw = !won && !next.contains('.')
                                val nextStatus = if (won || draw) "finished" else "playing"
                                val winner = if (won) currentUserId else if (draw) "DRAW" else ""
                                val nextTurn = if (won || draw) "" else if (currentUserId == room.hostUid) room.guestUid else room.hostUid
                                onMove(room, next, nextTurn, nextStatus, winner)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (ch != '.') {
                            Text(
                                text = ch.toString(),
                                fontFamily = SpaceGroteskFontFamily,
                                fontSize = 52.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (ch == 'X') NeonCyan else NeonCoral
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnlineConnectFourBoard(
    room: OnlineRoom,
    currentUserId: String,
    onMove: (OnlineRoom, String, String, String, String) -> Unit
) {
    val rows = 6
    val cols = 7
    val board = room.boardState.padEnd(42, '.').take(42)
    val mySym = if (currentUserId == room.hostUid) 'H' else 'G'
    val isMyTurn = room.status == "playing" && room.turnUid == currentUserId

    fun hasFour(b: String, p: Char): Boolean {
        val dirs = listOf(1 to 0, 0 to 1, 1 to 1, 1 to -1)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (b[r * cols + c] != p) continue
                for ((dc, dr) in dirs) {
                    var ok = true
                    for (k in 1..3) {
                        val nr = r + dr * k; val nc = c + dc * k
                        if (nr !in 0 until rows || nc !in 0 until cols || b[nr * cols + nc] != p) { ok = false; break }
                    }
                    if (ok) return true
                }
            }
        }
        return false
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(7f / 6f)
            .clip(RoundedCornerShape(22.dp))
            .background(SurfaceDark)
            .border(2.dp, SurfaceCardBorder, RoundedCornerShape(22.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (c in 0 until cols) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clickable(enabled = isMyTurn && board[c] == '.') {
                        var dropRow = -1
                        for (r in rows - 1 downTo 0) {
                            if (board[r * cols + c] == '.') { dropRow = r; break }
                        }
                        if (dropRow >= 0) {
                            val chars = board.toCharArray()
                            chars[dropRow * cols + c] = mySym
                            val next = String(chars)
                            val won = hasFour(next, mySym)
                            val draw = !won && !next.contains('.')
                            val status = if (won || draw) "finished" else "playing"
                            val winner = if (won) currentUserId else if (draw) "DRAW" else ""
                            val nextTurn = if (won || draw) "" else if (currentUserId == room.hostUid) room.guestUid else room.hostUid
                            onMove(room, next, nextTurn, status, winner)
                        }
                    },
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (r in 0 until rows) {
                    val ch = board[r * cols + c]
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(
                                when (ch) {
                                    'H' -> NeonCyan
                                    'G' -> NeonCoral
                                    else -> Color(0xFF1A2242)
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun OnlineReactionBoard(
    room: OnlineRoom,
    currentUserId: String,
    onSubmitReaction: (OnlineRoom, Int) -> Unit
) {
    val isHost = currentUserId == room.hostUid
    val mySaved = if (isHost) room.hostReactionMs else room.guestReactionMs
    val friendSaved = if (isHost) room.guestReactionMs else room.hostReactionMs

    var phase by remember(room.roundNumber, mySaved) { mutableStateOf(if (mySaved > 0) "SENT" else "WAIT") }
    var greenAt by remember(room.roundNumber) { mutableLongStateOf(0L) }

    LaunchedEffect(room.roundNumber, mySaved) {
        if (mySaved > 0) { phase = "SENT"; return@LaunchedEffect }
        phase = "WAIT"
        delay(Random(room.roomCode.hashCode() + room.roundNumber.toInt() * 31).nextLong(1500L, 3800L))
        if (phase == "WAIT") {
            greenAt = System.currentTimeMillis()
            phase = "GO"
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PlayerBadge(
                name = if (mySaved > 0) "$mySaved ms" else "لم تسجل بعد",
                role = "وقتك",
                accent = NeonCyan,
                modifier = Modifier.weight(1f)
            )
            PlayerBadge(
                name = if (friendSaved > 0) "$friendSaved ms" else "بانتظاره...",
                role = "وقت صديقك",
                accent = NeonCoral,
                modifier = Modifier.weight(1f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(26.dp))
                .background(if (phase == "GO") NeonEmerald else SurfaceDark)
                .border(3.dp, if (phase == "GO") Color.White else NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(26.dp))
                .clickable(enabled = phase == "GO") {
                    val ms = (System.currentTimeMillis() - greenAt).toInt().coerceIn(1, 60000)
                    phase = "SENT"
                    onSubmitReaction(room, ms)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = when (phase) {
                    "WAIT" -> "استعد...\nانتظر اللون الأخضر!"
                    "GO" -> "انقر الآن!"
                    else -> if (mySaved > 0 && friendSaved == 0L) "تم تسجيل $mySaved ms\nبانتظار صديقك..." else "انتهت الجولة!"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = if (phase == "GO") MidnightBg else Color.White
            )
        }
    }
}
