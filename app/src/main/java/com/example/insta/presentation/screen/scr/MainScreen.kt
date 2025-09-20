@file:Suppress("TYPE_INTERSECTION_AS_REIFIED_WARNING")

package com.example.insta.presentation.screen.scr

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.rememberSceneSetupNavEntryDecorator
import com.example.insta.R
import com.example.insta.Routes
import com.example.insta.common.ImageUtils
import com.example.insta.data.model.User
import com.example.insta.presentation.screen.viewModel.ChatViewModel
import com.example.insta.presentation.screen.viewModel.PostViewModel
import com.example.insta.presentation.screen.viewModel.StoryViewModel
import com.example.insta.presentation.screen.viewModel.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import org.koin.compose.viewmodel.koinViewModel


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(backStack: SnapshotStateList<Any>) {
    val backStack1 = remember { mutableStateListOf<Routes>(Routes.Home) }
    val postViewModel: PostViewModel = koinViewModel()
    val userViewModel: UserViewModel = koinViewModel()
    val storyViewModel: StoryViewModel = koinViewModel()
    val chatViewModel: ChatViewModel = koinViewModel()

    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: "user1"
    val userProfile by userViewModel.userProfile.collectAsState()

    // Fetch user profile
    LaunchedEffect(currentUserId) {
        userViewModel.getUserById(currentUserId)
    }

    // Synchronize backStack1 with backStack
    if (backStack.lastOrNull() is Routes.Main) {
        backStack1.clear()
        backStack1.add(Routes.Home)
    }

    val navList = listOf(
        NavItem(R.drawable.home, "Home"),
        NavItem(R.drawable.search, "Search"),
        NavItem(R.drawable.more, "AddPost"),
        NavItem(R.drawable.reel, "Reels"),
        NavItem(title = "Profile")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                BottomAppBar(
                    modifier = Modifier.height(56.dp), // Set height to match Instagram's bottom bar
                    containerColor = Color.White,
                    contentColor = Color.Black
                ) {
                    NavigationBar(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ) {
                        navList.forEachIndexed { index, navItem ->
                            NavigationBarItem(
                                selected = when (backStack1.last()) {
                                    Routes.Home -> navItem.title == "Home"
                                    Routes.Search -> navItem.title == "Search"
                                    Routes.AddPost -> navItem.title == "AddPost"
                                    Routes.Reels -> navItem.title == "Reels"
                                    Routes.Profile -> navItem.title == "Profile"
                                    else -> false
                                },
                                onClick = {
                                    val targetRoute = when (navItem.title) {
                                        "Home" -> Routes.Home
                                        "Search" -> Routes.Search
                                        "AddPost" -> Routes.AddPost
                                        "Reels" -> Routes.Reels
                                        "Profile" -> Routes.Profile(userId = FirebaseAuth.getInstance().currentUser!!.uid)
                                        else -> Routes.Home
                                    }

                                    if (backStack1.last() != targetRoute) {
                                        backStack1.clear()
                                        backStack1.add(targetRoute)
                                    }
                                },
                                icon = {
                                    if (navItem.title == "Profile") {
                                        ProfileIcon(
                                            userProfile = userProfile,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    } else {
                                        Icon(
                                            painter = painterResource(navItem.icon),
                                            contentDescription = navItem.title,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            NavDisplay(
                backStack = backStack1,
                entryDecorators = listOf(
                    rememberSceneSetupNavEntryDecorator(),
                    rememberSavedStateNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator()
                ),
                onBack = {
                    if (backStack1.size > 1) backStack1.removeAt(backStack1.lastIndex)
                    else if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) // Sync with parent backStack
                },
                entryProvider = { key ->
                    when (key) {
                        is Routes.Home -> NavEntry(key) {
                            Home(
                                innerPadding = padding,
                                viewModel = postViewModel,
                                userViewModel = userViewModel,
                                storyViewModel = storyViewModel,
                                onNavigateToStory = { backStack1.add(Routes.StoryDetail(it)) },
                                onAddStoryNavigate = { backStack1.add(Routes.AddStory) },
                                onNavigateToProfile = { backStack1.add(Routes.Profile(userId = it)) },
                                onNavigateToNotification = { backStack1.add(Routes.Notification) },
                                onNavigateToChat = { backStack1.add(Routes.Chat(it)) }
                            )
                        }

                        is Routes.EditProfile -> NavEntry(key) {
                            Text(text = "Edit Profile")
                        }

                        is Routes.StoryDetail -> NavEntry(key) {
                            StoryDetail(innerPadding = padding, userId = key.storyId)
                        }

                        is Routes.Search -> NavEntry(key) {
                            SearchScreen(innerPadding = padding, viewModel = userViewModel)
                        }

                        is Routes.AddPost -> NavEntry(key) {
                            AddPostScreen(
                                innerPadding = padding,
                                viewModel = postViewModel,
                                onPostCreated = { backStack1.add(Routes.Home) }
                            )
                        }

                        is Routes.Reels -> NavEntry(key) {
                            ReelsScreen()
                        }

                        is Routes.Profile -> NavEntry(key) {
                            ProfileScreen(
                                innerPadding = padding,
                                onNavigateToFollowing = { backStack1.add(Routes.Following) },
                                userId = key.userId!!,
                                userViewModel = userViewModel,
                                postViewModel = postViewModel,
                                onNavigateToSetting = { backStack1.add(Routes.Setting) },
                                onNavigateToFollowers = { backStack1.add(Routes.Followers(it)) },
                            )
                        }

                        is Routes.AddStory -> NavEntry(key) {
                            AddStoryScreen(modifier = Modifier, storyViewModel = storyViewModel)
                        }

                        is Routes.Following -> NavEntry(key) {
                            FollowingScreen(innerPadding = padding, viewModel = userViewModel)
                        }

                        is Routes.Followers -> NavEntry(key) {
                            FollowersScreen(userId = key.userId, viewModel = userViewModel)
                        }

                        is Routes.Setting -> NavEntry(key) {
                            SettingScreen(
                                innerPadding = padding,
                                onNavigateToLogin = { backStack1.add(Routes.Login) },
                                authViewModel = koinViewModel(),
                                onBack = { backStack1.removeAt(backStack1.lastIndex) },
                                backStack = backStack1
                            )
                        }

                        is Routes.Notification -> NavEntry(key) {
                            NotificationsScreen(innerPadding = padding)
                        }

                        is Routes.Chat -> NavEntry(key) {
                            ChatScreen(
                                otherUserId = key.userId,
                                otherUserName = "deepak",
                                viewModel = chatViewModel
                            )
                        }

                        else -> NavEntry(key) { Text(text = "Error: Unknown Route") }
                    }
                }
            )
        }
    }
}

@Composable
fun ProfileIcon(
    modifier: Modifier = Modifier,
    userProfile: User?
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        userProfile?.let { user ->
            ImageUtils.base64ToBitmap(user.profilePictureUrl)?.let { bitmap ->
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Profile Image",
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Gray)
                        .border(2.dp, Color.Gray, CircleShape),
                    contentScale = ContentScale.Crop
                )
            } ?: Image(
                painter = painterResource(id = R.drawable.user),
                contentDescription = "Default Profile Image",
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Gray)
                    .border(2.dp, Color.Gray, CircleShape),
                contentScale = ContentScale.Crop
            )
        } ?: Image(
            painter = painterResource(id = R.drawable.user),
            contentDescription = "Default Profile Image",
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.Gray)
                .border(2.dp, Color.Gray, CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

data class NavItem(
    val icon: Int = R.drawable.user,
    val title: String
)



