package com.example.insta.presentation.screen.scr


import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.insta.R
import com.example.insta.common.ImageUtils
import com.example.insta.data.model.Stories
import com.example.insta.presentation.screen.viewModel.StoryViewModel
import com.example.insta.presentation.screen.viewModel.UserViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StoryDetail(
    innerPadding: PaddingValues,
    userId: String,
    storyViewModel: StoryViewModel = koinViewModel(),
    userViewModel: UserViewModel = koinViewModel()
) {
    val stories by storyViewModel.stories.collectAsState()
    val users by userViewModel.users.collectAsState()
    val userStories = stories.filter { it.userId == userId }
    val user = users.firstOrNull { it.userId == userId }
    val userName = user?.username ?: "Unknown"
    val userImage = user?.profilePictureUrl

    if (userStories.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text("No stories available", color = Color.White)
        }
    } else {
        Stories1(
            stories = userStories,
            userName = userName,
            userImage = userImage ?: "",
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun Stories1(
    stories: List<Stories>,
    userName: String,
    userImage: String,
    modifier: Modifier = Modifier
) {
    // Pager for switching between different stories
    val storyPagerState = rememberPagerState(pageCount = { stories.size })
    // Pager for switching between images within a single story
    val imagePagerState = rememberPagerState(pageCount = { stories[storyPagerState.currentPage].imageBase64.size })
    val coroutineScope = rememberCoroutineScope()
    var currentStoryPage by remember { mutableIntStateOf(storyPagerState.currentPage) }
    var currentImagePage by remember { mutableIntStateOf(imagePagerState.currentPage) }

    Box(modifier = modifier.fillMaxSize()) {
        StoryImage(
            storyPagerState = storyPagerState,
            imagePagerState = imagePagerState,
            stories = stories,
            onStoryPageChange = { page ->
                currentStoryPage = page
                // Reset image pager when story changes
                coroutineScope.launch {
                    imagePagerState.scrollToPage(0)
                }
            },
            onImagePageChange = { page ->
                currentImagePage = page
            }
        )
        Column {
            // Progress bars for images within current story
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, start = 8.dp, end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                stories[currentStoryPage].imageBase64.indices.forEach { index ->
                    LinearIndicator(
                        modifier = Modifier.weight(1f),
                        startProgress = index == currentImagePage,
                        onAnimationEnd = {
                            coroutineScope.launch {
                                if (currentImagePage < stories[currentStoryPage].imageBase64.size - 1) {
                                    currentImagePage++
                                    imagePagerState.animateScrollToPage(currentImagePage)
                                } else if (currentStoryPage < stories.size - 1) {
                                    // Move to next story if this is the last image
                                    currentStoryPage++
                                    storyPagerState.animateScrollToPage(currentStoryPage)
                                    currentImagePage = 0
                                    imagePagerState.scrollToPage(0)
                                }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.padding(4.dp))
                }
            }

            // User info
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImageUtils.base64ToBitmap(userImage)?.let { bitmap ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = userName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                } ?: Image(
                    painter = painterResource(id = R.drawable.user),
                    contentDescription = userName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.padding(4.dp))
                Text(text = userName, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.padding(4.dp))
                Text(
                    text = formatTimestamp(stories[currentStoryPage].timestamp.seconds * 1000),
                    color = Color.White,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stories[currentStoryPage].caption ?: "",
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(8.dp),
                color = Color.White,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StoryImage(
    storyPagerState: PagerState,
    imagePagerState: PagerState,
    stories: List<Stories>,
    onStoryPageChange: (Int) -> Unit,
    onImagePageChange: (Int) -> Unit
) {
    HorizontalPager(
        state = storyPagerState
    ) { storyIndex ->
        // Nested pager for images within a story
        HorizontalPager(
            state = imagePagerState
        ) { imageIndex ->
            ImageUtils.base64ToBitmap(stories[storyIndex].imageBase64[imageIndex])?.let { bitmap ->
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Story image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } ?: Image(
                painter = painterResource(id = R.drawable.user),
                contentDescription = "Story image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            LaunchedEffect(imagePagerState.currentPage) {
                onImagePageChange(imagePagerState.currentPage)
            }
        }

        LaunchedEffect(storyPagerState.currentPage) {
            onStoryPageChange(storyPagerState.currentPage)
        }
    }
}

@Composable
fun LinearIndicator(
    modifier: Modifier,
    startProgress: Boolean = false,
    onAnimationEnd: () -> Unit
) {
    var progress by remember { mutableFloatStateOf(0.00f) }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = ""
    )

    if (startProgress) {
        LaunchedEffect(true) {
            while (progress < 1f) {
                progress += 0.01f
                delay(50)
            }
            onAnimationEnd()
        }
    }

    LinearProgressIndicator(
        modifier = modifier
            .padding(top = 12.dp, bottom = 12.dp)
            .clip(RoundedCornerShape(12.dp)),
        trackColor = Color.Black,
        color = Color.White,
        progress = animatedProgress
    )
}





