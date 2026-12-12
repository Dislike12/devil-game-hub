package com.devilgamehub.games.ludo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devilgamehub.games.ludo.data.model.LudoGameState
import com.devilgamehub.ui.theme.NeonCyan

@Composable
fun LudoBoard(
    gameState: LudoGameState,
    onPawnClick: (pawnId: Int) -> Unit,
    onDiceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Detailed 15x15 Ludo Board Graphic Rendering
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val quadrantW = w * 0.40f
            val quadrantH = h * 0.40f

            // Red Base Yard (Top Left)
            drawRect(color = Color(0xFFEF4444), size = androidx.compose.ui.geometry.Size(quadrantW, quadrantH))

            // Green Base Yard (Top Right)
            drawRect(color = Color(0xFF10B981), topLeft = androidx.compose.ui.geometry.Offset(w - quadrantW, 0f), size = androidx.compose.ui.geometry.Size(quadrantW, quadrantH))

            // Blue Base Yard (Bottom Left)
            drawRect(color = Color(0xFF3B82F6), topLeft = androidx.compose.ui.geometry.Offset(0f, h - quadrantH), size = androidx.compose.ui.geometry.Size(quadrantW, quadrantH))

            // Yellow Base Yard (Bottom Right)
            drawRect(color = Color(0xFFF59E0B), topLeft = androidx.compose.ui.geometry.Offset(w - quadrantW, h - quadrantH), size = androidx.compose.ui.geometry.Size(quadrantW, quadrantH))
        }

        // Center 3D Dice Container Button
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color.White, Color(0xFF1E1035))))
                .border(2.dp, NeonCyan, CircleShape)
                .clickable { onDiceClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (gameState.diceValue > 0) "🎲\n${gameState.diceValue}" else "🎲",
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}
