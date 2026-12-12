package com.devilgamehub.ui.screens.chat

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.devilgamehub.data.model.ChatMessage
import com.devilgamehub.data.model.Friend
import com.devilgamehub.ui.theme.*

@Composable
fun ChatScreen(
    friendUid: String,
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val messages by viewModel.messages.collectAsState()
    val friendInfo by viewModel.friendInfo.collectAsState()
    val messageInput by viewModel.messageInput.collectAsState()
    val sendingError by viewModel.sendingError.collectAsState()
    val selectedMessageIds by viewModel.selectedMessageIds.collectAsState()
    val listState = rememberLazyListState()

    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    val isSelectionMode = selectedMessageIds.isNotEmpty()

    // BackHandler 1: Exit selection mode first if active
    BackHandler(enabled = isSelectionMode) {
        viewModel.clearSelection()
    }

    // BackHandler 2: Trigger exit cleanup if not in selection mode
    BackHandler(enabled = !isSelectionMode) {
        viewModel.onExitChat { onBack() }
    }

    LaunchedEffect(friendUid) {
        viewModel.initChat(friendUid)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    LaunchedEffect(sendingError) {
        sendingError?.let { err ->
            Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
            viewModel.clearSendingError()
        }
    }

    val friend = friendInfo ?: Friend(
        uid = friendUid,
        authUid = friendUid,
        name = "Gamer",
        isOnline = true,
        currentActivity = "Online • Devil Game Hub"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        // Devil Gamepad Watermark in Background
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            DevilGamepadWatermark(modifier = Modifier.size(220.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding()
        ) {
            // Top Header: Selection Toolbar when selecting, normal ChatHeaderPanel otherwise
            if (isSelectionMode) {
                ChatSelectionHeaderToolbar(
                    selectedCount = selectedMessageIds.size,
                    onCloseClick = { viewModel.clearSelection() },
                    onCopyClick = { viewModel.copySelectedMessages(context) },
                    onSelectAllClick = { viewModel.selectAllMessages() },
                    onDeleteClick = { showDeleteConfirmDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            } else {
                ChatHeaderPanel(
                    friend = friend,
                    onBackClick = {
                        viewModel.onExitChat { onBack() }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            // 2. Chat Message Stream Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (messages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.ChatBubbleOutline,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No messages yet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Start a conversation with ${friend.name}!",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Date Divider
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SurfaceDark)
                                        .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Today",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        items(messages) { msg ->
                            val isOutgoing = msg.senderUid == viewModel.currentUid
                            val isSelected = selectedMessageIds.contains(msg.messageId)

                            ChatBubbleRow(
                                message = msg,
                                friend = friend,
                                isOutgoing = isOutgoing,
                                isSelected = isSelected,
                                isSelectionMode = isSelectionMode,
                                onBubbleClick = {
                                    if (isSelectionMode) {
                                        viewModel.toggleMessageSelection(msg.messageId)
                                    }
                                },
                                onBubbleLongClick = {
                                    viewModel.toggleMessageSelection(msg.messageId)
                                }
                            )
                        }
                    }
                }
            }

            // 3. Bottom Message Input Bar with Multiline Support & Send Button
            ChatBottomInputBar(
                text = messageInput,
                onTextChanged = { viewModel.onMessageInputChange(it) },
                onSendClick = { viewModel.sendMessage() },
                onAttachmentClick = {
                    Toast.makeText(context, "Attachment Options", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        // Delete Confirmation Dialog (Stacked Vertical 3-Row Layout)
        if (showDeleteConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmDialog = false },
                title = {
                    Text(
                        text = "Delete ${selectedMessageIds.size} message(s)?",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Choose deletion option for selected messages:",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )

                        // Row 1: Full-width "Delete for Everyone" button
                        Button(
                            onClick = {
                                showDeleteConfirmDialog = false
                                viewModel.deleteSelectedForEveryone()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Delete for Everyone", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        // Row 2: Full-width "Delete for Me" button
                        Button(
                            onClick = {
                                showDeleteConfirmDialog = false
                                viewModel.deleteSelectedForMe()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Delete for Me", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        // Row 3: Centered "Cancel" button on its own row at bottom
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            TextButton(
                                onClick = { showDeleteConfirmDialog = false }
                            ) {
                                Text("Cancel", color = TextSecondary, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                },
                confirmButton = {},
                containerColor = SurfaceDark
            )
        }
    }
}

@Composable
fun ChatSelectionHeaderToolbar(
    selectedCount: Int,
    onCloseClick: () -> Unit,
    onCopyClick: () -> Unit,
    onSelectAllClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF2A0A10), Color(0xFF1E1035))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(listOf(NeonPink, NeonCyan)),
                shape = RoundedCornerShape(32.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onCloseClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "$selectedCount selected",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onCopyClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        tint = NeonCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(onClick = onSelectAllClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.SelectAll,
                        contentDescription = "Select All",
                        tint = NeonPurple,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(onClick = onDeleteClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = NeonRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatHeaderPanel(
    friend: Friend,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF2A0A10), Color(0xFF0F0B1C))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(listOf(NeonPink, NeonPurple)),
                shape = RoundedCornerShape(32.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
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
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Avatar photo with red glowing status border
                Box(modifier = Modifier.size(42.dp)) {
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
                                .border(1.5.dp, NeonRed, CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color(0xFF7C3AED))
                                .border(1.5.dp, NeonRed, CircleShape),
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
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (!friend.name.contains("👑")) "${friend.name} 👑" else friend.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (friend.isOnline) NeonGreen else TextMuted)
                        )
                        Text(
                            text = friend.currentActivity,
                            fontSize = 11.sp,
                            color = if (friend.isOnline) NeonGreen else TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatBubbleRow(
    message: ChatMessage,
    friend: Friend,
    isOutgoing: Boolean,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    onBubbleClick: () -> Unit = {},
    onBubbleLongClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (isOutgoing) Arrangement.End else Arrangement.Start,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            if (!isOutgoing) {
                // Incoming Avatar on left
                Box(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(34.dp)
                ) {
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
                                .border(1.dp, NeonRed, CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color(0xFF7C3AED))
                                .border(1.dp, NeonRed, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = friend.initial,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Message Bubble (With long press selection support and glowing highlight)
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isOutgoing) 18.dp else 4.dp,
                            bottomEnd = if (isOutgoing) 4.dp else 18.dp
                        )
                    )
                    .background(
                        when {
                            isSelected -> Brush.horizontalGradient(listOf(NeonCyan.copy(alpha = 0.4f), NeonPurple.copy(alpha = 0.4f)))
                            isOutgoing -> Brush.horizontalGradient(listOf(Color(0xFFFF007F), Color(0xFFA855F7)))
                            else -> Brush.horizontalGradient(listOf(SurfaceDark, Color(0xFF1E1B2E)))
                        }
                    )
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) NeonCyan else if (isOutgoing) NeonPink else SurfaceBorder,
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isOutgoing) 18.dp else 4.dp,
                            bottomEnd = if (isOutgoing) 4.dp else 18.dp
                        )
                    )
                    .combinedClickable(
                        onClick = {
                            if (isSelectionMode) onBubbleClick()
                        },
                        onLongClick = {
                            onBubbleLongClick()
                        }
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = message.formattedTime.ifBlank { "Just now" },
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBottomInputBar(
    text: String,
    onTextChanged: (String) -> Unit,
    onSendClick: () -> Unit,
    onAttachmentClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceDark)
            .border(1.dp, NeonPink, RoundedCornerShape(24.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Paperclip Attachment Button
            IconButton(
                onClick = onAttachmentClick,
                modifier = Modifier
                    .size(36.dp)
                    .align(Alignment.CenterVertically)
            ) {
                Icon(
                    imageVector = Icons.Default.AttachFile,
                    contentDescription = "Attach",
                    tint = NeonPink,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Multiline Input Text Field (expands up to 4 lines, then scrolls)
            OutlinedTextField(
                value = text,
                onValueChange = onTextChanged,
                placeholder = {
                    Text(
                        text = "Type a message...",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                },
                singleLine = false,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.weight(1f)
            )

            // Emoji Icon Button
            IconButton(
                onClick = {},
                modifier = Modifier
                    .size(36.dp)
                    .align(Alignment.CenterVertically)
            ) {
                Icon(
                    imageVector = Icons.Default.SentimentSatisfiedAlt,
                    contentDescription = "Emoji",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Magenta Circular Send Button
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .align(Alignment.CenterVertically)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(NeonPink, NeonPurple))
                    )
                    .clickable { onSendClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun DevilGamepadWatermark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val pinkColor = NeonPink.copy(alpha = 0.08f)
        drawCircle(
            color = pinkColor,
            radius = size.width / 2.2f,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
