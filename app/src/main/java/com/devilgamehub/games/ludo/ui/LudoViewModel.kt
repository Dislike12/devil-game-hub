package com.devilgamehub.games.ludo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.devilgamehub.data.repository.PresenceManager
import com.devilgamehub.games.ludo.data.model.LudoGameState
import com.devilgamehub.games.ludo.data.model.LudoRoomChatMessage
import com.devilgamehub.games.ludo.data.repository.LudoGameEngine
import com.devilgamehub.games.ludo.data.repository.LudoRoomChatRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LudoViewModel(application: Application) : AndroidViewModel(application) {

    private val roomChatRepo = LudoRoomChatRepository.getInstance(application)
    private val presenceManager = PresenceManager.getInstance(application)

    private val _gameState = MutableStateFlow(LudoGameState())
    val gameState: StateFlow<LudoGameState> = _gameState.asStateFlow()

    private val _selectedPlayerCount = MutableStateFlow(4)
    val selectedPlayerCount: StateFlow<Int> = _selectedPlayerCount.asStateFlow()

    private val _selectedFriendUids = MutableStateFlow<Set<String>>(setOf("f1", "f2"))
    val selectedFriendUids: StateFlow<Set<String>> = _selectedFriendUids.asStateFlow()

    val roomChatMessages: StateFlow<List<LudoRoomChatMessage>> = roomChatRepo.messages

    private val _chatInputText = MutableStateFlow("")
    val chatInputText: StateFlow<String> = _chatInputText.asStateFlow()

    fun selectPlayerCount(count: Int) {
        _selectedPlayerCount.value = count
    }

    fun toggleFriendSelection(uid: String) {
        val current = _selectedFriendUids.value.toMutableSet()
        if (current.contains(uid)) {
            current.remove(uid)
        } else {
            if (current.size < _selectedPlayerCount.value - 1) {
                current.add(uid)
            }
        }
        _selectedFriendUids.value = current
    }

    fun startMatch(mode: String, playerCount: Int = _selectedPlayerCount.value) {
        presenceManager.setPlayingGame("Ludo")
        val initialState = LudoGameEngine.createInitialState(
            mode = mode,
            playerCount = playerCount,
            currentUser = Pair("DGH00001", "You")
        )
        _gameState.value = initialState
        roomChatRepo.populateDefaultRoomMessages(emptyList())
    }

    fun rollDice() {
        val current = _gameState.value
        if (current.isDiceRolled || current.winner != null) return

        val nextState = LudoGameEngine.rollDice(current)
        _gameState.value = nextState

        // Handle AI turn if current player is bot
        checkAndExecuteAiTurn()
    }

    fun movePawn(pawnId: Int) {
        val current = _gameState.value
        if (!current.isDiceRolled || current.winner != null) return

        val nextState = LudoGameEngine.movePawn(current, pawnId)
        _gameState.value = nextState

        // Handle AI turn if next player is bot
        checkAndExecuteAiTurn()
    }

    fun toggleAutoMode() {
        _gameState.value = _gameState.value.copy(isAutoMode = !_gameState.value.isAutoMode)
    }

    fun toggleAudioMute() {
        _gameState.value = _gameState.value.copy(isAudioMuted = !_gameState.value.isAudioMuted)
    }

    fun toggleChatOverlay() {
        _gameState.value = _gameState.value.copy(isChatOpen = !_gameState.value.isChatOpen)
    }

    fun onChatInputChanged(text: String) {
        _chatInputText.value = text
    }

    fun sendRoomChatMessage() {
        val text = _chatInputText.value.trim()
        if (text.isBlank()) return
        _chatInputText.value = ""
        roomChatRepo.sendRoomChatMessage(
            roomId = "ludo_room_1",
            senderUid = "DGH00001",
            senderName = "You",
            text = text
        )
    }

    private fun checkAndExecuteAiTurn() {
        val state = _gameState.value
        val currentPlayer = state.currentPlayer ?: return

        if (!currentPlayer.isHuman || state.isAutoMode) {
            viewModelScope.launch {
                delay(800)
                if (!_gameState.value.isDiceRolled) {
                    rollDice()
                }
                delay(600)
                if (_gameState.value.isDiceRolled) {
                    val movable = LudoGameEngine.getMovablePawns(currentPlayer, _gameState.value.diceValue)
                    if (movable.isNotEmpty()) {
                        movePawn(movable.first().id)
                    }
                }
            }
        }
    }

    fun exitLudoGame() {
        presenceManager.exitGame()
        roomChatRepo.stopListening()
    }
}
