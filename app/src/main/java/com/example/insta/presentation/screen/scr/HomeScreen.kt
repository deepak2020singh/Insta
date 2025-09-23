package com.example.insta.presentation.screen.scr


import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.insta.R
import com.example.insta.common.ImageUtils
import com.example.insta.data.model.Comment
import com.example.insta.data.model.Post
import com.example.insta.data.model.Stories
import com.example.insta.data.model.User
import com.example.insta.presentation.screen.viewModel.PostViewModel
import com.example.insta.presentation.screen.viewModel.StoryViewModel
import com.example.insta.presentation.screen.viewModel.UserViewModel
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.time.format.TextStyle
import java.util.UUID


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(
    viewModel: PostViewModel,
    userViewModel: UserViewModel,
    storyViewModel: StoryViewModel,
    onNavigateToStory: (String) -> Unit,
    onAddStoryNavigate: () -> Unit,
    onNavigateToProfile: (String) -> Unit,
    onNavigateToNotification: () -> Unit,
    onNavigateToChat: (String) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberLazyListState()
    val posts by viewModel.posts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val stories by storyViewModel.stories.collectAsState()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    val users by userViewModel.users.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchAllPosts()
        storyViewModel.getAllStories()
    }

    LaunchedEffect(currentUserId) {
        storyViewModel.getStoriesByUserId(userId = currentUserId ?: "")
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { values ->
        LazyColumn(
            state = scrollState,
            modifier = Modifier.padding(values)
        ) {
            // Header
            item {
                TopBarHeader(
                    onNavigateToNotification = onNavigateToNotification,
                    onNavigateToChat = onNavigateToChat
                )
            }

            // Stories section
            item {
                StorySection(
                    context = context,
                    stories = stories,
                    users = users,
                    currentUserId = currentUserId,
                    onNavigateToStory = onNavigateToStory,
                    onAddStory = onAddStoryNavigate
                )
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Loading/Error states
            if (isLoading && posts.isEmpty()) {
                item {
                    CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                }
            } else if (error != null && posts.isEmpty()) {
                item {
                    Text(text = error ?: "Unknown error", color = Color.Red)
                }
            }

            // Posts - SIMPLIFIED: Direct usage without derivedStateOf
            items(
                items = posts,
                key = { post -> post.postId }
            ) { post ->
                InstagramPostScreen(
                    post = post,
                    viewModel = viewModel,
                    userViewModel = userViewModel,
                    onNavigateToProfile = onNavigateToProfile,
                    onNavigateToChat = onNavigateToChat
                )
            }

            // Bottom spacer
            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun TopBarHeader(onNavigateToNotification: () -> Unit, onNavigateToChat: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "Instagram", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.FavoriteBorder,
                contentDescription = "",
                modifier = Modifier.clickable { onNavigateToNotification() })
            Spacer(modifier = Modifier.width(5.dp))
            Icon(
                painter = painterResource(R.drawable.communications),
                contentDescription = "",
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onNavigateToChat.invoke("user1") }
            )
        }
    }
}

@Composable
fun StorySection(
    context: Context,
    stories: List<Stories>,
    users: List<User>,
    currentUserId: String?,
    onNavigateToStory: (String) -> Unit,
    onAddStory: () -> Unit
) {
    val userMap = remember(users) { users.associateBy { it.userId } }
    val groupedStories = remember(stories) { stories.groupBy { it.userId } }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        // Current user's story
        item {
            CurrentUserStoryItem(
                currentUserId = currentUserId,
                userMap = userMap,
                groupedStories = groupedStories,
                onAddStory = onAddStory,
                onNavigateToStory = onNavigateToStory
            )
        }

        // Other users' stories
        items(
            items = groupedStories.keys.filter { it != currentUserId },
            key = { it }
        ) { userId ->
            OtherUserStoryItem(
                userId = userId,
                userMap = userMap,
                groupedStories = groupedStories,
                onNavigateToStory = onNavigateToStory
            )
        }
    }
}

@Composable
fun CurrentUserStoryItem(
    currentUserId: String?,
    userMap: Map<String, User>,
    groupedStories: Map<String, List<Stories>>,
    onAddStory: () -> Unit,
    onNavigateToStory: (String) -> Unit
) {
    val currentUser = remember(currentUserId, userMap) { userMap[currentUserId] }
    val currentUserStories = remember(currentUserId, groupedStories) {
        groupedStories[currentUserId] ?: emptyList()
    }

    StoryItem(
        user = currentUser,
        stories = currentUserStories,
        isCurrentUser = true,
        onAddStory = onAddStory,
        onNavigateToStory = { onNavigateToStory(currentUserId ?: "") }
    )
}

@Composable
fun OtherUserStoryItem(
    userId: String,
    userMap: Map<String, User>,
    groupedStories: Map<String, List<Stories>>,
    onNavigateToStory: (String) -> Unit
) {
    val user = remember(userId, userMap) { userMap[userId] }
    val userStories = remember(userId, groupedStories) { groupedStories[userId] ?: emptyList() }

    StoryItem(
        user = user,
        stories = userStories,
        isCurrentUser = false,
        onAddStory = {},
        onNavigateToStory = { onNavigateToStory(userId) }
    )
}

@Composable
fun StoryItem(
    user: User?,
    stories: List<Stories>,
    isCurrentUser: Boolean,
    onAddStory: () -> Unit,
    onNavigateToStory: () -> Unit
) {
    val userName = user?.username ?: if (isCurrentUser) "Your Story" else "Unknown"
    val firstImage = stories.firstOrNull()?.imageBase64?.firstOrNull()
    val hasStories = stories.isNotEmpty()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(64.dp)
    ) {
        StoryCircle(
            imageUrl = if (hasStories) firstImage else user?.profilePictureUrl,
            hasStories = hasStories,
            showAddIcon = isCurrentUser && !hasStories,
            onClick = {
                if (isCurrentUser && !hasStories) {
                    onAddStory()
                } else {
                    onNavigateToStory()
                }
            }
        )

        Text(
            text = userName,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(60.dp),
            textAlign = TextAlign.Center
        )
    }
}


@Composable
fun StoryImage(imageUrl: String?) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        ImageUtils.base64ToBitmap(imageUrl)?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Story image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } ?: Image(
            painter = painterResource(id = R.drawable.user),
            contentDescription = "Default user",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun StoryCircle(
    imageUrl: String?,
    hasStories: Boolean,
    showAddIcon: Boolean,
    onClick: () -> Unit
) {
    val borderBrush = remember(hasStories) {
        if (hasStories) {
            Brush.linearGradient(listOf(Color.Red, Color.Yellow))
        } else {
            Brush.linearGradient(listOf(Color.Gray, Color.Gray))
        }
    }

    Box(
        modifier = Modifier
            .size(64.dp)
            .border(
                width = 2.dp,
                brush = borderBrush,
                shape = CircleShape
            )
            .clip(CircleShape)
            .background(Color.Gray)
            .clickable(onClick = onClick)
    ) {
        // Center the story image
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(56.dp) // Slightly smaller to leave space for add icon
                .clip(CircleShape)
        ) {
            StoryImage(imageUrl = imageUrl)
        }

        // Position add icon at exact bottom center
        if (showAddIcon) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = ((-8).dp), y = ((-6).dp))
                    .size(20.dp)
                    .background(Color.White, CircleShape)
                    .border(1.dp, Color.Gray, CircleShape)

            ) {
                Icon(
                    imageVector = Icons.Default.AddCircle,
                    contentDescription = "Add Story",
                    tint = Color.Blue,
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.Center)
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstagramPostScreen(
    post: Post,
    viewModel: PostViewModel,
    userViewModel: UserViewModel,
    onNavigateToProfile: (String) -> Unit,
    onNavigateToChat: (String) -> Unit
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { post.imageBase64.size })
    var bottomSheetState by remember { mutableStateOf(false) }
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val users by userViewModel.users.collectAsState()

    // Use rememberUpdatedState for immediate state updates
    val currentPost by rememberUpdatedState(post)

    // Get user data - keep this derivedStateOf for user lookup optimization
    val user by remember(currentPost.userId, users) {
        derivedStateOf { users.firstOrNull { it.userId == currentPost.userId } }
    }
    val userName by remember(user) {
        derivedStateOf { user?.username ?: "Unknown" }
    }
    val userImage by remember(user) {
        derivedStateOf { user?.profilePictureUrl }
    }

    LaunchedEffect(bottomSheetState) {
        if (bottomSheetState) {
            viewModel.getCommentsForPost(currentPost.postId)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        PostHeader(
            userImage = userImage,
            userName = userName,
            timestamp = currentPost.timestamp,
            userId = currentPost.userId,
            onNavigateToProfile = onNavigateToProfile,
            onReport = { Log.d("Post", "Report post: ${currentPost.postId}") },
            onBlock = { Log.d("Post", "Block user: ${currentPost.userId}") },
            onMute = { Log.d("Post", "Mute user: ${currentPost.userId}") }
        )

        PostImageCarousel(
            post = currentPost,
            pagerState = pagerState
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Pass current post state directly
        PostActions(
            post = currentPost,
            currentUserId = currentUserId,
            viewModel = viewModel,
            context = context,
            userName = userName,
            userImage = userImage,
            onCommentClick = { bottomSheetState = true }
        )

        LikeIndicator(
            post = currentPost,
            users = users,
            currentUserId = currentUserId,
            onUserClick = onNavigateToProfile
        )

        PostCaption(userName = userName, caption = currentPost.caption)
    }

    if (bottomSheetState) {
        CommentsBottomSheet(
            postId = currentPost.postId,
            viewModel = viewModel,
            userViewModel = userViewModel,
            onNavigateToProfile = onNavigateToProfile,
            onNavigateToChat = onNavigateToChat,
            onDismiss = { bottomSheetState = false }
        )
    }
}

@Composable
fun PostHeader(
    userImage: String?,
    userName: String,
    timestamp: Timestamp,
    userId: String,
    onNavigateToProfile: (String) -> Unit,
    onReport: () -> Unit = {},
    onBlock: () -> Unit = {},
    onMute: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        UserInfoRow(
            userImage = userImage,
            userName = userName,
            timestamp = timestamp,
            userId = userId,
            onNavigateToProfile = onNavigateToProfile
        )

        MoreOptionsButton(
            onReportClick = onReport,
            onBlockClick = onBlock,
            onMuteClick = onMute
        )
    }
}

@Composable
fun UserInfoRow(
    userImage: String?,
    userName: String,
    timestamp: Timestamp,
    userId: String,
    onNavigateToProfile: (String) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        ProfileImage(
            imageUrl = userImage,
            size = 40.dp,
            onClick = { onNavigateToProfile(userId) }
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = userName,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Text(
                text = formatTimestamp(timestamp.seconds * 1000),
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun ProfileImage(
    imageUrl: String?,
    size: Dp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.Gray)
            .clickable(onClick = onClick)
    ) {
        ImageUtils.base64ToBitmap(imageUrl)?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Profile image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } ?: Image(
            painter = painterResource(id = R.drawable.user),
            contentDescription = "Default user",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun MoreOptionsButton(
    onReportClick: () -> Unit,
    onBlockClick: () -> Unit,
    onMuteClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "More options",
            modifier = Modifier.clickable { expanded = true }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Report") },
                onClick = {
                    onReportClick()
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("Block") },
                onClick = {
                    onBlockClick()
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("Mute") },
                onClick = {
                    onMuteClick()
                    expanded = false
                }
            )
        }
    }
}

@Composable
fun PostImageCarousel(
    post: Post,
    pagerState: PagerState
) {
    Box(modifier = Modifier.height(320.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            PostImage(
                imageBase64 = post.imageBase64[pageIndex],
                contentDescription = "Post image ${pageIndex + 1}"
            )
        }

        if (pagerState.pageCount > 1) {
            PageIndicator(
                pagerState = pagerState,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            )
        }
    }

    if (pagerState.pageCount > 1) {
        PagerIndicator(pagerState = pagerState)
    }
}

@Composable
fun PostImage(
    imageBase64: String,
    contentDescription: String
) {
    Box(modifier = Modifier.fillMaxSize()) {
        ImageUtils.base64ToBitmap(imageBase64)?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun PageIndicator(
    pagerState: PagerState,
    modifier: Modifier = Modifier
) {
    Text(
        text = "${pagerState.currentPage + 1}/${pagerState.pageCount}",
        modifier = modifier
            .background(
                color = Color.Black.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        color = Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold
    )
}


@Composable
fun PostActions(
    post: Post,
    currentUserId: String,
    viewModel: PostViewModel,
    context: Context,
    userName: String,
    userImage: String?,
    onCommentClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left side: Action buttons row
        Box(
            modifier = Modifier.weight(1f) // Take available space but leave room for SaveButton
        ) {
            ActionButtonsRow(
                post = post,
                currentUserId = currentUserId,
                viewModel = viewModel,
                context = context,
                userName = userName,
                userImage = userImage,
                onCommentClick = onCommentClick
            )
        }
        // Right side: Save button - aligned to the end
        SaveButton()
    }
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
fun ActionButtonsRow(
    post: Post,
    currentUserId: String,
    viewModel: PostViewModel,
    context: Context,
    userName: String,
    userImage: String?,
    onCommentClick: () -> Unit
) {
    // Use rememberUpdatedState to ensure immediate updates
    val currentPost by rememberUpdatedState(post)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Like button - IMMEDIATE FEEDBACK
        LikeButtonWithImmediateFeedback(
            postId = currentPost.postId,
            currentUserId = currentUserId,
            isLiked = currentPost.isLiked,
            likesCount = currentPost.likesCount,
            viewModel = viewModel
        )

        Spacer(modifier = Modifier.width(24.dp))

        CommentButton(
            commentsCount = currentPost.commentsCount,
            onClick = onCommentClick
        )

        Spacer(modifier = Modifier.width(16.dp))

        ShareButton(
            sharesCount = currentPost.sharesCount,
            onClick = { shareVia(context, userName, userImage) }
        )
    }
}

// NEW: Like button with immediate feedback
@Composable
fun LikeButtonWithImmediateFeedback(
    postId: String,
    currentUserId: String,
    isLiked: Boolean,
    likesCount: Int,
    viewModel: PostViewModel
) {
    // Use rememberUpdatedState for latest values
    val currentIsLiked by rememberUpdatedState(isLiked)
    val currentLikesCount by rememberUpdatedState(likesCount)

    // Create stable key for recomposition
    val likeKey = remember(currentIsLiked, currentLikesCount, postId) {
        "like_$postId"
    }

    key(likeKey) {
        LikeButtonImmediate(
            isLiked = currentIsLiked,
            likesCount = currentLikesCount,
            onLikeToggle = {
                if (currentIsLiked) {
                    viewModel.unlikePost(postId, currentUserId)
                } else {
                    viewModel.likePost(postId, currentUserId)
                }
            }
        )
    }
}

@Composable
fun LikeButtonImmediate(
    isLiked: Boolean,
    likesCount: Int,
    onLikeToggle: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current, // Use default ripple
                onClick = onLikeToggle
            )
            .padding(vertical = 4.dp)
    ) {
        // Heart icon with scale animation for immediate feedback
        val scale by animateFloatAsState(
            targetValue = if (isLiked) 1.2f else 1f,
            animationSpec = tween(
                durationMillis = 150,
                easing = FastOutSlowInEasing
            ),
            label = "heart_scale"
        )

        val infiniteTransition = rememberInfiniteTransition(label = "heart_pulse")
        val pulseAlpha by infiniteTransition.animateFloat(
            initialValue = 0.7f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        )

        Box(
            modifier = Modifier
                .scale(scale)
                .size(24.dp)
                .alpha(if (isLiked) pulseAlpha else 1f)
        ) {
            Crossfade(
                targetState = isLiked,
                animationSpec = tween(120),
                label = "heart_icon"
            ) { liked ->
                Icon(
                    imageVector = if (liked) {
                        Icons.Filled.Favorite
                    } else {
                        Icons.Default.FavoriteBorder
                    },
                    contentDescription = if (liked) "Unlike post" else "Like post",
                    tint = if (liked) Color.Red else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Like count with immediate color change
        Crossfade(
            targetState = Triple(isLiked, likesCount, formatLikeCount(likesCount)),
            animationSpec = tween(150),
            label = "like_count"
        ) { (liked, count, formattedText) ->
            Text(
                text = formattedText,
                fontSize = 14.sp,
                fontWeight = if (liked) FontWeight.SemiBold else FontWeight.Normal,
                color = if (liked) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.animateContentSize(
                    animationSpec = tween(200)
                )
            )
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
fun formatLikeCount(count: Int): String {
    return when {
        count == 0 -> ""
        count == 1 -> "1 like"
        count < 1000 -> "$count likes"
        count < 1000000 -> "${String.format("%.1f", (count / 1000f))}K likes"
        else -> "${String.format("%.1f", (count / 1000000f))}M likes"
    }
}


@Composable
fun CommentButton(
    commentsCount: Int,
    onClick: () -> Unit
) {
    ActionButton(
        icon = {
            Icon(
                painter = painterResource(id = R.drawable.communications),
                contentDescription = "Comment",
                modifier = Modifier.size(24.dp)
            )
        },
        count = commentsCount,
        onClicks = onClick
    )
}

@Composable
fun ShareButton(
    sharesCount: Int,
    onClick: () -> Unit
) {
    ActionButton(
        icon = {
            Icon(
                imageVector = Icons.Outlined.Share,
                contentDescription = "Share",
                modifier = Modifier.size(24.dp)
            )
        },
        count = sharesCount,
        onClicks = onClick
    )
}

@Composable
fun ActionButton(icon: @Composable () -> Unit, count: Int, onClicks: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { onClicks() }
    ) {
        icon()
        Spacer(modifier = Modifier.width(8.dp))
        if (count == 0) {
            Text(text = "")
        } else {
            Text(
                text = count.toString(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
fun SaveButton() {
    Icon(
        painter = painterResource(R.drawable.save_instagram),
        contentDescription = "Save",
        modifier = Modifier
            .size(24.dp)
            .clickable { }
    )
}


@Composable
fun PostCaption(userName: String, caption: String) {
    Text(
        text = buildAnnotatedString {
            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                append("$userName ")
            }
            append(caption)
        },
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        fontSize = 14.sp
    )
}


@Composable
fun LikeIndicator(
    post: Post,
    users: List<User>,
    currentUserId: String?,
    modifier: Modifier = Modifier,
    onUserClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val likesList = post.likes.take(4).toList()
    val totalLikes = post.likesCount
    val showProfiles = totalLikes > 1

    Row(
        modifier = modifier.padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (showProfiles && likesList.isNotEmpty()) {
            // Show user profile images (up to 4)
            likesList.forEachIndexed { index, userId ->
                if (index < 4) {
                    val user = users.firstOrNull { it.userId == userId }
                    val profileImageUrl = user?.profilePictureUrl

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .offset(x = (index * -10).dp) // Overlap effect
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(
                                width = 1.5.dp,
                                color = Color.White,
                                shape = CircleShape
                            )
                            .clickable { onUserClick(userId) }
                    ) {
                        ImageUtils.base64ToBitmap(profileImageUrl)?.let { bitmap ->
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Liked by ${user?.username}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } ?: Image(
                            painter = painterResource(id = R.drawable.user),
                            contentDescription = "Liked by ${user?.username}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Show "others" text if more than 4 likes
            if (totalLikes > 4) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .offset(x = (4 * 8).dp)
                        .background(
                            color = Color.Gray.copy(alpha = 0.8f),
                            shape = CircleShape
                        )
                        .clickable {
                            // Trigger the all likers dialog
                            val showAllLikersState = mutableStateOf(true)
                            val likersListState = mutableStateOf(post.likes)

                            // This would need to be passed from the parent or handled differently
                            // For now, we'll just navigate to a profile
                            onUserClick(post.likes.firstOrNull() ?: "")
                        }
                ) {
                    Text(
                        text = "+${totalLikes - 4}",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }

        // Like count text (only show if no profiles or for single like)
        val likeText = when {
            totalLikes == 0 -> ""
            totalLikes == 1 -> "1 like"
            else -> ""
        }

        if (likeText.isNotEmpty()) {
            Text(
                text = likeText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                modifier = Modifier.padding(start = if (showProfiles) 8.dp else 0.dp)
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    postId: String,
    viewModel: PostViewModel,
    userViewModel: UserViewModel,
    onNavigateToProfile: (String) -> Unit,
    onNavigateToChat: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val comments by viewModel.comments.collectAsState()
    val postComments = remember(comments[postId]) { comments[postId] ?: emptyList() }
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: "user1"
    val users by userViewModel.users.collectAsState()
    val commentText = remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
            confirmValueChange = { true }
        ),
        shape = BottomSheetDefaults.ExpandedShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(16.dp)
        ) {
            CommentsHeader()

            CommentsList(
                comments = postComments,
                users = users,
                viewModel = viewModel,
                currentUserId = currentUserId,
                postId = postId,
                onNavigateToProfile = onNavigateToProfile,
                onNavigateToChat = onNavigateToChat
            )

            CommentInput(
                commentText = commentText,
                onSendComment = { text ->
                    if (text.isNotBlank()) {
                        val comment = Comment(
                            commentId = UUID.randomUUID().toString(),
                            postId = postId,
                            userId = currentUserId,
                            username = users.firstOrNull { it.userId == currentUserId }?.username
                                ?: "You",
                            text = text,
                            timestamp = com.google.firebase.Timestamp.now()
                        )
                        viewModel.addComment(postId, comment)
                        commentText.value = ""
                    }
                }
            )
        }
    }
}

@Composable
fun CommentsHeader() {
    Text(
        text = "Comments",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 16.dp)
    )
}

@Composable
fun CommentsList(
    comments: List<Comment>,
    users: List<User>,
    viewModel: PostViewModel,
    currentUserId: String,
    postId: String,
    onNavigateToProfile: (String) -> Unit,
    onNavigateToChat: (String) -> Unit
) {
    if (comments.isEmpty()) {
        EmptyCommentsState()
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            items(
                items = comments.filter { it.isTopLevel },
                key = { it.commentId }
            ) { comment ->
                CommentItem(
                    comment = comment,
                    users = users,
                    viewModel = viewModel,
                    currentUserId = currentUserId,
                    postId = postId,
                    onNavigateToProfile = onNavigateToProfile,
                    onNavigateToChat = onNavigateToChat,
                    depth = 0
                )
            }
        }
    }
}

@Composable
fun EmptyCommentsState() {
    Text(
        text = "No comments yet",
        color = Color.Gray,
        modifier = Modifier.padding(vertical = 32.dp),
        textAlign = TextAlign.Center
    )
}

@Composable
fun CommentInput(
    commentText: MutableState<String>,
    onSendComment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = commentText.value,
                onValueChange = { commentText.value = it },
                placeholder = {
                    Text(
                        "Add a comment...",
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
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                singleLine = true,
                shape = RoundedCornerShape(24.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { onSendComment(commentText.value) },
                enabled = commentText.value.isNotBlank(),
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (commentText.value.isNotBlank()) Color(0xFF0095F6) else Color(0xFFB0B0B0), // Instagram blue when active, gray when disabled
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send comment",
                    tint = Color.White // White icon for contrast
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(
                listOf(
                    "Nice!", "❤️", "Haha", "😂", "Wow!",
                    "🔥", "Love this!", "So true", "OMG",
                    "🙌", "Amazing!", "Beautiful", "LOL",
                    "Yasss", "💯", "Same", "Stunning", "Too good",
                    "Perfect", "Slay", "Yes!", "Adorable",
                    "Gorgeous", "Incredible", "Fantastic", "Brilliant"
                )
            ) { suggestion ->
                Text(
                    text = suggestion,
                    modifier = Modifier
                        .clickable { commentText.value = suggestion }
                        .background(
                            color = Color(0xFFF1F1F1), // Instagram's light gray for chips
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    style = androidx.compose.ui.text.TextStyle(
                        fontSize = 12.sp,
                        color = Color(0xFF262626) // Instagram's dark text color
                    )
                )
            }
        }
    }
}

@Composable
fun SendButton(enabled: Boolean, onClick: () -> Unit) {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.Send,
        contentDescription = "Send comment",
        modifier = Modifier
            .size(24.dp)
            .clickable(enabled = enabled, onClick = onClick),
        tint = if (enabled) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant
    )
}


@Composable
fun CommentItem(
    comment: Comment,
    users: List<User>,
    viewModel: PostViewModel,
    currentUserId: String,
    postId: String,
    onNavigateToProfile: (String) -> Unit,
    onNavigateToChat: (String) -> Unit,
    depth: Int
) {
    val user = users.firstOrNull { it.userId == comment.userId }
    val isLiked = comment.likes.contains(currentUserId)
    var replyText by remember { mutableStateOf("") }
    var showReplyField by remember { mutableStateOf(false) }

    // State for profile/chat dialog
    var showProfileChatDialog by remember { mutableStateOf(false) }
    var selectedUserId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = (16 * depth).dp, top = 8.dp, end = 16.dp)
    ) {
        // Comment content (existing code)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            val profileImageModifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.Gray)
                .clickable {
                    selectedUserId = comment.userId
                    showProfileChatDialog = true
                }

            ImageUtils.base64ToBitmap(user?.profilePictureUrl)?.let { bitmap ->
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Profile image",
                    modifier = profileImageModifier,
                    contentScale = ContentScale.Crop
                )
            } ?: Image(
                painter = painterResource(id = R.drawable.user),
                contentDescription = "Profile image",
                modifier = profileImageModifier,
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = user?.username ?: "Unknown",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .clickable {
                                selectedUserId = comment.userId
                                showProfileChatDialog = true
                            }
                    )
                    Text(
                        text = formatTimestamp(comment.timestamp.seconds * 1000),
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = comment.text,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like comment",
                        tint = if (isLiked) Color.Red else Color.Black,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable {
                                if (isLiked) {
                                    viewModel.unlikeComment(
                                        postId,
                                        comment.commentId,
                                        currentUserId
                                    )
                                } else {
                                    viewModel.likeComment(postId, comment.commentId, currentUserId)
                                }
                            }
                    )
                    Text(
                        text = "${comment.likesCount} likes",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "Reply",
                        fontSize = 12.sp,
                        color = Color.Blue,
                        modifier = Modifier.clickable {
                            showReplyField = !showReplyField
                        }
                    )
                }
            }
        }

        // Animated reply field
        AnimatedVisibility(
            visible = showReplyField,
            enter = slideInVertically(
                initialOffsetY = { fullHeight -> fullHeight },
                animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
            ) + expandVertically(
                expandFrom = Alignment.Top,
                animationSpec = tween(250)
            ) + fadeIn(animationSpec = tween(250)),
            exit = slideOutVertically(
                targetOffsetY = { fullHeight -> fullHeight },
                animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
            ) + shrinkVertically(
                shrinkTowards = Alignment.Top,
                animationSpec = tween(250)
            ) + fadeOut(animationSpec = tween(250))
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Show who you're replying to
                    Row(
                        modifier = Modifier.weight(0.15f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "@${user?.username ?: "user"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Reply input
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        placeholder = { Text(text = "Write a reply...") },
                        modifier = Modifier.weight(1f),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (replyText.isNotBlank()) {
                                val reply = Comment(
                                    commentId = UUID.randomUUID().toString(),
                                    postId = postId,
                                    userId = currentUserId,
                                    username = users.firstOrNull { it.userId == currentUserId }?.username
                                        ?: "You",
                                    text = replyText,
                                    timestamp = com.google.firebase.Timestamp.now(),
                                    parentCommentId = comment.commentId
                                )
                                viewModel.addReply(postId, comment.commentId, reply)
                                replyText = ""
                                showReplyField = false
                            }
                        },
                        enabled = replyText.isNotBlank()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send reply",
                            tint = if (replyText.isNotBlank())
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Recursively render replies
        comment.replies.forEach { reply ->
            CommentItem(
                comment = reply,
                users = users,
                viewModel = viewModel,
                currentUserId = currentUserId,
                postId = postId,
                onNavigateToProfile = onNavigateToProfile,
                onNavigateToChat = onNavigateToChat,
                depth = depth + 1
            )
        }
    }

    // Profile/chat dialog (existing code)
    selectedUserId?.let { userId ->
        if (showProfileChatDialog) {
            ProfileChatDialog(
                userId = userId,
                userName = user?.username ?: "Unknown",
                onDismiss = {
                    showProfileChatDialog = false
                    selectedUserId = null
                },
                onNavigateToProfile = {
                    onNavigateToProfile(userId)
                    showProfileChatDialog = false
                    selectedUserId = null
                },
                onNavigateToChat = {
                    onNavigateToChat(userId)
                    showProfileChatDialog = false
                    selectedUserId = null
                }
            )
        }
    }
}

// Updated dialog composable
@Composable
fun ProfileChatDialog(
    userId: String,
    userName: String,
    onDismiss: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToChat: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Message $userName?") },
        text = { Text("Would you like to view their profile or send a message?") },
        confirmButton = {
            TextButton(
                onClick = onNavigateToChat
            ) {
                Text("Message")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onNavigateToProfile
            ) {
                Text("View Profile")
            }
        }
    )
}

@Composable
fun PagerIndicator(pagerState: PagerState) {
    val coroutine = rememberCoroutineScope()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until pagerState.pageCount) {
            val isSelected = pagerState.currentPage == index
            val dotColor = if (isSelected) Color.Blue else Color.Gray
            val dotSize = if (isSelected) 12.dp else 8.dp
            Box(
                modifier = Modifier
                    .padding(4.dp)
                    .size(dotSize)
                    .background(dotColor, CircleShape)
                    .clickable {
                        if (pagerState.currentPage != index) {
                            coroutine.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        }
                    }
            )
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60_000 -> "${diff / 1000}s ago"
        diff < 3_600_000 -> "${diff / 60_000}m ago"
        diff < 86_400_000 -> "${diff / 3_600_000}h ago"
        else -> "${diff / 86_400_000}d ago"
    }
}

fun shareVia(context: Context, userName: String, profileImageUrl: String?) {
    val shareText = "Check out the profile of $userName. https://www.instagram.com/$userName"
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share via"))
}





































































































































































