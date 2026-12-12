package com.devilgamehub.games.ludo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devilgamehub.games.ludo.data.model.LudoColor
import com.devilgamehub.games.ludo.data.model.LudoPlayer
import com.devilgamehub.ui.theme.NeonGreen
import com.devilgamehub.ui.theme.SurfaceBorder
import com.devilgamehub.ui.theme.SurfaceDark
import com.devilgamehub.ui.theme.TextSecondary

@Composable
fun LudoPlayerCard(
    player: LudoPlayer,
    isCurrentTurn: Boolean,
    hasCrown: Boolean = false,
    modifier: Modifier = Modifier
) {
    val borderColor = when (player.color) {
        LudoColor.RED -> Color(0xFFEF4444)
        LudoColor.GREEN -> Color(0xFF10B981)
        LudoColor.BLUE -> Color(0xFF3B82F6)
        LudoColor.YELLOW -> Color(0xFFF59E0B)
    }

    Box(
        modifier = modifier
            .width(105.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .border(
                width = if (isCurrentTurn) 2.dp else 1.dp,
                color = if (isCurrentTurn) borderColor else SurfaceBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(34.dp)) {
                if (hasCrown) {
                    Text("👑", fontSize = 11.sp, modifier = Modifier.align(Alignment.TopStart))
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(borderColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(player.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(NeonGreen)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = player.name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = player.uid,
                fontSize = 9.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
