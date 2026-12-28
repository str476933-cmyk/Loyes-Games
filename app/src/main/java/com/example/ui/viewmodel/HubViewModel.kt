package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.GameCatalog
import com.example.data.GameCategory
import com.example.data.GameDifficulty
import com.example.data.GameItem
import com.example.data.LocalStore
import com.example.data.OfflineProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class HubViewModel(application: Application) : AndroidViewModel(application) {
    private val store = LocalStore(application.applicationContext)

    val progress: StateFlow<OfflineProgress> = store.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = OfflineProgress()
    )

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _activeGame = MutableStateFlow<GameItem?>(null)
    val activeGame: StateFlow<GameItem?> = _activeGame.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<GameCategory?>(null)
    val selectedCategory: StateFlow<GameCategory?> = _selectedCategory.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow<GameDifficulty?>(null)
    val selectedDifficulty: StateFlow<GameDifficulty?> = _selectedDifficulty.asStateFlow()

    private val _favoritesOnly = MutableStateFlow(false)
    val favoritesOnly: StateFlow<Boolean> = _favoritesOnly.asStateFlow()

    val filteredGames: StateFlow<List<GameItem>> = combine(
        _searchQuery,
        _selectedCategory,
        _selectedDifficulty,
        _favoritesOnly,
        progress
    ) { query, cat, diff, favOnly, prog ->
        val trimmed = query.trim()
        GameCatalog.allGames.filter { game ->
            val matchCat = cat == null || game.category == cat
            val matchDiff = diff == null || game.difficulty == diff
            val matchFav = !favOnly || game.id in prog.favorites
            val matchQuery = trimmed.isEmpty() ||
                game.title.contains(trimmed, ignoreCase = true) ||
                game.engine.labelAr.contains(trimmed, ignoreCase = true) ||
                game.category.titleAr.contains(trimmed, ignoreCase = true)
            matchCat && matchDiff && matchFav && matchQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = GameCatalog.allGames
    )

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun openCategory(category: GameCategory?) {
        _selectedCategory.value = category
        _favoritesOnly.value = false
        _selectedTab.value = AppTab.LIBRARY
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setCategory(cat: GameCategory?) {
        _selectedCategory.value = cat
    }

    fun setDifficulty(diff: GameDifficulty?) {
        _selectedDifficulty.value = diff
    }

    fun toggleFavoritesOnly() {
        _favoritesOnly.value = !_favoritesOnly.value
    }

    fun launchGame(game: GameItem) {
        _activeGame.value = game
        viewModelScope.launch { store.markPlayed(game.id) }
    }

    fun launchRandomGame() {
        val list = GameCatalog.allGames
        launchGame(list[Random.nextInt(list.size)])
    }

    fun closeGame() {
        _activeGame.value = null
    }

    fun toggleFavorite(gameId: String) {
        viewModelScope.launch { store.toggleFavorite(gameId) }
    }

    fun recordGameResult(gameId: String, score: Int, stars: Int) {
        viewModelScope.launch { store.recordResult(gameId, score, stars) }
    }

    fun setHaptics(enabled: Boolean) {
        viewModelScope.launch { store.setHapticsEnabled(enabled) }
    }
}
