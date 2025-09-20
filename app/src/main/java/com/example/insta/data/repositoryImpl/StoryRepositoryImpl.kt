package com.example.insta.data.repositoryImpl


import com.example.insta.data.model.Stories
import com.example.insta.data.model.StoryViewer
import com.example.insta.domain.StoryRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.tasks.await


class StoryRepositoryImpl(
    private val firestore: FirebaseFirestore
) : StoryRepository {

    private val storiesCollection = firestore.collection("stories")

    override suspend fun createStory(userId: String, imageBase64: List<String>, caption: String): String {
        try {
            val storyId = storiesCollection.document().id
            val story = Stories(
                storyId = storyId,
                userId = userId,
                imageBase64 = imageBase64,
                caption = caption,
                timestamp = Timestamp.now(),
                seen = false,
                viewers = emptyList()
            )
            storiesCollection.document(storyId).set(story.toMap()).await()
            return storyId
        } catch (e: Exception) {
            throw Exception("Failed to create story: ${e.message}", e)
        }
    }

    override fun getStoriesByUserId(userId: String): Flow<List<Stories>> = callbackFlow {
        val listener = storiesCollection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val stories = snapshot?.documents?.mapNotNull { doc ->
                    val story = doc.toObject(Stories::class.java)
                    if (story?.isExpired() == false) story else null
                } ?: emptyList()
                trySend(stories).isSuccess
            }
        awaitClose { listener.remove() }
    }.catch { emit(emptyList()) }

    override fun getAllStories(): Flow<List<Stories>> = callbackFlow {
        val listener = storiesCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val stories = snapshot?.documents?.mapNotNull { doc ->
                    val story = doc.toObject(Stories::class.java)
                    if (story?.isExpired() == false) story else null
                } ?: emptyList()
                trySend(stories).isSuccess
            }
        awaitClose { listener.remove() }
    }.catch { emit(emptyList()) }

    override suspend fun markStoryAsSeen(storyId: String, userId: String) {
        try {
            val viewer = StoryViewer(
                userId = userId,
                timestamp = Timestamp.now(),
                reacted = false,
                reactionType = null
            )
            storiesCollection.document(storyId)
                .update(
                    mapOf(
                        "viewers" to FieldValue.arrayUnion(viewer.toMap()),
                        "seen" to true
                    )
                )
                .await()
        } catch (e: Exception) {
            throw Exception("Failed to mark story as seen: ${e.message}", e)
        }
    }

    override suspend fun deleteExpiredStories() {
        try {
            val snapshot = storiesCollection.get().await()
            snapshot.documents.forEach { doc ->
                val story = doc.toObject(Stories::class.java)
                if (story?.isExpired() == true) {
                    storiesCollection.document(story.storyId).delete().await()
                }
            }
        } catch (e: Exception) {
            throw Exception("Failed to delete expired stories: ${e.message}", e)
        }
    }
}
