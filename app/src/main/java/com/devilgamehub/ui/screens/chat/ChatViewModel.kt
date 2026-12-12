package com.devilgamehub.ui.screens.chat

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.devilgamehub.data.model.ChatMessage
import com.devilgamehub.data.model.Friend
import com.devilgamehub.data.repository.ChatRepository
import com.devilgamehub.data.repository.FriendsRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val chatRepository = ChatRepository.getInstance(application)
    private val friendsRepository = FriendsRepository.getInstance(application)
    private val firebaseAuth = FirebaseAuth.getInstance()

    val currentUid: String
        get() = firebaseAuth.currentUser?.uid ?: ""

    val messages: StateFlow<List<ChatMessage>> = chatRepository.messages

    private val _friendInfo = MutableStateFlow<Friend?>(null)
    val friendInfo: StateFlow<Friend?> = _friendInfo.asStateFlow()

    private val _messageInput = MutableStateFlow("")
    val messageInput: StateFlow<String> = _messageInput.asStateFlow()

    private val _sendingError = MutableStateFlow<String?>(null)
    val sendingError: StateFlow<String?> = _sendingError.asStateFlow()

    private val _selectedMessageIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedMessageIds: StateFlow<Set<String>> = _selectedMessageIds.asStateFlow()

    private var activeFriendUid: String = ""

    fun initChat(friendUidOrCustomUid: String) {
        val allFriends = friendsRepository.onlineFriends.value + friendsRepository.offlineFriends.value
        val matchedFriend = allFriends.find {
            it.uid.equals(friendUidOrCustomUid, ignoreCase = true) ||
            it.authUid.equals(friendUidOrCustomUid, ignoreCase = true) ||
            it.name.equals(friendUidOrCustomUid, ignoreCase = true)
        }

        activeFriendUid = matchedFriend?.authUid?.ifBlank { matchedFriend.uid } ?: friendUidOrCustomUid
        _friendInfo.value = matchedFriend ?: Friend(
            uid = activeFriendUid,
            authUid = activeFriendUid,
            name = friendUidOrCustomUid,
            isOnline = true,
            currentActivity = "Online • In Game"
        )

        chatRepository.startListeningToMessages(activeFriendUid)
    }

    fun onMessageInputChange(text: String) {
        _messageInput.value = text
    }

    fun sendMessage() {
        val text = _messageInput.value.trim()
        if (text.isBlank() || activeFriendUid.isBlank()) return
        _messageInput.value = ""
        _sendingError.value = null
        viewModelScope.launch {
            val result = chatRepository.sendMessage(activeFriendUid, text)
            if (result.isFailure) {
                _sendingError.value = result.exceptionOrNull()?.message ?: "Failed to send message."
            }
        }
    }

    fun toggleMessageSelection(messageId: String) {
        val currentSet = _selectedMessageIds.value.toMutableSet()
        if (currentSet.contains(messageId)) {
            currentSet.remove(messageId)
        } else {
            currentSet.add(messageId)
        }
        _selectedMessageIds.value = currentSet
    }

    fun selectAllMessages() {
        val allIds = messages.value.map { it.messageId }.filter { it.isNotBlank() }.toSet()
        _selectedMessageIds.value = allIds
    }

    fun clearSelection() {
        _selectedMessageIds.value = emptySet()
    }

    fun copySelectedMessages(context: Context) {
        val selectedIds = _selectedMessageIds.value
        if (selectedIds.isEmpty()) return

        val selectedMsgs = messages.value
            .filter { it.messageId in selectedIds }
            .sortedBy { it.timestamp }

        val copyText = selectedMsgs.joinToString("\n") { it.text }

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        if (clipboard != null && copyText.isNotBlank()) {
            val clip = ClipData.newPlainText("Chat Messages", copyText)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
        }
        clearSelection()
    }

    fun deleteSelectedForMe() {
        val selectedIds = _selectedMessageIds.value
        if (selectedIds.isEmpty() || activeFriendUid.isBlank()) return
        clearSelection()
        viewModelScope.launch {
            chatRepository.deleteMessagesForMe(activeFriendUid, selectedIds)
        }
    }

    fun deleteSelectedForEveryone() {
        val selectedIds = _selectedMessageIds.value
        if (selectedIds.isEmpty() || activeFriendUid.isBlank()) return
        clearSelection()
        viewModelScope.launch {
            chatRepository.deleteMessagesForEveryone(activeFriendUid, selectedIds)
        }
    }

    fun clearSendingError() {
        _sendingError.value = null
    }

    fun onExitChat(onComplete: () -> Unit) {
        viewModelScope.launch {
            if (activeFriendUid.isNotBlank()) {
                chatRepository.deleteChatMessagesOnExit(activeFriendUid)
            }
            onComplete()
        }
    }
}
