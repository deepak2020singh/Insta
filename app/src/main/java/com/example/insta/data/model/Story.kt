package com.example.insta.data.model

import androidx.lifecycle.ViewModel
import com.example.insta.domain.StoryRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

data class Stories(
    val storyId: String = "",
    val userId: String = "",
    val imageBase64: List<String> = emptyList(),
    val caption: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val seen: Boolean = false,
    val viewers: List<StoryViewer> = emptyList()
) {
    companion object {
        fun fromMap(map: Map<String, Any?>): Stories {
            return Stories(
                storyId = map["storyId"] as? String ?: "",
                userId = map["userId"] as? String ?: "",
                imageBase64 = map["imageBase64"] as? List<String> ?: emptyList(),
                caption = map["caption"] as? String ?: "",
                timestamp = map["timestamp"] as? Timestamp ?: Timestamp.now(),
                seen = map["seen"] as? Boolean ?: false,
                viewers = (map["viewers"] as? List<Map<String, Any?>>)
                    ?.mapNotNull { try { StoryViewer.fromMap(it) } catch (e: Exception) { null } }
                    ?: emptyList()
            )
        }
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "storyId" to storyId,
            "userId" to userId,
            "imageBase64" to imageBase64,
            "caption" to caption,
            "timestamp" to timestamp,
            "seen" to seen,
            "viewers" to viewers.map { it.toMap() }
        )
    }

    fun isExpired(currentTime: Timestamp = Timestamp.now()): Boolean {
        val expirationTime = Timestamp(timestamp.seconds + 24 * 60 * 60, timestamp.nanoseconds)
        return currentTime.seconds > expirationTime.seconds
    }
}

data class StoryViewer(
    val userId: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val reacted: Boolean = false,
    val reactionType: String? = null
) {
    companion object {
        fun fromMap(map: Map<String, Any?>): StoryViewer {
            return StoryViewer(
                userId = map["userId"] as? String ?: "",
                timestamp = map["timestamp"] as? Timestamp ?: Timestamp.now(),
                reacted = map["reacted"] as? Boolean ?: false,
                reactionType = map["reactionType"] as? String
            )
        }
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "userId" to userId,
            "timestamp" to timestamp,
            "reacted" to reacted,
            "reactionType" to reactionType
        )
    }
}
