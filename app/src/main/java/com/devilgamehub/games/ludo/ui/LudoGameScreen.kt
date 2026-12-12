package com.devilgamehub.games.ludo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devilgamehub.games.ludo.ui.components.LudoBoard
import com.devilgamehub.games.ludo.ui.components.LudoGameControls
import com.devilgamehub.games.ludo.ui.components.LudoPlayerCard
import com.devilgamehub.games.ludo.util.LudoAudioManager
import com.devilgamehub.ui.theme.*

@Composable
fun LudoGameScreen(
    viewModel: LudoViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    val gameState by viewModel.gameState.collectAsState()
    val chatMessages by viewModel.roomChatMessages.collectAsState()
    val chatInputText by viewModel.chatInputText.collectAsState()

    val audioManager = remember { LudoAudioManager.getInstance(context) }

    DisposableEffect(Unit) {
        onDispose {
            audioManager.release()
            viewModel.exitLudoGame()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Header Bar (Matching Reference Image file_00000000014881f8923c20e8684463d8.png)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SurfaceDark)
                            .border(1.dp, NeonPink, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("DEVIL ", fontSize = 13.sp, fontWeight = FontWeight.Black, color = NeonRed)
                            Text("GAME HUB", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }
                }

                // Center Mode Pill: Ludo Online + latency
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(SurfaceDark)
                        .border(1.dp, NeonPurple, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Ludo Online",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "📶 48 ms",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonGreen
                        )
                    }
                }

                // Top Right Action Buttons: Audio Mute & Room Chat
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = {
                            viewModel.toggleAudioMute()
                            audioManager.toggleMute()
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SurfaceDark)
                            .border(1.dp, SurfaceBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (gameState.isAudioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Mute",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.toggleChatOverlay() },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SurfaceDark)
                            .border(1.dp, NeonPurple, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Forum,
                            contentDescription = "Room Chat",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 2. Center Board & Player Corner Cards Area (Matching Reference Image file_00000000014881f8923c20e8684463d8.png)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                // The Ludo Board in Center
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF0F0B1A))
                        .border(2.5.dp, Brush.horizontalGradient(listOf(NeonRed, NeonGreen, NeonCyan, NeonPurple)), RoundedCornerShape(24.dp))
                ) {
                    LudoBoard(
                        gameState = gameState,
                        onPawnClick = { pawnId ->
                            viewModel.movePawn(pawnId)
                            audioManager.playPawnMoveSound()
                        },
                        onDiceClick = {
                            viewModel.rollDice()
                            audioManager.playDiceRollSound()
                        }
                    )
                }

                // 4 Corner Player Cards (Positioned around the board matching Reference Image file_00000000014881f8923c20e8684463d8.png)
                // Red Corner (Top-Left)
                gameState.players.getOrNull(0)?.let { player ->
                    LudoPlayerCard(
                        player = player,
                        isCurrentTurn = gameState.currentPlayerIndex == 0,
                        hasCrown = true,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 0.dp, start = 0.dp)
                    )
                }

                // Green Corner (Top-Right)
                gameState.players.getOrNull(1)?.let { player ->
                    LudoPlayerCard(
                        player = player,
                        isCurrentTurn = gameState.currentPlayerIndex == 1,
                        hasCrown = false,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 0.dp, end = 0.dp)
                    )
                }

                // Blue Corner (Bottom-Left)
                gameState.players.getOrNull(2)?.let { player ->
                    LudoPlayerCard(
                        player = player,
                        isCurrentTurn = gameState.currentPlayerIndex == 2,
                        hasCrown = false,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = 0.dp, start = 0.dp)
                    )
                }

                // Yellow Corner (Bottom-Right)
                gameState.players.getOrNull(3)?.let { player ->
                    LudoPlayerCard(
                        player = player,
                        isCurrentTurn = gameState.currentPlayerIndex == 3,
                        hasCrown = false,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 0.dp, end = 0.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3. Bottom Action Bar & Status Banner (Matching Reference Image file_00000000014881f8923c20e8684463d8.png)
            LudoGameControls(
                gameState = gameState,
                onRollDiceClick = {
                    viewModel.rollDice()
                    audioManager.playDiceRollSound()
                },
                onToggleAutoClick = { viewModel.toggleAutoMode() }
            )
        }

        // Room Chat Overlay Window (Matching Reference Image file_000000007f3c820ba70017b41bb5c81e.png)
        if (gameState.isChatOpen) {
            LudoRoomChatOverlay(
                messages = chatMessages,
                inputText = chatInputText,
                onInputTextChanged = { viewModel.onChatInputChanged(it) },
                onSendMessageClick = { viewModel.sendRoomChatMessage() },
                onCloseClick = { viewModel.toggleChatOverlay() }
            )
        }
    }
}
