package com.example.insta.domain



import com.example.insta.common.Result
import com.example.insta.data.model.User
import com.example.insta.data.repositoryImpl.UserPreferences
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.StateFlow


interface AuthRepository {
    val currentUser: StateFlow<FirebaseUser?>
    val currentUserPreferences: StateFlow<UserPreferences?>

    suspend fun signUp(
        fullName: String,
        email: String,
        password: String,
        username: String,
        profilePictureBase64: String?
    ): Result<FirebaseUser?>

    suspend fun login(email: String, password: String): Result<FirebaseUser?>

    suspend fun logout()

    fun getCurrentUserId(): String

    suspend fun getUserByUserId(userId: String): Result<User?>

    suspend fun saveUserToFirestore(user: User): Result<Unit>

    suspend fun getUserFromFirestore(userId: String): Result<User?>

    suspend fun getCurrentUserPreferences(): Result<UserPreferences?>
}
