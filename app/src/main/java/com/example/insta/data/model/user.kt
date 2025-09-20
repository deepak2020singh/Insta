package com.example.insta.data.model


import com.google.firebase.Timestamp
import com.google.firebase.firestore.Exclude


/**
 * Data class representing a user in the application.
 */
data class User(
    val isOnline: Boolean = false,
    val userId: String = "",
    val username: String = "",
    val profilePictureUrl: String? = null,
    val bio: String = "",
    val website: String = "",
    val email: String = "",
    @Exclude val password: String = "", // Excluded from Firestore serialization
    val fullName: String = "",
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val followers: List<String> = emptyList(),
    val following: List<String> = emptyList(),
    val createdAt: Timestamp = Timestamp.now()
) {
    companion object {
        /**
         * Creates a [User] instance from a Firestore map.
         */
        fun fromMap(map: Map<String, Any?>): User {
            return User(
                isOnline = map["isOnline"] as? Boolean ?: false,
                userId = map["userId"] as? String ?: "",
                username = map["username"] as? String ?: "",
                profilePictureUrl = map["profilePictureUrl"] as? String,
                bio = map["bio"] as? String ?: "",
                website = map["website"] as? String ?: "",
                email = map["email"] as? String ?: "",
                password = "", // Never stored in Firestore
                fullName = map["fullName"] as? String ?: "",
                followersCount = (map["followersCount"] as? Number)?.toInt() ?: 0,
                followingCount = (map["followingCount"] as? Number)?.toInt() ?: 0,
                followers = (map["followers"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                following = (map["following"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                createdAt = map["createdAt"] as? Timestamp ?: Timestamp.now()
            )
        }
    }

    /**
     * Converts the [User] instance to a Firestore-compatible map.
     */
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "isOnline" to isOnline,
            "userId" to userId,
            "username" to username,
            "profilePictureUrl" to profilePictureUrl,
            "bio" to bio,
            "website" to website,
            "email" to email,
            "fullName" to fullName,
            "followersCount" to followersCount,
            "followingCount" to followingCount,
            "followers" to followers,
            "following" to following,
            "createdAt" to createdAt
        )
    }

    /**
     * Validates the user data before saving to Firestore.
     * @throws IllegalArgumentException if validation fails.
     */
    fun validate() {
        require(userId.isNotBlank()) { "User ID cannot be blank" }
        require(username.isNotBlank()) { "Username cannot be blank" }
        require(email.isNotBlank()) { "Email cannot be blank" }
        require(followersCount >= 0) { "Followers count cannot be negative" }
        require(followingCount >= 0) { "Following count cannot be negative" }
    }
}