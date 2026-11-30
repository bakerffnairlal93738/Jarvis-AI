package com.example.firebase

import android.content.Context
import com.example.R
import com.example.data.model.NoteEntity
import com.example.data.model.PersonalMemoryEntity
import com.example.data.model.ReminderEntity
import com.example.service.ChatMessageItem
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Cloud persistence repository for JARVIS backed by the provisioned named Firestore database.
 * Uses strict zero-trust user isolation (/users/{uid}/...) and server-assigned timestamps.
 */
class JarvisCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        auth = Firebase.auth
    )

    companion object {
        private val VALID_LANGUAGES = setOf("auto", "en", "ur", "pa", "hi")
        private val VALID_COMMAND_MODES = setOf("AUTO", "QUICK", "DETAIL", "BUILD", "TERMUX", "DEFENSE")

        internal fun normalizeLanguage(lang: String): String {
            val normalized = lang.lowercase().trim()
            return if (normalized in VALID_LANGUAGES) normalized else "auto"
        }

        internal fun normalizeCommandMode(mode: String): String {
            val normalized = mode.uppercase().trim()
            return if (normalized in VALID_COMMAND_MODES) normalized else "AUTO"
        }

        internal fun safeDocId(prefix: String, rawId: String): String {
            val clean = rawId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val combined = "${prefix}_$clean".take(128)
            return combined.ifBlank { "${prefix}_item" }
        }
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Authenticated Firebase user required for Firestore access")
    }

    private fun userDocRef(uid: String) = db.collection("users").document(uid)
    private fun notesRef(uid: String) = userDocRef(uid).collection("notes")
    private fun memoriesRef(uid: String) = userDocRef(uid).collection("memories")
    private fun conversationsRef(uid: String) = userDocRef(uid).collection("conversations")
    private fun remindersRef(uid: String) = userDocRef(uid).collection("reminders")

    // --- STREAMS ---

    fun observeUserProfile(): Flow<UserProfile?> {
        val uid = requireUserId()
        val path = "users/$uid"
        return userDocRef(uid)
            .snapshots(MetadataChanges.INCLUDE)
            .map { snap ->
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                val firestoreEx = e as? FirebaseFirestoreException ?: (e.cause as? FirebaseFirestoreException)
                handleFirestoreError(firestoreEx ?: e, OperationType.GET, path, auth)
                emit(null)
            }
    }

    fun observeNotes(): Flow<List<CloudNote>> {
        val uid = requireUserId()
        val path = "users/$uid/notes"
        return notesRef(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(CloudNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                val firestoreEx = e as? FirebaseFirestoreException ?: (e.cause as? FirebaseFirestoreException)
                handleFirestoreError(firestoreEx ?: e, OperationType.LIST, path, auth)
                emit(emptyList())
            }
    }

    fun observeMemories(): Flow<List<CloudMemory>> {
        val uid = requireUserId()
        val path = "users/$uid/memories"
        return memoriesRef(uid)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(CloudMemory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                val firestoreEx = e as? FirebaseFirestoreException ?: (e.cause as? FirebaseFirestoreException)
                handleFirestoreError(firestoreEx ?: e, OperationType.LIST, path, auth)
                emit(emptyList())
            }
    }

    fun observeConversations(limit: Long = 50): Flow<List<CloudConversation>> {
        val uid = requireUserId()
        val path = "users/$uid/conversations"
        return conversationsRef(uid)
            .orderBy("clientTimestamp", Query.Direction.ASCENDING)
            .limitToLast(limit)
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(CloudConversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                val firestoreEx = e as? FirebaseFirestoreException ?: (e.cause as? FirebaseFirestoreException)
                handleFirestoreError(firestoreEx ?: e, OperationType.LIST, path, auth)
                emit(emptyList())
            }
    }

    fun observeReminders(): Flow<List<CloudReminder>> {
        val uid = requireUserId()
        val path = "users/$uid/reminders"
        return remindersRef(uid)
            .orderBy("triggerTime", Query.Direction.ASCENDING)
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(CloudReminder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                val firestoreEx = e as? FirebaseFirestoreException ?: (e.cause as? FirebaseFirestoreException)
                handleFirestoreError(firestoreEx ?: e, OperationType.LIST, path, auth)
                emit(emptyList())
            }
    }

    // --- MUTATIONS ---

    suspend fun upsertUserProfile(
        displayName: String?,
        email: String?,
        preferredLanguage: String,
        commandMode: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("User not signed in"))
        val path = "users/$uid"
        val cleanName = (displayName?.trim().takeIf { !it.isNullOrBlank() } ?: "JARVIS User").take(120)
        val cleanEmail = email?.trim()?.takeIf { it.isNotBlank() }?.take(254)
        val lang = normalizeLanguage(preferredLanguage)
        val mode = normalizeCommandMode(commandMode)

        return try {
            val docRef = userDocRef(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to cleanName,
                    "preferredLanguage" to lang,
                    "commandMode" to mode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanEmail != null) {
                    updates["email"] = cleanEmail
                }
                docRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "preferredLanguage" to lang,
                    "commandMode" to mode,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanEmail != null) {
                    payload["email"] = cleanEmail
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(
        preferredLanguage: String? = null,
        commandMode: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("User not signed in"))
        val path = "users/$uid"
        return try {
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (preferredLanguage != null) {
                updates["preferredLanguage"] = normalizeLanguage(preferredLanguage)
            }
            if (commandMode != null) {
                updates["commandMode"] = normalizeCommandMode(commandMode)
            }
            userDocRef(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun saveNote(note: NoteEntity): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("User not signed in"))
        val cleanContent = note.content.trim().take(5000)
        if (cleanContent.isBlank()) return Result.success(Unit)

        val docId = if (note.id > 0L) safeDocId("note", note.id.toString()) else notesRef(uid).document().id
        val path = "users/$uid/notes/$docId"
        return try {
            val docRef = notesRef(uid).document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "content" to cleanContent,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "content" to cleanContent,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(noteId: Long): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("User not signed in"))
        val docId = safeDocId("note", noteId.toString())
        val path = "users/$uid/notes/$docId"
        return try {
            notesRef(uid).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun saveMemory(memory: PersonalMemoryEntity): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("User not signed in"))
        val cleanContent = memory.content.trim().take(2000)
        if (cleanContent.isBlank()) return Result.success(Unit)
        val cleanKey = memory.memoryKey.trim().ifBlank { "Fact" }.take(100)
        val cleanCategory = memory.category.trim().ifBlank { "Preference" }.take(64)

        val docId = if (memory.id > 0L) safeDocId("mem", memory.id.toString()) else memoriesRef(uid).document().id
        val path = "users/$uid/memories/$docId"
        return try {
            val docRef = memoriesRef(uid).document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "memoryKey" to cleanKey,
                        "category" to cleanCategory,
                        "content" to cleanContent,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "memoryKey" to cleanKey,
                        "category" to cleanCategory,
                        "content" to cleanContent,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun deleteMemory(memoryId: Long): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("User not signed in"))
        val docId = safeDocId("mem", memoryId.toString())
        val path = "users/$uid/memories/$docId"
        return try {
            memoriesRef(uid).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun saveConversationMessage(message: ChatMessageItem): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("User not signed in"))
        val cleanText = message.text.trim().take(20000)
        if (cleanText.isBlank()) return Result.success(Unit)
        val cleanRole = if (message.role.equals("model", ignoreCase = true)) "model" else "user"
        val cleanBadge = message.actionBadge?.trim()?.takeIf { it.isNotBlank() }?.take(500)
        val clientTs = message.timestamp.coerceAtLeast(0L)

        val docId = if (message.id > 0L) safeDocId("msg", message.id.toString()) else safeDocId("msg", clientTs.toString())
        val path = "users/$uid/conversations/$docId"
        return try {
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "role" to cleanRole,
                "text" to cleanText,
                "clientTimestamp" to clientTs,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanBadge != null) {
                payload["actionBadge"] = cleanBadge
            }
            val docRef = conversationsRef(uid).document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "text" to cleanText,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanBadge != null) {
                    updates["actionBadge"] = cleanBadge
                }
                docRef.update(updates).await()
            } else {
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun deleteConversationMessage(messageId: Long): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("User not signed in"))
        val docId = safeDocId("msg", messageId.toString())
        val path = "users/$uid/conversations/$docId"
        return try {
            conversationsRef(uid).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun clearAllConversations(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("User not signed in"))
        val path = "users/$uid/conversations"
        return try {
            val snapshot = conversationsRef(uid).get().await()
            if (!snapshot.isEmpty) {
                val batch = db.batch()
                snapshot.documents.forEach { doc -> batch.delete(doc.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun saveReminder(reminder: ReminderEntity): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("User not signed in"))
        val cleanTitle = reminder.title.trim().take(300)
        if (cleanTitle.isBlank()) return Result.success(Unit)
        val docId = if (reminder.id > 0L) safeDocId("rem", reminder.id.toString()) else remindersRef(uid).document().id
        val path = "users/$uid/reminders/$docId"
        return try {
            val docRef = remindersRef(uid).document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "triggerTime" to reminder.triggerTime.coerceAtLeast(0L),
                        "completed" to reminder.isCompleted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to cleanTitle,
                        "triggerTime" to reminder.triggerTime.coerceAtLeast(0L),
                        "completed" to reminder.isCompleted,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path, auth)
            Result.failure(e)
        }
    }

    suspend fun deleteReminder(reminderId: Long): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("User not signed in"))
        val docId = safeDocId("rem", reminderId.toString())
        val path = "users/$uid/reminders/$docId"
        return try {
            remindersRef(uid).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path, auth)
            Result.failure(e)
        }
    }
}
