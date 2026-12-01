package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val uid: String = "",
    val username: String = "User",
    val initials: String = "U",
    val countryCode: String = "ET",
    val countryName: String = "Ethiopia",
    val bio: String = "Live music, voice rooms & good vibes.",
    val level: Long = 1L,
    val vipLevel: Long = 3L,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val receivedGifts: Long = 0L,
    val sentGifts: Long = 0L,
    val charmScore: Long = 0L,
    val coinBalance: Long = 2500000L,
    val diamonds: Long = 6300L,
    val familyName: String? = null,
    val cpPartnerName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val amountDelta: Long = 0L,
    val type: String = "Bonus",
    val timestampLabel: String = "Just now",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreFollowRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetUserId: String = "",
    val targetUsername: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreModerationReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetName: String = "",
    val reason: String = "",
    val status: String = "Submitted",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreModerationSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bannedWordsFilterEnabled: Boolean = true,
    val autoMuteSpamEnabled: Boolean = true,
    val roomLockEnabled: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreJoinedEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eventId: String = "",
    val joined: Boolean = false,
    val progress: Double = 0.0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreDirectMessageThread(
    @DocumentId val id: String = "",
    val userId: String = "",
    val peerId: String = "",
    val peerUsername: String = "",
    val lastMessage: String = "",
    val unreadCount: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreDirectMessageEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fromMe: Boolean = true,
    val text: String = "",
    val timestampLabel: String = "Now",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreUserRoomState(
    @DocumentId val id: String = "",
    val userId: String = "",
    val roomId: String = "",
    val themeName: String = "ROYAL_VELVET",
    val bossMode: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreUserRoomChatEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val kind: String = "USER_CHAT",
    val senderName: String = "",
    val senderVipLevel: Long = 0L,
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreFamilyRecord(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val name: String = "",
    val badgeTag: String = "ANU",
    val level: Long = 1L,
    val totalPoints: Long = 1000L,
    val leaderName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreFamilyChatEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val memberUids: List<String> = emptyList(),
    val senderName: String = "",
    val senderVipLevel: Long = 0L,
    val text: String = "",
    val kind: String = "USER_CHAT",
    @ServerTimestamp val createdAt: Timestamp? = null
)
