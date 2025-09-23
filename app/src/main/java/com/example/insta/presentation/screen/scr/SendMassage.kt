package com.example.insta.presentation.screen.scr

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.insta.R
import com.example.insta.common.ImageUtils
import com.example.insta.data.model.DirectMessage
import com.example.insta.data.model.User
import com.example.insta.presentation.screen.viewModel.ChatViewModel
import com.example.insta.presentation.screen.viewModel.MessageBubbleColors
import com.example.insta.presentation.screen.viewModel.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    otherUserId: String,
    otherUserName: String,
    viewModel: ChatViewModel = koinViewModel(),
    userViewModel: UserViewModel = koinViewModel(),
    onBackClick: () -> Unit = {}
) {
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser
    val messages by viewModel.messages.collectAsState()
    val error by viewModel.error.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var messageText by remember { mutableStateOf("") }

    // Fetch other user's profile
    val otherUser by userViewModel.userProfile.collectAsState()
    val isUserLoading by userViewModel.isLoading.collectAsState()

    // Fetch user profile when screen loads
    LaunchedEffect(otherUserId) {
        userViewModel.getUserById(otherUserId)
    }

    // Error handling
    error?.let {
        LaunchedEffect(it) {
            viewModel.clearError()
        }
    }

    // Start listening to messages when screen is shown
    LaunchedEffect(Unit) {
        currentUser?.uid?.let { userId ->
            viewModel.listenToMessages(userId, otherUserId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Show user profile image with base64 conversion
                        if (!isUserLoading && otherUser != null) {
                            Box(
                                modifier = Modifier.size(32.dp)
                            ) {
                                // Try to load base64 image first
                                ImageUtils.base64ToBitmap(otherUser!!.profilePictureUrl)?.let { bitmap ->
                                    Image(
                                        bitmap = bitmap.asImageBitmap(),
                                        contentDescription = "${otherUser!!.username}'s profile",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } ?: run {
                                    // Fallback to default drawable
                                    Image(
                                        painter = painterResource(id = R.drawable.user),
                                        contentDescription = "${otherUser!!.username}'s profile",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.Gray)
                            )
                        }

                        Column {
                            Text(
                                text = otherUser?.username ?: otherUserName,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            // Show online status or last seen
                            Text(
                                text = if (otherUser?.isOnline == true) "online" else "last seen recently",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
        ) {
            if (isLoading || isUserLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    MessagesList(
                        messages = messages,
                        currentUserId = currentUser?.uid ?: "",
                        otherUser = otherUser,
                        onLikeMessage = { conversationId, messageId, isLiked ->
                            viewModel.toggleLikeMessage(conversationId, messageId, isLiked)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    MessageInput(
                        messageText = messageText,
                        onMessageChange = { messageText = it },
                        onSendMessage = {
                            currentUser?.uid?.let { userId ->
                                viewModel.sendMessage(userId, otherUserId, messageText)
                                messageText = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    )
                    Spacer(modifier = Modifier.height(37.dp))
                }
            }
        }
    }
}

@Composable
fun MessagesList(
    messages: List<DirectMessage>,
    currentUserId: String,
    otherUser: User?,
    onLikeMessage: (String, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        reverseLayout = true
    ) {
        items(messages.reversed()) { message ->
            MessageBubble(
                message = message,
                isOwnMessage = currentUserId == message.senderId,
                otherUser = otherUser,
                onLikeMessage = onLikeMessage
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
fun MessageBubble(
    message: DirectMessage,
    isOwnMessage: Boolean,
    otherUser: User?,
    onLikeMessage: (String, String, Boolean) -> Unit
) {
    val alignment = if (isOwnMessage) Alignment.End else Alignment.Start
    val colors = if (isOwnMessage) {
        MessageBubbleColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    } else {
        MessageBubbleColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalAlignment = alignment
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = colors.containerColor,
                contentColor = colors.contentColor
            ),
            shape = RoundedCornerShape(
                topStart = if (isOwnMessage) 16.dp else 4.dp,
                topEnd = if (isOwnMessage) 4.dp else 16.dp,
                bottomStart = 16.dp,
                bottomEnd = 16.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                if (message.isMedia) {
                    // For media messages - handle base64 media
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // Try to load base64 media first
                            ImageUtils.base64ToBitmap(message.mediaUrl)?.let { bitmap ->
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Media",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } ?: run {
                                // Fallback to URL loading or default placeholder
                                AsyncImage(
                                    model = message.mediaUrl, // This will be a URL if not base64
                                    contentDescription = "Media",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                    placeholder = painterResource(id = R.drawable.user) // Default placeholder
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = SimpleDateFormat("HH:mm", Locale.getDefault())
                            .format(message.timestamp.toDate()),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // Like button and status indicator
        Row(
            horizontalArrangement = if (isOwnMessage) Arrangement.End else Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isOwnMessage) {
                Text(
                    text = if (message.isSeen) "Seen" else "Sent",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            } else {
                IconButton(
                    onClick = {
                        onLikeMessage(message.conversationId, message.id, message.isLiked)
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (message.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Like message",
                        tint = if (message.isLiked) Color.Red else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun MessageInput(
    messageText: String,
    onMessageChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = messageText,
            onValueChange = onMessageChange,
            placeholder = {
                Text(
                    "Type a message...",
                    color = Color(0xFF8E8E93) // Instagram's placeholder gray
                )
            },
            modifier = Modifier
                .weight(1f)
                .background(
                    color = Color(0xFFF1F1F1), // Instagram's light gray background
                    shape = RoundedCornerShape(24.dp) // Rounded corners
                )
                .border(
                    width = 1.dp,
                    color = Color(0xFFE5E5EA), // Subtle border like Instagram
                    shape = RoundedCornerShape(24.dp)
                ),
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            singleLine = false,
            maxLines = 3,
            shape = RoundedCornerShape(24.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
            onClick = onSendMessage,
            enabled = messageText.isNotBlank(),
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = if (messageText.isNotBlank()) Color(0xFF0095F6) else Color(0xFFB0B0B0), // Instagram blue when active, gray when disabled
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Send message",
                tint = Color.White // White icon for contrast
            )
        }
    }
}
