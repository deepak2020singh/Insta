package com.example.insta.presentation.screen.viewModel


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.insta.data.model.DirectMessage
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*

sealed class ChatUiState {
    object Initial : ChatUiState()
    data class Success(val messages: List<DirectMessage> = emptyList()) : ChatUiState()
    data class Error(val message: String) : ChatUiState()
    data class SendingMessage(val isSending: Boolean) : ChatUiState()

}

fun getChatId(currentUserID: String, otherUserId: String): String {
    return if (currentUserID < otherUserId) {
        "${currentUserID}_$otherUserId"
    } else {
        "${otherUserId}_$currentUserID"
    }
}




class ChatViewModel(private val db: FirebaseFirestore, private val auth: FirebaseAuth) : ViewModel() {
    private val _messages = MutableStateFlow<List<DirectMessage>>(emptyList())
    val messages: StateFlow<List<DirectMessage>> = _messages.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var listenerRegistration: ListenerRegistration? = null

    fun listenToMessages(currentUserID: String, otherUserId: String) {
        _isLoading.value = true

        // Remove any existing listener
        listenerRegistration?.remove()

        val conversationId = getConversationId(currentUserID, otherUserId)

        listenerRegistration = db.collection("conversations").document(conversationId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                _isLoading.value = false

                if (error != null) {
                    _error.value = "Error listening to messages: ${error.message}"
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val messages = snapshot.documents.mapNotNull { document ->
                        document.toObject(DirectMessage::class.java)?.copy(id = document.id)
                    }
                    _messages.value = messages
                    _error.value = null

                    // Mark messages as seen if they're from the other user
                    markMessagesAsSeen(messages, currentUserID, otherUserId, conversationId)
                } else {
                    _messages.value = emptyList()
                }
            }
    }

    fun sendMessage(currentUserID: String, otherUserId: String, content: String, isMedia: Boolean = false, mediaUrl: String = "") {
        if (content.isBlank() && !isMedia) {
            _error.value = "Message cannot be empty"
            return
        }

        val conversationId = getConversationId(currentUserID, otherUserId)
        val messageId = db.collection("conversations").document(conversationId)
            .collection("messages").document().id

        val directMessage = DirectMessage(
            id = messageId,
            conversationId = conversationId,
            senderId = currentUserID,
            receiverId = otherUserId,
            content = content.trim(),
            timestamp = Timestamp.now(),
            isMedia = isMedia,
            mediaUrl = mediaUrl,
            isSeen = false,
            isLiked = false
        )

        // Add message to Firestore
        db.collection("conversations").document(conversationId)
            .collection("messages").document(messageId)
            .set(directMessage.toMap())
            .addOnSuccessListener {
                // Update conversation last message timestamp
                updateConversationTimestamp(conversationId, directMessage.timestamp)
                _error.value = null
            }
            .addOnFailureListener { e ->
                _error.value = "Failed to send message: ${e.message}"
            }
    }

    private fun updateConversationTimestamp(conversationId: String, timestamp: Timestamp) {
        db.collection("conversations").document(conversationId)
            .update("lastMessageTimestamp", timestamp)
            .addOnFailureListener { e ->
                _error.value = "Failed to update conversation: ${e.message}"
            }
    }

    private fun markMessagesAsSeen(
        messages: List<DirectMessage>,
        currentUserID: String,
        otherUserId: String,
        conversationId: String
    ) {
        viewModelScope.launch {
            val unreadMessages = messages.filter {
                it.senderId == otherUserId && !it.isSeen
            }

            unreadMessages.forEach { message ->
                db.collection("conversations").document(conversationId)
                    .collection("messages").document(message.id)
                    .update("isSeen", true)
                    .addOnFailureListener { e ->
                        _error.value = "Failed to mark message as seen: ${e.message}"
                    }
            }
        }
    }

    fun toggleLikeMessage(conversationId: String, messageId: String, isLiked: Boolean) {
        db.collection("conversations").document(conversationId)
            .collection("messages").document(messageId)
            .update("isLiked", !isLiked)
            .addOnFailureListener { e ->
                _error.value = "Failed to update like status: ${e.message}"
            }
    }

    private fun getConversationId(userId1: String, userId2: String): String {
        // Create a consistent conversation ID regardless of user order
        return if (userId1 < userId2) {
            "${userId1}_$userId2"
        } else {
            "${userId2}_$userId1"
        }
    }

    fun clearError() {
        _error.value = null
    }

    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }
}



data class MessageBubbleColors(
    val containerColor: Color,
    val contentColor: Color
)