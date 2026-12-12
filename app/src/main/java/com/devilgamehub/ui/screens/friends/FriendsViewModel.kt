package com.devilgamehub.ui.screens.friends

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.devilgamehub.data.model.Friend
import com.devilgamehub.data.model.FriendRequest
import com.devilgamehub.data.repository.FriendsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FriendsModalState {
    NONE,
    ADD_FRIEND,
    REQUESTS,
    MY_FRIENDS,
    INVITE,
    SENT_CONFIRMATION,
    CHAT_DETAILS
}

enum class FriendsFilterTab {
    ALL,
    ONLINE,
    OFFLINE
}

class FriendsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FriendsRepository.getInstance(application)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterTab = MutableStateFlow(FriendsFilterTab.ALL)
    val filterTab: StateFlow<FriendsFilterTab> = _filterTab.asStateFlow()

    private val _isOfflineExpanded = MutableStateFlow(false)
    val isOfflineExpanded: StateFlow<Boolean> = _isOfflineExpanded.asStateFlow()

    private val _activeModal = MutableStateFlow(FriendsModalState.NONE)
    val activeModal: StateFlow<FriendsModalState> = _activeModal.asStateFlow()

    private val _selectedFriendForChat = MutableStateFlow<Friend?>(null)
    val selectedFriendForChat: StateFlow<Friend?> = _selectedFriendForChat.asStateFlow()

    private val _isSendingRequest = MutableStateFlow(false)
    val isSendingRequest: StateFlow<Boolean> = _isSendingRequest.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val sentTargetUid: StateFlow<String?> = repository.sentRequestTargetUid

    val friendRequests: StateFlow<List<FriendRequest>> = repository.friendRequests

    val rawOnlineFriends: StateFlow<List<Friend>> = repository.onlineFriends
    val rawOfflineFriends: StateFlow<List<Friend>> = repository.offlineFriends

    val filteredOnlineFriends: StateFlow<List<Friend>> = combine(
        repository.onlineFriends,
        _searchQuery
    ) { friends, query ->
        if (query.isBlank()) {
            friends
        } else {
            val q = query.trim().lowercase()
            friends.filter {
                it.name.lowercase().contains(q) || it.uid.lowercase().contains(q)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredOfflineFriends: StateFlow<List<Friend>> = combine(
        repository.offlineFriends,
        _searchQuery
    ) { friends, query ->
        if (query.isBlank()) {
            friends
        } else {
            val q = query.trim().lowercase()
            friends.filter {
                it.name.lowercase().contains(q) || it.uid.lowercase().contains(q)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val displayedFriendsList: StateFlow<List<Friend>> = combine(
        repository.onlineFriends,
        repository.offlineFriends,
        _searchQuery,
        _filterTab
    ) { online, offline, query, tab ->
        val fullList = when (tab) {
            FriendsFilterTab.ALL -> online + offline
            FriendsFilterTab.ONLINE -> online
            FriendsFilterTab.OFFLINE -> offline
        }

        if (query.isBlank()) {
            fullList
        } else {
            val q = query.trim().lowercase()
            fullList.filter {
                it.name.lowercase().contains(q) || it.uid.lowercase().contains(q)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun selectFilterTab(tab: FriendsFilterTab) {
        _filterTab.value = tab
    }

    fun toggleOfflineExpanded() {
        _isOfflineExpanded.value = !_isOfflineExpanded.value
    }

    fun openModal(modal: FriendsModalState) {
        _activeModal.value = modal
        _errorMessage.value = null
        _isSendingRequest.value = false
    }

    fun openChatModal(friend: Friend) {
        _selectedFriendForChat.value = friend
        _activeModal.value = FriendsModalState.CHAT_DETAILS
    }

    fun dismissModal() {
        _activeModal.value = FriendsModalState.NONE
        _selectedFriendForChat.value = null
        _errorMessage.value = null
        _isSendingRequest.value = false
        repository.clearSentRequestTarget()
    }

    fun acceptRequest(senderUid: String) {
        viewModelScope.launch {
            repository.acceptFriendRequest(senderUid)
        }
    }

    fun rejectRequest(senderUid: String) {
        viewModelScope.launch {
            repository.rejectFriendRequest(senderUid)
        }
    }

    fun sendFriendRequest(targetQuery: String) {
        if (_isSendingRequest.value) return
        viewModelScope.launch {
            _isSendingRequest.value = true
            _errorMessage.value = null
            val result = repository.sendFriendRequest(targetQuery)
            _isSendingRequest.value = false
            if (result.isSuccess) {
                _activeModal.value = FriendsModalState.SENT_CONFIRMATION
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Failed to send friend request."
            }
        }
    }
}
