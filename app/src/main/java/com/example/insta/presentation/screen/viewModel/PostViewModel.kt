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
                    _posts.value = posts
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch posts"
                _isLoading.value = false
            }
        }
    }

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

    fun likePost(postId: String, userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                postRepository.likePost(postId, userId)
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to like post"
                _isLoading.value = false
            }
        }
    }

    fun unlikePost(postId: String, userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                postRepository.unlikePost(postId, userId)
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to unlike post"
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

    fun likeComment(postId: String, commentId: String, userId: String) {
        viewModelScope.launch {
            try {
                postRepository.likeComment(postId, commentId, userId)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to like comment"
            }
        }
    }

    fun unlikeComment(postId: String, commentId: String, userId: String) {
        viewModelScope.launch {
            try {
                postRepository.unlikeComment(postId, commentId, userId)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to unlike comment"
            }
        }
    }

}
