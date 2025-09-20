package com.example.insta.data.model

import com.google.firebase.Timestamp

data class DirectMessage(
    val id: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val content: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val isMedia: Boolean = false,
    val mediaUrl: String = "",
    val isSeen: Boolean = false,
    val isLiked: Boolean = false
) {
    companion object {
        fun fromMap(map: Map<String, Any?>): DirectMessage {
            return DirectMessage(
                id = map["id"] as? String ?: "",
                conversationId = map["conversationId"] as? String ?: "",
                senderId = map["senderId"] as? String ?: "",
                receiverId = map["receiverId"] as? String ?: "",
                content = map["content"] as? String ?: "",
                timestamp = map["timestamp"] as? Timestamp ?: Timestamp.now(),
                isMedia = map["isMedia"] as? Boolean ?: false,
                mediaUrl = map["mediaUrl"] as? String ?: "",
                isSeen = map["isSeen"] as? Boolean ?: false,
                isLiked = map["isLiked"] as? Boolean ?: false
            )
        }
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "conversationId" to conversationId,
            "senderId" to senderId,
            "receiverId" to receiverId,
            "content" to content,
            "timestamp" to timestamp,
            "isMedia" to isMedia,
            "mediaUrl" to mediaUrl,
            "isSeen" to isSeen,
            "isLiked" to isLiked
        )
    }
}