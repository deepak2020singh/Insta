package com.example.insta.presentation.screen.scr

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.insta.R
import com.example.insta.presentation.screen.viewModel.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToMain: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val userPreferences by viewModel.currentUserPreferences.collectAsState()
    var showLogo by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = showLogo,
            enter = fadeIn() + scaleIn(initialScale = 0.8f),
            exit = fadeOut() + scaleOut(targetScale = 0.8f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.instagram),
                contentDescription = "Instagram Logo",
                modifier = Modifier.size(100.dp),
                contentScale = ContentScale.Fit
            )
        }
    }

    LaunchedEffect(currentUser, userPreferences) {
        showLogo = true
        viewModel.loadUserPreferences()
        // Wait for both Firebase auth and preferences to stabilize
        delay(1500) // Minimum splash screen duration

        // Navigation logic
        if (currentUser != null && userPreferences != null && userPreferences!!.isLoggedIn && userPreferences!!.userId.isNotBlank()) {
            // User is authenticated and preferences confirm login
            onNavigateToMain()
        } else {
            // Either no user is logged in or preferences are invalid
            if (currentUser != null) {
                // If Firebase has a user but preferences are missing, sync them
                viewModel.syncUserWithPreferences(currentUser!!.uid)
                delay(500) // Allow time for sync
                onNavigateToMain()
            } else {
                // No user logged in
                onNavigateToLogin()
            }
        }
        isLoading = false
    }
}