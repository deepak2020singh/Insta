package com.example.insta.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class Comment(
    val commentId: String = "",
    val postId: String = "",
    val userId: String = "",
    val username: String = "",
    val userProfilePic: String? = null,
    val text: String = "",
    @ServerTimestamp
    val timestamp: Timestamp = Timestamp.now(),
    val likes: List<String> = emptyList(),
    val likesCount: Int = 0,
    val parentCommentId: String? = null, // null for top-level comments
    val replies: List<Comment> = emptyList()
) {
    val isTopLevel: Boolean get() = parentCommentId == null

    companion object {
        fun fromMap(map: Map<String, Any?>): Comment {
            return Comment(
                commentId = map["commentId"] as? String ?: "",
                postId = map["postId"] as? String ?: "",
                userId = map["userId"] as? String ?: "",
                username = map["username"] as? String ?: "",
                userProfilePic = map["userProfilePic"] as? String,
                text = map["text"] as? String ?: "",
                timestamp = map["timestamp"] as? Timestamp ?: Timestamp.now(),
                likes = (map["likes"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                likesCount = (map["likesCount"] as? Number)?.toInt() ?: 0,
                parentCommentId = map["parentCommentId"] as? String,
                replies = (map["replies"] as? List<Map<String, Any?>>)
                    ?.mapNotNull { try { fromMap(it) } catch (e: Exception) { null } }
                    ?: emptyList()
            )
        }
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "commentId" to commentId,
            "postId" to postId,
            "userId" to userId,
            "username" to username,
            "userProfilePic" to userProfilePic,
            "text" to text,
            "timestamp" to timestamp,
            "likes" to likes,
            "likesCount" to likesCount,
            "parentCommentId" to parentCommentId,
            "replies" to replies.map { it.toMap() }
        )
    }
}