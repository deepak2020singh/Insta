package com.example.insta.presentation.screen.scr

import android.annotation.SuppressLint
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.insta.data.model.Reel
import com.example.insta.data.model.TaggedUser
import com.google.firebase.Timestamp


// Sample data for reels (unchanged)
val dummyReels = listOf(
    Reel(
        reelId = "reel1",
        userId = "user1",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        caption = "Enjoying the beach vibes! 🌊 #Reel",
        timestamp = Timestamp.now(),
        likesCount = 150,
        commentsCount = 20,
        taggedUsers = listOf(TaggedUser("user2", "friend1")),
        location = "Miami Beach"
    ),
    Reel(
        reelId = "reel2",
        userId = "user2",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
        caption = "City lights at night! 🌃 #CityLife",
        timestamp = Timestamp.now(),
        likesCount = 200,
        commentsCount = 15
    ),
    Reel(
        reelId = "reel3",
        userId = "user3",
        videoUrl = null, // Simulating a failed video URL
        caption = "Exploring nature! 🌳 #Adventure",
        timestamp = Timestamp.now(),
        likesCount = 80,
        commentsCount = 10
    )
)


@Composable
fun ReelsScreen(modifier: Modifier = Modifier) {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val context = LocalContext.current
    var currentPlayingPlayer by remember { mutableStateOf<ExoPlayer?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        items(dummyReels) { reel ->
            ReelItem(
                reel = reel,
                screenHeight = screenHeight,
                onPlayPause = { player ->
                    currentPlayingPlayer?.let {
                        if (it != player) {
                            it.pause()
                            it.seekTo(0)
                        }
                    }
                    currentPlayingPlayer = player
                }
            )
        }
    }
}

@Composable
fun ReelItem(
    reel: Reel,
    screenHeight: Dp,
    onPlayPause: (ExoPlayer) -> Unit
) {
    val context = LocalContext.current
    var isLiked by remember { mutableStateOf(false) }
    var likesCount by remember { mutableStateOf(reel.likesCount) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(screenHeight)
    ) {
        // Video or Image
        if (reel.videoUrl != null) {
            VideoPlayer(
                videoUrl = reel.videoUrl,
                onPlayerReady = { player ->
                    player.setMediaItem(MediaItem.fromUri(reel.videoUrl))
                    player.prepare()
                    player.playWhenReady = true
                    player.repeatMode = Player.REPEAT_MODE_ALL
                    onPlayPause(player)
                }
            )
        } else {
            // Fallback image if video URL is invalid
            AsyncImage(
                model = "https://via.placeholder.com/1080x1920",
                contentDescription = "Fallback image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        // Gradient overlay for better text visibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f)),
                        startY = screenHeight.value * 0.7f
                    )
                )
        )

        // Content (Profile, Caption, Interactions)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top: More options
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = "More options",
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.End)
                    .size(24.dp)
                    .clickable { /* Handle more options */ }
            )

            // Bottom: Profile, Caption, Interactions
            Column {
                // Profile and username
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    AsyncImage(
                        model = "https://via.placeholder.com/40",
                        contentDescription = "Profile picture",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color.White, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = reel.userId,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Verified",
                        tint = Color(0xFF3897F0),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(30.dp))
                    Text(text = "follow", color = Color.Blue, fontSize = 14.sp, modifier = Modifier.clickable{})
                }

                // Caption and location
                if (reel.caption.isNotEmpty()) {
                    Text(
                        text = reel.caption,
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                if (reel.location != null) {
                    Text(
                        text = reel.location,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }

                // Tagged users
                if (reel.taggedUsers.isNotEmpty()) {
                    Text(
                        text = "with ${reel.taggedUsers.joinToString { it.username }}",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // Right side: Interaction buttons
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Like button
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLiked) Color.Red else Color.White,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable {
                            isLiked = !isLiked
                            likesCount += if (isLiked) 1 else -1
                        }
                )
                Text(
                    text = likesCount.toString(),
                    color = Color.White,
                    fontSize = 12.sp
                )
            }

            // Comment button
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle, // Placeholder, replace with comment icon
                    contentDescription = "Comment",
                    tint = Color.White,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { /* Handle comment */ }
                )
                Text(
                    text = reel.commentsCount.toString(),
                    color = Color.White,
                    fontSize = 12.sp
                )
            }

            // Share button
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Send,
                contentDescription = "Share",
                tint = Color.White,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { /* Handle share */ }
            )
        }
    }
}

@SuppressLint("OpaqueUnitKey")
@Composable
fun VideoPlayer(
    videoUrl: String,
    onPlayerReady: (ExoPlayer) -> Unit
) {
    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            onPlayerReady(this)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = {
            PlayerView(context).apply {
                player = exoPlayer
                useController = false
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}
