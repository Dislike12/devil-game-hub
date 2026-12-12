package com.devilgamehub.games.ludo.data.model

data class LudoPlayer(
    val id: String,
    val name: String,
    val uid: String,
    val avatarUrl: String = "",
    val color: LudoColor,
    val isHuman: Boolean = true,
    val isWinner: Boolean = false,
    val pawns: List<LudoPawn> = (0..3).map { LudoPawn(id = it, color = color) }
) {
    val isAllPawnsFinished: Boolean
        get() = pawns.all { it.isFinished }
}
