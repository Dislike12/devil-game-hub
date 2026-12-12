package com.devilgamehub.games.ludo.data.model

enum class LudoColor {
    RED,
    GREEN,
    YELLOW,
    BLUE
}

data class LudoPawn(
    val id: Int, // 0..3 for each player
    val color: LudoColor,
    val position: Int = -1, // -1 = Home Yard/Base, 0..51 = Common Track, 52..56 = Home Stretch, 57 = Finished in Center
    val isFinished: Boolean = false
) {
    val isHomeBase: Boolean
        get() = position == -1
}
