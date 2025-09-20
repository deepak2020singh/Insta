package com.example.insta.domain

import com.example.insta.data.model.Stories
import kotlinx.coroutines.flow.Flow


interface StoryRepository {
    suspend fun createStory(userId: String, imageBase64: List<String>, caption: String): String
    fun getStoriesByUserId(userId: String): Flow<List<Stories>>
    fun getAllStories(): Flow<List<Stories>>
    suspend fun markStoryAsSeen(storyId: String, userId: String)
    suspend fun deleteExpiredStories()
}