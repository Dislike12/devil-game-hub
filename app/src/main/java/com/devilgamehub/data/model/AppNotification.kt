package com.devilgamehub.data.model

enum class NotificationType {
    FRIEND_REQUEST,
    GAME_UPDATE,
    DAILY_REWARD,
    NEW_EVENT,
    LEADERBOARD_UPDATE,
    ANNOUNCEMENT
}

enum class NotificationCategory {
    ALL,
    FRIENDS,
    GAMES,
    UPDATES,
    SYSTEM
}

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val subtitle: String = "",
    val timestamp: String,
    val type: NotificationType,
    val category: NotificationCategory,
    val isRead: Boolean = false,
    val actionText: String = "",
    val gameId: String = "game_king_mumbai"
)
