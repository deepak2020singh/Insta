package com.example.insta.presentation.screen.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insta.data.model.User
import com.example.insta.domain.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserViewModel(
    private val userRepository: UserRepository
) : ViewModel()
{

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _searchResults = MutableStateFlow<List<User>>(emptyList())
    val searchResults: StateFlow<List<User>> = _searchResults.asStateFlow()

    private val _userProfile = MutableStateFlow<User?>(null)
    val userProfile: StateFlow<User?> = _userProfile.asStateFlow()

    private val _followers = MutableStateFlow<List<User>>(emptyList())
    val followers: StateFlow<List<User>> = _followers.asStateFlow()

    private val _following = MutableStateFlow<List<User>>(emptyList())
    val following: StateFlow<List<User>> = _following.asStateFlow()

    private val _isFollowing = MutableStateFlow<Boolean>(false)
    val isFollowing: StateFlow<Boolean> = _isFollowing.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isFollowActionLoading = MutableStateFlow(false)
    val isFollowActionLoading: StateFlow<Boolean> = _isFollowActionLoading.asStateFlow()

    // Add these state flows to your ViewModel
    private val _followActionLoadingMap = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val followActionLoadingMap: StateFlow<Map<String, Boolean>> = _followActionLoadingMap.asStateFlow()

    private val _followErrorMap = MutableStateFlow<Map<String, String>>(emptyMap())
    val followErrorMap: StateFlow<Map<String, String>> = _followErrorMap.asStateFlow()


    // New map to track follow status per user
    private val _followStatusMap = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val followStatusMap: StateFlow<Map<String, Boolean>> = _followStatusMap.asStateFlow()

    init {
        fetchAllUsers()
    }

    fun fetchAllUsers() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                userRepository.getAllUsers().collect { users ->
                    _users.value = users
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch users"
                _isLoading.value = false
            }
        }
    }

    fun searchUsers(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _searchResults.value = userRepository.searchUsersByUsername(query)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to search users"
                _searchResults.value = emptyList()
            }
            _isLoading.value = false
        }
    }

    fun getUserById(userId: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                userRepository.getUserById(userId).collect { user ->
                    _userProfile.value = user
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch user"
                _isLoading.value = false
            }
        }
    }

    fun updateUserProfile(userId: String, updates: Map<String, Any>) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                userRepository.updateUserProfile(userId, updates)
                // Profile updates are reflected via Flow
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to update profile"
            }
            _isLoading.value = false
        }
    }

    // Update followUser and unfollowUser to use _isFollowActionLoading
    fun followUser(currentUserId: String, targetUserId: String) {
        viewModelScope.launch {
            // Update loading state for this specific user
            _followActionLoadingMap.value = _followActionLoadingMap.value.toMutableMap().apply {
                put(targetUserId, true)
            }

            // Clear any previous error for this user
            _followErrorMap.value = _followErrorMap.value.toMutableMap().apply {
                remove(targetUserId)
            }

            _error.value = null
            try {
                userRepository.followUser(currentUserId, targetUserId)
                _followStatusMap.value = _followStatusMap.value.toMutableMap().apply {
                    put(targetUserId, true)
                }
            } catch (e: Exception) {
                _followErrorMap.value = _followErrorMap.value.toMutableMap().apply {
                    put(targetUserId, e.message ?: "Failed to follow user")
                }
            }

            // Update loading state for this specific user
            _followActionLoadingMap.value = _followActionLoadingMap.value.toMutableMap().apply {
                put(targetUserId, false)
            }
        }
    }

    fun unfollowUser(currentUserId: String, targetUserId: String) {
        viewModelScope.launch {
            // Update loading state for this specific user
            _followActionLoadingMap.value = _followActionLoadingMap.value.toMutableMap().apply {
                put(targetUserId, true)
            }

            // Clear any previous error for this user
            _followErrorMap.value = _followErrorMap.value.toMutableMap().apply {
                remove(targetUserId)
            }

            _error.value = null
            try {
                userRepository.unfollowUser(currentUserId, targetUserId)
                _followStatusMap.value = _followStatusMap.value.toMutableMap().apply {
                    put(targetUserId, false)
                }
            } catch (e: Exception) {
                _followErrorMap.value = _followErrorMap.value.toMutableMap().apply {
                    put(targetUserId, e.message ?: "Failed to unfollow user")
                }
            }

            // Update loading state for this specific user
            _followActionLoadingMap.value = _followActionLoadingMap.value.toMutableMap().apply {
                put(targetUserId, false)
            }
        }
    }


    fun checkIfFollowing(currentUserId: String, targetUserId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                userRepository.checkIfFollowing(currentUserId, targetUserId).collect { isFollowing ->
                    _followStatusMap.value = _followStatusMap.value.toMutableMap().apply {
                        put(targetUserId, isFollowing)
                    }
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to check follow status"
                _isLoading.value = false
            }
        }
    }




    fun getFollowers(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                userRepository.getFollowers(userId).collect { followers ->
                    _followers.value = followers
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch followers"
                _isLoading.value = false
            }
        }
    }

    fun getFollowing(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                userRepository.getFollowing(userId).collect { following ->
                    _following.value = following
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch following"
                _isLoading.value = false
            }
        }
    }



    fun getUsersByIds(userIds: List<String>) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                userRepository.getUsersByIds(userIds).collect { users ->
                    _users.value = users
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch users"
                _isLoading.value = false
            }
        }
    }

    fun updateUserStats(userId: String, field: String, increment: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                userRepository.updateUserStats(userId, field, increment)
                // User profile updates are reflected via Flow
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to update stats"
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}

