package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class OnlineGameType(val labelAr: String, val descriptionAr: String) {
    TIC_TAC_TOE("إكس أو أون لاين", "تحدي سريع 3×3 مباشر ضد صديقك"),
    CONNECT_FOUR("أربعة في صف أون لاين", "صف 4 أقراص متتالية قبل صديقك"),
    REACTION_DUEL("وميض التفاعل أون لاين", "سجّل أسرع رد فعل بالمللي ثانية!")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val displayName: String = "",
    val totalScore: Long = 0L,
    val gamesPlayed: Long = 0L,
    val onlineWins: Long = 0L,
    val favoriteCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameRecord(
    val userId: String = "",
    val gameId: String = "",
    val bestScore: Long = 0L,
    val stars: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineRoom(
    val roomCode: String = "",
    val gameType: String = OnlineGameType.TIC_TAC_TOE.name,
    val hostUid: String = "",
    val hostName: String = "",
    val guestUid: String = "",
    val guestName: String = "",
    val memberUids: List<String> = emptyList(),
    val boardState: String = "",
    val turnUid: String = "",
    val status: String = "waiting",
    val winnerUid: String = "",
    val hostReactionMs: Long = 0L,
    val guestReactionMs: Long = 0L,
    val roundNumber: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedGameType(): OnlineGameType =
        OnlineGameType.entries.firstOrNull { it.name == gameType } ?: OnlineGameType.TIC_TAC_TOE
}
