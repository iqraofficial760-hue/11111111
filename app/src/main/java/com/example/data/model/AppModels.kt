package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LuxuryGoldMid
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RoyalPurple

enum class BottomTab {
    HOME,
    MESSAGE,
    ME
}

enum class HomeFeedFilter {
    MINE,
    POPULAR
}

enum class HomeCategoryTab(val label: String) {
    POPULAR("Popular"),
    GAME("Game"),
    VIDEO_MUSIC("Video/Music")
}

enum class AppRoute {
    MAIN_TABS,
    LIVE_ROOM,
    RANKING,
    CP_SPACE,
    FAMILY_HUB,
    MOMENTS_FEED,
    EVENTS_CENTER,
    VIP_CENTER,
    SEARCH,
    NOTIFICATIONS,
    ADMIN_MODERATION
}

enum class RoomTheme(val title: String, val topColor: Color, val midColor: Color, val bottomColor: Color) {
    ROYAL_VELVET("Royal Velvet Night", Color(0xFF0A0618), Color(0xFF1A0F36), Color(0xFF07050E)),
    EMERALD_OASIS("Emerald Crescent", Color(0xFF051C1B), Color(0xFF0D332D), Color(0xFF060E12)),
    CRIMSON_IMPERIAL("Crimson Imperial", Color(0xFF28081C), Color(0xFF3E1028), Color(0xFF0C050D)),
    COSMIC_AURORA("Cosmic Aurora", Color(0xFF0A1432), Color(0xFF28124D), Color(0xFF07050E))
}

enum class GiftCategory(val label: String) {
    GIFT("gift"),
    EVENTS("Events"),
    REBATE("rebate"),
    CP("CP"),
    COUNTRY("Country"),
    PERSONALITY("personality"),
    INTIMACY("intimacy")
}

enum class RankingPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

enum class RankingCategory(val label: String) {
    HOST("Host"),
    GIFT("Gift"),
    FAMILY("Family"),
    CP("CP")
}

enum class RoomChatTab(val label: String) {
    ALL("All"),
    CHAT("Chat")
}

enum class RoomMessageKind {
    USER_CHAT,
    JOIN_EVENT,
    GIFT_EVENT,
    GAME_WIN,
    VIP_UPGRADE,
    SYSTEM_ANNOUNCEMENT
}

data class VIPFrame(
    val level: Int,
    val name: String,
    val isLocked: Boolean = false
)

data class VIP(
    val level: Int,
    val name: String,
    val requiredPoints: Long,
    val currentPoints: Long,
    val perks: List<String>,
    val frame: VIPFrame,
    val isComingSoon: Boolean = false
)

data class User(
    val id: String,
    val uid: String,
    val username: String,
    val initials: String,
    val countryCode: String,
    val countryName: String,
    val level: Int,
    val vipLevel: Int,
    val followersCount: Int,
    val followingCount: Int,
    val receivedGifts: Long,
    val sentGifts: Long,
    val charmScore: Long,
    val gender: String = "Female",
    val bio: String = "Live music, voice rooms & good vibes.",
    val familyName: String? = null,
    val cpPartnerName: String? = null,
    val isFollowing: Boolean = false,
    val isMuted: Boolean = false,
    val isBlocked: Boolean = false,
    val badges: List<String> = emptyList(),
    val achievements: List<String> = emptyList(),
    val avatarColorStart: Color = RoyalPurple,
    val avatarColorEnd: Color = NeonPink
)

data class Seat(
    val number: Int,
    val occupant: User? = null,
    val isMuted: Boolean = false,
    val isSpeaking: Boolean = false,
    val heartCount: Int = 0
) {
    val isOccupied: Boolean get() = occupant != null
}

data class RoomChatMessage(
    val id: String,
    val kind: RoomMessageKind,
    val senderName: String,
    val senderVipLevel: Int = 0,
    val text: String,
    val highlightColor: Color = CyanNeon
)

data class Room(
    val id: String,
    val title: String,
    val category: HomeCategoryTab,
    val host: User,
    @DrawableRes val coverImageRes: Int,
    val viewerCount: Int,
    val popularityScore: Int,
    val dailyRank: Int,
    val theme: RoomTheme = RoomTheme.ROYAL_VELVET,
    val isBossMode: Boolean = false,
    val seats: List<Seat> = emptyList(),
    val messages: List<RoomChatMessage> = emptyList(),
    val announcement: String = "Welcome! Tap any empty seat 1-8 to join on mic."
)

data class Gift(
    val id: String,
    val name: String,
    val priceCoins: Long,
    val category: GiftCategory,
    val isPro: Boolean = false,
    val vipRequired: Int = 0,
    val countryCode: String? = null,
    val accentColor: Color = LuxuryGoldMid,
    val secondaryColor: Color = NeonPink,
    val isFullScreenAnimation: Boolean = false
)

data class CoinPackage(
    val id: String,
    val priceUsd: String,
    val baseCoins: Long,
    val bonusCoins: Long,
    val promoTag: String? = null
)

data class Transaction(
    val id: String,
    val title: String,
    val amountDelta: Long,
    val timestamp: String,
    val type: String
)

data class CoinWallet(
    val balance: Long,
    val diamonds: Long,
    val transactions: List<Transaction> = emptyList()
)

data class FamilyMember(
    val user: User,
    val role: String,
    val contribution: Long
)

data class Family(
    val id: String,
    val name: String,
    val badgeTag: String,
    val level: Int,
    val rank: Int,
    val totalPoints: Long,
    val leaderName: String,
    val members: List<FamilyMember>,
    val chatMessages: List<RoomChatMessage>
)

data class CP(
    val id: String,
    val partnerLeft: User,
    val partnerRight: User,
    val cpLevel: Int,
    val cpScore: Long,
    val giftsExchanged: Int,
    val rank: Int,
    val frameTitle: String
)

data class DirectMessage(
    val id: String,
    val fromMe: Boolean,
    val text: String,
    val timestamp: String
)

data class Message(
    val id: String,
    val peer: User,
    val lastMessage: String,
    val timestamp: String,
    val unreadCount: Int,
    val isOnline: Boolean,
    val history: List<DirectMessage>
)

data class MomentComment(
    val id: String,
    val author: User,
    val text: String,
    val timeAgo: String
)

data class Moment(
    val id: String,
    val author: User,
    val caption: String,
    val musicTitle: String,
    @DrawableRes val mediaRes: Int,
    val likes: Int,
    val isLiked: Boolean,
    val shares: Int,
    val timeAgo: String,
    val comments: List<MomentComment>
)

data class Game(
    val id: String,
    val name: String,
    val tag: String,
    val isRecent: Boolean,
    val accentColor: Color,
    val secondaryColor: Color
)

data class Event(
    val id: String,
    val title: String,
    val description: String,
    val countdownLabel: String,
    val isUpcoming: Boolean,
    val progress: Float,
    val rewardLabel: String,
    val isJoined: Boolean = false
)

data class Ranking(
    val rank: Int,
    val user: User,
    val scoreLabel: String,
    val category: RankingCategory,
    val period: RankingPeriod
)

data class Notification(
    val id: String,
    val type: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val isRead: Boolean
)

data class ModerationReport(
    val id: String,
    val targetName: String,
    val reason: String,
    val status: String
)

data class AdminConfig(
    val bannedWordsFilterEnabled: Boolean = true,
    val autoMuteSpamEnabled: Boolean = true,
    val roomLockEnabled: Boolean = false,
    val maintenanceNotice: String = "Virtual entertainment coins only. Be respectful on mic."
)

data class HeroSlide(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val targetRoute: AppRoute,
    val startColor: Color,
    val endColor: Color
)

data class ActiveGiftPlay(
    val id: Long,
    val gift: Gift,
    val quantity: Int,
    val sender: User,
    val receiverName: String
)

data class VipLevelUpNotice(
    val fromLevel: Int,
    val toLevel: Int
)

data class SystemBannerEvent(
    val id: Long,
    val title: String,
    val subtitle: String,
    val accentColor: Color = EmeraldBright
)
