package com.devilgamehub.games.ludo.data.repository

import com.devilgamehub.games.ludo.data.model.LudoColor
import com.devilgamehub.games.ludo.data.model.LudoGameState
import com.devilgamehub.games.ludo.data.model.LudoPawn
import com.devilgamehub.games.ludo.data.model.LudoPlayer
import kotlin.random.Random

object LudoGameEngine {

    val SAFE_POSITIONS = setOf(0, 8, 13, 21, 26, 34, 39, 47)

    fun createInitialState(
        mode: String,
        playerCount: Int,
        currentUser: Pair<String, String>, // uid, name
        friendsSelected: List<Pair<String, String>> = emptyList()
    ): LudoGameState {
        val colors = when (playerCount) {
            2 -> listOf(LudoColor.RED, LudoColor.YELLOW)
            3 -> listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW)
            else -> listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.BLUE, LudoColor.YELLOW)
        }

        val players = mutableListOf<LudoPlayer>()

        // Player 1: You
        players.add(
            LudoPlayer(
                id = "p1",
                name = "You",
                uid = "DGH00001",
                color = colors[0],
                isHuman = true
            )
        )

        // Other Players
        for (i in 1 until playerCount) {
            val color = colors[i]
            if (i - 1 < friendsSelected.size) {
                val friend = friendsSelected[i - 1]
                players.add(
                    LudoPlayer(
                        id = "p${i + 1}",
                        name = friend.second,
                        uid = friend.first,
                        color = color,
                        isHuman = mode != "ai"
                    )
                )
            } else {
                players.add(
                    LudoPlayer(
                        id = "p${i + 1}",
                        name = "Player ${i + 1}",
                        uid = "DGH000${78 + i * 12}",
                        color = color,
                        isHuman = mode == "offline"
                    )
                )
            }
        }

        return LudoGameState(
            mode = mode,
            players = players,
            currentPlayerIndex = 0,
            statusText = "${players[0].name}'s Turn! Roll the dice."
        )
    }

    fun rollDice(state: LudoGameState): LudoGameState {
        if (state.isDiceRolled || state.winner != null) return state

        val value = Random.nextInt(1, 7)
        val player = state.players[state.currentPlayerIndex]

        val movablePawns = getMovablePawns(player, value)

        if (movablePawns.isEmpty()) {
            // Cannot move any pawn -> Pass turn unless rolled a 6
            val nextIndex = if (value == 6) state.currentPlayerIndex else (state.currentPlayerIndex + 1) % state.players.size
            val nextPlayer = state.players[nextIndex]

            return state.copy(
                diceValue = value,
                isDiceRolled = false,
                currentPlayerIndex = nextIndex,
                statusText = if (value == 6) "${player.name} rolled a 6! Roll again." else "${player.name} rolled $value. No moves available. ${nextPlayer.name}'s turn!"
            )
        }

        return state.copy(
            diceValue = value,
            isDiceRolled = true,
            statusText = "${player.name} rolled $value! Select a pawn to move."
        )
    }

    fun movePawn(state: LudoGameState, pawnId: Int): LudoGameState {
        if (!state.isDiceRolled || state.winner != null) return state

        val currentPlayer = state.players[state.currentPlayerIndex]
        val pawn = currentPlayer.pawns.find { it.id == pawnId } ?: return state

        if (!canMovePawn(pawn, state.diceValue)) return state

        // Calculate new position
        val newPos = if (pawn.isHomeBase) {
            0 // Starts on board track
        } else {
            pawn.position + state.diceValue
        }

        val isFinished = newPos >= 57
        val updatedPawn = pawn.copy(
            position = if (isFinished) 57 else newPos,
            isFinished = isFinished
        )

        val updatedPawns = currentPlayer.pawns.map { if (it.id == pawnId) updatedPawn else it }
        val updatedPlayer = currentPlayer.copy(pawns = updatedPawns)

        // Check Winner
        val isWinner = updatedPlayer.pawns.all { it.isFinished }

        // Check pawn cutting/capture
        var capturedOpponent = false
        val updatedPlayers = state.players.map { player ->
            if (player.id == currentPlayer.id) {
                updatedPlayer.copy(isWinner = isWinner)
            } else {
                // Check if any opponent pawn is captured on the same tile (non-safe)
                val newPlayerPawns = player.pawns.map { oppPawn ->
                    if (!oppPawn.isHomeBase && !oppPawn.isFinished && oppPawn.position == newPos && newPos !in SAFE_POSITIONS) {
                        capturedOpponent = true
                        oppPawn.copy(position = -1) // Sent back to home base
                    } else {
                        oppPawn
                    }
                }
                player.copy(pawns = newPlayerPawns)
            }
        }

        val winner = if (isWinner) updatedPlayer else state.winner
        val bonusRoll = state.diceValue == 6 || capturedOpponent || isFinished
        val nextIndex = if (bonusRoll && winner == null) state.currentPlayerIndex else (state.currentPlayerIndex + 1) % updatedPlayers.size
        val nextPlayer = updatedPlayers[nextIndex]

        val statusMsg = when {
            winner != null -> "🎉 ${winner.name} WINS THE MATCH! 🎉"
            capturedOpponent -> "💥 ${currentPlayer.name} captured an opponent's pawn! Bonus roll!"
            state.diceValue == 6 -> "🎲 ${currentPlayer.name} rolled a 6! Bonus roll!"
            else -> "${nextPlayer.name}'s Turn! Roll the dice."
        }

        return state.copy(
            players = updatedPlayers,
            currentPlayerIndex = nextIndex,
            isDiceRolled = false,
            winner = winner,
            statusText = statusMsg
        )
    }

    fun getMovablePawns(player: LudoPlayer, diceValue: Int): List<LudoPawn> {
        return player.pawns.filter { canMovePawn(it, diceValue) }
    }

    private fun canMovePawn(pawn: LudoPawn, diceValue: Int): Boolean {
        if (pawn.isFinished) return false
        if (pawn.isHomeBase) return diceValue == 6
        return pawn.position + diceValue <= 57
    }
}
