package com.example.insta.presentation.screen.viewModel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insta.common.Result
import com.example.insta.data.model.User
import com.example.insta.data.repositoryImpl.UserPreferences
import com.example.insta.data.repositoryImpl.UserPreferencesManager
import com.example.insta.domain.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _firebaseUser = MutableStateFlow<FirebaseUser?>(null)
    val firebaseUser: StateFlow<FirebaseUser?> = _firebaseUser

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Initial)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUser: StateFlow<FirebaseUser?> = authRepository.currentUser
    val currentUserPreferences: StateFlow<UserPreferences?> = authRepository.currentUserPreferences

    fun signUp(
        fullName: String,
        email: String,
        password: String,
        username: String,
        profilePictureBase64: String?
    ) {
        viewModelScope.launch {
            if (email.isBlank() || password.isBlank() || username.isBlank()) {
                _uiState.value = AuthUiState.Error("Email, password, and username cannot be empty")
                return@launch
            }
            if (password.length < 6) {
                _uiState.value = AuthUiState.Error("Password must be at least 6 characters long")
                return@launch
            }
            if (!email.matches(Regex("^[A-Za-z0-9+_.-]+@(.+)$"))) {
                _uiState.value = AuthUiState.Error("Invalid email format")
                return@launch
            }

            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.signUp(fullName, email, password, username, profilePictureBase64)) {
                is Result.Success -> {
                    val user = result.data
                    if (user != null) {
                        val newUser = User(
                            userId = user.uid,
                            username = username,
                            email = email,
                            profilePictureUrl = profilePictureBase64,
                            fullName = fullName,
                            bio = "",
                            website = ""
                        )
                        userPreferencesManager.saveUserPreferences(newUser)
                        _uiState.value = AuthUiState.SignUpSuccess(user.uid)
                    } else {
                        _uiState.value = AuthUiState.Error("Sign-up failed: User is null")
                    }
                }
                is Result.Failure -> {
                    val message = when {
                        result.exception.message?.contains("email is already in use", true) == true ->
                            "Email is already in use"
                        result.exception.message?.contains("weak password", true) == true ->
                            "Password is too weak"
                        else -> result.exception.message ?: "Unknown error during sign-up"
                    }
                    _uiState.value = AuthUiState.Error("Sign-up failed: $message")
                }
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            if (email.isBlank() || password.isBlank()) {
                _uiState.value = AuthUiState.Error("Email and password cannot be empty")
                return@launch
            }
            if (password.length < 6) {
                _uiState.value = AuthUiState.Error("Password must be at least 6 characters long")
                return@launch
            }
            if (!email.matches(Regex("^[A-Za-z0-9+_.-]+@(.+)$"))) {
                _uiState.value = AuthUiState.Error("Invalid email format")
                return@launch
            }

            _uiState.value = AuthUiState.Loading
            when (val result = authRepository.login(email, password)) {
                is Result.Success -> {
                    val user = result.data
                    if (user != null) {
                        syncUserWithPreferences(user.uid)
                        _uiState.value = AuthUiState.LoginSuccess(user.uid)
                    } else {
                        _uiState.value = AuthUiState.Error("Login failed: User is null")
                    }
                }
                is Result.Failure -> {
                    val message = when {
                        result.exception.message?.contains("invalid email or password", true) == true ->
                            "Invalid email or password"
                        else -> result.exception.message ?: "Unknown error during login"
                    }
                    _uiState.value = AuthUiState.Error("Login failed: $message")
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                // 1. Clear user preferences first
                userPreferencesManager.clearUserPreferences()

                // 2. Logout from Firebase/auth repository
                authRepository.logout()

                // 3. Update UI state
                _uiState.value = AuthUiState.LogoutSuccess
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error("Logout failed: ${e.message}")
            }
        }
    }

    // In your AuthViewModel
    fun loadUserPreferences(suppressError: Boolean = true) {
        viewModelScope.launch {
            try {
                val preferences = userPreferencesManager.getUserPreferences().first()
                if (preferences.isLoggedIn && preferences.userId.isNotBlank()) {
                    _uiState.value = AuthUiState.Initial
                } else if (!suppressError) {
                    // Only show error if explicitly requested
                    _uiState.value = AuthUiState.Error("No user logged in")
                } else {
                    // Just stay in Initial state without error
                    _uiState.value = AuthUiState.Initial
                }
            } catch (e: Exception) {
                if (!suppressError) {
                    _uiState.value = AuthUiState.Error("Failed to load preferences: ${e.message}")
                } else {
                    _uiState.value = AuthUiState.Initial
                }
            }
        }
    }

    fun syncUserWithPreferences(userId: String) {
        viewModelScope.launch {
            try {
                when (val userResult = authRepository.getUserFromFirestore(userId)) {
                    is Result.Success -> {
                        val userData = userResult.data
                        if (userData != null) {
                            userPreferencesManager.saveUserPreferences(userData)
                        } else {
                            _uiState.value = AuthUiState.Error("User data not found")
                        }
                    }
                    is Result.Failure -> {
                        _uiState.value = AuthUiState.Error("Failed to sync user data: ${userResult.exception.message}")
                    }
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error("Failed to sync preferences: ${e.message}")
            }
        }
    }
    fun getCurrentUserId(): String? {
        return currentUser.value?.uid
    }
}

sealed class AuthUiState {
    object Initial : AuthUiState()
    object Loading : AuthUiState()
    data class SignUpSuccess(val userId: String?) : AuthUiState()
    data class LoginSuccess(val userId: String?) : AuthUiState()
    object LogoutSuccess : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}









