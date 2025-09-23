import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.example.insta.data.model.Comment
import com.example.insta.data.model.Post
import com.example.insta.domain.PostRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream

class PostRepositoryImpl(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) : PostRepository {

    private val postsCollection = db.collection("posts")

    override fun getAllPosts(): Flow<List<Post>> = callbackFlow {
        val listener = postsCollection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val posts = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { Post.fromMap(it, auth.currentUser?.uid) }
                } ?: emptyList()

                trySend(posts).isSuccess
            }

        awaitClose { listener.remove() }
    }.catch { emit(emptyList()) }

    override fun getPostsByUserId(userId: String?): Flow<List<Post>> = callbackFlow {
        val listener = postsCollection
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val posts = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { Post.fromMap(it, auth.currentUser?.uid) }
                } ?: emptyList()
                trySend(posts).isSuccess
            }
        awaitClose { listener.remove() }
    }.catch { emit(emptyList()) }

    override suspend fun createPost(post: Post, imageUris: List<Uri>, context: Context) {
        try {
            // Convert URIs to Base64 strings
            val imageBase64List = imageUris.mapNotNull { uri ->
                ImageUtils.uriToBase64(context, uri, maxSize = 800, quality = 80)
            }

            // Create post with Base64 images
            val updatedPost = post.copy(imageBase64 = imageBase64List)
            postsCollection.document(post.postId).set(updatedPost.toMap()).await()
        } catch (e: Exception) {
            throw PostRepositoryException("Failed to create post: ${e.message}", e)
        }
    }

    override suspend fun likePost(postId: String, userId: String) {
        try {
            val docRef = postsCollection.document(postId)
            db.runTransaction { transaction ->
                val snapshot = transaction.get(docRef)
                val likes = snapshot.get("likes") as? List<String> ?: emptyList()
                if (!likes.contains(userId)) {
                    val updatedLikes = likes + userId
                    transaction.update(
                        docRef, mapOf(
                            "likes" to updatedLikes,
                            "likesCount" to updatedLikes.size,
                            "isLiked" to true // CRITICAL: Update isLiked field
                        )
                    )
                }
            }.await()
        } catch (e: Exception) {
            throw PostRepositoryException("Failed to like post: ${e.message}", e)
        }
    }

    override suspend fun unlikePost(postId: String, userId: String) {
        try {
            val docRef = postsCollection.document(postId)
            db.runTransaction { transaction ->
                val snapshot = transaction.get(docRef)
                val likes = snapshot.get("likes") as? List<String> ?: emptyList()
                if (likes.contains(userId)) {
                    val updatedLikes = likes - userId
                    transaction.update(
                        docRef, mapOf(
                            "likes" to updatedLikes,
                            "likesCount" to updatedLikes.size,
                            "isLiked" to false // CRITICAL: Update isLiked field
                        )
                    )
                }
            }.await()
        } catch (e: Exception) {
            throw PostRepositoryException("Failed to unlike post: ${e.message}", e)
        }
    }

    override suspend fun savePostLocally(post: Post) {
        throw NotImplementedError("savePostLocally is not implemented")
    }

    override fun getCommentsForPost(postId: String): Flow<List<Comment>> = callbackFlow {
        val commentsCollection = postsCollection.document(postId).collection("comments")
        val listener = commentsCollection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val comments = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { Comment.fromMap(it) }
                } ?: emptyList()

                trySend(comments).isSuccess
            }

        awaitClose { listener.remove() }
    }.catch { emit(emptyList()) }

    override suspend fun addComment(postId: String, comment: Comment) {
        try {
            val postRef = postsCollection.document(postId)
            val commentsCollection = postRef.collection("comments")
            db.runTransaction { transaction ->
                val postSnapshot = transaction.get(postRef)
                val currentCommentsCount = postSnapshot.getLong("commentsCount")?.toInt() ?: 0
                transaction.set(commentsCollection.document(comment.commentId), comment.toMap())
                transaction.update(postRef, "commentsCount", currentCommentsCount + 1)
            }.await()
        } catch (e: Exception) {
            throw PostRepositoryException("Failed to add comment: ${e.message}", e)
        }
    }

    override suspend fun addReply(postId: String, parentCommentId: String, reply: Comment) {
        try {
            val postRef = postsCollection.document(postId)
            val commentRef = postRef.collection("comments").document(parentCommentId)
            db.runTransaction { transaction ->
                val postSnapshot = transaction.get(postRef)
                val currentCommentsCount = postSnapshot.getLong("commentsCount")?.toInt() ?: 0
                val commentSnapshot = transaction.get(commentRef)
                val currentComment = commentSnapshot.data?.let { Comment.fromMap(it) }
                    ?: throw PostRepositoryException("Parent comment not found")
                val updatedReplies = currentComment.replies + reply
                transaction.update(commentRef, "replies", updatedReplies.map { it.toMap() })
                transaction.update(postRef, "commentsCount", currentCommentsCount + 1)
            }.await()
        } catch (e: Exception) {
            throw PostRepositoryException("Failed to add reply: ${e.message}", e)
        }
    }

    override suspend fun likeComment(postId: String, commentId: String, userId: String) {
        try {
            val commentRef = postsCollection.document(postId).collection("comments").document(commentId)
            db.runTransaction { transaction ->
                val snapshot = transaction.get(commentRef)
                val currentComment = snapshot.data?.let { Comment.fromMap(it) }
                    ?: throw PostRepositoryException("Comment not found")
                if (!currentComment.likes.contains(userId)) {
                    val updatedLikes = currentComment.likes + userId
                    transaction.update(
                        commentRef, mapOf(
                            "likes" to updatedLikes,
                            "likesCount" to updatedLikes.size
                        )
                    )
                }
            }.await()
        } catch (e: Exception) {
            throw PostRepositoryException("Failed to like comment: ${e.message}", e)
        }
    }

    override suspend fun unlikeComment(postId: String, commentId: String, userId: String) {
        try {
            val commentRef = postsCollection.document(postId).collection("comments").document(commentId)
            db.runTransaction { transaction ->
                val snapshot = transaction.get(commentRef)
                val currentComment = snapshot.data?.let { Comment.fromMap(it) }
                    ?: throw PostRepositoryException("Comment not found")
                if (currentComment.likes.contains(userId)) {
                    val updatedLikes = currentComment.likes - userId
                    transaction.update(
                        commentRef, mapOf(
                            "likes" to updatedLikes,
                            "likesCount" to updatedLikes.size
                        )
                    )
                }
            }.await()
        } catch (e: Exception) {
            throw PostRepositoryException("Failed to unlike comment: ${e.message}", e)
        }
    }
}

class PostRepositoryException(message: String, cause: Throwable? = null) : Exception(message, cause)

object ImageUtils {
    private const val TAG = "ImageUtils"

    @SuppressLint("UseKtx")
    fun uriToBase64(context: Context, uri: Uri, maxSize: Int = 800, quality: Int = 80): String? {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            inputStream?.use { stream ->
                var bitmap = BitmapFactory.decodeStream(stream)

                if (bitmap.width > maxSize || bitmap.height > maxSize) {
                    val aspectRatio =
                        maxSize.toFloat() / maxOf(bitmap.width, bitmap.height).toFloat()
                    bitmap = Bitmap.createScaledBitmap(
                        bitmap,
                        (bitmap.width * aspectRatio).toInt(),
                        (bitmap.height * aspectRatio).toInt(),
                        true
                    )
                }
                val byteArrayOutputStream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, byteArrayOutputStream)
                val byteArray = byteArrayOutputStream.toByteArray()
                return Base64.encodeToString(byteArray, Base64.DEFAULT)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to convert URI to Base64", e)
        }
        return null
    }

    fun base64ToBitmap(base64String: String?): Bitmap? {
        if (base64String.isNullOrBlank()) {
            Log.w(TAG, "Base64 string is null or blank")
            return null
        }

        var cleanStr = base64String.trim()

        val prefixJpeg = "data:image/jpeg;base64,"
        val prefixPng = "data:image/png;base64,"
        if (cleanStr.startsWith(prefixJpeg)) {
            cleanStr = cleanStr.substring(prefixJpeg.length)
            Log.d(TAG, "Stripped JPEG Data URI prefix")
        } else if (cleanStr.startsWith(prefixPng)) {
            cleanStr = cleanStr.substring(prefixPng.length)
            Log.d(TAG, "Stripped PNG Data URI prefix")
        }

        cleanStr = cleanStr.replace(Regex("[\n\r\t ]"), "")

        if (!isValidBase64Format(cleanStr)) {
            Log.e(
                TAG,
                "Invalid Base64 format: Length=${cleanStr.length}, First 50 chars: ${
                    cleanStr.take(50)
                }"
            )
            return null
        }

        return try {
            val decodedBytes = Base64.decode(cleanStr, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
            if (bitmap != null) bitmap else {
                Log.w(TAG, "Decoded bytes but BitmapFactory failed")
                null
            }
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "DEFAULT decode failed: ${e.message}. Trying URL_SAFE...", e)
            try {
                val decodedBytes = Base64.decode(cleanStr, Base64.URL_SAFE)
                val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                if (bitmap != null) bitmap else {
                    Log.w(TAG, "URL_SAFE decoded bytes but BitmapFactory failed")
                    null
                }
            } catch (e2: Exception) {
                Log.e(TAG, "URL_SAFE decode also failed: ${e2.message}", e2)
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error in base64ToBitmap", e)
            null
        }
    }


    private fun isValidBase64Format(str: String): Boolean {
        if (str.length % 4 != 0) return false
        val validChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/="
        return str.all { it in validChars }
    }
}

