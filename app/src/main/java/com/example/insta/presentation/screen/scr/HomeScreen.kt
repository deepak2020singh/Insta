package com.example.insta.presentation.screen.scr


import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.util.UUID


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(
    innerPadding: PaddingValues,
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
        modifier = Modifier
            .fillMaxSize()
    ) { values ->
        LazyColumn(state = scrollState, modifier = Modifier.padding(values)) {
            item {
                TopBarHeader(
                    onNavigateToNotification = onNavigateToNotification,
                    onNavigateToChat = onNavigateToChat
                )
            }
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
            if (isLoading) {
                item {
                    CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                }
            } else if (error != null) {
                item {
                    Text(text = error ?: "Unknown error", color = Color.Red)
                }
            } else {
                items(posts) { post ->
                    InstagramPostScreen(
                        post = post,
                        viewModel = viewModel,
                        userViewModel = userViewModel,
                        onNavigateToProfile = onNavigateToProfile,
                        onNavigateToChat = onNavigateToChat
                    )
                }
            }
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


    // Create a map for faster user lookup
    val userMap = users.associateBy { it.userId }
    // Group stories by userId
    val groupedStories = stories.groupBy { it.userId }
    // Separate current user's stories
    val currentUserStories = groupedStories[currentUserId] ?: emptyList()
    // Other users with stories (exclude current user)
    val otherUserIdsWithStories = groupedStories.keys.filter { it != currentUserId }


    Log.d("oth", "$otherUserIdsWithStories")

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Current user's story (or Add Story option)
        item {
            //   val currentUser = userMap[currentUserId]
            val currentUser = users.firstOrNull { it.userId == currentUserId }
            val userName = currentUser?.username ?: "Your Story"
            val firstImage = currentUserStories.firstOrNull()?.imageBase64?.firstOrNull()

            Column {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .border(
                            width = 2.dp,
                            brush = if (currentUserStories.isNotEmpty()) {
                                Brush.linearGradient(listOf(Color.Red, Color.Yellow))
                            } else {
                                Brush.linearGradient(listOf(Color.Gray, Color.Gray))
                            },
                            shape = CircleShape
                        )
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(Color.Gray)
                        .clickable {
                            if (currentUserStories.isEmpty()) {
                                onAddStory()
                            } else {
                                onNavigateToStory(currentUserId!!)
                            }
                        }
                ) {
                    if (currentUserStories.isNotEmpty()) {
                        // Show first story image
                        ImageUtils.base64ToBitmap(firstImage)?.let { bitmap ->
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = userName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } ?: Image(
                            painter = painterResource(id = R.drawable.user),
                            contentDescription = userName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        // Show profile image for current user
                        ImageUtils.base64ToBitmap(currentUser?.profilePictureUrl)?.let { bitmap ->
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = userName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } ?: Image(
                            painter = painterResource(id = R.drawable.user),
                            contentDescription = userName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (currentUserStories.isEmpty()) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "Add Story",
                            modifier = Modifier.align(Alignment.BottomEnd)
                        )
                    }
                }
                Text(
                    text = userName,
                    modifier = Modifier.width(60.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Other users' stories
        items(otherUserIdsWithStories) { userId ->
//          val user = userMap[userId]
            val user = users.firstOrNull { it.userId == userId }
            val userName = user?.username ?: "Unknown"
            val userStories = groupedStories[userId] ?: emptyList()
            val firstImage = userStories.firstOrNull()?.imageBase64?.firstOrNull()
            Log.d("IMG", "I $firstImage")

            Column {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(Color.Red, Color.Yellow)),
                            shape = CircleShape
                        )
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(Color.Gray)
                        .clickable { onNavigateToStory(userId) }
                ) {
                    ImageUtils.base64ToBitmap(firstImage)?.let { bitmap ->
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = userName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } ?: Image(
                        painter = painterResource(id = R.drawable.user),
                        contentDescription = userName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = userName,
                    modifier = Modifier.width(60.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
    onNavigateToChat: (String) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { post.imageBase64.size })
    var bottomSheetState by remember { mutableStateOf(false) }
    val commentText = remember { mutableStateOf("") }
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: "user1"
    val users by userViewModel.users.collectAsState()
    val user = users.firstOrNull { it.userId == post.userId }
    val userName = user?.username ?: "Unknown"
    val userImage = user?.profilePictureUrl
    val comments by viewModel.comments.collectAsState()
    val postComments = comments[post.postId] ?: emptyList()

    // State for showing all likers dialog
    var showAllLikers by remember { mutableStateOf(false) }
    val likersList = remember { mutableStateOf<List<String>>(emptyList()) }

    // Function to show all likers
    val showLikersDialog: (Post) -> Unit = { selectedPost ->
        likersList.value = selectedPost.likes
        showAllLikers = true
    }

    // Fetch comments when the bottom sheet is opened
    LaunchedEffect(bottomSheetState) {
        if (bottomSheetState) {
            viewModel.getCommentsForPost(post.postId)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Header section (existing code)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ImageUtils.base64ToBitmap(userImage)?.let { bitmap ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Profile image",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(color = Color.Gray)
                            .clickable { onNavigateToProfile(post.userId) },
                        contentScale = ContentScale.Crop
                    )
                } ?: Image(
                    painter = painterResource(id = R.drawable.user),
                    contentDescription = "Profile image",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color = Color.Gray),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = userName)
                    Text(text = formatTimestamp(post.timestamp.seconds * 1000))
                }
            }
            Icon(imageVector = Icons.Default.MoreVert, contentDescription = "More options")
        }
        Spacer(modifier = Modifier.height(5.dp))

        // Wrap pager in Box to overlay static page count
        Box(modifier = Modifier.height(320.dp)) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { pageIndex ->
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    ImageUtils.base64ToBitmap(post.imageBase64[pageIndex])?.let { bitmap ->
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Post image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            if (pagerState.pageCount > 1) {
                Text(
                    text = "${pagerState.currentPage + 1}/${pagerState.pageCount}",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 8.dp)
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
        }

        if (pagerState.pageCount > 1) {
            PagerIndicator(pagerState)
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Action buttons section (YOUR EXISTING ICON UI - UNCHANGED)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row {
                    Icon(
                        imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like post",
                        tint = if (post.isLiked) Color.Red else Color.Black,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable {
                                if (post.isLiked) {
                                    viewModel.unlikePost(post.postId, currentUserId)
                                } else {
                                    viewModel.likePost(post.postId, currentUserId)
                                }
                            }
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "${post.likesCount} likes")
                }
                Spacer(modifier = Modifier.width(12.dp))
                Row {
                    Icon(
                        painter = painterResource(id = R.drawable.communications),
                        contentDescription = "Comment",
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { bottomSheetState = true }
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "${post.commentsCount}")
                }
                Spacer(modifier = Modifier.width(12.dp))
                Row {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share",
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { shareVia(context, userName, userImage) }
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "${post.sharesCount}")
                }
                Spacer(modifier = Modifier.width(12.dp))
                Row {
                    Icon(
                        painter = painterResource(R.drawable.up_arrow___copy),
                        contentDescription = "Save",
                        modifier = Modifier
                            .size(23.dp)
                            .clickable { }
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "2")
                }
            }
            Icon(
                painter = painterResource(R.drawable.save_instagram),
                contentDescription = "Save",
                modifier = Modifier
                    .size(24.dp)
                    .clickable { }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // LikeIndicator positioned BELOW icons and ABOVE caption
        LikeIndicator(
            post = post,
            users = users,
            currentUserId = currentUserId,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            onUserClick = { userId ->
                onNavigateToProfile(userId)
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Post caption
        Text(
            text = "$userName ${post.caption}",
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
    }

    // Bottom sheet for comments (existing code)
    if (bottomSheetState) {
        ModalBottomSheet(
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true,
                confirmValueChange = { true }
            ),
            onDismissRequest = { bottomSheetState = false },
            shape = BottomSheetDefaults.ExpandedShape
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Comments",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (postComments.isEmpty()) {
                    Text(
                        text = "No comments yet",
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        items(postComments.filter { it.isTopLevel }) { comment ->
                            CommentItem(
                                comment = comment,
                                users = users,
                                viewModel = viewModel,
                                currentUserId = currentUserId,
                                postId = post.postId,
                                onNavigateToProfile = onNavigateToProfile,
                                onNavigateToChat = onNavigateToChat,
                                depth = 0
                            )
                        }
                    }
                }

                // Main comment input - always visible
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = commentText.value,
                        onValueChange = { commentText.value = it },
                        placeholder = { Text(text = "Add a comment...") },
                        modifier = Modifier.weight(1f),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send comment",
                        modifier = Modifier
                            .size(24.dp)
                            .clickable {
                                if (commentText.value.isNotBlank()) {
                                    val comment = Comment(
                                        commentId = UUID.randomUUID().toString(),
                                        postId = post.postId,
                                        userId = currentUserId,
                                        username = users.firstOrNull { it.userId == currentUserId }?.username
                                            ?: "You",
                                        text = commentText.value,
                                        timestamp = com.google.firebase.Timestamp.now()
                                    )
                                    viewModel.addComment(post.postId, comment)
                                    commentText.value = ""
                                }
                            }
                    )
                }

                // Animated reply input section (existing code)
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically(
                        initialOffsetY = { fullHeight -> fullHeight },
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(300)),
                    exit = slideOutVertically(
                        targetOffsetY = { fullHeight -> fullHeight },
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                    ) + fadeOut(animationSpec = tween(300))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { /* You can add toggle logic here if needed */ }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Reply to comments",
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Reply to comments",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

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
                                        .clickable {
                                            commentText.value = suggestion
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .background(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(16.dp)
                                        ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }

    // All likers dialog
    if (showAllLikers && likersList.value.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = {
                showAllLikers = false
                likersList.value = emptyList()
            },
            title = {
                Text(
                    text = "${post.likesCount} people liked this",
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                ) {
                    items(likersList.value.distinct()) { userId ->
                        val likerUser = users.firstOrNull { it.userId == userId }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onNavigateToProfile(userId)
                                    showAllLikers = false
                                    likersList.value = emptyList()
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ImageUtils.base64ToBitmap(likerUser?.profilePictureUrl)?.let { bitmap ->
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = likerUser?.username,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } ?: Image(
                                painter = painterResource(id = R.drawable.user),
                                contentDescription = likerUser?.username,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = likerUser?.username ?: "Unknown User",
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Liked ${formatTimestamp(post.timestamp.seconds * 1000)}",
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAllLikers = false
                        likersList.value = emptyList()
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }

    // Add SnackbarHost at the end
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.fillMaxWidth()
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
        modifier = modifier,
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
            else -> "" // Don't show text when showing profiles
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






































































































































































