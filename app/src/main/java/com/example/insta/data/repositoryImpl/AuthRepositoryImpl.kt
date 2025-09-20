package com.example.insta.data.repositoryImpl



import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.insta.common.Result
import com.example.insta.data.model.User
import com.example.insta.domain.AuthRepository
import com.google.api.Context
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await


class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val userPreferencesManager: UserPreferencesManager
) : AuthRepository {

    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    override val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _currentUserPreferences = MutableStateFlow<UserPreferences?>(null)
    override val currentUserPreferences: StateFlow<UserPreferences?> = _currentUserPreferences.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            _currentUser.value = firebaseAuth.currentUser
            if (firebaseAuth.currentUser == null) {
                _currentUserPreferences.value = null
            }
        }
    }

    override suspend fun signUp(
        fullName: String,
        email: String,
        password: String,
        username: String,
        profilePictureBase64: String?
    ): Result<FirebaseUser?> {
        return try {
            // Validation checks
            if (email.isBlank() || password.isBlank() || username.isBlank()) {
                return Result.Failure(IllegalArgumentException("Email, password, and username cannot be empty"))
            }
            if (password.length < 6) {
                return Result.Failure(IllegalArgumentException("Password must be at least 6 characters long"))
            }
            if (!email.matches(Regex("^[A-Za-z0-9+_.-]+@(.+)$"))) {
                return Result.Failure(IllegalArgumentException("Invalid email format"))
            }

            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return Result.Failure(Exception("Sign-up failed: User is null"))

            val user = User(
                userId = firebaseUser.uid,
                username = username,
                email = email,
                profilePictureUrl = profilePictureBase64,
                fullName = fullName,
                bio = "",
                website = "",
                createdAt = Timestamp.now()
            ).apply { validate() }

            when (val saveResult = saveUserToFirestore(user)) {
                is Result.Success -> {
                    val preferences = UserPreferences(
                        userId = user.userId,
                        username = user.username,
                        email = user.email,
                        profilePictureUrl = user.profilePictureUrl,
                        isLoggedIn = true,
                        fullName = user.fullName,
                        bio = user.bio,
                        website = user.website
                    )
                    _currentUserPreferences.value = preferences
                    userPreferencesManager.saveUserPreferences(user) // Uses injected DataStore
                    Result.Success(firebaseUser)
                }
                is Result.Failure -> {
                    auth.signOut()
                    Result.Failure(saveResult.exception)
                }
            }
        } catch (e: FirebaseAuthWeakPasswordException) {
            Result.Failure(Exception("Weak password: Password must be at least 6 characters and include a mix of letters and numbers"))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.Failure(Exception("Invalid credentials: Email or password is invalid"))
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.Failure(Exception("Email is already in use"))
        } catch (e: FirebaseAuthException) {
            Result.Failure(Exception("Sign-up failed: ${e.message}"))
        } catch (e: Exception) {
            Result.Failure(Exception("Unexpected error during sign-up: ${e.message}", e))
        }
    }

    override suspend fun login(email: String, password: String): Result<FirebaseUser?> {
        return try {
            if (email.isBlank() || password.isBlank()) {
                return Result.Failure(IllegalArgumentException("Email and password cannot be empty"))
            }
            if (!email.matches(Regex("^[A-Za-z0-9+_.-]+@(.+)$"))) {
                return Result.Failure(IllegalArgumentException("Invalid email format"))
            }

            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val user = authResult.user ?: return Result.Failure(Exception("Login failed: User is null"))

            when (val userDataResult = getUserFromFirestore(user.uid)) {
                is Result.Success -> {
                    val userData = userDataResult.data
                    if (userData != null) {
                        val preferences = UserPreferences(
                            userId = userData.userId,
                            username = userData.username,
                            email = userData.email,
                            profilePictureUrl = userData.profilePictureUrl,
                            isLoggedIn = true,
                            fullName = userData.fullName,
                            bio = userData.bio,
                            website = userData.website
                        )
                        _currentUserPreferences.value = preferences
                        userPreferencesManager.saveUserPreferences(userData)
                    } else {
                        _currentUserPreferences.value = UserPreferences(
                            userId = user.uid,
                            username = "",
                            email = email,
                            profilePictureUrl = null,
                            isLoggedIn = true,
                            fullName = "",
                            bio = "",
                            website = ""
                        )
                    }
                    Result.Success(user)
                }
                is Result.Failure -> {
                    _currentUserPreferences.value = UserPreferences(
                        userId = user.uid,
                        username = "",
                        email = email,
                        profilePictureUrl = null,
                        isLoggedIn = true,
                        fullName = "",
                        bio = "",
                        website = ""
                    )
                    Result.Success(user)
                }
            }
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.Failure(Exception("Invalid email or password"))
        } catch (e: FirebaseAuthException) {
            Result.Failure(Exception("Login failed: ${e.message}"))
        } catch (e: Exception) {
            Result.Failure(Exception("Unexpected error during login: ${e.message}", e))
        }
    }

    override suspend fun logout() {
        auth.signOut()
        userPreferencesManager.clearUserPreferences()
        _currentUserPreferences.value = null
    }

    override fun getCurrentUserId(): String {
        return auth.currentUser?.uid ?: ""
    }

    override suspend fun getUserByUserId(userId: String): Result<User?> {
        return try {
            if (userId.isBlank()) {
                return Result.Failure(IllegalArgumentException("User ID cannot be blank"))
            }
            val document = firestore.collection("users").document(userId).get().await()
            val user = if (document.exists()) User.fromMap(document.data ?: emptyMap()) else null
            Result.Success(user)
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to fetch user: ${e.message}", e))
        }
    }

    override suspend fun saveUserToFirestore(user: User): Result<Unit> {
        return try {
            user.validate()
            val userMap = user.toMap().toMutableMap().apply {
                remove("password")
            }
            firestore.collection("users").document(user.userId).set(userMap).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to save user to Firestore: ${e.message}", e))
        }
    }

    override suspend fun getUserFromFirestore(userId: String): Result<User?> {
        return try {
            if (userId.isBlank()) {
                return Result.Failure(IllegalArgumentException("User ID cannot be blank"))
            }
            val document = firestore.collection("users").document(userId).get().await()
            val user = if (document.exists()) User.fromMap(document.data ?: emptyMap()) else null
            Result.Success(user)
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to fetch user from Firestore: ${e.message}", e))
        }
    }

    override suspend fun getCurrentUserPreferences(): Result<UserPreferences?> {
        return try {
            Result.Success(_currentUserPreferences.value)
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to get user preferences: ${e.message}", e))
        }
    }
}