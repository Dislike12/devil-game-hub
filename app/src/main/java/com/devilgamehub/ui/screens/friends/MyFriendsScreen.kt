package com.devilgamehub.ui.screens.friends

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.devilgamehub.data.model.Friend
import com.devilgamehub.ui.components.GlassHeader
import com.devilgamehub.ui.theme.*

@Composable
fun MyFriendsScreen(
    viewModel: FriendsViewModel,
    onBack: () -> Unit,
    onNavigateToChat: (String) -> Unit = {},
    onPlayTogether: (String) -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val context = LocalContext.current
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterTab by viewModel.filterTab.collectAsState()
    val displayedFriends by viewModel.displayedFriendsList.collectAsState()
    val onlineFriends by viewModel.rawOnlineFriends.collectAsState()
    val offlineFriends by viewModel.rawOfflineFriends.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 115.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Top Glass Header
            item {
                GlassHeader(
                    subtitle = "DYNAMIC GAME PLATFORM",
                    onProfileClick = onNavigateToProfile
                )
            }

            // 2. My Friends Hero Banner Card (With Back Arrow)
            item {
                MyFriendsHeroBanner(
                    onBackClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // 3. Search Bar with Red QR Scanner Icon
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(SurfaceDark)
                        .border(1.dp, NeonRed.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.onSearchQueryChange(it) },
                            placeholder = {
                                Text(
                                    text = "Search friends by name or UID...",
                                    fontSize = 13.sp,
                                    color = TextMuted
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan QR",
                            tint = NeonRed,
                            modifier = Modifier
                                .size(22.dp)
                                .clickable {
                                    Toast.makeText(context, "QR Scanner Ready: Scan Player Code", Toast.LENGTH_SHORT).show()
                                }
                        )
                    }
                }
            }

            // 4. Three Filter Tabs (All Friends, Online, Offline)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val totalCount = onlineFriends.size + offlineFriends.size

                    FilterTabBadge(
                        label = "All Friends ($totalCount)",
                        icon = Icons.Default.People,
                        iconTint = Color.White,
                        isSelected = filterTab == FriendsFilterTab.ALL,
                        onClick = { viewModel.selectFilterTab(FriendsFilterTab.ALL) },
                        modifier = Modifier.weight(1.2f)
                    )

                    FilterTabBadge(
                        label = "Online (${onlineFriends.size})",
                        statusDotColor = NeonGreen,
                        isSelected = filterTab == FriendsFilterTab.ONLINE,
                        onClick = { viewModel.selectFilterTab(FriendsFilterTab.ONLINE) },
                        modifier = Modifier.weight(1f)
                    )

                    FilterTabBadge(
                        label = "Offline (${offlineFriends.size})",
                        statusDotColor = TextMuted,
                        isSelected = filterTab == FriendsFilterTab.OFFLINE,
                        onClick = { viewModel.selectFilterTab(FriendsFilterTab.OFFLINE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 5. Scrollable Friends List Items (Direct 1-to-1 Chat Navigation on Tap)
            if (displayedFriends.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.People,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No Friends Found",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Add players using their unique UID to connect and play together!",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(displayedFriends) { friend ->
                    MyFriendRowCard(
                        friend = friend,
                        onClick = { onNavigateToChat(friend.authUid.ifBlank { friend.uid }) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MyFriendsHeroBanner(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF2A0A10), Color(0xFF0F0B1C))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(listOf(NeonRed, NeonPurple)),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0x33FF2A6D))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(NeonRed.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.People,
                        contentDescription = "My Friends Icon",
                        tint = NeonRed,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column {
                    Text(
                        text = "My Friends",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "All your gaming friends in one place!",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Red Glowing Devil Horns 3D Graphic
            Canvas(modifier = Modifier.size(54.dp)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(NeonRed.copy(alpha = 0.5f), Color.Transparent)
                    ),
                    radius = 30.dp.toPx()
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(NeonRed, NeonPink, NeonPurple)),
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
fun FilterTabBadge(
    label: String,
    icon: ImageVector? = null,
    iconTint: Color = Color.White,
    statusDotColor: Color? = null,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) NeonRed else SurfaceDark)
            .border(
                width = 1.dp,
                color = if (isSelected) NeonRed else SurfaceBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
            }

            statusDotColor?.let {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(it)
                )
            }

            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MyFriendRowCard(
    friend: Friend,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceDark)
            .border(
                width = 1.dp,
                color = if (friend.isOnline) NeonGreen.copy(alpha = 0.6f) else SurfaceBorder,
                shape = RoundedCornerShape(18.dp)
            )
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
                // Avatar circle with glowing green/red status border
                Box(modifier = Modifier.size(46.dp)) {
                    if (friend.avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(friend.avatarUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = friend.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .border(1.5.dp, if (friend.isOnline) NeonGreen else NeonRed, CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color(friend.avatarBgColor))
                                .border(1.5.dp, if (friend.isOnline) NeonGreen else NeonRed, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = friend.initial,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    }

                    // Online Status Dot at bottom right
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(if (friend.isOnline) NeonGreen else TextMuted)
                            .border(1.5.dp, VoidBlack, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = friend.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = friend.currentActivity,
                        fontSize = 11.sp,
                        color = if (friend.isOnline) NeonGreen else TextMuted,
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
