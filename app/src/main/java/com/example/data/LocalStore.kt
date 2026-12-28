package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gamePrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gameworld_offline_prefs"
)

data class OfflineProgress(
    val favorites: Set<String> = emptySet(),
    val recentIds: List<String> = emptyList(),
    val highScores: Map<String, Int> = emptyMap(),
    val stars: Map<String, Int> = emptyMap(),
    val totalScore: Int = 0,
    val gamesPlayed: Int = 0,
    val hapticsEnabled: Boolean = true
)

class LocalStore(private val context: Context) {

    private object Keys {
        val FAVORITES = stringSetPreferencesKey("favorites")
        val RECENTS = stringPreferencesKey("recents")
        val SCORES = stringPreferencesKey("scores_csv")
        val STARS = stringPreferencesKey("stars_csv")
        val TOTAL_SCORE = intPreferencesKey("total_score")
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
    }

    val progressFlow: Flow<OfflineProgress> = context.gamePrefsDataStore.data.map { prefs ->
        val favs = prefs[Keys.FAVORITES] ?: emptySet()
        val recents = prefs[Keys.RECENTS]
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        val scores = decodeIntMap(prefs[Keys.SCORES].orEmpty())
        val stars = decodeIntMap(prefs[Keys.STARS].orEmpty())
        OfflineProgress(
            favorites = favs,
            recentIds = recents,
            highScores = scores,
            stars = stars,
            totalScore = prefs[Keys.TOTAL_SCORE] ?: 0,
            gamesPlayed = prefs[Keys.GAMES_PLAYED] ?: 0,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true
        )
    }

    suspend fun toggleFavorite(gameId: String) {
        context.gamePrefsDataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITES] ?: emptySet()).toMutableSet()
            if (!current.add(gameId)) current.remove(gameId)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun markPlayed(gameId: String) {
        context.gamePrefsDataStore.edit { prefs ->
            val list = (prefs[Keys.RECENTS]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()).toMutableList()
            list.remove(gameId)
            list.add(0, gameId)
            prefs[Keys.RECENTS] = list.take(20).joinToString(",")
        }
    }

    suspend fun recordResult(gameId: String, score: Int, earnedStars: Int) {
        val safeScore = score.coerceAtLeast(0)
        val safeStars = earnedStars.coerceIn(0, 3)
        context.gamePrefsDataStore.edit { prefs ->
            val scores = decodeIntMap(prefs[Keys.SCORES].orEmpty()).toMutableMap()
            val prevBest = scores[gameId] ?: 0
            if (safeScore > prevBest) {
                scores[gameId] = safeScore
            }
            prefs[Keys.SCORES] = encodeIntMap(scores)

            val stars = decodeIntMap(prefs[Keys.STARS].orEmpty()).toMutableMap()
            val prevStars = stars[gameId] ?: 0
            if (safeStars > prevStars) {
                stars[gameId] = safeStars
            }
            prefs[Keys.STARS] = encodeIntMap(stars)

            prefs[Keys.TOTAL_SCORE] = (prefs[Keys.TOTAL_SCORE] ?: 0) + safeScore
            prefs[Keys.GAMES_PLAYED] = (prefs[Keys.GAMES_PLAYED] ?: 0) + 1
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.gamePrefsDataStore.edit { prefs ->
            prefs[Keys.HAPTICS] = enabled
        }
    }

    private fun encodeIntMap(map: Map<String, Int>): String =
        map.entries.joinToString(";") { "${it.key}:${it.value}" }

    private fun decodeIntMap(raw: String): Map<String, Int> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(";").mapNotNull { entry ->
            val idx = entry.lastIndexOf(':')
            if (idx <= 0) return@mapNotNull null
            val k = entry.substring(0, idx)
            val v = entry.substring(idx + 1).toIntOrNull() ?: return@mapNotNull null
            k to v
        }.toMap()
    }
}
