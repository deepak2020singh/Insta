package com.example.insta.data.repositoryImpl


import com.example.insta.data.model.User
import com.example.insta.domain.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch

class UserRepositoryImpl(
    private val firestore: FirebaseFirestore
) : UserRepository {

    private val usersCollection = firestore.collection("users")

    override fun getAllUsers(): Flow<List<User>> = callbackFlow {
        val listener = usersCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val users = snapshot?.toObjects(User::class.java) ?: emptyList()
                trySend(users).isSuccess
            }
        awaitClose { listener.remove() }
    }.catch { emit(emptyList()) }

    override suspend fun searchUsersByUsername(query: String): List<User> {
        try {
            val snapshot = usersCollection
                .whereGreaterThanOrEqualTo("username", query)
                .whereLessThanOrEqualTo("username", query + "\uf8ff")
                .get()
                .await()
            return snapshot.toObjects(User::class.java)
        } catch (e: Exception) {
            throw Exception("Failed to search users: ${e.message}", e)
        }
    }

    override fun getUserById(userId: String?): Flow<User?> = callbackFlow {
        if (userId == null) {
            trySend(null).isSuccess
            return@callbackFlow
        }
        val listener = usersCollection.document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val user = snapshot?.toObject(User::class.java)
                trySend(user).isSuccess
            }
        awaitClose { listener.remove() }
    }.catch { emit(null) }

    override suspend fun updateUserProfile(userId: String, updates: Map<String, Any>) {
        try {
            usersCollection.document(userId).update(updates).await()
        } catch (e: Exception) {
            throw Exception("Failed to update profile: ${e.message}", e)
        }
    }

    override suspend fun followUser(currentUserId: String, targetUserId: String) {
        if (currentUserId == targetUserId) {
            throw Exception("Cannot follow self")
        }
        try {
            firestore.runTransaction { transaction ->
                val currentUserRef = usersCollection.document(currentUserId)
                val targetUserRef = usersCollection.document(targetUserId)

                transaction.update(currentUserRef, "following", FieldValue.arrayUnion(targetUserId))
                transaction.update(currentUserRef, "followingCount", FieldValue.increment(1))
                transaction.update(targetUserRef, "followers", FieldValue.arrayUnion(currentUserId))
                transaction.update(targetUserRef, "followersCount", FieldValue.increment(1))
            }.await()
        } catch (e: Exception) {
            throw Exception("Failed to follow user: ${e.message}", e)
        }
    }

    override suspend fun unfollowUser(currentUserId: String, targetUserId: String) {
        try {
            firestore.runTransaction { transaction ->
                val currentUserRef = usersCollection.document(currentUserId)
                val targetUserRef = usersCollection.document(targetUserId)

                transaction.update(currentUserRef, "following", FieldValue.arrayRemove(targetUserId))
                transaction.update(currentUserRef, "followingCount", FieldValue.increment(-1))
                transaction.update(targetUserRef, "followers", FieldValue.arrayRemove(currentUserId))
                transaction.update(targetUserRef, "followersCount", FieldValue.increment(-1))
            }.await()
        } catch (e: Exception) {
            throw Exception("Failed to unfollow user: ${e.message}", e)
        }
    }

    override fun getFollowers(userId: String): Flow<List<User>> = callbackFlow {
        val listener = usersCollection.document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val followerIds = snapshot?.get("followers") as? List<String> ?: emptyList()
                if (followerIds.isEmpty()) {
                    trySend(emptyList()).isSuccess
                } else {
                    usersCollection.whereIn("userId", followerIds)
                        .addSnapshotListener { followerSnapshot, followerError ->
                            if (followerError != null) {
                                close(followerError)
                                return@addSnapshotListener
                            }
                            val users = followerSnapshot?.toObjects(User::class.java) ?: emptyList()
                            trySend(users).isSuccess
                        }
                }
            }
        awaitClose { listener.remove() }
    }.catch { emit(emptyList()) }

    override fun getFollowing(userId: String): Flow<List<User>> = callbackFlow {
        val listener = usersCollection.document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val followingIds = snapshot?.get("following") as? List<String> ?: emptyList()
                if (followingIds.isEmpty()) {
                    trySend(emptyList()).isSuccess
                } else {
                    usersCollection.whereIn("userId", followingIds)
                        .addSnapshotListener { followingSnapshot, followingError ->
                            if (followingError != null) {
                                close(followingError)
                                return@addSnapshotListener
                            }
                            val users = followingSnapshot?.toObjects(User::class.java) ?: emptyList()
                            trySend(users).isSuccess
                        }
                }
            }
        awaitClose { listener.remove() }
    }.catch { emit(emptyList()) }

    override fun checkIfFollowing(currentUserId: String, targetUserId: String): Flow<Boolean> = callbackFlow {
        val listener = usersCollection.document(currentUserId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val following = snapshot?.get("following") as? List<String> ?: emptyList()
                trySend(targetUserId in following).isSuccess
            }
        awaitClose { listener.remove() }
    }.catch { emit(false) }

    override fun getUsersByIds(userIds: List<String>): Flow<List<User>> = callbackFlow {
        if (userIds.isEmpty()) {
            trySend(emptyList()).isSuccess
            return@callbackFlow
        }
        val listener = usersCollection.whereIn("userId", userIds)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val users = snapshot?.toObjects(User::class.java) ?: emptyList()
                trySend(users).isSuccess
            }
        awaitClose { listener.remove() }
    }.catch { emit(emptyList()) }

    override suspend fun updateUserStats(userId: String, field: String, increment: Int) {
        try {
            usersCollection.document(userId)
                .update(field, FieldValue.increment(increment.toLong()))
                .await()
        } catch (e: Exception) {
            throw Exception("Failed to update stats: ${e.message}", e)
        }
    }
}






