package com.example.insta.presentation.screen.scr

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.insta.data.model.User
import com.example.insta.presentation.screen.viewModel.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.insta.R
import com.example.insta.common.ImageUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FollowingScreen(
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier,
    viewModel: UserViewModel
) {
    val context = LocalContext.current
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: "user1"
    val following by viewModel.following.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val followStatusMap by viewModel.followStatusMap.collectAsState()
    val followActionLoadingMap by viewModel.followActionLoadingMap.collectAsState() // Add this
    val followErrorMap by viewModel.followErrorMap.collectAsState() // Add this

    // Fetch following list
    LaunchedEffect(Unit) {
        viewModel.getFollowing(currentUserId)
    }

    // Show error toast
    LaunchedEffect(error) {
        if (error != null) {
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    // Check follow status for displayed users
    LaunchedEffect(following) {
        following.forEach { user ->
            if (user.userId != currentUserId && followStatusMap[user.userId] == null) {
                viewModel.checkIfFollowing(currentUserId, user.userId)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title
        Text(
            text = "Following",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Loading indicator
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            // Display following list
            if (following.isEmpty()) {
                Text(
                    text = "You are not following anyone",
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = Color.Gray,
                    fontSize = 16.sp
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(following) { user ->
                        UserItem(
                            user = user,
                            isFollowing = followStatusMap[user.userId] ?: true,
                            isFollowActionLoading = followActionLoadingMap[user.userId] ?: false,
                            followError = followErrorMap[user.userId],
                            onFollowClick = {
                                viewModel.followUser(currentUserId, user.userId)
                            },
                            onUnfollowClick = {
                                viewModel.unfollowUser(currentUserId, user.userId)
                            },
                            onUserClick = {} // Stub for profile navigation
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UserItem(
    user: User,
    isFollowing: Boolean,
    isFollowActionLoading: Boolean,
    followError: String?,
    onFollowClick: () -> Unit,
    onUnfollowClick: () -> Unit,
    onUserClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onUserClick() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile image
            if (user.profilePictureUrl != null && user.profilePictureUrl.isNotBlank()) {
                ImageUtils.base64ToBitmap(user.profilePictureUrl)?.let { bitmap ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Profile Image",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(Color.Gray),
                        contentScale = ContentScale.Crop
                    )
                } ?: Image(
                    painter = painterResource(id = R.drawable.user),
                    contentDescription = "Default Profile Image",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(Color.Gray),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.user),
                    contentDescription = "Default Profile Image",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(Color.Gray),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = user.username,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Followers: ${user.followersCount ?: 0}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.End
        ) {
            Button(
                onClick = {
                    if (!isFollowActionLoading) {
                        if (isFollowing) onUnfollowClick() else onFollowClick()
                    }
                },
                modifier = Modifier.height(36.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                enabled = !isFollowActionLoading,
            ) {
                if (isFollowActionLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (isFollowing) "Unfollow" else "Follow",
                        fontSize = 14.sp
                    )
                }
            }
            if (followError != null) {
                Text(
                    text = followError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
