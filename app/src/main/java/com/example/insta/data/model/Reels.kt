package com.example.insta.data.model

import com.google.firebase.Timestamp

// Data model for Reel (unchanged)
data class Reel(
    val reelId: String,
    val userId: String,
    val videoUrl: String?,
    val caption: String,
    val timestamp: Timestamp,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val isLiked: Boolean = false,
    val taggedUsers: List<TaggedUser> = emptyList(),
    val location: String? = null
)