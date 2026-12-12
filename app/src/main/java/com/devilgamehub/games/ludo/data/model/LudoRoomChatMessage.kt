package com.devilgamehub.games.ludo.data.model

data class LudoRoomChatMessage(
    val messageId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderAvatarUrl: String = "",
    val text: String = "",
    val formattedTime: String = ""
)
