package com.devilgamehub.games.ludo.data.model

data class LudoGameState(
    val gameId: String = "",
    val mode: String = "online", // "online", "ai", "friends", "offline"
    val players: List<LudoPlayer> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val diceValue: Int = 0,
    val isDiceRolled: Boolean = false,
    val isAutoMode: Boolean = false,
    val isAudioMuted: Boolean = false,
    val isChatOpen: Boolean = false,
    val winner: LudoPlayer? = null,
    val statusText: String = "Roll the dice to start!"
) {
    val currentPlayer: LudoPlayer?
        get() = players.getOrNull(currentPlayerIndex)
}
