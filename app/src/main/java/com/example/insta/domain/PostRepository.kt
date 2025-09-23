package com.example.insta.domain

import android.content.Context
import android.net.Uri
import com.example.insta.data.model.Comment
import com.example.insta.data.model.Post
import kotlinx.coroutines.flow.Flow


interface PostRepository {
    fun getAllPosts(): Flow<List<Post>>
    fun getPostsByUserId(userId: String?): Flow<List<Post>> // Changed to List<Post>
    suspend fun createPost(post: Post, imageUris: List<Uri>, context: Context)
    suspend fun likePost(postId: String, userId: String)
    suspend fun unlikePost(postId: String, userId: String)
    suspend fun savePostLocally(post: Post)


    fun getCommentsForPost(postId: String): Flow<List<Comment>>
    suspend fun addComment(postId: String, comment: Comment)
    suspend fun addReply(postId: String, parentCommentId: String, reply: Comment)
    suspend fun likeComment(postId: String, commentId: String, userId: String)
    suspend fun unlikeComment(postId: String, commentId: String, userId: String)   
}










