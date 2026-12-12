package com.devilgamehub.ui.screens.notifications

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devilgamehub.data.model.AppNotification
import com.devilgamehub.data.model.NotificationCategory
import com.devilgamehub.data.model.NotificationType
import com.devilgamehub.ui.components.GlassHeader
import com.devilgamehub.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel,
    onNavigateToGame: (String) -> Unit = {},
    onNavigateToLibrary: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val notifications by viewModel.filteredNotifications.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val recentlyDeleted by viewModel.recentlyDeletedItem.collectAsState()

    var showClearAllDialog by remember { mutableStateOf(false) }

    // Show Snackbar with UNDO action on item deletion
    LaunchedEffect(recentlyDeleted) {
        recentlyDeleted?.let { item ->
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = "Notification deleted",
                    actionLabel = "UNDO",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.undoDelete()
                }
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = SurfaceDark,
                    contentColor = TextPrimary,
                    actionColor = NeonCyan,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        containerColor = VoidBlack
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(VoidBlack)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 115.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. Top App Header
                item {
                    GlassHeader(
                        subtitle = "DYNAMIC GAME PLATFORM",
                        onProfileClick = onNavigateToProfile
                    )
                }

                // 2. Notifications Hero Banner Card
                item {
                    NotificationsHeroBanner(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                // 3. Category Filter Chips (All, Friends, Games, Updates, System)
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 10.dp)
                    ) {
                        val categories = NotificationCategory.values()
                        items(categories) { category ->
                            val isSelected = category == selectedCategory
                            NotificationCategoryChip(
                                category = category,
                                isSelected = isSelected,
                                onClick = { viewModel.selectCategory(category) }
                            )
                        }
                    }
                }

                // Empty State
                if (notifications.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsOff,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No Notifications",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "You're all caught up! Check back later.",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                // 4. Notifications List with Swipe-To-Dismiss
                items(
                    items = notifications,
                    key = { it.id }
                ) { notification ->
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { dismissValue ->
                            if (dismissValue == SwipeToDismissBoxValue.StartToEnd || dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                viewModel.deleteNotification(notification.id)
                                true
                            } else false
                        }
                    )

                    SwipeToDismissBox(
                        state = dismissState,
                        backgroundContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(NeonRed.copy(alpha = 0.85f))
                                    .padding(horizontal = 24.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = "Delete",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        },
                        content = {
                            NotificationRowCard(
                                notification = notification,
                                onActionClick = {
                                    viewModel.markAsRead(notification.id)
                                    when (notification.type) {
                                        NotificationType.FRIEND_REQUEST -> {
                                            Toast.makeText(context, "Friend Request Accepted!", Toast.LENGTH_SHORT).show()
                                        }
                                        NotificationType.GAME_UPDATE -> {
                                            Toast.makeText(context, "Updating Game...", Toast.LENGTH_SHORT).show()
                                            onNavigateToGame(notification.gameId)
                                        }
                                        NotificationType.DAILY_REWARD -> {
                                            Toast.makeText(context, "🎁 Daily Reward Claimed! +500 Coins", Toast.LENGTH_SHORT).show()
                                        }
                                        NotificationType.NEW_EVENT -> {
                                            onNavigateToGame(notification.gameId)
                                        }
                                        NotificationType.LEADERBOARD_UPDATE -> {
                                            Toast.makeText(context, "Opening Leaderboards...", Toast.LENGTH_SHORT).show()
                                        }
                                        NotificationType.ANNOUNCEMENT -> {
                                            onNavigateToLibrary()
                                        }
                                    }
                                },
                                onCardClick = {
                                    viewModel.markAsRead(notification.id)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                    )
                }

                // 5. Clear All Notifications Button
                if (notifications.isNotEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            OutlinedButton(
                                onClick = { showClearAllDialog = true },
                                border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth(0.7f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = NeonPink,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Clear All Notifications",
                                    fontSize = 12.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Clear All Confirmation Dialog
            if (showClearAllDialog) {
                AlertDialog(
                    onDismissRequest = { showClearAllDialog = false },
                    title = {
                        Text(
                            text = "Clear All Notifications?",
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    },
                    text = {
                        Text(
                            text = "Are you sure you want to delete all notifications? This action cannot be undone.",
                            color = TextSecondary
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showClearAllDialog = false
                                viewModel.clearAll()
                                Toast.makeText(context, "All notifications cleared", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text("Clear All", color = NeonRed, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showClearAllDialog = false }) {
                            Text("Cancel", color = TextSecondary)
                        }
                    },
                    containerColor = SurfaceDark
                )
            }
        }
    }
}

@Composable
fun NotificationsHeroBanner(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF1E1035), Color(0xFF0F0B1C))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(listOf(NeonPink, NeonCyan)),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(NeonPink.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications Icon",
                            tint = NeonPink,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = "Notifications",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Stay updated with your games, friends and events!",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            // Dual Controllers Graphic
            Canvas(modifier = Modifier.size(56.dp)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(NeonPink.copy(alpha = 0.4f), Color.Transparent)
                    ),
                    radius = 32.dp.toPx()
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(NeonPurple, NeonPink, NeonCyan)),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
fun NotificationCategoryChip(
    category: NotificationCategory,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val (label, icon) = when (category) {
        NotificationCategory.ALL -> "All" to null
        NotificationCategory.FRIENDS -> "Friends" to Icons.Default.People
        NotificationCategory.GAMES -> "Games" to Icons.Default.SportsEsports
        NotificationCategory.UPDATES -> "Updates" to Icons.Default.Download
        NotificationCategory.SYSTEM -> "System" to Icons.Default.Settings
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) {
                    Brush.horizontalGradient(listOf(NeonCyan, NeonBlue))
                } else {
                    Brush.horizontalGradient(listOf(SurfaceDark, SurfaceLightDark))
                }
            )
            .border(
                width = 1.dp,
                color = if (isSelected) NeonCyan else SurfaceBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = label,
                    tint = if (isSelected) VoidBlack else TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                color = if (isSelected) VoidBlack else TextPrimary
            )
        }
    }
}

@Composable
fun NotificationRowCard(
    notification: AppNotification,
    onActionClick: () -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (typeIcon, iconTint) = when (notification.type) {
        NotificationType.FRIEND_REQUEST -> Icons.Default.PersonAdd to NeonCyan
        NotificationType.GAME_UPDATE -> Icons.Default.SportsEsports to NeonPink
        NotificationType.DAILY_REWARD -> Icons.Default.CardGiftcard to NeonAmber
        NotificationType.NEW_EVENT -> Icons.Default.Event to NeonPurple
        NotificationType.LEADERBOARD_UPDATE -> Icons.Default.EmojiEvents to NeonAmber
        NotificationType.ANNOUNCEMENT -> Icons.Default.Campaign to NeonCyan
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceDark)
            .border(
                width = 1.dp,
                color = if (!notification.isRead) NeonPurple.copy(alpha = 0.6f) else SurfaceBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onCardClick() }
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Unread Indicator Dot + Icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Unread Indicator Dot on Left
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (!notification.isRead) NeonPink else TextMuted)
                )

                Spacer(modifier = Modifier.width(10.dp))

                // Notification Type Icon Box
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceLightDark)
                        .border(1.dp, iconTint.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = typeIcon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Title & Message Content
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = notification.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = notification.timestamp,
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = notification.message,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (notification.subtitle.isNotBlank()) {
                        Text(
                            text = notification.subtitle,
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Action Button (Accept/Reject or Update or Claim or View)
            if (notification.type == NotificationType.FRIEND_REQUEST) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onActionClick,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(text = "Accept", fontSize = 11.sp, color = NeonGreen, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onActionClick,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonRed.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = null, tint = NeonRed, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(text = "Reject", fontSize = 11.sp, color = NeonRed, fontWeight = FontWeight.Bold)
                    }
                }
            } else if (notification.actionText.isNotBlank()) {
                OutlinedButton(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonPurple),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    if (notification.type == NotificationType.GAME_UPDATE) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                    } else if (notification.type == NotificationType.DAILY_REWARD) {
                        Icon(imageVector = Icons.Default.CardGiftcard, contentDescription = null, tint = NeonPink, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    Text(
                        text = if (notification.type == NotificationType.NEW_EVENT || notification.type == NotificationType.LEADERBOARD_UPDATE || notification.type == NotificationType.ANNOUNCEMENT) "${notification.actionText} →" else notification.actionText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
