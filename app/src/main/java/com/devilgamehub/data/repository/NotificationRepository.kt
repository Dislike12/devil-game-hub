package com.devilgamehub.data.repository

import android.content.Context
import com.devilgamehub.data.model.AppNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class NotificationRepository private constructor(context: Context) {

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())

    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    val unreadCount: StateFlow<Int> = _notifications.map { list ->
        list.count { !it.isRead }
    }.stateIn(
        scope = CoroutineScope(Dispatchers.IO),
        started = SharingStarted.Eagerly,
        initialValue = 0
    )

    fun markAsRead(notificationId: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == notificationId) it.copy(isRead = true) else it
        }
    }

    fun deleteNotification(notificationId: String): Pair<AppNotification, Int>? {
        val currentList = _notifications.value
        val index = currentList.indexOfFirst { it.id == notificationId }
        if (index != -1) {
            val item = currentList[index]
            _notifications.value = currentList.filter { it.id != notificationId }
            return Pair(item, index)
        }
        return null
    }

    fun restoreNotification(notification: AppNotification, index: Int) {
        val currentList = _notifications.value.toMutableList()
        val targetIndex = index.coerceIn(0, currentList.size)
        currentList.add(targetIndex, notification)
        _notifications.value = currentList
    }

    fun clearAllNotifications() {
        _notifications.value = emptyList()
    }

    companion object {
        @Volatile
        private var INSTANCE: NotificationRepository? = null

        fun getInstance(context: Context): NotificationRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NotificationRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
