package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class OnlineRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun generateRoomCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString(6) {
            repeat(6) { append(alphabet[Random.nextInt(alphabet.length)]) }
        }
    }

    fun initialBoardFor(gameType: OnlineGameType): String = when (gameType) {
        OnlineGameType.TIC_TAC_TOE -> ".".repeat(9)
        OnlineGameType.CONNECT_FOUR -> ".".repeat(42)
        OnlineGameType.REACTION_DUEL -> "DUEL"
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        if (uid != userId) return@flow
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyRooms(userId: String): Flow<List<OnlineRoom>> = flow {
        val uid = requireUserId()
        if (uid != userId) return@flow
        val path = "rooms"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRoom(roomCode: String): Flow<OnlineRoom?> = flow {
        val uid = requireUserId()
        val cleanCode = roomCode.trim().uppercase()
        val path = "rooms/$cleanCode"
        emitAll(
            db.collection("rooms").document(cleanCode)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncProfile(
        displayName: String,
        totalScore: Int,
        gamesPlayed: Int,
        favoriteCount: Int
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val safeName = displayName.trim().ifBlank { "لاعب" }.take(50)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "totalScore" to totalScore.coerceIn(0, 100_000_000),
                    "gamesPlayed" to gamesPlayed.coerceIn(0, 1_000_000),
                    "onlineWins" to 0,
                    "favoriteCount" to favoriteCount.coerceIn(0, 5_000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val currentTotal = (existing.getLong("totalScore") ?: 0L).toInt()
                val currentPlayed = (existing.getLong("gamesPlayed") ?: 0L).toInt()
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "totalScore" to maxOf(currentTotal, totalScore).coerceIn(0, 100_000_000),
                        "gamesPlayed" to maxOf(currentPlayed, gamesPlayed).coerceIn(0, 1_000_000),
                        "favoriteCount" to favoriteCount.coerceIn(0, 5_000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementOnlineWin(): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "onlineWins" to FieldValue.increment(1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createRoom(gameType: OnlineGameType, hostName: String): Result<String> {
        var path = "rooms"
        return try {
            val uid = requireUserId()
            val code = generateRoomCode()
            path = "rooms/$code"
            val safeHostName = hostName.trim().ifBlank { "المضيف" }.take(40)
            val payload = mapOf(
                "roomCode" to code,
                "gameType" to gameType.name,
                "hostUid" to uid,
                "hostName" to safeHostName,
                "guestUid" to "",
                "guestName" to "",
                "memberUids" to listOf(uid),
                "boardState" to initialBoardFor(gameType),
                "turnUid" to uid,
                "status" to "waiting",
                "winnerUid" to "",
                "hostReactionMs" to 0,
                "guestReactionMs" to 0,
                "roundNumber" to 1,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("rooms").document(code).set(payload).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinRoom(rawCode: String, guestName: String): Result<String> {
        val code = rawCode.trim().uppercase()
        if (!Regex("^[A-Z0-9]{6}$").matches(code)) {
            return Result.failure(IllegalArgumentException("أدخل كود غرفة مكون من 6 أحرف أو أرقام"))
        }
        val path = "rooms/$code"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("rooms").document(code)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                return Result.failure(IllegalStateException("لم يتم العثور على غرفة بهذا الكود"))
            }
            val room = snapshot.toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("بيانات الغرفة غير صالحة"))

            if (uid in room.memberUids) {
                return Result.success(code)
            }
            if (room.status != "waiting" || room.guestUid.isNotBlank()) {
                return Result.failure(IllegalStateException("الغرفة ممتلئة أو بدأت المباراة بالفعل"))
            }

            val safeGuestName = guestName.trim().ifBlank { "الصديق" }.take(40)
            docRef.update(
                mapOf(
                    "guestUid" to uid,
                    "guestName" to safeGuestName,
                    "memberUids" to listOf(room.hostUid, uid),
                    "status" to "playing",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitBoardMove(
        roomCode: String,
        newBoardState: String,
        nextTurnUid: String,
        status: String,
        winnerUid: String
    ): Result<Unit> {
        val path = "rooms/$roomCode"
        return try {
            requireUserId()
            db.collection("rooms").document(roomCode).update(
                mapOf(
                    "boardState" to newBoardState,
                    "turnUid" to nextTurnUid,
                    "status" to status,
                    "winnerUid" to winnerUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitReactionResult(
        room: OnlineRoom,
        reactionMs: Int
    ): Result<Unit> {
        val path = "rooms/${room.roomCode}"
        return try {
            val uid = requireUserId()
            val clamped = reactionMs.coerceIn(1, 60000)
            val isHost = uid == room.hostUid
            val hostMs = if (isHost) clamped else room.hostReactionMs.toInt()
            val guestMs = if (!isHost) clamped else room.guestReactionMs.toInt()

            val bothDone = hostMs > 0 && guestMs > 0
            val newStatus = if (bothDone) "finished" else "playing"
            val winner = when {
                !bothDone -> ""
                hostMs < guestMs -> room.hostUid
                guestMs < hostMs -> room.guestUid
                else -> "DRAW"
            }

            db.collection("rooms").document(room.roomCode).update(
                mapOf(
                    "hostReactionMs" to hostMs,
                    "guestReactionMs" to guestMs,
                    "status" to newStatus,
                    "winnerUid" to winner,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun rematch(room: OnlineRoom): Result<Unit> {
        val path = "rooms/${room.roomCode}"
        return try {
            requireUserId()
            val nextTurn = if (room.roundNumber % 2L == 1L) room.guestUid else room.hostUid
            val board = initialBoardFor(room.resolvedGameType())
            db.collection("rooms").document(room.roomCode).update(
                mapOf(
                    "boardState" to board,
                    "turnUid" to nextTurn.ifBlank { room.hostUid },
                    "status" to "playing",
                    "winnerUid" to "",
                    "hostReactionMs" to 0,
                    "guestReactionMs" to 0,
                    "roundNumber" to (room.roundNumber + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteRoom(roomCode: String): Result<Unit> {
        val path = "rooms/$roomCode"
        return try {
            requireUserId()
            db.collection("rooms").document(roomCode).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
