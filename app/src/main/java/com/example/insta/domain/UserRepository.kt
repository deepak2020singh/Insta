package com.example.insta.domain

import com.example.insta.data.model.User
import kotlinx.coroutines.flow.Flow


interface UserRepository {
    fun getAllUsers(): Flow<List<User>>
    suspend fun searchUsersByUsername(query: String): List<User>
    fun getUserById(userId: String?): Flow<User?>
    suspend fun updateUserProfile(userId: String, updates: Map<String, Any>)
    suspend fun followUser(currentUserId: String, targetUserId: String)
    suspend fun unfollowUser(currentUserId: String, targetUserId: String)
    fun getFollowers(userId: String): Flow<List<User>>
    fun getFollowing(userId: String): Flow<List<User>>
    fun checkIfFollowing(currentUserId: String, targetUserId: String): Flow<Boolean>
    fun getUsersByIds(userIds: List<String>): Flow<List<User>>
    suspend fun updateUserStats(userId: String, field: String, increment: Int)
}

