package com.devilgamehub.ui.screens.profile

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.devilgamehub.ui.components.GlassHeader
import com.devilgamehub.ui.theme.*

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigateToLibrary: () -> Unit = {},
    onNavigateToFavorites: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current

    val name = viewModel.userDisplayName
    val email = viewModel.userEmail
    val uid = viewModel.uniqueUid
    val photoUrl = viewModel.userPhotoUrl

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var editNameInput by remember { mutableStateOf(name) }

    var showLogoutDialog by remember { mutableStateOf(false) }
    var activeModalTitle by remember { mutableStateOf<String?>(null) }
    var activeModalText by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 115.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        GlassHeader(
                            userName = name,
                            subtitle = "DYNAMIC GAME PLATFORM",
                            onProfileClick = {}
                        )
                    }

                    // Settings Gear Icon Button (Top Right)
                    IconButton(
                        onClick = { onNavigateToSettings() },
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = TextPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // 2. User Profile Hero Section
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    // Profile Photo Avatar with Glowing Gradient Border & Edit Button
                    Box(
                        modifier = Modifier.size(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(
                                    Brush.sweepGradient(
                                        listOf(NeonCyan, NeonPurple, NeonPink, NeonCyan)
                                    )
                                )
                                .padding(3.dp)
                        ) {
                            if (photoUrl.isNotBlank()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(photoUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(Color(0xFF2563EB)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = name.take(1).uppercase(),
                                        fontSize = 42.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Edit Pencil Button (Bottom Right)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(SurfaceDark)
                                .border(1.5.dp, NeonCyan, CircleShape)
                                .clickable {
                                    editNameInput = name
                                    showEditProfileDialog = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Profile",
                                tint = NeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // User Name & Verified Blue Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = name,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Verified",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Unique UID & Copy Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("UID", uid)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "UID copied to clipboard!", Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "UID: $uid",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy UID",
                            tint = TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Online Status Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(NeonGreen)
                        )
                        Text(
                            text = "Online",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonGreen
                        )
                    }
                }
            }

            // 3. Gaming Level & XP Progress Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(SurfaceDark)
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(listOf(NeonPurple, NeonCyan)),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Level Shield Badge
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(NeonPurple, Color(0xFF6B21A8)))
                                )
                                .border(2.dp, NeonPurple, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = NeonAmber,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Lv. ${viewModel.level}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        // Title & Progress Bar
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (viewModel.level > 1) "Gaming Pro" else "Novice Gamer",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${viewModel.currentXp} / ${viewModel.nextLevelXp} XP",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // XP Progress Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceLightDark)
                            ) {
                                val progressFraction = (viewModel.currentXp.toFloat() / viewModel.nextLevelXp.toFloat()).coerceIn(0.1f, 1f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(progressFraction)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(NeonCyan, NeonPurple, NeonPink)
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // 4. Stats Grid (4 Metric Cards)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatCard(
                        count = viewModel.gamesPlayedCount.toString(),
                        label = "Games",
                        icon = Icons.Default.SportsEsports,
                        borderColor = NeonPurple,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatCard(
                        count = viewModel.achievementsCount.toString(),
                        label = "Achievements",
                        icon = Icons.Default.EmojiEvents,
                        borderColor = NeonAmber,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatCard(
                        count = viewModel.friendsCount.toString(),
                        label = "Friends",
                        icon = Icons.Default.People,
                        borderColor = NeonCyan,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatCard(
                        count = viewModel.dayStreak.toString(),
                        label = "Day Streak",
                        icon = Icons.Default.Whatshot,
                        borderColor = NeonPink,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 5. Profile Menu Items List (8 Clickable Options)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileMenuItem(
                        icon = Icons.Default.SportsEsports,
                        title = "My Library",
                        subtitle = "Your downloaded & saved games",
                        tint = NeonPurple,
                        onClick = { onNavigateToLibrary() }
                    )

                    ProfileMenuItem(
                        icon = Icons.Default.EmojiEvents,
                        title = "Achievements",
                        subtitle = "View your badges and rewards",
                        tint = NeonAmber,
                        onClick = { onNavigateToFavorites() }
                    )

                    ProfileMenuItem(
                        icon = Icons.Default.BarChart,
                        title = "Game Stats",
                        subtitle = "Your gaming activity and progress",
                        tint = NeonCyan,
                        onClick = {
                            activeModalTitle = "Game Stats"
                            activeModalText = "Total Play Time: 142 Hours\nWin Rate: 78.4%\nFavorite Category: Action Games"
                        }
                    )

                    ProfileMenuItem(
                        icon = Icons.Default.CardGiftcard,
                        title = "Rewards & Coins",
                        subtitle = "Claim rewards, daily bonus and offers",
                        tint = NeonPink,
                        onClick = {
                            Toast.makeText(context, "🎁 Daily Bonus Claimed! +250 Cyber Coins", Toast.LENGTH_SHORT).show()
                        }
                    )

                    ProfileMenuItem(
                        icon = Icons.Default.Security,
                        title = "Account & Security",
                        subtitle = "Manage your account, email and security",
                        tint = NeonCyan,
                        onClick = {
                            activeModalTitle = "Account & Security"
                            activeModalText = "Email: $email\nAuth Provider: Google Sign-In\nSecurity Status: Protected"
                        }
                    )

                    ProfileMenuItem(
                        icon = Icons.Default.Settings,
                        title = "Settings",
                        subtitle = "App, download and notification preferences",
                        tint = NeonPurple,
                        onClick = { onNavigateToSettings() }
                    )

                    ProfileMenuItem(
                        icon = Icons.AutoMirrored.Filled.Help,
                        title = "Help & Support",
                        subtitle = "Get help, report issues or contact us",
                        tint = NeonPink,
                        onClick = {
                            activeModalTitle = "Help & Support"
                            activeModalText = "Contact Support: support@devilgamehub.com\nDiscord: discord.gg/devilgamehub"
                        }
                    )

                    ProfileMenuItem(
                        icon = Icons.Default.Info,
                        title = "About Devil Game Hub",
                        subtitle = "App version, terms and privacy policy",
                        tint = NeonCyan,
                        onClick = {
                            activeModalTitle = "About Devil Game Hub"
                            activeModalText = "Devil Game Hub v1.0\nDynamic Gaming Platform\nBuilt with Kotlin & Jetpack Compose"
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Sign Out Button
                    OutlinedButton(
                        onClick = { showLogoutDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout",
                            tint = NeonRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sign Out of Account",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonRed
                        )
                    }
                }
            }
        }

        // Edit Profile Name Dialog
        if (showEditProfileDialog) {
            AlertDialog(
                onDismissRequest = { showEditProfileDialog = false },
                title = {
                    Text(text = "Edit Profile Name", fontWeight = FontWeight.Bold, color = TextPrimary)
                },
                text = {
                    OutlinedTextField(
                        value = editNameInput,
                        onValueChange = { editNameInput = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = SurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (editNameInput.isNotBlank()) {
                                viewModel.updateDisplayName(editNameInput)
                                Toast.makeText(context, "Profile Name Updated!", Toast.LENGTH_SHORT).show()
                                showEditProfileDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                    ) {
                        Text("Save", color = VoidBlack, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditProfileDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = SurfaceDark
            )
        }

        // Info Modal Sheet for Menu Items
        if (activeModalTitle != null) {
            AlertDialog(
                onDismissRequest = { activeModalTitle = null },
                title = {
                    Text(text = activeModalTitle!!, fontWeight = FontWeight.Bold, color = TextPrimary)
                },
                text = {
                    Text(text = activeModalText ?: "", color = TextSecondary, fontSize = 13.sp)
                },
                confirmButton = {
                    TextButton(onClick = { activeModalTitle = null }) {
                        Text("Close", color = NeonCyan, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = SurfaceDark
            )
        }

        // Logout Confirmation Dialog
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = {
                    Text(text = "Sign Out?", fontWeight = FontWeight.Bold, color = TextPrimary)
                },
                text = {
                    Text(
                        text = "Are you sure you want to sign out of Devil Game Hub? You will need to sign in with Google again.",
                        color = TextSecondary
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showLogoutDialog = false
                            viewModel.logout { onLogout() }
                        }
                    ) {
                        Text("Sign Out", color = NeonRed, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = SurfaceDark
            )
        }
    }
}

@Composable
fun ProfileStatCard(
    count: String,
    label: String,
    icon: ImageVector,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceDark)
            .border(1.dp, borderColor.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
            .padding(vertical = 12.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = borderColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = count,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary
            )
            Text(
                text = label,
                fontSize = 10.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceDark)
            .border(1.dp, SurfaceBorder, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SurfaceLightDark)
                        .border(1.dp, tint.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
