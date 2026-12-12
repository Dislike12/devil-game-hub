package com.devilgamehub.data.model

data class Friend(
    val uid: String, // Custom UID e.g. DGH84050
    val authUid: String = "", // Firebase Auth UID e.g. fiF3KkH6ore4RvqJsWcY0c7Q7bE2
    val name: String,
    val avatarUrl: String = "",
    val isOnline: Boolean = true,
    val currentActivity: String = "Online • In Game",
    val isMultiplayerSupported: Boolean = true,
    val currentGameId: String = "game_2048",
    val initial: String = name.take(1).uppercase(),
    val avatarBgColor: Long = 0xFF2563EB
)

data class FriendRequest(
    val requestId: String,
    val senderUid: String, // Firebase Auth UID of sender
    val senderName: String,
    val senderAvatarUrl: String = "",
    val timestamp: String = "Just now",
    val initial: String = senderName.take(1).uppercase(),
    val avatarBgColor: Long = 0xFF7C3AED
)
