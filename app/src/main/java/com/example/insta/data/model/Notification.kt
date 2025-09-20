package com.example.insta.data.model

import com.google.firebase.Timestamp


data class Notification(
    val id: String = "",
    val userId: String = "",
    val type: NotificationType = NotificationType.LIKE,
    val timestamp: Timestamp = Timestamp.now(),
    val postId: String? = null,
    val commentId: String? = null,
    val isRead: Boolean = false
) {
    companion object {
        fun fromMap(map: Map<String, Any?>): Notification {
            return Notification(
                id = map["id"] as? String ?: "",
                userId = map["userId"] as? String ?: "",
                type = (map["type"] as? String)?.let { typeStr ->
                    try {
                        NotificationType.valueOf(typeStr)
                    } catch (e: IllegalArgumentException) {
                        NotificationType.LIKE // Fallback to default
                    }
                } ?: NotificationType.LIKE,
                timestamp = map["timestamp"] as? Timestamp ?: Timestamp.now(),
                postId = map["postId"] as? String,
                commentId = map["commentId"] as? String,
                isRead = map["isRead"] as? Boolean ?: false
            )
        }
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "userId" to userId,
            "type" to type.name,
            "timestamp" to timestamp,
            "postId" to postId,
            "commentId" to commentId,
            "isRead" to isRead
        )
    }
}

enum class NotificationType {
    LIKE, COMMENT, FOLLOW, DM, STORY_MENTION, STORY_VIEW
}