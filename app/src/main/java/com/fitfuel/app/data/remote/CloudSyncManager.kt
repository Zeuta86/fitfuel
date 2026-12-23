package com.fitfuel.app.data.remote

import android.app.Activity
import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.PersistentCacheSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

enum class CloudSyncStatus {
    NOT_CONFIGURED,
    SIGNED_OUT,
    SYNCING,
    SYNCED,
    OFFLINE_QUEUED,
    ERROR
}

data class CloudSyncUiState(
    val isConfigured: Boolean = false,
    val userEmail: String? = null,
    val userId: String? = null,
    val status: CloudSyncStatus = CloudSyncStatus.NOT_CONFIGURED,
    val lastSyncedAtMillis: Long = 0L,
    val message: String? = null
)

/**
 * Offline-first Firebase Auth + Cloud Firestore sync manager.
 * - Gracefully reports NOT_CONFIGURED if google-services.json wasn't bundled.
 * - Enables persistent on-device Firestore cache so offline writes queue on disk
 *   and automatically sync to the server the moment internet returns.
 */
class CloudSyncManager(context: Context) {
    private val appContext = context.applicationContext
    private var auth: FirebaseAuth? = null
    private var firestore: FirebaseFirestore? = null
    private var metaListener: ListenerRegistration? = null

    private val _state = MutableStateFlow(CloudSyncUiState())
    val state: StateFlow<CloudSyncUiState> = _state.asStateFlow()

    val isConfigured: Boolean get() = auth != null && firestore != null
    val isSignedIn: Boolean get() = auth?.currentUser != null

    init {
        initializeSafely()
    }

    private fun initializeSafely() {
        try {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                _state.value = CloudSyncUiState(
                    isConfigured = false,
                    status = CloudSyncStatus.NOT_CONFIGURED,
                    message = "Cloud sync activates once Firebase config is connected."
                )
                return
            }
            val fbAuth = FirebaseAuth.getInstance()
            val fbDb = FirebaseFirestore.getInstance()
            try {
                val settings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                    .build()
                fbDb.firestoreSettings = settings
            } catch (_: Exception) {
                // Already initialized with settings
            }
            auth = fbAuth
            firestore = fbDb
            val user = fbAuth.currentUser
            if (user != null) {
                _state.value = CloudSyncUiState(
                    isConfigured = true,
                    userEmail = user.email,
                    userId = user.uid,
                    status = CloudSyncStatus.SYNCED
                )
                attachMetaListener(user.uid)
            } else {
                _state.value = CloudSyncUiState(
                    isConfigured = true,
                    status = CloudSyncStatus.SIGNED_OUT
                )
            }
        } catch (e: Exception) {
            _state.value = CloudSyncUiState(
                isConfigured = false,
                status = CloudSyncStatus.NOT_CONFIGURED,
                message = "Running in offline mode."
            )
        }
    }

    private fun attachMetaListener(uid: String) {
        metaListener?.remove()
        val db = firestore ?: return
        metaListener = db.collection("users").document(uid)
            .collection("sync").document("meta")
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    _state.value = _state.value.copy(
                        status = CloudSyncStatus.OFFLINE_QUEUED,
                        message = "Offline — saved locally. Will auto-sync on reconnect."
                    )
                    return@addSnapshotListener
                }
                if (snap == null) return@addSnapshotListener
                val updatedAt = snap.getLong("updated_at") ?: _state.value.lastSyncedAtMillis
                val newStatus = when {
                    snap.metadata.hasPendingWrites() -> CloudSyncStatus.OFFLINE_QUEUED
                    snap.metadata.isFromCache -> CloudSyncStatus.OFFLINE_QUEUED
                    else -> CloudSyncStatus.SYNCED
                }
                _state.value = _state.value.copy(
                    status = newStatus,
                    lastSyncedAtMillis = updatedAt,
                    message = when (newStatus) {
                        CloudSyncStatus.SYNCED -> "All records synced with Firebase."
                        CloudSyncStatus.OFFLINE_QUEUED -> "Offline — saved locally. Auto-syncs when online."
                        else -> _state.value.message
                    }
                )
            }
    }

    suspend fun signIn(email: String, password: String): Result<String> {
        val fbAuth = auth ?: return Result.failure(IllegalStateException("Cloud sync is not configured in this build yet."))
        return try {
            _state.value = _state.value.copy(status = CloudSyncStatus.SYNCING, message = "Signing in...")
            val res = fbAuth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = res.user ?: return Result.failure(IllegalStateException("Sign-in did not return a user."))
            _state.value = CloudSyncUiState(
                isConfigured = true,
                userEmail = user.email,
                userId = user.uid,
                status = CloudSyncStatus.SYNCED,
                message = "Signed in as ${user.email}."
            )
            attachMetaListener(user.uid)
            Result.success(user.uid)
        } catch (e: Exception) {
            val msg = friendlyAuthError(e)
            _state.value = _state.value.copy(status = CloudSyncStatus.SIGNED_OUT, message = msg)
            Result.failure(Exception(msg))
        }
    }

    suspend fun signUp(email: String, password: String): Result<String> {
        val fbAuth = auth ?: return Result.failure(IllegalStateException("Cloud sync is not configured in this build yet."))
        return try {
            _state.value = _state.value.copy(status = CloudSyncStatus.SYNCING, message = "Creating account...")
            val res = fbAuth.createUserWithEmailAndPassword(email.trim(), password).await()
            val user = res.user ?: return Result.failure(IllegalStateException("Account creation failed."))
            _state.value = CloudSyncUiState(
                isConfigured = true,
                userEmail = user.email,
                userId = user.uid,
                status = CloudSyncStatus.SYNCED,
                message = "Account created! Syncing your data..."
            )
            attachMetaListener(user.uid)
            Result.success(user.uid)
        } catch (e: Exception) {
            val msg = friendlyAuthError(e)
            _state.value = _state.value.copy(status = CloudSyncStatus.SIGNED_OUT, message = msg)
            Result.failure(Exception(msg))
        }
    }

    suspend fun signInWithGoogleIdToken(idToken: String): Result<String> {
        val fbAuth = auth ?: return Result.failure(IllegalStateException("Cloud sync is not configured in this build yet."))
        return try {
            _state.value = _state.value.copy(status = CloudSyncStatus.SYNCING, message = "Signing in with Google...")
            val cred = GoogleAuthProvider.getCredential(idToken, null)
            val res = fbAuth.signInWithCredential(cred).await()
            val user = res.user ?: return Result.failure(IllegalStateException("Google Sign-In did not return a user."))
            _state.value = CloudSyncUiState(
                isConfigured = true,
                userEmail = user.email,
                userId = user.uid,
                status = CloudSyncStatus.SYNCED,
                message = "Signed in as ${user.email}."
            )
            attachMetaListener(user.uid)
            Result.success(user.uid)
        } catch (e: Exception) {
            val msg = friendlyAuthError(e)
            _state.value = _state.value.copy(status = CloudSyncStatus.SIGNED_OUT, message = msg)
            Result.failure(Exception(msg))
        }
    }

    suspend fun signInWithGoogleWebFallback(activity: Activity): Result<String> {
        val fbAuth = auth ?: return Result.failure(IllegalStateException("Cloud sync is not configured in this build yet."))
        return try {
            _state.value = _state.value.copy(status = CloudSyncStatus.SYNCING, message = "Opening Google Sign-In...")
            val provider = OAuthProvider.newBuilder("google.com")
                .addCustomParameter("prompt", "select_account")
                .build()
            val pending = fbAuth.pendingAuthResult
            val res = if (pending != null) {
                pending.await()
            } else {
                fbAuth.startActivityForSignInWithProvider(activity, provider).await()
            }
            val user = res.user ?: return Result.failure(IllegalStateException("Google Sign-In did not return a user."))
            _state.value = CloudSyncUiState(
                isConfigured = true,
                userEmail = user.email,
                userId = user.uid,
                status = CloudSyncStatus.SYNCED,
                message = "Signed in as ${user.email}."
            )
            attachMetaListener(user.uid)
            Result.success(user.uid)
        } catch (e: Exception) {
            val msg = friendlyAuthError(e)
            _state.value = _state.value.copy(status = CloudSyncStatus.SIGNED_OUT, message = msg)
            Result.failure(Exception(msg))
        }
    }

    fun signOut() {
        metaListener?.remove()
        metaListener = null
        auth?.signOut()
        _state.value = CloudSyncUiState(
            isConfigured = isConfigured,
            status = if (isConfigured) CloudSyncStatus.SIGNED_OUT else CloudSyncStatus.NOT_CONFIGURED,
            message = "Signed out. Your local data stays safe on this device."
        )
    }

    /**
     * Queues all 4 sync sections + meta atomically via Firestore's offline-capable batch write.
     * Even if the device has no signal, Firestore persists this batch to disk and uploads
     * automatically the moment connectivity returns.
     */
    suspend fun uploadSections(sections: Map<String, String>, updatedAtMillis: Long): Boolean {
        val uid = auth?.currentUser?.uid ?: return false
        val db = firestore ?: return false
        return try {
            _state.value = _state.value.copy(status = CloudSyncStatus.SYNCING, message = "Syncing records...")
            val userSync = db.collection("users").document(uid).collection("sync")
            val batch = db.batch()
            sections.forEach { (key, json) ->
                batch.set(
                    userSync.document(key),
                    mapOf("payload" to json, "updated_at" to updatedAtMillis)
                )
            }
            batch.set(
                userSync.document("meta"),
                mapOf("updated_at" to updatedAtMillis, "schema_version" to 1)
            )
            // Note: commit() completes immediately when online, or queues on disk when offline.
            batch.commit().addOnSuccessListener {
                _state.value = _state.value.copy(
                    status = CloudSyncStatus.SYNCED,
                    lastSyncedAtMillis = updatedAtMillis,
                    message = "All records synced with Firebase."
                )
            }.addOnFailureListener { e ->
                _state.value = _state.value.copy(
                    status = CloudSyncStatus.OFFLINE_QUEUED,
                    message = "Offline — queued for auto-sync (${e.localizedMessage ?: "no signal"})."
                )
            }
            _state.value = _state.value.copy(
                lastSyncedAtMillis = updatedAtMillis,
                status = CloudSyncStatus.OFFLINE_QUEUED,
                message = "Saved locally & queued to sync."
            )
            true
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                status = CloudSyncStatus.ERROR,
                message = "Sync failed: ${e.localizedMessage ?: "unknown error"}"
            )
            false
        }
    }

    suspend fun downloadSections(): Pair<Long, Map<String, String>>? {
        val uid = auth?.currentUser?.uid ?: return null
        val db = firestore ?: return null
        return try {
            _state.value = _state.value.copy(status = CloudSyncStatus.SYNCING, message = "Checking cloud backup...")
            val userSync = db.collection("users").document(uid).collection("sync")
            val meta = userSync.document("meta").get().await()
            if (!meta.exists()) {
                _state.value = _state.value.copy(status = CloudSyncStatus.SYNCED, message = "No cloud backup yet — uploading yours next.")
                return null
            }
            val updatedAt = meta.getLong("updated_at") ?: 0L
            val result = mutableMapOf<String, String>()
            listOf("profile", "nutrition", "fitness", "wellness").forEach { key ->
                val doc = userSync.document(key).get().await()
                doc.getString("payload")?.let { result[key] = it }
            }
            _state.value = _state.value.copy(
                status = if (meta.metadata.isFromCache) CloudSyncStatus.OFFLINE_QUEUED else CloudSyncStatus.SYNCED,
                lastSyncedAtMillis = updatedAt,
                message = if (meta.metadata.isFromCache) "Loaded from offline cache." else "Cloud data up to date."
            )
            updatedAt to result
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                status = CloudSyncStatus.OFFLINE_QUEUED,
                message = "Offline — using local data."
            )
            null
        }
    }

    private fun friendlyAuthError(e: Exception): String {
        val raw = e.localizedMessage.orEmpty()
        return when {
            raw.contains("network", true) -> "No internet connection. Try again when online."
            raw.contains("badly formatted", true) -> "Please enter a valid email address."
            raw.contains("already in use", true) -> "That email already has an account — switch to Sign In."
            raw.contains("no user record", true) || raw.contains("invalid", true) || raw.contains("credential", true) ->
                "Incorrect email or password."
            raw.contains("6 characters", true) -> "Password must be at least 6 characters."
            else -> raw.ifBlank { "Authentication failed. Please try again." }
        }
    }
}
