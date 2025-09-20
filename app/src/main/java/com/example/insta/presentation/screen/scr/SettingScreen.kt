@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.insta.presentation.screen.scr

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.insta.Routes
import com.example.insta.presentation.screen.viewModel.AuthUiState
import com.example.insta.presentation.screen.viewModel.AuthViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingScreen(
    innerPadding: PaddingValues,
    onNavigateToLogin: () -> Unit,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    backStack: SnapshotStateList<Routes>
) {
    val uiState by authViewModel.uiState.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.LogoutSuccess) {
            onNavigateToLogin()
        }
    }

    val scrollState = rememberScrollState()
    Scaffold(
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onBack.invoke()},
                        modifier = Modifier
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "",
                        )
                    }



                    Spacer(modifier = Modifier.width(15.dp))
                    Text(
                        text = "Settings",
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }

                SettingItem(
                    title = "Password and security",
                    isChecked = true,
                    onCheckedChange = { checked -> /* Handle toggle, e.g., navigate to security */ }
                )
                SettingItem(
                    title = "Notifications",
                    isChecked = false,
                    onCheckedChange = { checked -> /* Handle toggle, e.g., navigate to notifications */ }
                )
                SecondTitle("How to use Instagram")
                SettingItem(
                    title = "Help Center",
                    isChecked = false,
                    onCheckedChange = { }
                )
                SettingItem(
                    title = "Terms",
                    isChecked = false,
                    onCheckedChange = { }
                )
                SettingItem(
                    title = "Privacy policy",
                    isChecked = false,
                    onCheckedChange = { }
                )
                SecondTitle("For professionals")
                SettingItem(
                    title = "Help Center",
                    isChecked = false,
                    onCheckedChange = { }
                )
                SettingItem(
                    title = "Terms",
                    isChecked = false,
                    onCheckedChange = { }
                )
                SecondTitle("Who can see your content")
                SettingItem(
                    title = "Help Center",
                    isChecked = false,
                    onCheckedChange = { }
                )
                SettingItem(
                    title = "Terms",
                    isChecked = false,
                    onCheckedChange = { }
                )

                SecondTitle("Account")
                SettingItem(
                    title = "Help Center",
                    isChecked = false,
                    onCheckedChange = { }
                )
                SettingItem(
                    title = "Terms",
                    isChecked = false,
                    onCheckedChange = { }
                )
                SettingItem(
                    title = "Logout",
                    isChecked = false,
                    onCheckedChange = { },
                    onClick = {
                        authViewModel.logout()
                        backStack.add(Routes.Login)
                              },
                    showToggle = false
                )
                Spacer(modifier = Modifier.height(45.dp))
            }
        }
    )
}

@Composable
fun SecondTitle(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 16.dp, start = 16.dp, bottom = 16.dp)
    )
}

@Composable
fun SettingItem(
    title: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: (() -> Unit)? = null,
    showToggle: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (onClick != null) {
                    onClick()  // Use custom click if provided
                } else {
                    onCheckedChange(!isChecked)  // Default toggle behavior
                }
            }
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        if (showToggle) {
            Icon(
                imageVector = if (isChecked) Icons.Default.Settings else Icons.Default.AccountBox,
                contentDescription = if (isChecked) "Enabled" else "Disabled",
                tint = if (isChecked) Color(0xFF37797F) else Color.Gray,  // Fixed hex color
                modifier = Modifier.size(24.dp)
            )
        }
    }
    HorizontalDivider(
        thickness = 0.5.dp,
        color = Color.LightGray,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}