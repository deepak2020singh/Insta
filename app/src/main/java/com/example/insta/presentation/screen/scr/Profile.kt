package com.example.insta.presentation.screen.scr


import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.insta.R
import com.example.insta.common.ImageUtils
import com.example.insta.data.model.Post
import com.example.insta.data.model.User
import com.example.insta.presentation.screen.viewModel.PostViewModel
import com.example.insta.presentation.screen.viewModel.UserViewModel
import com.google.firebase.auth.FirebaseAuth


                
           
              
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun ProfileScreen(
    userId: String,
    innerPadding: PaddingValues,
    userViewModel: UserViewModel,
    postViewModel: PostViewModel,
    onNavigateToSetting: () -> Unit = {},
    onNavigateToFollowing: () -> Unit = {},
    onNavigateToFollowers: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: "user1"
    val userProfile by userViewModel.userProfile.collectAsState()
    val posts by postViewModel.posts.collectAsState()
    val isFollowing by userViewModel.isFollowing.collectAsState()
    val isLoading by userViewModel.isLoading.collectAsState()
    val error by userViewModel.error.collectAsState()
    var isEditing by remember { mutableStateOf(false) }
    var editedUsername by remember { mutableStateOf("") }
    var editedBio by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    // Fetch user profile and posts
    LaunchedEffect(userId) {
        userViewModel.getUserById(userId)
        postViewModel.getPostsByUserId(userId)
        if (userId != currentUserId) {
            userViewModel.checkIfFollowing(currentUserId, userId)
        }
    }

    // Initialize edit fields
    LaunchedEffect(userProfile) {
        userProfile?.let { user ->
            editedUsername = user.username
            editedBio = user.bio
        }
    }

    // Show error toast
    LaunchedEffect(error) {
        if (error != null) {
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            userViewModel.clearError()
        }
    }

    // Image picker for profile image
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedImageUri = uri
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row {
                Text(
                    text = "@${userProfile?.username ?: ""}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Back")
            }
            Row {
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
                IconButton(
                    onClick = { onNavigateToSetting() }
                ) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More")
                }
            }
        }
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else if (userProfile == null) {
            Text(
                text = "User not found",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = Color.Red
            )
        } else {
            userProfile?.let { user ->
                // Profile header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile image
                    ImageUtils.base64ToBitmap(user.profilePictureUrl)?.let { bitmap ->
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Profile Image",
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(Color.Gray)
                                .border(2.dp, Color.Gray, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } ?: Image(
                        painter = painterResource(id = R.drawable.user),
                        contentDescription = "Default Profile Image",
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color.Gray)
                            .border(2.dp, Color.Gray, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    // Stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "3",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text("Posts", fontSize = 12.sp)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onNavigateToFollowers.invoke(userId) }) {
                            Text(
                                text = "${user.followersCount}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text("Followers", fontSize = 12.sp)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                if (userId == currentUserId) {
                                    onNavigateToFollowing.invoke()
                                }
                            }) {
                            Text(
                                text = "${user.followingCount}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text("Following", fontSize = 12.sp)
                        }
                    }
                }
                // Username and bio
                Text(
                    text = user.username,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = user.bio,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                // Edit Profile or Follow/Unfollow
                if (userId == currentUserId && isEditing) {
                    // Edit Profile Form
                    OutlinedTextField(
                        value = editedUsername,
                        onValueChange = { editedUsername = it },
                        label = { Text("Username") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editedBio,
                        onValueChange = { editedBio = it },
                        label = { Text("Bio") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                    Button(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Change Profile Image")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = {
                                isEditing = false
                                editedUsername = user.username
                                editedBio = user.bio
                                selectedImageUri = null
                            }
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                val updates = mutableMapOf<String, Any>(
                                    "username" to editedUsername,
                                    "bio" to editedBio
                                )
                                selectedImageUri?.let { uri ->
                                    ImageUtils.uriToBase64(
                                        context,
                                        uri,
                                        maxSize = 800,
                                        quality = 80
                                    )
                                        ?.let { base64 ->
                                            updates["profileImageBase64"] = base64
                                        }
                                }
                                userViewModel.updateUserProfile(userId, updates)
                                isEditing = false
                                selectedImageUri = null
                            },
                            enabled = editedUsername.isNotBlank()
                        ) {
                            Text("Save")
                        }
                    }
                } else if (userId != currentUserId) {
                    Button(
                        onClick = {
                            if (isFollowing) {
                                userViewModel.unfollowUser(currentUserId, userId)
                            } else {
                                userViewModel.followUser(currentUserId, userId)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isFollowing) "Unfollow" else "Follow")
                    }
                }

                ProfileHighlightsSection()

                // Posts
                if (posts.isEmpty()) {
                    Text(
                        text = "No posts yet",
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = Color.Gray
                    )
                } else {
                    var showFullScreenImage by remember { mutableStateOf(false) }
                    var selectedImage by remember { mutableStateOf<String?>(null) }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        posts.forEach { post ->
                            items(post.imageBase64) { base64 ->
                                ImageCard(base64, onItemClick = {
                                    selectedImage = base64
                                    showFullScreenImage = true
                                })
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = showFullScreenImage,
                        enter = fadeIn(animationSpec = tween(300)) + scaleIn(
                            initialScale = 0.8f,
                            animationSpec = tween(300)
                        ),
                        exit = fadeOut(animationSpec = tween(300)) + scaleOut(
                            targetScale = 0.8f,
                            animationSpec = tween(300)
                        ),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.7f))
                                .clickable { showFullScreenImage = false }
                        ) {
                            if (showFullScreenImage) {
                                selectedImage?.let {
                                    FullScreenImage(it) {
                                        showFullScreenImage = false
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

}

@Composable
fun ImageCard(x0: String, onItemClick: () -> Unit) {
    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable { onItemClick() },
        shape = RoundedCornerShape(4.dp)
    ) {
        ImageUtils.base64ToBitmap(x0)?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = "Post Image",
                modifier = Modifier
                    .aspectRatio(1f)
                    .background(Color.Gray),
                contentScale = ContentScale.Crop
            )
        }
    }
}


@Composable
fun FullScreenImage(
    image: String,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Clickable background area (outside the image)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { onDismiss() }
        )
        ImageUtils.base64ToBitmap(image)?.asImageBitmap()?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize(0.9f) // Leave some margin
                    .clip(RoundedCornerShape(16.dp))
            )
        }
    }
}


@Composable
fun ProfileHighlightsSection() {
    Column(
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(5) { index ->
                HighlightItem(
                    title = when (index) {
                        0 -> "New"
                        1 -> "Travel"
                        2 -> "Food"
                        3 -> "Work"
                        else -> "Memories"
                    }
                )
            }
        }
    }
}

@Composable
fun HighlightItem(title: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(64.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(Color.LightGray, CircleShape)
                .border(1.dp, Color.LightGray, CircleShape)
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = "Add highlight",
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.Center),
                tint = Color.White
            )
        }
        Text(
            text = title,
            fontSize = 12.sp,
            color = Color.Black,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}    




















