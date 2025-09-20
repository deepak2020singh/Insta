package com.example.insta.data.model

import com.google.firebase.Timestamp


data class Post(
    val postId: String = "",
    val userId: String = "",
    val username: String = "",
    val userProfilePic: String? = null,
    val imageBase64: List<String> = emptyList(), // Changed from String? to List<String>
    val caption: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val location: String = "",
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val isLiked: Boolean = false,  // Client-side convenience (computed from likes list)
    val isSaved: Boolean = false,
    val likes: List<String> = emptyList(),  // NEW: List of user IDs who liked
    val taggedUsers: List<TaggedUser> = emptyList(),
    val aspectRatio: Float = 1f,
    val mediaType: MediaType = MediaType.IMAGE,
    val duration: Long = 0L,
    val hashtags: List<String> = emptyList(),
    val mentions: List<String> = emptyList(),
    val privacy: PrivacyType = PrivacyType.PUBLIC,
    val allowComments: Boolean = true,
    val allowLikes: Boolean = true,
    val allowSharing: Boolean = true
) {
    companion object {
        fun fromMap(map: Map<String, Any?>, uid: String?): Post {
            return Post(
                postId = map["postId"] as? String ?: "",
                userId = map["userId"] as? String ?: "",
                username = map["username"] as? String ?: "",
                userProfilePic = map["userProfilePic"] as? String,
                imageBase64 = (map["imageBase64"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                caption = map["caption"] as? String ?: "",
                timestamp = (map["timestamp"] as? Timestamp) ?: Timestamp.now(),
                location = map["location"] as? String ?: "",
                likesCount = (map["likesCount"] as? Number)?.toInt() ?: 0,
                commentsCount = (map["commentsCount"] as? Number)?.toInt() ?: 0,
                sharesCount = (map["sharesCount"] as? Number)?.toInt() ?: 0,
                isLiked = map["isLiked"] as? Boolean ?: false,
                isSaved = map["isSaved"] as? Boolean ?: false,
                likes = (map["likes"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),  // NEW: Deserialize likes array
                taggedUsers = (map["taggedUsers"] as? List<Map<String, Any?>>)
                    ?.mapNotNull { try { TaggedUser.fromMap(it) } catch (e: Exception) { null } }
                    ?: emptyList(),
                aspectRatio = (map["aspectRatio"] as? Number)?.toFloat() ?: 1f,
                mediaType = MediaType.fromString(map["mediaType"] as? String ?: "IMAGE"),
                duration = (map["duration"] as? Number)?.toLong() ?: 0L,
                hashtags = (map["hashtags"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                mentions = (map["mentions"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                privacy = PrivacyType.fromString(map["privacy"] as? String ?: "PUBLIC"),
                allowComments = map["allowComments"] as? Boolean ?: true,
                allowLikes = map["allowLikes"] as? Boolean ?: true,
                allowSharing = map["allowSharing"] as? Boolean ?: true
            )
        }
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "postId" to postId,
            "userId" to userId,
            "username" to username,
            "userProfilePic" to userProfilePic,
            "imageBase64" to imageBase64,
            "caption" to caption,
            "timestamp" to timestamp,
            "location" to location,
            "likesCount" to likesCount,
            "commentsCount" to commentsCount,
            "sharesCount" to sharesCount,
            "isLiked" to isLiked,
            "isSaved" to isSaved,
            "likes" to likes,  // NEW: Serialize likes array to Firestore
            "taggedUsers" to taggedUsers.map { it.toMap() },
            "aspectRatio" to aspectRatio,
            "mediaType" to mediaType.value,
            "duration" to duration,
            "hashtags" to hashtags,
            "mentions" to mentions,
            "privacy" to privacy.value,
            "allowComments" to allowComments,
            "allowLikes" to allowLikes,
            "allowSharing" to allowSharing
        )
    }
}

// ... (TaggedUser, MediaType, PrivacyType unchanged)

data class TaggedUser(
    val userId: String = "",
    val username: String = "",
    val xPosition: Float = 0f,
    val yPosition: Float = 0f
) {
    companion object {
        fun fromMap(map: Map<String, Any?>): TaggedUser {
            return TaggedUser(
                userId = map["userId"] as? String ?: "",
                username = map["username"] as? String ?: "",
                xPosition = (map["xPosition"] as? Number)?.toFloat() ?: 0f,
                yPosition = (map["yPosition"] as? Number)?.toFloat() ?: 0f
            )
        }
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "userId" to userId,
            "username" to username,
            "xPosition" to xPosition,
            "yPosition" to yPosition
        )
    }
}

enum class MediaType(val value: String) {
    IMAGE("IMAGE"), VIDEO("VIDEO"), CAROUSEL("CAROUSEL");

    companion object {
        fun fromString(value: String): MediaType {
            return values().find { it.value == value } ?: IMAGE
        }
    }
}

enum class PrivacyType(val value: String) {
    PUBLIC("PUBLIC"), PRIVATE("PRIVATE"), FRIENDS_ONLY("FRIENDS_ONLY");

    companion object {
        fun fromString(value: String): PrivacyType {
            return values().find { it.value == value } ?: PUBLIC
        }
    }
}



