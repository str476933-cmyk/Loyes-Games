package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.attemptAutoSignIn
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.GameHostScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LocalArenaScreen
import com.example.ui.screens.OnlineHubScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.GameWorldTheme
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.HubViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameWorldTheme {
                GameWorldApp()
            }
        }
    }
}

@Composable
private fun GameWorldApp(hubViewModel: HubViewModel = viewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var onlineRoomOpen by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = { },
            scope = scope
        )
    }

    val selectedTab by hubViewModel.selectedTab.collectAsStateWithLifecycle()
    val activeGame by hubViewModel.activeGame.collectAsStateWithLifecycle()
    val progress by hubViewModel.progress.collectAsStateWithLifecycle()
    val filteredGames by hubViewModel.filteredGames.collectAsStateWithLifecycle()
    val searchQuery by hubViewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by hubViewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedDifficulty by hubViewModel.selectedDifficulty.collectAsStateWithLifecycle()
    val favoritesOnly by hubViewModel.favoritesOnly.collectAsStateWithLifecycle()

    if (activeGame != null) {
        val game = activeGame!!
        GameHostScreen(
            game = game,
            bestScore = progress.highScores[game.id] ?: 0,
            isFavorite = game.id in progress.favorites,
            onBack = { hubViewModel.closeGame() },
            onToggleFavorite = { hubViewModel.toggleFavorite(game.id) },
            onRecordResult = { score, stars -> hubViewModel.recordGameResult(game.id, score, stars) }
        )
        return
    }

    if (selectedTab != AppTab.HOME && !onlineRoomOpen) {
        BackHandler { hubViewModel.selectTab(AppTab.HOME) }
    }

    val navItems = remember {
        listOf(
            AppTab.HOME to Icons.Rounded.Home,
            AppTab.LIBRARY to Icons.Rounded.Apps,
            AppTab.LOCAL_2P to Icons.Rounded.Group,
            AppTab.ONLINE to Icons.Rounded.Public,
            AppTab.PROFILE to Icons.Rounded.Person
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MidnightBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && !onlineRoomOpen) {
                    NavigationBar(
                        containerColor = SurfaceDark,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEach { (tab, icon) ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { hubViewModel.selectTab(tab) },
                                icon = { Icon(icon, contentDescription = tab.labelAr) },
                                label = { Text(tab.labelAr, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MidnightBg,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = NeonCyan,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !onlineRoomOpen) {
                    NavigationRail(
                        containerColor = SurfaceDark,
                        modifier = Modifier.statusBarsPadding()
                    ) {
                        navItems.forEach { (tab, icon) ->
                            NavigationRailItem(
                                selected = selectedTab == tab,
                                onClick = { hubViewModel.selectTab(tab) },
                                icon = { Icon(icon, contentDescription = tab.labelAr) },
                                label = { Text(tab.labelAr, maxLines = 1) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (selectedTab) {
                        AppTab.HOME -> HomeScreen(
                            progress = progress,
                            onNavigateTab = { hubViewModel.selectTab(it) },
                            onOpenCategory = { hubViewModel.openCategory(it) },
                            onPlayGame = { hubViewModel.launchGame(it) },
                            onPlayRandom = { hubViewModel.launchRandomGame() },
                            onToggleFavorite = { hubViewModel.toggleFavorite(it) }
                        )
                        AppTab.LIBRARY -> CatalogScreen(
                            games = filteredGames,
                            progress = progress,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            selectedDifficulty = selectedDifficulty,
                            favoritesOnly = favoritesOnly,
                            onSearchChange = { hubViewModel.setSearchQuery(it) },
                            onSelectCategory = { hubViewModel.setCategory(it) },
                            onSelectDifficulty = { hubViewModel.setDifficulty(it) },
                            onToggleFavoritesOnly = { hubViewModel.toggleFavoritesOnly() },
                            onPlayGame = { hubViewModel.launchGame(it) },
                            onToggleFavorite = { hubViewModel.toggleFavorite(it) }
                        )
                        AppTab.LOCAL_2P -> LocalArenaScreen(
                            progress = progress,
                            onPlayGame = { hubViewModel.launchGame(it) },
                            onToggleFavorite = { hubViewModel.toggleFavorite(it) }
                        )
                        AppTab.ONLINE -> OnlineHubScreen(
                            currentUser = currentUser,
                            progress = progress,
                            onRoomOverlayChanged = { onlineRoomOpen = it }
                        )
                        AppTab.PROFILE -> ProfileScreen(
                            currentUser = currentUser,
                            progress = progress,
                            onToggleHaptics = { hubViewModel.setHaptics(it) },
                            onOpenFavorites = {
                                hubViewModel.setCategory(null)
                                if (!favoritesOnly) hubViewModel.toggleFavoritesOnly()
                                hubViewModel.selectTab(AppTab.LIBRARY)
                            },
                            onGoToOnlineSignIn = { hubViewModel.selectTab(AppTab.ONLINE) }
                        )
                    }
                }
            }
        }
    }
}
