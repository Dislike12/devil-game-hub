package com.devilgamehub.games.ludo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Phonelink
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devilgamehub.ui.theme.*

@Composable
fun LudoMenuScreen(
    onBackClick: () -> Unit,
    onPlayOnlineClick: () -> Unit,
    onPlayOfflineClick: () -> Unit,
    onPlayWithFriendsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        // Background Ambient Glows
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonPink.copy(alpha = 0.18f), Color.Transparent)
                ),
                radius = size.width / 1.4f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(SurfaceDark)
                        .border(1.dp, NeonPink, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "DEVIL ",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = NeonRed
                    )
                    Text(
                        text = "GAME HUB",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }

            // Hero Graphic Section (Matching Screenshot 1)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 10.dp)
            ) {
                // Crown and Ludo title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "🎲", fontSize = 28.sp)
                    Text(text = "👑", fontSize = 36.sp)
                    Text(
                        text = "Ludo",
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFFD700) // Gold Title Font
                    )
                    Text(text = "🎲", fontSize = 28.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3D Perspective Board Graphic Card
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF2A0A10), Color(0xFF101830))
                            )
                        )
                        .border(
                            2.dp,
                            Brush.horizontalGradient(listOf(NeonRed, NeonGreen, NeonCyan, NeonPurple)),
                            RoundedCornerShape(32.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Casino,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                            Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(Color(0xFF10B981)))
                            Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(Color(0xFF3B82F6)))
                            Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(Color(0xFFF59E0B)))
                        }
                    }
                }
            }

            // 3 Main Mode Option Buttons (Matching Screenshot 1)
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                // Button 1: Play Online
                LudoModePillButton(
                    title = "Play Online",
                    subtitle = "Play with Friends & Other Players",
                    icon = Icons.Default.Group,
                    rightBadgeIcon = Icons.Default.Wifi,
                    gradientColors = listOf(Color(0xFFFF0055), Color(0xFFB0003A)),
                    borderColor = NeonPink,
                    onClick = onPlayOnlineClick
                )

                // Button 2: Play Offline
                LudoModePillButton(
                    title = "Play Offline",
                    subtitle = "Play on Same Device",
                    icon = Icons.Default.Phonelink,
                    gradientColors = listOf(Color(0xFF0070F3), Color(0xFF0038A8)),
                    borderColor = NeonCyan,
                    onClick = onPlayOfflineClick
                )

                // Button 3: Play with Friends
                LudoModePillButton(
                    title = "Play with Friends",
                    subtitle = "Play with Your Friends",
                    icon = Icons.Default.Group,
                    gradientColors = listOf(Color(0xFF8B5CF6), Color(0xFF4C1D95)),
                    borderColor = NeonPurple,
                    onClick = onPlayWithFriendsClick
                )
            }
        }
    }
}

@Composable
fun LudoModePillButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    rightBadgeIcon: ImageVector? = null,
    gradientColors: List<Color>,
    borderColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.horizontalGradient(gradientColors))
            .border(2.dp, borderColor, RoundedCornerShape(26.dp))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column {
                    Text(
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            rightBadgeIcon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
