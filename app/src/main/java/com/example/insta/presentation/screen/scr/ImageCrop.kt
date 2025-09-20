package com.example.insta.presentation.screen.scr


import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStroke


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropImageScreen(
    imageUri: String,
    onNavigateBack: () -> Unit,
    onCropComplete: (Uri) -> Unit = {}
) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var cropRect by remember { mutableStateOf<Rect?>(null) }
    var isCropping by remember { mutableStateOf(false) }

    // Load bitmap from URI
    LaunchedEffect(imageUri) {
        try {
            isLoading = true
//            val inputStream = context.contentResolver.openInputStream(imageUri)
//            bitmap = BitmapFactory.decodeStream(inputStream)
//            inputStream?.close()
            isLoading = false
        } catch (e: Exception) {
            // Handle error
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            CropImageTopBar(
                onNavigateBack = onNavigateBack,
                onCropComplete = {
                    if (bitmap != null && cropRect != null) {
                        isCropping = true
                        // Perform cropping in coroutine
                        CoroutineScope(Dispatchers.IO).launch {
                            val croppedBitmap = cropBitmap(bitmap!!, cropRect!!)
                            withContext(Dispatchers.Main) {
                                croppedBitmap?.let { cropped ->
                                    // Save cropped image to temp file
                                    val croppedUri = saveCroppedImageToTempFile(context, cropped)
                                    croppedUri?.let { uri ->
                                        onCropComplete(uri)
                                        onNavigateBack()
                                    }
                                }
                                isCropping = false
                            }
                        }
                    }
                },
                isCropEnabled = bitmap != null && !isLoading && !isCropping
            )
        },
        containerColor = Color.Black
    ) { scaffoldPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Loading image...",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
            } else if (bitmap != null) {
                CropImageContent(
                    bitmap = bitmap!!,
                    onCropRectChanged = { rect ->
                        cropRect = rect
                    }
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Failed to load image",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }
            }

            // Overlay for cropping instructions
            if (!isLoading && bitmap != null) {
                CropInstructionsOverlay()
            }

            // Loading overlay during crop
            if (isCropping) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = Color.Black,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Cropping image...",
                            color = Color.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropImageTopBar(
    onNavigateBack: () -> Unit,
    onCropComplete: () -> Unit,
    isCropEnabled: Boolean
) {
    TopAppBar(
        title = { },
        navigationIcon = {
            IconButton(
                onClick = onNavigateBack
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Cancel",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        actions = {
            TextButton(
                onClick = onCropComplete,
                enabled = isCropEnabled
            ) {
                Text(
                    text = "Done",
                    color = if (isCropEnabled) Color.White else Color.Gray,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = Color.White
        ),
    )
}

@Composable
fun CropImageContent(
    bitmap: Bitmap,
    onCropRectChanged: (Rect) -> Unit
) {
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var cropSize by remember { mutableStateOf(300f) } // Default crop size in pixels

    // Convert dp to pixels
    val cropSizePx by remember(cropSize) {
        derivedStateOf {
            with(density) { cropSize.dp }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Background Image
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                ),
            contentScale = ContentScale.Fit
        )

        // Crop Overlay
        CropOverlay(
            cropSize = cropSizePx,
            onCropRectChanged = { rect ->
                // Convert rect to bitmap coordinates
                val bitmapRect = convertToBitmapCoordinates(
                    rect,
                    bitmap,
                    scale,
                    offset,
                    configuration.screenWidthDp.dp,
                    configuration.screenHeightDp.dp
                )
                onCropRectChanged(bitmapRect)
            }
        )

        // Gesture Detector for pan and zoom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures(
                        onGesture = { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(0.5f, 5f)
                            offset = offset + pan
                        }
                    )
                }
        )

        // Crop handle indicators
        CropHandles(
            cropSize = cropSizePx,
            onCropSizeChanged = { newSize ->
                cropSize = newSize
            }
        )
    }
}

@Composable
fun CropOverlay(
    cropSize: Dp,
    onCropRectChanged: @Composable (Rect) -> Unit
) {
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current

    // Calculate crop rect
    val screenWidth = with(density) { configuration.screenWidthDp.dp.toPx() }
    val screenHeight = with(density) { configuration.screenHeightDp.dp.toPx() }
    val cropSizePx = with(density) { cropSize.toPx() }

    val cropRect = Rect(
        (((screenWidth - cropSizePx) / 2).toInt()),
        ((screenHeight - cropSizePx) / 2).toInt(),
        ((screenWidth + cropSizePx) / 2).toInt(),
        ((screenHeight + cropSizePx) / 2).toInt()
    )

//    // Call the callback with the crop rect
//    LaunchedEffect(cropRect) {
//        onCropRectChanged(cropRect)
//    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            // Semi-transparent overlay outside crop area
            // Top overlay
            drawRect(
                color = Color.Black.copy(alpha = 0.7f),
                topLeft = Offset(0f, 0f),
                size = Size(screenWidth, (screenHeight - cropSizePx) / 2)
            )

            // Bottom overlay
            drawRect(
                color = Color.Black.copy(alpha = 0.7f),
                topLeft = Offset(0f, (screenHeight + cropSizePx) / 2),
                size = Size(screenWidth, (screenHeight - cropSizePx) / 2)
            )

            // Left overlay
            drawRect(
                color = Color.Black.copy(alpha = 0.7f),
                topLeft = Offset(0f, (screenHeight - cropSizePx) / 2),
                size = Size((screenWidth - cropSizePx) / 2, cropSizePx)
            )

            // Right overlay
            drawRect(
                color = Color.Black.copy(alpha = 0.7f),
                topLeft = Offset((screenWidth + cropSizePx) / 2, (screenHeight - cropSizePx) / 2),
                size = Size((screenWidth - cropSizePx) / 2, cropSizePx)
            )

            // Crop frame border
            drawRect(
                color = Color.White,
                topLeft = Offset((screenWidth - cropSizePx) / 2, (screenHeight - cropSizePx) / 2),
                size = Size(cropSizePx, cropSizePx),
                style = DrawStroke(width = 2f)
            )

            // Corner handles
            val handleSize = 20f
            val cornerOffset = Offset((screenWidth - cropSizePx) / 2, (screenHeight - cropSizePx) / 2)

            // Top-left corner
            drawRect(
                color = Color.White,
                topLeft = cornerOffset,
                size = Size(handleSize, handleSize)
            )

            // Top-right corner
            drawRect(
                color = Color.White,
                topLeft = Offset(cornerOffset.x + cropSizePx - handleSize, cornerOffset.y),
                size = Size(handleSize, handleSize)
            )

            // Bottom-left corner
            drawRect(
                color = Color.White,
                topLeft = Offset(cornerOffset.x, cornerOffset.y + cropSizePx - handleSize),
                size = Size(handleSize, handleSize)
            )

            // Bottom-right corner
            drawRect(
                color = Color.White,
                topLeft = Offset(
                    cornerOffset.x + cropSizePx - handleSize,
                    cornerOffset.y + cropSizePx - handleSize
                ),
                size = Size(handleSize, handleSize)
            )
        }
    }
}


@Composable
fun CropHandles(
    cropSize: Dp,
    onCropSizeChanged: (Float) -> Unit
) {
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        val centerX = configuration.screenWidthDp.dp / 2
        val centerY = configuration.screenHeightDp.dp / 2

        // Top handle
        Box(
            modifier = Modifier
                .offset(x = centerX - 16.dp, y = centerY - cropSize / 2 - 32.dp)
                .size(32.dp)
                .background(Color.White, CircleShape)
                .border(2.dp, Color.Black, CircleShape)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        val newSize = (cropSize.value - dragAmount.y).coerceIn(100f, 500f)
                        onCropSizeChanged(newSize)
                    }
                }
        ) {
            Icon(
                Icons.Default.FavoriteBorder,
                contentDescription = "Resize crop",
                modifier = Modifier.align(Alignment.Center),
                tint = Color.Black
            )
        }

        // Bottom handle
        Box(
            modifier = Modifier
                .offset(x = centerX - 16.dp, y = centerY + cropSize / 2)
                .size(32.dp)
                .background(Color.White, CircleShape)
                .border(2.dp, Color.Black, CircleShape)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        val newSize = (cropSize.value + dragAmount.y).coerceIn(100f, 500f)
                        onCropSizeChanged(newSize)
                    }
                }
        ) {
            Icon(
                Icons.Default.Share,
                contentDescription = "Resize crop",
                modifier = Modifier.align(Alignment.Center),
                tint = Color.Black
            )
        }
    }
}

@Composable
fun CropInstructionsOverlay() {
    var showInstructions by remember { mutableStateOf(true) }

    AnimatedVisibility(
        visible = showInstructions,
        enter = fadeIn() + slideInVertically { it },
        exit = fadeOut() + slideOutVertically { it }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { showInstructions = false }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Drag the image to reposition it",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "Pinch to zoom",
                    color = Color.White,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Drag the handles to resize the crop area",
                    color = Color.White,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// Utility functions
fun cropBitmap(originalBitmap: Bitmap, cropRect: Rect): Bitmap? {
    return try {
        val x = cropRect.left.coerceIn(0f.toInt(), originalBitmap.width.toFloat().toInt())
        val y = cropRect.top.coerceIn(0f.toInt(), originalBitmap.height.toFloat().toInt())
        val width = cropRect.width().coerceAtMost((originalBitmap.width - x).toFloat().toInt()).toInt()
        val height = cropRect.height().coerceAtMost((originalBitmap.height - y).toFloat().toInt()).toInt()

        Bitmap.createBitmap(
            originalBitmap,
            x, y, width, height
        ).let { cropped ->
            // Create square crop if needed (Instagram profile pictures are square)
            if (width != height) {
                val size = minOf(width, height)
                val startX = (width - size) / 2
                val startY = (height - size) / 2
                Bitmap.createBitmap(cropped, startX, startY, size, size)
            } else {
                cropped
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun saveCroppedImageToTempFile(context: Context, bitmap: Bitmap): Uri? {
    return try {
        val file = File(context.cacheDir, "cropped_profile_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
fun convertToBitmapCoordinates(
    screenRect: Rect,
    bitmap: Bitmap,
    scale: Float,
    offset: Offset,
    screenWidth: Dp,
    screenHeight: Dp
): Rect {
    val density = LocalDensity.current
    val screenWidthPx = with(density) { screenWidth.toPx() }
    val screenHeightPx = with(density) { screenHeight.toPx() }

    // Calculate the displayed image dimensions
    val imageWidth = bitmap.width * scale
    val imageHeight = bitmap.height * scale

    // Calculate the offset to center the image
    val imageOffsetX = (screenWidthPx - imageWidth) / 2 + offset.x
    val imageOffsetY = (screenHeightPx - imageHeight) / 2 + offset.y

    // Convert screen coordinates to image coordinates
    val left = ((screenRect.left - imageOffsetX) / scale).coerceIn(0f, bitmap.width.toFloat())
    val top = ((screenRect.top - imageOffsetY) / scale).coerceIn(0f, bitmap.height.toFloat())
    val right = ((screenRect.right - imageOffsetX) / scale).coerceIn(0f, bitmap.width.toFloat())
    val bottom = ((screenRect.bottom - imageOffsetY) / scale).coerceIn(0f, bitmap.height.toFloat())

    return Rect(
        left.toInt(), top.toInt(),
        right.toInt(), bottom.toInt()
    )
}