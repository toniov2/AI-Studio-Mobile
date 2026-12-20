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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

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
                .distinctUntilChanged { old, new ->
                    old.size == new.size && old.indices.all { i ->
                        val a = old[i]
                        val b = new[i]
                        a.id == b.id &&
                            a.title == b.title &&
                            a.modelName == b.modelName &&
                            a.messageCount == b.messageCount &&
                            a.systemInstruction == b.systemInstruction &&
                            a.temperature == b.temperature &&
                            a.thinkingLevel == b.thinkingLevel
                    }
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
                .flowOn(Dispatchers.Default)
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
                .distinctUntilChanged { old, new ->
                    old.size == new.size && old.indices.all { i ->
                        val a = old[i]
                        val b = new[i]
                        a.id == b.id &&
                            a.role == b.role &&
                            a.text == b.text &&
                            a.modelUsed == b.modelUsed &&
                            a.attachments == b.attachments
                    }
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
                .flowOn(Dispatchers.Default)
        )
    }

    suspend fun getMessagesOnce(userId: String, sessionId: String): Result<List<ChatMessage>> {
        var docPath = "users/$userId/sessions/$sessionId/messages"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Active user mismatch" }
            require(sessionId.isNotBlank()) { "Session ID required" }

            val snapshot = db.collection("users").document(uid)
                .collection("sessions").document(sessionId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .get()
                .await()
            val list = withContext(Dispatchers.Default) {
                snapshot.toObjects(
                    ChatMessage::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, docPath)
            Result.failure(e)
        }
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
                .distinctUntilChanged { old, new ->
                    old.size == new.size && old.indices.all { i ->
                        val a = old[i]
                        val b = new[i]
                        a.id == b.id &&
                            a.title == b.title &&
                            a.description == b.description &&
                            a.systemInstruction == b.systemInstruction &&
                            a.starterPrompt == b.starterPrompt &&
                            a.modelName == b.modelName &&
                            a.temperature == b.temperature
                    }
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
                .flowOn(Dispatchers.Default)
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
            val safeTitle = truncateUtf8Bytes(title.trim().ifBlank { "Новый чат" }, 160)
            val safeSystem = truncateUtf8Bytes(systemInstruction, 8000)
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
                updates["title"] = truncateUtf8Bytes(title.trim().ifBlank { "Новый чат" }, 160)
            }
            if (model != null) {
                updates["modelName"] = model.modelId
            }
            if (systemInstruction != null) {
                updates["systemInstruction"] = truncateUtf8Bytes(systemInstruction, 8000)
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

            val safeAttachments = attachments.take(10).map { meta ->
                meta.copy(
                    name = truncateUtf8Bytes(meta.name.ifBlank { "attachment" }, 240),
                    mimeType = truncateUtf8Bytes(meta.mimeType.ifBlank { "application/octet-stream" }, 120)
                ).toMap()
            }
            val msgPayload = mapOf(
                "userId" to uid,
                "sessionId" to sessionId,
                "role" to role,
                "text" to truncateUtf8Bytes(text, 64000),
                "modelUsed" to modelUsed.take(64),
                "attachments" to safeAttachments,
                "createdAt" to FieldValue.serverTimestamp()
            )
            val batch = db.batch()
            batch.set(msgRef, msgPayload)
            batch.update(
                sessionRef,
                mapOf(
                    "messageCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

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
            val messageRefs = messagesSnapshot.documents.map { it.reference }
            if (messageRefs.isEmpty()) {
                sessionRef.delete().await()
            } else {
                val chunks = messageRefs.chunked(450)
                chunks.forEachIndexed { index, chunk ->
                    val batch = db.batch()
                    chunk.forEach { ref -> batch.delete(ref) }
                    if (index == chunks.lastIndex) {
                        batch.delete(sessionRef)
                    }
                    batch.commit().await()
                }
            }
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
            val safeTitle = truncateUtf8Bytes(title.trim().ifBlank { "Новый пресет" }, 120)

            val docRef = db.collection("users").document(uid).collection("presets").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "description" to truncateUtf8Bytes(description.trim(), 400),
                "systemInstruction" to truncateUtf8Bytes(systemInstruction, 8000),
                "starterPrompt" to truncateUtf8Bytes(starterPrompt, 4000),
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

    companion object {
        internal fun truncateUtf8Bytes(input: String, maxBytes: Int): String {
            if (maxBytes <= 0 || input.isEmpty()) return ""
            if (input.length * 4 <= maxBytes) return input
            var byteCount = 0
            var i = 0
            while (i < input.length) {
                val codePoint = input.codePointAt(i)
                val charCount = Character.charCount(codePoint)
                val cpBytes = when {
                    codePoint <= 0x7F -> 1
                    codePoint <= 0x7FF -> 2
                    codePoint <= 0xFFFF -> 3
                    else -> 4
                }
                if (byteCount + cpBytes > maxBytes) break
                byteCount += cpBytes
                i += charCount
            }
            return input.substring(0, i)
        }
    }
}
