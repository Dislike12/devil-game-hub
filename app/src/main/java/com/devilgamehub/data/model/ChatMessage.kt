package com.devilgamehub.data.model

data class ChatMessage(
    val messageId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isSeen: Boolean = false,
    val formattedTime: String = ""
)
