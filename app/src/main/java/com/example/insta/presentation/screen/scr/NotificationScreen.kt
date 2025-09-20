package com.example.insta.presentation.screen.scr

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Notification(
    val title: String,
    val timeAgo: String,
    val isBold: Boolean = false,
    val isSectionHeader: Boolean = false
)

@Composable
fun NotificationsScreen(innerPadding: PaddingValues) {
    val notifications = listOf(
        Notification("This week", "", isSectionHeader = true),
        Notification("life_of.123 started following you", "4d", isBold = true),
        Notification("", "", isSectionHeader = true), // Divider section
        Notification("This month", "", isSectionHeader = true),
        Notification("abhishek.sharma_82 started following you", "Aug 28", isBold = true),
        Notification("You have 1 new follower on Threads", "Aug 14"),
        Notification("", "", isSectionHeader = true), // Divider section
        Notification("Earlier", "", isSectionHeader = true),
        Notification("You have 1 new follower on Threads", "Aug 09"),
        Notification("You have 1 new follower on Threads", "Aug 08"),
        Notification("You have 1 new follower on Threads", "Aug 06"),
        Notification("You have 1 new follower on Threads", "Aug 05"),
        Notification("You have 1 new follower on Threads", "Aug 03")
    )

    Column(
        modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Notifications",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )

        notifications.forEachIndexed { index, notification ->
            if (notification.isSectionHeader) {
                if (notification.title.isNotEmpty()) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = 16.dp,
                            bottom = 8.dp
                        )
                    )
                } else {
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        thickness = DividerDefaults.Thickness, color = Color.LightGray.copy(alpha = 0.5f)
                    )
                }
            } else {
                NotificationItem(
                    title = notification.title,
                    timeAgo = notification.timeAgo,
                    isBold = notification.isBold
                )
                if (index < notifications.size - 1 && !notifications[index + 1].isSectionHeader) {
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp),
                        thickness = DividerDefaults.Thickness, color = Color.LightGray.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationItem(title: String, timeAgo: String, isBold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = timeAgo,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal
        )
    }
}
