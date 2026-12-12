package com.devilgamehub.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.devilgamehub.ui.theme.*

@Composable
fun BottomNavBar(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    // Hide navigation bar on login, player, chat, or ANY Ludo screen
    if (currentRoute == null ||
        currentRoute.startsWith("login") ||
        currentRoute.startsWith("player") ||
        currentRoute.startsWith("chat") ||
        currentRoute.startsWith("ludo")
    ) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // 1. Dark Pill Background Container (Height = 60.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(SurfaceDark)
                .border(
                    width = 1.dp,
                    color = SurfaceBorder,
                    shape = RoundedCornerShape(30.dp)
                )
        )

        // 2. Navigation Items Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Screen.bottomNavItems.forEach { screen ->
                val isSelected = currentDestination?.hierarchy?.any {
                    it.route != null && it.route!!.startsWith(screen.route)
                } == true

                val isCenterGamesButton = screen.route == Screen.Library.route

                if (isCenterGamesButton) {
                    // Reserve central space for elevated button
                    Spacer(modifier = Modifier.width(52.dp))
                } else {
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) NeonCyan else TextMuted,
                        label = "iconTint"
                    )

                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) TextPrimary else TextMuted,
                        label = "textColor"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            screen.icon?.let { icon ->
                                Icon(
                                    imageVector = icon,
                                    contentDescription = screen.title,
                                    tint = iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            if (screen.route == Screen.Notifications.route) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 4.dp, y = (-2).dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(NeonRed)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = screen.title,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor
                        )
                    }
                }
            }
        }

        // 3. Central Elevated Game Button
        val gamesScreen = Screen.Library
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-8).dp)
                .size(54.dp)
                .shadow(10.dp, CircleShape, spotColor = NeonPink)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(NeonPurple, NeonPink)
                    )
                )
                .border(2.dp, NeonCyan, CircleShape)
                .clickable {
                    navController.navigate(gamesScreen.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            gamesScreen.icon?.let { icon ->
                Icon(
                    imageVector = icon,
                    contentDescription = gamesScreen.title,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}
