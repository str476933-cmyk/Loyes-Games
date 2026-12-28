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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.OfflineProgress
import com.example.data.OnlineGameType
import com.example.data.OnlineRepository
import com.example.data.OnlineRoom
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.LocalArtworkImage
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.OnlineUiState
import com.example.ui.viewmodel.OnlineViewModel
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun OnlineHubScreen(
    currentUser: FirebaseUser?,
    progress: OfflineProgress,
    onRoomOverlayChanged: (Boolean) -> Unit
) {
    if (currentUser == null) {
        LaunchedEffect(Unit) { onRoomOverlayChanged(false) }
        OnlineAuthGateScreen()
    } else {
        key(currentUser.uid) {
            val vm: OnlineViewModel = viewModel(
                key = currentUser.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        OnlineViewModel(
                            repository = OnlineRepository(db),
                            currentUserId = currentUser.uid,
                            displayName = currentUser.displayName ?: "لاعب"
                        )
                    }
                }
            )
            OnlineAuthenticatedContent(
                vm = vm,
                progress = progress,
                onRoomOverlayChanged = onRoomOverlayChanged
            )
        }
    }
}

@Composable
private fun OnlineAuthGateScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(26.dp))
                .border(1.5.dp, NeonViolet.copy(alpha = 0.5f), RoundedCornerShape(26.dp))
        ) {
            LocalArtworkImage(
                resId = R.drawable.img_mode_online_1798474666780,
                contentDescription = "اللعب أون لاين مع صديقك",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, MidnightBg.copy(alpha = 0.9f))))
            )
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                Text("العب أون لاين مع صديقك", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text("غرف خاصة بكود فوري — إكس أو، أربعة في صف، ورد الفعل", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "سجّل دخولك بحساب Google لإنشاء غرف اللعب أون لاين ومزامنة نتائجك بأمان.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                isLoading = true
                errorMsg = null
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = { isLoading = false },
                    onAuthError = { msg -> isLoading = false; errorMsg = msg },
                    scope = scope,
                    onAuthCancelled = { isLoading = false }
                )
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("google_sign_in_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MidnightBg)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = MidnightBg, strokeWidth = 2.dp)
            } else {
                Icon(Icons.Rounded.Login, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("تسجيل الدخول باستخدام Google", style = MaterialTheme.typography.titleMedium)
            }
        }

        if (!errorMsg.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(errorMsg!!, color = NeonCoral, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun OnlineAuthenticatedContent(
    vm: OnlineViewModel,
    progress: OfflineProgress,
    onRoomOverlayChanged: (Boolean) -> Unit
) {
    val activeCode by vm.activeRoomCode.collectAsStateWithLifecycle()
    val roomState by vm.activeRoomState.collectAsStateWithLifecycle()
    val myRoomsState by vm.myRoomsState.collectAsStateWithLifecycle()
    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val message by vm.actionMessage.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    var joinCode by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.syncCloudProfile(progress) }
    LaunchedEffect(activeCode) { onRoomOverlayChanged(!activeCode.isNullOrBlank()) }

    if (!activeCode.isNullOrBlank()) {
        OnlineRoomScreen(
            roomState = roomState,
            currentUserId = vm.currentUserId,
            onBack = { vm.leaveRoomScreen() },
            onSubmitBoardMove = { room, board, nextTurn, status, winner ->
                vm.submitBoardMove(room, board, nextTurn, status, winner)
            },
            onSubmitReaction = { room, ms -> vm.submitReaction(room, ms) },
            onRematch = { room -> vm.rematch(room) }
        )
        return
    }

    val onlineWins = ((profileState as? OnlineUiState.Success)?.data?.onlineWins ?: 0L).toInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(SurfaceDark)
                    .border(1.5.dp, NeonViolet.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("أهلاً، ${vm.displayName}", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("متصل وجاهز لتحدي أصدقائك", style = MaterialTheme.typography.labelMedium, color = NeonEmerald)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$onlineWins", fontFamily = SpaceGroteskFontFamily, style = MaterialTheme.typography.headlineSmall, color = NeonGold)
                    Text("انتصارات", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }

        // Join Room Card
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
                Text("الانضمام إلى غرفة صديقك", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = joinCode,
                            onValueChange = { if (it.length <= 6) joinCode = it.uppercase() },
                            modifier = Modifier.weight(1f).testTag("join_room_code_input"),
                            singleLine = true,
                            placeholder = { Text("مثال: A7K9P2") },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceElevated,
                                unfocusedContainerColor = SurfaceElevated,
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = SurfaceCardBorder
                            )
                        )
                    }
                    Button(
                        onClick = { vm.joinRoom(joinCode) },
                        enabled = !isBusy && joinCode.length == 6,
                        modifier = Modifier.height(54.dp).testTag("join_room_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = MidnightBg)
                    ) {
                        Text("دخول", style = MaterialTheme.typography.titleMedium)
                    }
                }
                if (!message.isNullOrBlank()) {
                    Text(message!!, color = NeonCoral, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Create Room Options
        item {
            Text("أنشئ غرفة جديدة", style = MaterialTheme.typography.headlineSmall, color = Color.White)
        }
        items(OnlineGameType.entries) { type ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceDark)
                    .border(1.dp, NeonViolet.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(NeonViolet.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Group, contentDescription = null, tint = NeonViolet)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(type.labelAr, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(type.descriptionAr, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                Button(
                    onClick = { vm.createRoom(type) },
                    enabled = !isBusy,
                    modifier = Modifier.height(48.dp).testTag("create_room_${type.name}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonViolet, contentColor = Color.White)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إنشاء")
                }
            }
        }

        // My Active Rooms
        item {
            Text("غرفك النشطة", style = MaterialTheme.typography.headlineSmall, color = Color.White)
        }
        when (val state = myRoomsState) {
            OnlineUiState.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NeonCyan)
                }
            }
            is OnlineUiState.Error -> item {
                Text(state.message, color = NeonCoral, style = MaterialTheme.typography.bodyMedium)
            }
            is OnlineUiState.Success -> {
                if (state.data.isEmpty()) {
                    item {
                        Text(
                            "لا توجد غرف حالياً. أنشئ غرفة بالأعلى وشارك كودها مع صديقك!",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    items(state.data, key = { it.roomCode }) { room ->
                        RoomSummaryRow(
                            room = room,
                            isHost = room.hostUid == vm.currentUserId,
                            onOpen = { vm.openRoom(room.roomCode) },
                            onDelete = { vm.deleteRoom(room.roomCode) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomSummaryRow(
    room: OnlineRoom,
    isHost: Boolean,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val badgeColor = when (room.status) {
        "waiting" -> NeonGold
        "playing" -> NeonEmerald
        else -> TextSecondary
    }
    val badgeLabel = when (room.status) {
        "waiting" -> "بانتظار صديق"
        "playing" -> "جارية الآن"
        else -> "منتهية"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceDark)
            .border(1.dp, SurfaceCardBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onOpen)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(room.resolvedGameType().labelAr, style = MaterialTheme.typography.titleSmall, color = Color.White)
                Surface(color = badgeColor.copy(alpha = 0.16f), shape = RoundedCornerShape(6.dp)) {
                    Text(badgeLabel, color = badgeColor, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    "كود: ${room.roomCode}",
                    fontFamily = SpaceGroteskFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (isHost) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الغرفة", tint = NeonCoral)
            }
        }
        OutlinedButton(
            onClick = onOpen,
            modifier = Modifier.height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Text("دخول")
        }
    }
}
