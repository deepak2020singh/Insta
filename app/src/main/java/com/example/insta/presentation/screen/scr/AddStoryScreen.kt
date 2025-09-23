package com.example.insta.presentation.screen.scr

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.insta.common.ImageUtils
import com.example.insta.presentation.screen.viewModel.StoryViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStoryScreen(
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier,
    storyViewModel: StoryViewModel
) {
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser
    val userId = currentUser?.uid ?: "user1" // Fallback for testing
    var caption by remember { mutableStateOf("") }
    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    val isLoading by storyViewModel.isLoading.collectAsState()
    val error by storyViewModel.error.collectAsState()

    // Image picker for multiple images
    val pickImagesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        selectedImageUris = uris
    }

    // Show error toast
    LaunchedEffect(error) {
        if (error != null) {
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            storyViewModel.clearError()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White) // Match AddPostScreen's white background
            .padding(horizontal = 16.dp)
            .padding(innerPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header with Cancel and Your Story buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { /* Navigate back or cancel */ }) {
                Text(
                    text = "Cancel",
                    fontSize = 16.sp,
                    color = Color(0xFF0095F6), // Instagram's blue
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "New Story",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF262626) // Instagram's dark text
            )
            Spacer(modifier = Modifier.weight(1f))
            TextButton(
                onClick = {
                    if (caption.isNotBlank() && selectedImageUris.isNotEmpty()) {
                        val imageBase64List = selectedImageUris.mapNotNull { uri ->
                            ImageUtils.uriToBase64(context, uri, maxSize = 800, quality = 80)
                        }
                        if (imageBase64List.isNotEmpty()) {
                            storyViewModel.createStory(userId, imageBase64List, caption)
                        } else {
                            Toast.makeText(
                                context,
                                "Failed to process images",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            context,
                            "Please add a caption and at least one image",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                enabled = !isLoading && caption.isNotBlank() && selectedImageUris.isNotEmpty()
            ) {
                Text(
                    text = "Your Story",
                    fontSize = 16.sp,
                    color = if (!isLoading && caption.isNotBlank() && selectedImageUris.isNotEmpty()) {
                        Color(0xFF0095F6) // Instagram's blue
                    } else {
                        Color(0xFFB0B0B0) // Disabled gray
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Image preview section
        if (selectedImageUris.isNotEmpty()) {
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
                                    .size(120.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = 1.dp,
                                        color = Color(0xFFE5E5EA), // Subtle Instagram border
                                        shape = RoundedCornerShape(8.dp)
                                    ),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        } else {
            // Placeholder for no images selected
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        color = Color(0xFFF1F1F1), // Instagram's light gray
                        shape = RoundedCornerShape(8.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = Color(0xFFE5E5EA),
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No images selected",
                    color = Color(0xFF8E8E93), // Instagram's placeholder gray
                    fontSize = 14.sp
                )
            }
        }

        // Image picker button
        Button(
            onClick = {
                pickImagesLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0095F6), // Instagram's blue
                contentColor = Color.White,
                disabledContainerColor = Color(0xFFB0B0B0),
                disabledContentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Select Images",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Caption input
        TextField(
            value = caption,
            onValueChange = { caption = it },
            placeholder = {
                Text(
                    text = "Write a caption...",
                    color = Color(0xFF8E8E93) // Instagram's placeholder gray
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color(0xFFF1F1F1), // Instagram's light gray background
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    color = Color(0xFFE5E5EA), // Subtle border
                    shape = RoundedCornerShape(12.dp)
                ),
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color(0xFF262626), // Instagram's dark text
                unfocusedTextColor = Color(0xFF262626),
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            textStyle = TextStyle(fontSize = 14.sp),
            maxLines = 4,
            shape = RoundedCornerShape(12.dp)
        )

        // Loading indicator
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = Color(0xFF0095F6) // Instagram's blue
            )
        }
    }
}
