package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OfflineProgress
import com.example.data.OnlineGameType
import com.example.data.OnlineRepository
import com.example.data.OnlineRoom
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface OnlineUiState<out T> {
    data object Loading : OnlineUiState<Nothing>
    data class Success<T>(val data: T) : OnlineUiState<T>
    data class Error(val message: String) : OnlineUiState<Nothing>
}

class OnlineViewModel(
    private val repository: OnlineRepository,
    val currentUserId: String,
    val displayName: String
) : ViewModel() {

    private val _activeRoomCode = MutableStateFlow<String?>(null)
    val activeRoomCode: StateFlow<String?> = _activeRoomCode.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val profileState: StateFlow<OnlineUiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, OnlineUiState<UserProfile?>> { OnlineUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Profile observe error", root)
            emit(OnlineUiState.Error(root.message ?: "تعذر تحميل الملف السحابي"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = OnlineUiState.Loading
        )

    val myRoomsState: StateFlow<OnlineUiState<List<OnlineRoom>>> = repository.observeMyRooms(currentUserId)
        .map<List<OnlineRoom>, OnlineUiState<List<OnlineRoom>>> { OnlineUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Rooms observe error", root)
            emit(OnlineUiState.Error(root.message ?: "تعذر تحميل غرف اللعب"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = OnlineUiState.Loading
        )

    @Suppress("OPT_IN_USAGE")
    val activeRoomState: StateFlow<OnlineUiState<OnlineRoom?>> = _activeRoomCode
        .flatMapLatest { code ->
            if (code.isNullOrBlank()) flowOf(OnlineUiState.Success(null))
            else repository.observeRoom(code)
                .map<OnlineRoom?, OnlineUiState<OnlineRoom?>> { OnlineUiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Active room error", root)
                    emit(OnlineUiState.Error(root.message ?: "انقطع الاتصال بالغرفة"))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = OnlineUiState.Success(null)
        )

    fun syncCloudProfile(progress: OfflineProgress) {
        viewModelScope.launch {
            repository.syncProfile(
                displayName = displayName,
                totalScore = progress.totalScore,
                gamesPlayed = progress.gamesPlayed,
                favoriteCount = progress.favorites.size
            )
        }
    }

    fun createRoom(gameType: OnlineGameType) {
        if (_isBusy.value) return
        _isBusy.value = true
        _actionMessage.value = null
        viewModelScope.launch {
            val result = repository.createRoom(gameType, displayName)
            _isBusy.value = false
            result.onSuccess { code ->
                _activeRoomCode.value = code
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "تعذر إنشاء الغرفة"
            }
        }
    }

    fun joinRoom(code: String) {
        if (_isBusy.value) return
        _isBusy.value = true
        _actionMessage.value = null
        viewModelScope.launch {
            val result = repository.joinRoom(code, displayName)
            _isBusy.value = false
            result.onSuccess { joinedCode ->
                _activeRoomCode.value = joinedCode
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "تعذر الانضمام إلى الغرفة"
            }
        }
    }

    fun openRoom(code: String) {
        _activeRoomCode.value = code
    }

    fun leaveRoomScreen() {
        _activeRoomCode.value = null
    }

    fun submitBoardMove(
        room: OnlineRoom,
        newBoard: String,
        nextTurnUid: String,
        status: String,
        winnerUid: String
    ) {
        viewModelScope.launch {
            val result = repository.submitBoardMove(room.roomCode, newBoard, nextTurnUid, status, winnerUid)
            result.onSuccess {
                if (winnerUid == currentUserId && status == "finished") {
                    repository.incrementOnlineWin()
                }
            }.onFailure {
                _actionMessage.value = it.message ?: "تعذر إرسال الحركة"
            }
        }
    }

    fun submitReaction(room: OnlineRoom, reactionMs: Int) {
        viewModelScope.launch {
            val result = repository.submitReactionResult(room, reactionMs)
            result.onFailure {
                _actionMessage.value = it.message ?: "تعذر حفظ وقت التفاعل"
            }
        }
    }

    fun rematch(room: OnlineRoom) {
        viewModelScope.launch {
            val result = repository.rematch(room)
            result.onFailure {
                _actionMessage.value = it.message ?: "تعذر بدء جولة جديدة"
            }
        }
    }

    fun deleteRoom(code: String) {
        viewModelScope.launch {
            val result = repository.deleteRoom(code)
            result.onSuccess {
                if (_activeRoomCode.value == code) _activeRoomCode.value = null
            }.onFailure {
                _actionMessage.value = it.message ?: "تعذر حذف الغرفة"
            }
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    private companion object {
        const val TAG = "OnlineVM"
    }
}
