package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.CoinWallet
import com.example.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirestoreAnuLiveRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifEmpty { UUID.randomUUID().toString() }
    }

    private fun <T> Flow<T>.logFirestoreErrors(
        uid: String,
        operationType: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- Real-Time Observation Streams ---

    fun observeUserProfile(userId: String): Flow<FirestoreUserProfile?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        FirestoreUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observeTransactions(userId: String): Flow<List<FirestoreTransaction>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/transactions"
        emitAll(
            db.collection("users").document(userId).collection("transactions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreTransaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeFollows(userId: String): Flow<List<FirestoreFollowRecord>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/follows"
        emitAll(
            db.collection("users").document(userId).collection("follows")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreFollowRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeReports(userId: String): Flow<List<FirestoreModerationReport>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/reports"
        emitAll(
            db.collection("users").document(userId).collection("reports")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreModerationReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeModerationSettings(userId: String): Flow<FirestoreModerationSettings?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId/settings/moderation_config"
        emitAll(
            db.collection("users").document(userId).collection("settings").document("moderation_config")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        FirestoreModerationSettings::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observeJoinedEvents(userId: String): Flow<List<FirestoreJoinedEvent>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/joinedEvents"
        emitAll(
            db.collection("users").document(userId).collection("joinedEvents")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreJoinedEvent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeDirectMessageThreads(userId: String): Flow<List<FirestoreDirectMessageThread>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/directMessages"
        emitAll(
            db.collection("users").document(userId).collection("directMessages")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreDirectMessageThread::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeDirectMessageEntries(userId: String, threadId: String): Flow<List<FirestoreDirectMessageEntry>> = flow {
        if (userId.isBlank() || threadId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val safeThreadId = sanitizeDocId(threadId)
        val path = "users/$userId/directMessages/$safeThreadId/entries"
        emitAll(
            db.collection("users").document(userId)
                .collection("directMessages").document(safeThreadId)
                .collection("entries")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreDirectMessageEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeRoomStates(userId: String): Flow<List<FirestoreUserRoomState>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/roomStates"
        emitAll(
            db.collection("users").document(userId).collection("roomStates")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreUserRoomState::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeRoomMessages(userId: String, roomId: String): Flow<List<FirestoreUserRoomChatEntry>> = flow {
        if (userId.isBlank() || roomId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val safeRoomId = sanitizeDocId(roomId)
        val path = "users/$userId/roomStates/$safeRoomId/messages"
        emitAll(
            db.collection("users").document(userId)
                .collection("roomStates").document(safeRoomId)
                .collection("messages")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreUserRoomChatEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeFamilies(userId: String): Flow<List<FirestoreFamilyRecord>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "families"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreFamilyRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeFamilyMessages(userId: String, familyId: String): Flow<List<FirestoreFamilyChatEntry>> = flow {
        if (userId.isBlank() || familyId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val safeFamilyId = sanitizeDocId(familyId)
        val path = "families/$safeFamilyId/messages"
        emitAll(
            db.collection("families").document(safeFamilyId).collection("messages")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreFamilyChatEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    // --- Mutations (Validated & Wrapped in Result<T>) ---

    suspend fun ensureUserProfile(
        defaultUser: User,
        initialWallet: CoinWallet,
        displayNameOverride: String?
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val safeUid = sanitizeDocId(uid)
            val docRef = db.collection("users").document(safeUid)
            docPath = docRef.path

            val existing = docRef.get().await()
            if (!existing.exists()) {
                val cleanName = (displayNameOverride?.trim()?.takeIf { it.isNotEmpty() } ?: defaultUser.username)
                    .take(30)
                    .ifEmpty { "ANU Host" }
                val initials = cleanName.take(2).uppercase().ifEmpty { "AN" }
                val numericUid = defaultUser.uid.take(20).ifEmpty { "10173053" }
                val payload = mapOf<String, Any?>(
                    "userId" to safeUid,
                    "uid" to numericUid,
                    "username" to cleanName,
                    "initials" to initials,
                    "countryCode" to defaultUser.countryCode.take(4).ifEmpty { "ET" },
                    "countryName" to defaultUser.countryName.take(40).ifEmpty { "Ethiopia" },
                    "bio" to defaultUser.bio.take(200),
                    "level" to defaultUser.level.coerceIn(1, 200).toLong(),
                    "vipLevel" to defaultUser.vipLevel.coerceIn(0, 8).toLong(),
                    "followersCount" to defaultUser.followersCount.coerceAtLeast(0).toLong(),
                    "followingCount" to defaultUser.followingCount.coerceAtLeast(0).toLong(),
                    "receivedGifts" to defaultUser.receivedGifts.coerceAtLeast(0L),
                    "sentGifts" to defaultUser.sentGifts.coerceAtLeast(0L),
                    "charmScore" to defaultUser.charmScore.coerceAtLeast(0L),
                    "coinBalance" to initialWallet.balance.coerceAtLeast(0L),
                    "diamonds" to initialWallet.diamonds.coerceAtLeast(0L),
                    "familyName" to defaultUser.familyName?.take(40),
                    "cpPartnerName" to defaultUser.cpPartnerName?.take(40),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        username: String,
        initials: String,
        bio: String,
        countryCode: String,
        countryName: String
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val cleanName = username.trim().take(30).ifEmpty { "ANU User" }
            val cleanInitials = initials.trim().take(4).ifEmpty { cleanName.take(2).uppercase() }
            docRef.update(
                mapOf(
                    "username" to cleanName,
                    "initials" to cleanInitials,
                    "bio" to bio.trim().take(200),
                    "countryCode" to countryCode.trim().take(4).ifEmpty { "ET" },
                    "countryName" to countryName.trim().take(40).ifEmpty { "Ethiopia" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateWalletAndStats(
        coinBalance: Long? = null,
        diamonds: Long? = null,
        sentGifts: Long? = null,
        receivedGifts: Long? = null,
        charmScore: Long? = null,
        followingCount: Int? = null,
        vipLevel: Int? = null,
        familyName: String? = null
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            coinBalance?.let { payload["coinBalance"] = it.coerceAtLeast(0L) }
            diamonds?.let { payload["diamonds"] = it.coerceAtLeast(0L) }
            sentGifts?.let { payload["sentGifts"] = it.coerceAtLeast(0L) }
            receivedGifts?.let { payload["receivedGifts"] = it.coerceAtLeast(0L) }
            charmScore?.let { payload["charmScore"] = it.coerceAtLeast(0L) }
            followingCount?.let { payload["followingCount"] = it.coerceAtLeast(0).toLong() }
            vipLevel?.let { payload["vipLevel"] = it.coerceIn(0, 8).toLong() }
            familyName?.let { payload["familyName"] = it.trim().take(40) }
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordTransaction(
        txId: String,
        title: String,
        amountDelta: Long,
        type: String,
        timestampLabel: String
    ): Result<Unit> {
        var docPath = "users/unauthenticated/transactions"
        return try {
            val uid = requireUserId()
            val safeTxId = sanitizeDocId(txId)
            val allowedType = if (type in setOf("Gift", "Recharge", "Game", "Bonus", "Reward", "CP")) type else "Bonus"
            val docRef = db.collection("users").document(uid).collection("transactions").document(safeTxId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().take(120).ifEmpty { "Wallet activity" },
                    "amountDelta" to amountDelta,
                    "type" to allowedType,
                    "timestampLabel" to timestampLabel.trim().take(40).ifEmpty { "Just now" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setFollow(targetUserId: String, targetUsername: String): Result<Unit> {
        var docPath = "users/unauthenticated/follows"
        return try {
            val uid = requireUserId()
            val safeTargetId = sanitizeDocId(targetUserId)
            val docRef = db.collection("users").document(uid).collection("follows").document(safeTargetId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "targetUserId" to safeTargetId,
                    "targetUsername" to targetUsername.trim().take(40).ifEmpty { safeTargetId },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeFollow(targetUserId: String): Result<Unit> {
        var docPath = "users/unauthenticated/follows"
        return try {
            val uid = requireUserId()
            val safeTargetId = sanitizeDocId(targetUserId)
            val docRef = db.collection("users").document(uid).collection("follows").document(safeTargetId)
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

    suspend fun submitReport(reportId: String, targetName: String, reason: String): Result<Unit> {
        var docPath = "users/unauthenticated/reports"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(reportId)
            val docRef = db.collection("users").document(uid).collection("reports").document(safeId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "targetName" to targetName.trim().take(60).ifEmpty { "Unknown" },
                    "reason" to reason.trim().take(200).ifEmpty { "Conduct review" },
                    "status" to "Submitted",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveModerationSettings(
        bannedWordsFilterEnabled: Boolean,
        autoMuteSpamEnabled: Boolean,
        roomLockEnabled: Boolean
    ): Result<Unit> {
        var docPath = "users/unauthenticated/settings/moderation_config"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("settings").document("moderation_config")
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "bannedWordsFilterEnabled" to bannedWordsFilterEnabled,
                    "autoMuteSpamEnabled" to autoMuteSpamEnabled,
                    "roomLockEnabled" to roomLockEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveJoinedEvent(eventId: String, joined: Boolean, progress: Float): Result<Unit> {
        var docPath = "users/unauthenticated/joinedEvents"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(eventId)
            val docRef = db.collection("users").document(uid).collection("joinedEvents").document(safeId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "eventId" to safeId,
                    "joined" to joined,
                    "progress" to progress.coerceIn(0f, 1f).toDouble(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveDirectMessage(
        threadId: String,
        peerId: String,
        peerUsername: String,
        entryId: String,
        text: String,
        timestampLabel: String
    ): Result<Unit> {
        var docPath = "users/unauthenticated/directMessages"
        return try {
            val uid = requireUserId()
            val safeThreadId = sanitizeDocId(threadId)
            val safeEntryId = sanitizeDocId(entryId)
            val cleanText = text.trim().take(500)
            require(cleanText.isNotEmpty()) { "Message text cannot be blank" }

            val threadRef = db.collection("users").document(uid).collection("directMessages").document(safeThreadId)
            docPath = threadRef.path
            threadRef.set(
                mapOf(
                    "userId" to uid,
                    "peerId" to peerId.trim().take(64).ifEmpty { safeThreadId },
                    "peerUsername" to peerUsername.trim().take(40).ifEmpty { "Host" },
                    "lastMessage" to cleanText,
                    "unreadCount" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val entryRef = threadRef.collection("entries").document(safeEntryId)
            docPath = entryRef.path
            entryRef.set(
                mapOf(
                    "userId" to uid,
                    "fromMe" to true,
                    "text" to cleanText,
                    "timestampLabel" to timestampLabel.trim().take(40).ifEmpty { "Now" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveRoomState(roomId: String, themeName: String, bossMode: Boolean): Result<Unit> {
        var docPath = "users/unauthenticated/roomStates"
        return try {
            val uid = requireUserId()
            val safeRoomId = sanitizeDocId(roomId)
            val allowedTheme = if (themeName in setOf("ROYAL_VELVET", "EMERALD_OASIS", "CRIMSON_IMPERIAL", "COSMIC_AURORA")) {
                themeName
            } else "ROYAL_VELVET"
            val docRef = db.collection("users").document(uid).collection("roomStates").document(safeRoomId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "roomId" to safeRoomId,
                    "themeName" to allowedTheme,
                    "bossMode" to bossMode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addRoomMessage(
        roomId: String,
        msgId: String,
        kind: String,
        senderName: String,
        senderVipLevel: Int,
        text: String
    ): Result<Unit> {
        var docPath = "users/unauthenticated/roomStates"
        return try {
            val uid = requireUserId()
            val safeRoomId = sanitizeDocId(roomId)
            val safeMsgId = sanitizeDocId(msgId)
            val allowedKind = if (kind in setOf("USER_CHAT", "JOIN_EVENT", "GIFT_EVENT", "GAME_WIN", "VIP_UPGRADE", "SYSTEM_ANNOUNCEMENT")) {
                kind
            } else "USER_CHAT"
            val docRef = db.collection("users").document(uid)
                .collection("roomStates").document(safeRoomId)
                .collection("messages").document(safeMsgId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "kind" to allowedKind,
                    "senderName" to senderName.trim().take(40).ifEmpty { "User" },
                    "senderVipLevel" to senderVipLevel.coerceIn(0, 8).toLong(),
                    "text" to text.trim().take(500).ifEmpty { "Joined" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createFamily(
        familyId: String,
        name: String,
        badgeTag: String,
        leaderName: String
    ): Result<Unit> {
        var docPath = "families"
        return try {
            val uid = requireUserId()
            val safeFamilyId = sanitizeDocId(familyId)
            val docRef = db.collection("families").document(safeFamilyId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "ownerId" to uid,
                    "memberUids" to listOf(uid),
                    "name" to name.trim().take(40).ifEmpty { "ANU Family" },
                    "badgeTag" to badgeTag.trim().uppercase().take(6).ifEmpty { "ANU" },
                    "level" to 1L,
                    "totalPoints" to 1000L,
                    "leaderName" to leaderName.trim().take(40).ifEmpty { "Leader" },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendFamilyMessage(
        familyId: String,
        msgId: String,
        memberUids: List<String>,
        senderName: String,
        senderVipLevel: Int,
        text: String,
        kind: String = "USER_CHAT"
    ): Result<Unit> {
        var docPath = "families/$familyId/messages"
        return try {
            val uid = requireUserId()
            val safeFamilyId = sanitizeDocId(familyId)
            val safeMsgId = sanitizeDocId(msgId)
            val normalizedMembers = (listOf(uid) + memberUids).distinct().take(50)
            val allowedKind = if (kind in setOf("USER_CHAT", "SYSTEM_ANNOUNCEMENT")) kind else "USER_CHAT"
            val docRef = db.collection("families").document(safeFamilyId)
                .collection("messages").document(safeMsgId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "memberUids" to normalizedMembers,
                    "senderName" to senderName.trim().take(40).ifEmpty { "Member" },
                    "senderVipLevel" to senderVipLevel.coerceIn(0, 8).toLong(),
                    "text" to text.trim().take(500).ifEmpty { "Hello!" },
                    "kind" to allowedKind,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
