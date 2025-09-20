package com.example.insta.presentation.screen.viewModel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insta.data.model.Stories
import com.example.insta.domain.StoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class StoryViewModel(
    private val storyRepository: StoryRepository
) : ViewModel() {

    private val _stories = MutableStateFlow<List<Stories>>(emptyList())
    val stories: StateFlow<List<Stories>> = _stories.asStateFlow()

    private val _userStories = MutableStateFlow<List<Stories>>(emptyList())
    val userStories: StateFlow<List<Stories>> = _userStories.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        getAllStories()
        deleteExpiredStories()
    }

    fun createStory(userId: String, imageBase64: List<String>, caption: String = "") {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                storyRepository.createStory(userId, imageBase64, caption)
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to create story"
                _isLoading.value = false
            }
        }
    }


    fun getStoriesByUserId(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                storyRepository.getStoriesByUserId(userId).collect { stories ->
                    _userStories.value = stories
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch user stories"
                _isLoading.value = false
            }
        }
    }

    fun getAllStories() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                storyRepository.getAllStories().collect { stories ->
                    _stories.value = stories
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch stories"
                _isLoading.value = false
            }
        }
    }

    fun markStoryAsSeen(storyId: String, userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                storyRepository.markStoryAsSeen(storyId, userId)
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to mark story as seen"
                _isLoading.value = false
            }
        }
    }

    fun deleteExpiredStories() {
        viewModelScope.launch {
            try {
                storyRepository.deleteExpiredStories()
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to delete expired stories"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}