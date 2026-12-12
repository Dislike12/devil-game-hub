package com.devilgamehub.ui.screens.notifications

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.devilgamehub.data.model.AppNotification
import com.devilgamehub.data.model.NotificationCategory
import com.devilgamehub.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class NotificationsViewModel(application: Application) : AndroidViewModel(application) {
    val repository = NotificationRepository.getInstance(application)

    private val _selectedCategory = MutableStateFlow(NotificationCategory.ALL)
    val selectedCategory: StateFlow<NotificationCategory> = _selectedCategory.asStateFlow()

    private val _recentlyDeletedItem = MutableStateFlow<Pair<AppNotification, Int>?>(null)
    val recentlyDeletedItem: StateFlow<Pair<AppNotification, Int>?> = _recentlyDeletedItem.asStateFlow()

    val unreadCount: StateFlow<Int> = repository.unreadCount

    val filteredNotifications: StateFlow<List<AppNotification>> = combine(
        repository.notifications,
        _selectedCategory
    ) { list, category ->
        if (category == NotificationCategory.ALL) {
            list
        } else {
            list.filter { it.category == category }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun selectCategory(category: NotificationCategory) {
        _selectedCategory.value = category
    }

    fun markAsRead(notificationId: String) {
        repository.markAsRead(notificationId)
    }

    fun deleteNotification(notificationId: String) {
        val deleted = repository.deleteNotification(notificationId)
        if (deleted != null) {
            _recentlyDeletedItem.value = deleted
        }
    }

    fun undoDelete() {
        val deleted = _recentlyDeletedItem.value
        if (deleted != null) {
            repository.restoreNotification(deleted.first, deleted.second)
            _recentlyDeletedItem.value = null
        }
    }

    fun clearAll() {
        repository.clearAllNotifications()
    }
}
