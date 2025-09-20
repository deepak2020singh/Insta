package com.example.insta.presentation.screen.scr

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.insta.common.ImageUtils
import com.example.insta.data.model.Post
import com.example.insta.presentation.screen.viewModel.PostViewModel
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPostScreen(
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier,
    viewModel: PostViewModel,
    onPostCreated: () -> Unit = {}
) {
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser
    val userId = currentUser?.uid ?: "user1" // Fallback for testing
    val username = currentUser?.displayName ?: "john_doe" // Fallback for testing
    var caption by remember { mutableStateOf("") }
    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    // Image picker for multiple images
    val pickImagesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10) // Limit to 10 images
    ) { uris ->
        selectedImageUris = uris
    }

    // Show error toast if error occurs
    LaunchedEffect(error) {
        if (error != null) {
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
        }
    }


        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "New Post",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    onClick = {
                        if (caption.isNotBlank() && selectedImageUris.isNotEmpty()) {
                            val post = Post(
                                postId = UUID.randomUUID().toString(),
                                userId = userId,
                                username = username,
                                caption = caption,
                                imageBase64 = emptyList(), // Will be populated in repository
                                timestamp = Timestamp.now()
                            )
                            viewModel.createPost(post, selectedImageUris, context)
                            onPostCreated() // Navigate back or refresh
                        } else {
                            Toast.makeText(
                                context,
                                "Please add a caption and at least one image",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    enabled = !isLoading
                ) {
                    Text("Post", fontSize = 16.sp)
                }
            }

            // Caption input
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("Caption") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4
            )

            // Image picker button
            Button(
                onClick = {
                    pickImagesLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Select Images")
            }

            // Preview selected images
            if (selectedImageUris.isNotEmpty()) {
                Text("Selected Images:", fontWeight = FontWeight.Bold)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(selectedImageUris) { uri ->
                        ImageUtils.uriToBase64(context, uri, maxSize = 800, quality = 80)?.let { base64 ->
                            ImageUtils.base64ToBitmap(base64)?.let { bitmap ->
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Selected image",
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(MaterialTheme.shapes.medium)
                                        .background(Color.Gray),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            }

            // Loading indicator
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }

}

