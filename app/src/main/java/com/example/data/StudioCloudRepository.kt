package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AttachmentMeta
import com.example.model.ChatMessage
import com.example.model.ChatSession
import com.example.model.PromptPreset
import com.example.model.StudioModelOption
import com.example.model.StudioThinkingLevel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StudioCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Для синхронизации необходимо войти через Google.")
    }

    fun observeSessions(userId: String): Flow<List<ChatSession>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/sessions"
        emitAll(
            db.collection("users").document(userId).collection("sessions")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw (firestoreError ?: error)
                }
        )
    }

    fun observeMessages(userId: String, sessionId: String): Flow<List<ChatMessage>> = flow {
        require(userId.isNotBlank() && sessionId.isNotBlank()) { "User and Session IDs required" }
        val path = "users/$userId/sessions/$sessionId/messages"
        emitAll(
            db.collection("users").document(userId)
                .collection("sessions").document(sessionId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw (firestoreError ?: error)
                }
        )
    }

    fun observePresets(userId: String): Flow<List<PromptPreset>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/presets"
        emitAll(
            db.collection("users").document(userId).collection("presets")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PromptPreset::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw (firestoreError ?: error)
                }
        )
    }

    suspend fun createSession(
        userId: String,
        title: String,
        model: StudioModelOption,
        systemInstruction: String,
        temperature: Double,
        thinkingLevel: StudioThinkingLevel
    ): Result<String> {
        var docPath = "users/$userId/sessions"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Active user mismatch" }
            val safeTitle = title.trim().ifBlank { "Новый чат" }.take(160)
            val safeSystem = systemInstruction.take(8000)
            val safeTemp = temperature.coerceIn(0.0, 2.0)
            val coercedThinking = model.coerceThinkingLevel(thinkingLevel)

            val docRef = db.collection("users").document(uid).collection("sessions").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "modelName" to model.modelId,
                "systemInstruction" to safeSystem,
                "temperature" to safeTemp,
                "thinkingLevel" to coercedThinking.name,
                "messageCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSessionSettings(
        userId: String,
        sessionId: String,
        title: String? = null,
        model: StudioModelOption? = null,
        systemInstruction: String? = null,
        temperature: Double? = null,
        thinkingLevel: StudioThinkingLevel? = null
    ): Result<Unit> {
        var docPath = "users/$userId/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Active user mismatch" }
            require(sessionId.isNotBlank()) { "Session ID required" }

            val docRef = db.collection("users").document(uid).collection("sessions").document(sessionId)
            docPath = docRef.path

            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (title != null) {
                updates["title"] = title.trim().ifBlank { "Новый чат" }.take(160)
            }
            if (model != null) {
                updates["modelName"] = model.modelId
            }
            if (systemInstruction != null) {
                updates["systemInstruction"] = systemInstruction.take(8000)
            }
            if (temperature != null) {
                updates["temperature"] = temperature.coerceIn(0.0, 2.0)
            }
            if (thinkingLevel != null) {
                val effectiveLevel = model?.coerceThinkingLevel(thinkingLevel) ?: thinkingLevel
                updates["thinkingLevel"] = effectiveLevel.name
            }

            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun appendMessage(
        userId: String,
        sessionId: String,
        role: String,
        text: String,
        modelUsed: String,
        attachments: List<AttachmentMeta>
    ): Result<String> {
        var docPath = "users/$userId/sessions/$sessionId/messages"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Active user mismatch" }
            require(sessionId.isNotBlank()) { "Session ID required" }
            require(role == "user" || role == "model") { "Invalid role: $role" }

            val sessionRef = db.collection("users").document(uid).collection("sessions").document(sessionId)
            val msgRef = sessionRef.collection("messages").document()
            docPath = msgRef.path

            val safeAttachments = attachments.take(10).map { it.toMap() }
            val msgPayload = mapOf(
                "userId" to uid,
                "sessionId" to sessionId,
                "role" to role,
                "text" to text.take(64000),
                "modelUsed" to modelUsed.take(64),
                "attachments" to safeAttachments,
                "createdAt" to FieldValue.serverTimestamp()
            )
            msgRef.set(msgPayload).await()

            sessionRef.update(
                mapOf(
                    "messageCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(msgRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSession(userId: String, sessionId: String): Result<Unit> {
        var docPath = "users/$userId/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Active user mismatch" }
            require(sessionId.isNotBlank()) { "Session ID required" }

            val sessionRef = db.collection("users").document(uid).collection("sessions").document(sessionId)
            docPath = sessionRef.path
            val messagesSnapshot = sessionRef.collection("messages").get().await()
            val batch = db.batch()
            for (msgDoc in messagesSnapshot.documents) {
                batch.delete(msgDoc.reference)
            }
            batch.delete(sessionRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMessage(userId: String, sessionId: String, messageId: String): Result<Unit> {
        var docPath = "users/$userId/sessions/$sessionId/messages/$messageId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Active user mismatch" }
            require(sessionId.isNotBlank() && messageId.isNotBlank()) { "IDs required" }

            val msgRef = db.collection("users").document(uid)
                .collection("sessions").document(sessionId)
                .collection("messages").document(messageId)
            docPath = msgRef.path
            msgRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun savePreset(
        userId: String,
        title: String,
        description: String,
        systemInstruction: String,
        starterPrompt: String,
        model: StudioModelOption,
        temperature: Double
    ): Result<String> {
        var docPath = "users/$userId/presets"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Active user mismatch" }
            val safeTitle = title.trim().ifBlank { "Новый пресет" }.take(120)

            val docRef = db.collection("users").document(uid).collection("presets").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "description" to description.trim().take(400),
                "systemInstruction" to systemInstruction.take(8000),
                "starterPrompt" to starterPrompt.take(4000),
                "modelName" to model.modelId,
                "temperature" to temperature.coerceIn(0.0, 2.0),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePreset(userId: String, presetId: String): Result<Unit> {
        var docPath = "users/$userId/presets/$presetId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Active user mismatch" }
            require(presetId.isNotBlank()) { "Preset ID required" }

            val docRef = db.collection("users").document(uid).collection("presets").document(presetId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
