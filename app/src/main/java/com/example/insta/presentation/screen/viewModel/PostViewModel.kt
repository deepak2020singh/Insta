package com.example.insta.presentation.screen.viewModel


import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insta.data.model.Comment
import com.example.insta.data.model.Post
import com.example.insta.domain.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.max

class PostViewModel(
    private val postRepository: PostRepository
) : ViewModel()
{

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _comments = MutableStateFlow<Map<String, List<Comment>>>(emptyMap())
    val comments: StateFlow<Map<String, List<Comment>>> = _comments.asStateFlow()

    init {
        fetchAllPosts()
    }

    fun fetchAllPosts() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                postRepository.getAllPosts().collect { posts ->
                    // IMMEDIATE UPDATE: Update the posts list directly
                    _posts.value = posts
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch posts"
                _isLoading.value = false
            }
        }
    }

    // CRITICAL: Improved optimistic update with immediate UI feedback
    private fun updatePostLikeStateOptimistically(postId: String, userId: String, isLiking: Boolean) {
        _posts.value = _posts.value.map { post ->
            if (post.postId == postId) {
                val currentlyLiked = post.likes.contains(userId)
                val shouldLike = isLiking

                when {
                    shouldLike && !currentlyLiked -> {
                        // Like action - IMMEDIATE UI UPDATE
                        post.copy(
                            likes = post.likes + userId,
                            likesCount = post.likesCount + 1,
                            isLiked = true
                        )
                    }
                    !shouldLike && currentlyLiked -> {
                        // Unlike action - IMMEDIATE UI UPDATE
                        post.copy(
                            likes = post.likes - userId,
                            likesCount = maxOf(0, post.likesCount - 1),
                            isLiked = false
                        )
                    }
                    else -> post // No change needed
                }
            } else {
                post
            }
        }
    }

    // IMMEDIATE LIKE - UI updates before network call
    fun likePost(postId: String, userId: String) {
        viewModelScope.launch {
            try {
                // STEP 1: IMMEDIATE OPTIMISTIC UPDATE
                updatePostLikeStateOptimistically(postId, userId, isLiking = true)

                // STEP 2: Background network call (UI already updated)
                postRepository.likePost(postId, userId)

            } catch (e: Exception) {
                // STEP 3: Revert on error
                updatePostLikeStateOptimistically(postId, userId, isLiking = false)
                _error.value = e.message ?: "Failed to like post"
            }
        }
    }

    // IMMEDIATE UNLIKE - UI updates before network call
    fun unlikePost(postId: String, userId: String) {
        viewModelScope.launch {
            try {
                // STEP 1: IMMEDIATE OPTIMISTIC UPDATE
                updatePostLikeStateOptimistically(postId, userId, isLiking = false)

                // STEP 2: Background network call (UI already updated)
                postRepository.unlikePost(postId, userId)

            } catch (e: Exception) {
                // STEP 3: Revert on error
                updatePostLikeStateOptimistically(postId, userId, isLiking = true)
                _error.value = e.message ?: "Failed to unlike post"
            }
        }
    }

    // Rest of your methods remain the same...
    fun getPostsByUserId(userId: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                postRepository.getPostsByUserId(userId).collect { posts ->
                    _posts.value = posts
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch posts"
                _isLoading.value = false
            }
        }
    }

    fun createPost(post: Post, imageUris: List<Uri>, context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                postRepository.createPost(post, imageUris, context)
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to create post"
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun getCommentsForPost(postId: String) {
        viewModelScope.launch {
            try {
                postRepository.getCommentsForPost(postId).collect { comments ->
                    _comments.value = _comments.value.toMutableMap().apply {
                        put(postId, comments)
                    }
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch comments"
            }
        }
    }

    fun addComment(postId: String, comment: Comment) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                postRepository.addComment(postId, comment)
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to add comment"
                _isLoading.value = false
            }
        }
    }

    fun addReply(postId: String, parentCommentId: String, reply: Comment) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                postRepository.addReply(postId, parentCommentId, reply)
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to add reply"
                _isLoading.value = false
            }
        }
    }

    private fun updateCommentInState(postId: String, updatedComment: Comment) {
        _comments.value = _comments.value.toMutableMap().apply {
            val currentComments = get(postId) ?: emptyList()
            val updatedComments = currentComments.map { comment ->
                if (comment.commentId == updatedComment.commentId) {
                    updatedComment
                } else {
                    comment.updateComment(updatedComment)
                }
            }
            put(postId, updatedComments)
        }
    }

    fun likeComment(postId: String, commentId: String, userId: String) {
        viewModelScope.launch {
            try {
                // Optimistic update for comments
                _comments.value[postId]?.forEach { comment ->
                    comment.findCommentById(commentId)?.let { foundComment ->
                        if (!foundComment.likes.contains(userId)) {
                            val updatedComment = foundComment.copy(
                                likes = foundComment.likes + userId,
                                likesCount = foundComment.likesCount + 1
                            )
                            updateCommentInState(postId, updatedComment)
                        }
                    }
                }

                postRepository.likeComment(postId, commentId, userId)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to like comment"
                // Revert on error
                _comments.value[postId]?.forEach { comment ->
                    comment.findCommentById(commentId)?.let { foundComment ->
                        if (foundComment.likes.contains(userId)) {
                            val updatedComment = foundComment.copy(
                                likes = foundComment.likes - userId,
                                likesCount = foundComment.likesCount - 1
                            )
                            updateCommentInState(postId, updatedComment)
                        }
                    }
                }
            }
        }
    }

    fun unlikeComment(postId: String, commentId: String, userId: String) {
        viewModelScope.launch {
            try {
                // Optimistic update for comments
                _comments.value[postId]?.forEach { comment ->
                    comment.findCommentById(commentId)?.let { foundComment ->
                        if (foundComment.likes.contains(userId)) {
                            val updatedComment = foundComment.copy(
                                likes = foundComment.likes - userId,
                                likesCount = foundComment.likesCount - 1
                            )
                            updateCommentInState(postId, updatedComment)
                        }
                    }
                }

                postRepository.unlikeComment(postId, commentId, userId)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to unlike comment"
                // Revert on error
                _comments.value[postId]?.forEach { comment ->
                    comment.findCommentById(commentId)?.let { foundComment ->
                        if (!foundComment.likes.contains(userId)) {
                            val updatedComment = foundComment.copy(
                                likes = foundComment.likes + userId,
                                likesCount = foundComment.likesCount + 1
                            )
                            updateCommentInState(postId, updatedComment)
                        }
                    }
                }
            }
        }
    }
}
