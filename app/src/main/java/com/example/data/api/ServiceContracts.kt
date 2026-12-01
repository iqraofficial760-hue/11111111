package com.example.data.api

import com.example.R
import com.example.data.model.AdminConfig
import com.example.data.model.CP
import com.example.data.model.CoinPackage
import com.example.data.model.CoinWallet
import com.example.data.model.DirectMessage
import com.example.data.model.Event
import com.example.data.model.Family
import com.example.data.model.FamilyMember
import com.example.data.model.Game
import com.example.data.model.Gift
import com.example.data.model.GiftCategory
import com.example.data.model.HeroSlide
import com.example.data.model.HomeCategoryTab
import com.example.data.model.Message
import com.example.data.model.ModerationReport
import com.example.data.model.Moment
import com.example.data.model.MomentComment
import com.example.data.model.Notification
import com.example.data.model.Ranking
import com.example.data.model.RankingCategory
import com.example.data.model.RankingPeriod
import com.example.data.model.Room
import com.example.data.model.RoomChatMessage
import com.example.data.model.RoomMessageKind
import com.example.data.model.RoomTheme
import com.example.data.model.Seat
import com.example.data.model.Transaction
import com.example.data.model.User
import com.example.data.model.VIP
import com.example.data.model.VIPFrame
import com.example.data.model.AppRoute
import com.example.ui.theme.BossRedGold
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DeepPurpleAccent
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LuxuryGoldBright
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldMid
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TealNavActive

/**
 * Clean API-ready service boundaries so real REST / WebSocket / Play Billing
 * implementations can replace MockAnuLiveRepository without modifying UI screens.
 */
interface AuthServiceContract {
    suspend fun getCurrentUser(): User
    suspend fun updateProfile(username: String, bio: String, countryCode: String): User
}

interface LiveRoomServiceContract {
    suspend fun fetchLiveRooms(): List<Room>
    suspend fun fetchGames(): List<Game>
    suspend fun fetchGifts(): List<Gift>
}

interface RealtimeSocketContract {
    fun buildSocketEndpoint(roomId: String): String
}

interface WalletPaymentContract {
    suspend fun fetchPackages(): List<CoinPackage>
    suspend fun purchaseVirtualPack(pack: CoinPackage, currentBalance: Long): Long
}

interface SocialGraphContract {
    suspend fun fetchRankings(): List<Ranking>
    suspend fun fetchFamilies(): List<Family>
    suspend fun fetchCpPairs(): List<CP>
    suspend fun fetchMoments(): List<Moment>
    suspend fun fetchMessages(): List<Message>
    suspend fun fetchEvents(): List<Event>
    suspend fun fetchNotifications(): List<Notification>
}

interface AdminModerationContract {
    suspend fun submitReport(targetName: String, reason: String): ModerationReport
    suspend fun fetchAdminConfig(): AdminConfig
}

class MockAnuLiveRepository :
    AuthServiceContract,
    LiveRoomServiceContract,
    RealtimeSocketContract,
    WalletPaymentContract,
    SocialGraphContract,
    AdminModerationContract {

    val users: List<User> = listOf(
        User(
            id = "u_me",
            uid = "10173053",
            username = "lili",
            initials = "L",
            countryCode = "ET",
            countryName = "Ethiopia",
            level = 12,
            vipLevel = 3,
            followersCount = 1280,
            followingCount = 46,
            receivedGifts = 48200,
            sentGifts = 19400,
            charmScore = 6300,
            familyName = "Royal Addis",
            cpPartnerName = "Dawit",
            badges = listOf("VIP 3", "Star Voice", "Festival Pioneer"),
            achievements = listOf("100 Hours Live", "Top Supporter", "Family Founder"),
            avatarColorStart = RoyalPurple,
            avatarColorEnd = NeonPink
        ),
        User(
            id = "u_jalane",
            uid = "20498112",
            username = "jalane",
            initials = "J",
            countryCode = "ET",
            countryName = "Ethiopia",
            level = 28,
            vipLevel = 7,
            followersCount = 42900,
            followingCount = 112,
            receivedGifts = 985000,
            sentGifts = 142000,
            charmScore = 84200,
            familyName = "Royal Addis",
            cpPartnerName = "Beka",
            isFollowing = true,
            badges = listOf("VIP 7", "Daily #1", "Queen of Melody"),
            avatarColorStart = NeonPink,
            avatarColorEnd = LuxuryGoldDeep
        ),
        User(
            id = "u_susii",
            uid = "30912445",
            username = "Susii Getinet",
            initials = "SG",
            countryCode = "ET",
            countryName = "Ethiopia",
            level = 25,
            vipLevel = 6,
            followersCount = 31500,
            followingCount = 89,
            receivedGifts = 612000,
            sentGifts = 93000,
            charmScore = 61900,
            familyName = "Abyssinia Stars",
            isFollowing = false,
            badges = listOf("VIP 6", "Acoustic Ace"),
            avatarColorStart = EmeraldGlow,
            avatarColorEnd = CyanNeon
        ),
        User(
            id = "u_dawit",
            uid = "40118822",
            username = "Dawit K",
            initials = "DK",
            countryCode = "ET",
            countryName = "Ethiopia",
            level = 22,
            vipLevel = 5,
            followersCount = 19800,
            followingCount = 74,
            receivedGifts = 410000,
            sentGifts = 260000,
            charmScore = 44700,
            familyName = "Royal Addis",
            cpPartnerName = "lili",
            isFollowing = true,
            badges = listOf("VIP 5", "PK Legend"),
            avatarColorStart = DeepPurpleAccent,
            avatarColorEnd = CyanNeon
        ),
        User(
            id = "u_mekdes",
            uid = "50882311",
            username = "Mekdes T",
            initials = "MT",
            countryCode = "ET",
            countryName = "Ethiopia",
            level = 19,
            vipLevel = 4,
            followersCount = 15200,
            followingCount = 63,
            receivedGifts = 285000,
            sentGifts = 68000,
            charmScore = 31400,
            familyName = "Abyssinia Stars",
            isFollowing = false,
            badges = listOf("VIP 4", "Night Host"),
            avatarColorStart = CrimsonRose,
            avatarColorEnd = LuxuryGoldMid
        ),
        User(
            id = "u_beka",
            uid = "60339910",
            username = "Beka Beats",
            initials = "BB",
            countryCode = "ET",
            countryName = "Ethiopia",
            level = 24,
            vipLevel = 8,
            followersCount = 27400,
            followingCount = 55,
            receivedGifts = 750000,
            sentGifts = 520000,
            charmScore = 71000,
            familyName = "Crown Club",
            cpPartnerName = "jalane",
            isFollowing = true,
            badges = listOf("VIP 8", "Top1 Sponsor"),
            avatarColorStart = LuxuryGoldDeep,
            avatarColorEnd = EmeraldDeep
        ),
        User(
            id = "u_selam",
            uid = "70441209",
            username = "Selamawit",
            initials = "SL",
            countryCode = "ET",
            countryName = "Ethiopia",
            level = 16,
            vipLevel = 2,
            followersCount = 8900,
            followingCount = 91,
            receivedGifts = 124000,
            sentGifts = 44000,
            charmScore = 19500,
            familyName = "Golden Nile",
            isFollowing = false,
            badges = listOf("VIP 2"),
            avatarColorStart = TealNavActive,
            avatarColorEnd = RoyalPurple
        ),
        User(
            id = "u_noura",
            uid = "80991144",
            username = "Noura EG",
            initials = "NE",
            countryCode = "EG",
            countryName = "Egypt",
            level = 21,
            vipLevel = 5,
            followersCount = 22100,
            followingCount = 49,
            receivedGifts = 390000,
            sentGifts = 115000,
            charmScore = 40800,
            familyName = "Nile Diamonds",
            isFollowing = false,
            badges = listOf("VIP 5", "Country Star"),
            avatarColorStart = NeonPink,
            avatarColorEnd = RoyalPurple
        )
    )

    val vipCatalog: List<VIP> = listOf(
        VIP(1, "VIP 1", 1000, 1000, listOf("Emerald-gold frame Lv.1", "Entry notice badge"), VIPFrame(1, "Emerald Crest")),
        VIP(2, "VIP 2", 5000, 5000, listOf("Double gold frame Lv.2", "Custom chat bubble"), VIPFrame(2, "Radiant Leaf")),
        VIP(3, "VIP 3", 15000, 15000, listOf("Golden wing frame Lv.3", "Priority mic queue"), VIPFrame(3, "Winged Jewel")),
        VIP(4, "VIP 4", 40000, 26000, listOf("Royal multi-layer frame Lv.4", "1.2x room charm"), VIPFrame(4, "Royal Prism")),
        VIP(5, "VIP 5", 90000, 26000, listOf("Emerald centerpiece frame Lv.5", "Mystery gift box"), VIPFrame(5, "Emerald Sovereign")),
        VIP(6, "VIP 6", 180000, 26000, listOf("Elite crystal crown Lv.6", "Stealth room visit"), VIPFrame(6, "Crystal Elite")),
        VIP(7, "VIP 7", 350000, 26000, listOf("Complex gold wing aura Lv.7", "Global entrance flare"), VIPFrame(7, "Imperial Halo")),
        VIP(8, "VIP 8", 750000, 26000, listOf("Supreme VIP 8 aura & crown", "Dedicated concierge"), VIPFrame(8, "Supreme Emerald")),
        VIP(9, "VIP 9", 1500000, 0, listOf("Mythic celestial tier (Coming Soon)"), VIPFrame(9, "Celestial Mythic", isLocked = true), isComingSoon = true)
    )

    val heroSlides: List<HeroSlide> = listOf(
        HeroSlide(
            id = "slide_vip",
            badge = "VIP 1–8",
            title = "Unlock Emerald Royal Frames",
            subtitle = "Upgrade your VIP frame with golden wings & particle aura",
            targetRoute = AppRoute.VIP_CENTER,
            startColor = DeepPurpleAccent,
            endColor = NeonPink
        ),
        HeroSlide(
            id = "slide_event",
            badge = "LIVE EVENT",
            title = "Addis Starlight Carnival",
            subtitle = "Send festival gifts & climb the Daily Top 10",
            targetRoute = AppRoute.EVENTS_CENTER,
            startColor = EmeraldDeep,
            endColor = TealNavActive
        ),
        HeroSlide(
            id = "slide_cp",
            badge = "CP SEASON",
            title = "Couple Nest & Heart Ranking",
            subtitle = "Pair up with your partner and unlock matching frames",
            targetRoute = AppRoute.CP_SPACE,
            startColor = CrimsonRose,
            endColor = RoyalPurple
        )
    )

    override suspend fun getCurrentUser(): User = users.first()

    override suspend fun updateProfile(username: String, bio: String, countryCode: String): User {
        val current = users.first()
        val initials = username.trim().take(2).uppercase().ifEmpty { "L" }
        return current.copy(username = username, bio = bio, countryCode = countryCode, initials = initials)
    }

    override suspend fun fetchLiveRooms(): List<Room> = defaultLiveRooms()

    fun defaultLiveRooms(): List<Room> {
        val jalane = users[1]
        val susii = users[2]
        val dawit = users[3]
        val mekdes = users[4]
        val beka = users[5]
        val selam = users[6]
        val noura = users[7]

        return listOf(
            Room(
                id = "room_jalane",
                title = "Addis Midnight Chill & Songs",
                category = HomeCategoryTab.POPULAR,
                host = jalane,
                coverImageRes = R.drawable.img_stream_acoustic_stage,
                viewerCount = 2480,
                popularityScore = 98400,
                dailyRank = 1,
                theme = RoomTheme.ROYAL_VELVET,
                seats = buildSeats(listOf(susii, dawit, beka, mekdes)),
                messages = listOf(
                    RoomChatMessage("rm1", RoomMessageKind.SYSTEM_ANNOUNCEMENT, "System", 0, "Room Notice: Welcome to jalane's VIP lounge! Be kind and enjoy the music.", LuxuryGoldMid),
                    RoomChatMessage("rm2", RoomMessageKind.JOIN_EVENT, "lili", 3, "lili enters the room", CyanNeon),
                    RoomChatMessage("rm3", RoomMessageKind.GIFT_EVENT, "Beka Beats", 8, "sent Butterfly Box x1 to jalane!", LuxuryGoldMid),
                    RoomChatMessage("rm4", RoomMessageKind.USER_CHAT, "Susii Getinet", 6, "Sing the chorus one more time please!", NeonPink)
                )
            ),
            Room(
                id = "room_susii",
                title = "Susii Acoustic & Coffee Talk",
                category = HomeCategoryTab.VIDEO_MUSIC,
                host = susii,
                coverImageRes = R.drawable.img_stream_dj_neon,
                viewerCount = 1920,
                popularityScore = 76200,
                dailyRank = 2,
                theme = RoomTheme.EMERALD_OASIS,
                seats = buildSeats(listOf(jalane, selam, noura)),
                messages = listOf(
                    RoomChatMessage("rm5", RoomMessageKind.SYSTEM_ANNOUNCEMENT, "System", 0, "Daily Ranking #2! Help Susii Getinet reach #1 tonight.", EmeraldBright),
                    RoomChatMessage("rm6", RoomMessageKind.USER_CHAT, "Dawit K", 5, "Vibes in here are immaculate!", CyanNeon)
                )
            ),
            Room(
                id = "room_dawit",
                title = "PK Arena & Speed Games",
                category = HomeCategoryTab.GAME,
                host = dawit,
                coverImageRes = R.drawable.img_stream_gaming_cyber,
                viewerCount = 1650,
                popularityScore = 64900,
                dailyRank = 3,
                theme = RoomTheme.COSMIC_AURORA,
                seats = buildSeats(listOf(beka, mekdes)),
                messages = listOf(
                    RoomChatMessage("rm7", RoomMessageKind.GAME_WIN, "Beka Beats", 8, "won 12,000 coins in Dragon and Tiger!", LuxuryGoldMid)
                )
            ),
            Room(
                id = "room_mekdes",
                title = "Late Night Voice Party",
                category = HomeCategoryTab.POPULAR,
                host = mekdes,
                coverImageRes = R.drawable.img_party_vip_banner,
                viewerCount = 1290,
                popularityScore = 51300,
                dailyRank = 4,
                theme = RoomTheme.CRIMSON_IMPERIAL,
                seats = buildSeats(listOf(selam, noura, dawit)),
                messages = listOf(
                    RoomChatMessage("rm8", RoomMessageKind.VIP_UPGRADE, "Mekdes T", 4, "upgraded to VIP 4! Welcome to Royal Prism!", EmeraldBright)
                )
            ),
            Room(
                id = "room_beka",
                title = "Synth & AfroBeats Live Mix",
                category = HomeCategoryTab.VIDEO_MUSIC,
                host = beka,
                coverImageRes = R.drawable.img_stream_dj_neon,
                viewerCount = 1140,
                popularityScore = 47800,
                dailyRank = 5,
                theme = RoomTheme.ROYAL_VELVET,
                seats = buildSeats(listOf(jalane, dawit)),
                messages = listOf(
                    RoomChatMessage("rm9", RoomMessageKind.USER_CHAT, "Selamawit", 2, "Drop that Habesha synth remix!", CyanNeon)
                )
            ),
            Room(
                id = "room_selam",
                title = "Rocket & Lucky77 Fun Lounge",
                category = HomeCategoryTab.GAME,
                host = selam,
                coverImageRes = R.drawable.img_stream_gaming_cyber,
                viewerCount = 875,
                popularityScore = 33900,
                dailyRank = 6,
                theme = RoomTheme.COSMIC_AURORA,
                seats = buildSeats(listOf(mekdes)),
                messages = listOf(
                    RoomChatMessage("rm10", RoomMessageKind.SYSTEM_ANNOUNCEMENT, "System", 0, "Virtual entertainment games open — play for fun!", LuxuryGoldMid)
                )
            )
        )
    }

    private fun buildSeats(occupants: List<User>): List<Seat> {
        return (1..8).map { seatNum ->
            val user = occupants.getOrNull(seatNum - 1)
            Seat(
                number = seatNum,
                occupant = user,
                isMuted = seatNum == 3 && user != null,
                isSpeaking = user != null && seatNum != 3,
                heartCount = if (user != null) seatNum * 120 + 45 else 0
            )
        }
    }

    override suspend fun fetchGames(): List<Game> = defaultGames()

    fun defaultGames(): List<Game> = listOf(
        Game("g_car_league", "CarLeague", "Recent", isRecent = true, accentColor = CyanNeon, secondaryColor = RoyalPurple),
        Game("g_luxury_car", "LuxuryCar", "Recent", isRecent = true, accentColor = LuxuryGoldMid, secondaryColor = BossRedGold),
        Game("g_rocket", "Rocket", "Recent", isRecent = true, accentColor = NeonPink, secondaryColor = DeepPurpleAccent),
        Game("g_roulette", "Roulette", "Recent", isRecent = true, accentColor = EmeraldBright, secondaryColor = LuxuryGoldDeep),
        Game("g_dragon_tiger", "Dragon and Tiger", "Hot", isRecent = false, accentColor = CrimsonRose, secondaryColor = LuxuryGoldMid),
        Game("g_teen_patti", "Teen Patti", "Card", isRecent = false, accentColor = RoyalPurple, secondaryColor = CyanNeon),
        Game("g_lucky77", "Lucky77", "Arcade", isRecent = false, accentColor = LuxuryGoldBright, secondaryColor = NeonPink),
        Game("g_olympus", "Gates of Olympus", "Myth", isRecent = false, accentColor = CyanNeon, secondaryColor = DeepPurpleAccent),
        Game("g_delicious", "Delicious", "Fun", isRecent = false, accentColor = NeonPink, secondaryColor = LuxuryGoldMid),
        Game("g_lavalink", "LavaLink", "Action", isRecent = false, accentColor = BossRedGold, secondaryColor = LuxuryGoldDeep),
        Game("g_greedylion", "GreedyLion", "Hot", isRecent = false, accentColor = LuxuryGoldDeep, secondaryColor = EmeraldDeep),
        Game("g_pinata2", "Pinata 2", "Party", isRecent = false, accentColor = EmeraldBright, secondaryColor = NeonPink),
        Game("g_magic_slot", "Magic Slot", "Spin", isRecent = false, accentColor = RoyalPurple, secondaryColor = LuxuryGoldMid),
        Game("g_fishing", "Fishing", "Ocean", isRecent = false, accentColor = TealNavActive, secondaryColor = CyanNeon)
    )

    override suspend fun fetchGifts(): List<Gift> = defaultGifts()

    fun defaultGifts(): List<Gift> = listOf(
        // Standard "gift" tab
        Gift("gift_heart", "heart", 270, GiftCategory.GIFT, accentColor = CrimsonRose, secondaryColor = NeonPink),
        Gift("gift_lucky", "Lucky Package", 5000, GiftCategory.GIFT, accentColor = EmeraldBright, secondaryColor = LuxuryGoldMid),
        Gift("gift_corgi", "corgi", 600000, GiftCategory.GIFT, vipRequired = 2, accentColor = LuxuryGoldMid, secondaryColor = NeonPink, isFullScreenAnimation = true),
        Gift("gift_love_heart", "Love of my heart", 828000, GiftCategory.GIFT, vipRequired = 3, accentColor = NeonPink, secondaryColor = CrimsonRose, isFullScreenAnimation = true),
        Gift("gift_butterfly", "Butterfly Box", 1500000, GiftCategory.GIFT, isPro = true, vipRequired = 5, accentColor = CyanNeon, secondaryColor = RoyalPurple, isFullScreenAnimation = true),
        Gift("gift_diwali", "Diwali candlelight", 1800000, GiftCategory.GIFT, isPro = true, vipRequired = 6, accentColor = LuxuryGoldMid, secondaryColor = BossRedGold, isFullScreenAnimation = true),

        // Events tab
        Gift("ev_lantern", "Starlight Lantern", 1200, GiftCategory.EVENTS, accentColor = LuxuryGoldMid, secondaryColor = EmeraldGlow),
        Gift("ev_drum", "Festival Drum", 8800, GiftCategory.EVENTS, accentColor = NeonPink, secondaryColor = LuxuryGoldDeep),
        Gift("ev_firework", "Carnival Firework", 68000, GiftCategory.EVENTS, isPro = true, accentColor = CyanNeon, secondaryColor = NeonPink, isFullScreenAnimation = true),
        Gift("ev_castle", "Addis Palace", 450000, GiftCategory.EVENTS, isPro = true, vipRequired = 4, accentColor = LuxuryGoldMid, secondaryColor = RoyalPurple, isFullScreenAnimation = true),

        // Rebate tab (PRO gifts)
        Gift("reb_sunglasses", "Love Sunglasses", 5000, GiftCategory.REBATE, isPro = true, accentColor = NeonPink, secondaryColor = CyanNeon),
        Gift("reb_cat", "Snowy Cat", 10000, GiftCategory.REBATE, isPro = true, accentColor = CyanNeon, secondaryColor = RoyalPurple),
        Gift("reb_angel", "Baby Angel", 30000, GiftCategory.REBATE, isPro = true, accentColor = LuxuryGoldMid, secondaryColor = NeonPink),
        Gift("reb_fan", "Money Fan", 50000, GiftCategory.REBATE, isPro = true, accentColor = EmeraldBright, secondaryColor = LuxuryGoldMid),
        Gift("reb_jewels", "Royal Jewels", 100000, GiftCategory.REBATE, isPro = true, vipRequired = 3, accentColor = RoyalPurple, secondaryColor = LuxuryGoldMid, isFullScreenAnimation = true),
        Gift("reb_camel", "Golden Camel", 200000, GiftCategory.REBATE, isPro = true, vipRequired = 4, accentColor = LuxuryGoldMid, secondaryColor = BossRedGold, isFullScreenAnimation = true),
        Gift("reb_whale", "Star Whale", 300000, GiftCategory.REBATE, isPro = true, vipRequired = 5, accentColor = CyanNeon, secondaryColor = DeepPurpleAccent, isFullScreenAnimation = true),
        Gift("reb_top1", "Top1 Sponsor", 3000000, GiftCategory.REBATE, isPro = true, vipRequired = 7, accentColor = LuxuryGoldMid, secondaryColor = EmeraldGlow, isFullScreenAnimation = true),

        // CP tab
        Gift("cp_ring", "Promise Ring", 999, GiftCategory.CP, accentColor = NeonPink, secondaryColor = LuxuryGoldMid),
        Gift("cp_lock", "Couple Love Lock", 13140, GiftCategory.CP, accentColor = CrimsonRose, secondaryColor = RoyalPurple),
        Gift("cp_carriage", "Royal Carriage", 199000, GiftCategory.CP, isPro = true, accentColor = LuxuryGoldMid, secondaryColor = NeonPink, isFullScreenAnimation = true),
        Gift("cp_arch", "Forever Arch", 520000, GiftCategory.CP, isPro = true, accentColor = NeonPink, secondaryColor = CyanNeon, isFullScreenAnimation = true),

        // Country tab
        Gift("ct_id", "Indonesia", 1800, GiftCategory.COUNTRY, countryCode = "ID", accentColor = CrimsonRose, secondaryColor = LuxuryGoldMid),
        Gift("ct_sa", "Saudi Arabia", 1800, GiftCategory.COUNTRY, countryCode = "SA", accentColor = EmeraldGlow, secondaryColor = LuxuryGoldMid),
        Gift("ct_tn", "Tunisia", 1800, GiftCategory.COUNTRY, countryCode = "TN", accentColor = CrimsonRose, secondaryColor = NeonPink),
        Gift("ct_dz", "Algeria", 1800, GiftCategory.COUNTRY, countryCode = "DZ", accentColor = EmeraldBright, secondaryColor = CrimsonRose),
        Gift("ct_bh", "Bahrain", 1800, GiftCategory.COUNTRY, countryCode = "BH", accentColor = CrimsonRose, secondaryColor = LuxuryGoldDeep),
        Gift("ct_eg", "Egypt", 1800, GiftCategory.COUNTRY, countryCode = "EG", accentColor = LuxuryGoldMid, secondaryColor = CrimsonRose),
        Gift("ct_ae", "The UAE", 1800, GiftCategory.COUNTRY, countryCode = "AE", accentColor = EmeraldGlow, secondaryColor = CrimsonRose),
        Gift("ct_jo", "Jordan", 1800, GiftCategory.COUNTRY, countryCode = "JO", accentColor = EmeraldDeep, secondaryColor = CrimsonRose),

        // Personality tab
        Gift("per_crown", "VIP Aura Crown", 15000, GiftCategory.PERSONALITY, vipRequired = 2, accentColor = LuxuryGoldMid, secondaryColor = RoyalPurple),
        Gift("per_mic", "Golden Mic", 25000, GiftCategory.PERSONALITY, accentColor = CyanNeon, secondaryColor = LuxuryGoldMid),
        Gift("per_lion", "Lion Emblem", 120000, GiftCategory.PERSONALITY, isPro = true, accentColor = LuxuryGoldDeep, secondaryColor = EmeraldGlow, isFullScreenAnimation = true),
        Gift("per_wings", "Emerald Wings", 240000, GiftCategory.PERSONALITY, isPro = true, vipRequired = 4, accentColor = EmeraldBright, secondaryColor = LuxuryGoldMid, isFullScreenAnimation = true),

        // Intimacy tab
        Gift("int_tea", "Buna Ceremony", 520, GiftCategory.INTIMACY, accentColor = EmeraldBright, secondaryColor = LuxuryGoldMid),
        Gift("int_rose", "Midnight Rose", 2400, GiftCategory.INTIMACY, accentColor = NeonPink, secondaryColor = CrimsonRose),
        Gift("int_whisper", "Sweet Whisper", 18800, GiftCategory.INTIMACY, accentColor = RoyalPurple, secondaryColor = NeonPink),
        Gift("int_star", "Twin Stars", 99000, GiftCategory.INTIMACY, isPro = true, accentColor = CyanNeon, secondaryColor = NeonPink, isFullScreenAnimation = true)
    )

    override fun buildSocketEndpoint(roomId: String): String =
        "wss://realtime.anulive.example/v1/rooms/$roomId"

    override suspend fun fetchPackages(): List<CoinPackage> = defaultPackages()

    fun defaultPackages(): List<CoinPackage> = listOf(
        CoinPackage("pk_1", "$1", 1000, 3000, promoTag = "Recharge $1 to receive a $30 gift package"),
        CoinPackage("pk_2", "$4.99", 5500, 1200, promoTag = "Popular"),
        CoinPackage("pk_3", "$19.99", 24000, 6000, promoTag = "+25% Bonus"),
        CoinPackage("pk_4", "$49.99", 65000, 18000, promoTag = "VIP Fast Track"),
        CoinPackage("pk_5", "$99.99", 140000, 45000, promoTag = "Royal Pack")
    )

    override suspend fun purchaseVirtualPack(pack: CoinPackage, currentBalance: Long): Long =
        currentBalance + pack.baseCoins + pack.bonusCoins

    fun initialWallet(): CoinWallet = CoinWallet(
        balance = 2500000L,
        diamonds = 6300L,
        transactions = listOf(
            Transaction("tx1", "Welcome Bonus Package", 50000L, "Today 19:20", "Bonus"),
            Transaction("tx2", "Daily Check-In Reward", 1200L, "Today 14:10", "Reward")
        )
    )

    override suspend fun fetchRankings(): List<Ranking> = defaultRankings()

    fun defaultRankings(): List<Ranking> {
        val list = mutableListOf<Ranking>()
        val topUsers = listOf(users[1], users[5], users[2], users[3], users[4], users[0], users[7], users[6])
        RankingPeriod.entries.forEach { period ->
            RankingCategory.entries.forEach { category ->
                topUsers.forEachIndexed { idx, user ->
                    val multiplier = when (period) {
                        RankingPeriod.DAILY -> 1
                        RankingPeriod.WEEKLY -> 6
                        RankingPeriod.MONTHLY -> 24
                    }
                    val base = (980 - idx * 95) * multiplier
                    list += Ranking(
                        rank = idx + 1,
                        user = user,
                        scoreLabel = "${base}k",
                        category = category,
                        period = period
                    )
                }
            }
        }
        return list
    }

    override suspend fun fetchFamilies(): List<Family> = defaultFamilies()

    fun defaultFamilies(): List<Family> = listOf(
        Family(
            id = "fam_1",
            name = "Royal Addis",
            badgeTag = "ROYAL",
            level = 9,
            rank = 1,
            totalPoints = 942000L,
            leaderName = "jalane",
            members = listOf(
                FamilyMember(users[1], "Leader", 420000),
                FamilyMember(users[3], "Co-Leader", 280000),
                FamilyMember(users[0], "Elder", 142000)
            ),
            chatMessages = listOf(
                RoomChatMessage("fc1", RoomMessageKind.USER_CHAT, "jalane", 7, "Family Ranking Battle starts at 9 PM! Let's defend #1.", LuxuryGoldMid),
                RoomChatMessage("fc2", RoomMessageKind.USER_CHAT, "Dawit K", 5, "Ready with 100k gift power!", CyanNeon)
            )
        ),
        Family(
            id = "fam_2",
            name = "Abyssinia Stars",
            badgeTag = "STAR",
            level = 8,
            rank = 2,
            totalPoints = 786000L,
            leaderName = "Susii Getinet",
            members = listOf(
                FamilyMember(users[2], "Leader", 360000),
                FamilyMember(users[4], "Captain", 215000)
            ),
            chatMessages = listOf(
                RoomChatMessage("fc3", RoomMessageKind.USER_CHAT, "Susii Getinet", 6, "Acoustic party room is open for all family members!", EmeraldBright)
            )
        )
    )

    override suspend fun fetchCpPairs(): List<CP> = defaultCpPairs()

    fun defaultCpPairs(): List<CP> = listOf(
        CP("cp_1", users[0], users[3], cpLevel = 7, cpScore = 88400, giftsExchanged = 142, rank = 1, frameTitle = "Emerald Heart Bond"),
        CP("cp_2", users[1], users[5], cpLevel = 9, cpScore = 164200, giftsExchanged = 310, rank = 2, frameTitle = "Royal Crown Couple")
    )

    override suspend fun fetchMoments(): List<Moment> = defaultMoments()

    fun defaultMoments(): List<Moment> = listOf(
        Moment(
            id = "mom_1",
            author = users[1],
            caption = "Soundcheck before tonight's Addis Midnight Chill live room! Come claim seat #1.",
            musicTitle = "Ethio-Synth Midnight (Live Edit) • jalane",
            mediaRes = R.drawable.img_stream_acoustic_stage,
            likes = 1480,
            isLiked = false,
            shares = 94,
            timeAgo = "12m ago",
            comments = listOf(
                MomentComment("mc1", users[3], "Save a seat for me!", "8m ago"),
                MomentComment("mc2", users[0], "VIP 7 frame looks unreal tonight!", "3m ago")
            )
        ),
        Moment(
            id = "mom_2",
            author = users[2],
            caption = "Coffee & acoustic melodies with the Abyssinia Stars family. Drop your requests!",
            musicTitle = "Velvet Strings • Susii Getinet",
            mediaRes = R.drawable.img_stream_dj_neon,
            likes = 965,
            isLiked = true,
            shares = 61,
            timeAgo = "48m ago",
            comments = listOf(
                MomentComment("mc3", users[4], "Pure magic every single evening.", "20m ago")
            )
        ),
        Moment(
            id = "mom_3",
            author = users[5],
            caption = "Just unlocked VIP 8 Supreme Emerald aura! Dropping Star Whales all night.",
            musicTitle = "Neon Horizon • Beka Beats",
            mediaRes = R.drawable.img_party_vip_banner,
            likes = 2130,
            isLiked = false,
            shares = 175,
            timeAgo = "2h ago",
            comments = emptyList()
        )
    )

    override suspend fun fetchMessages(): List<Message> = defaultMessages()

    fun defaultMessages(): List<Message> = listOf(
        Message(
            id = "msg_1",
            peer = users[1],
            lastMessage = "Are you joining my room for the PK battle?",
            timestamp = "2m",
            unreadCount = 14,
            isOnline = true,
            history = listOf(
                DirectMessage("d1", false, "Hey lili! Thanks for the Lucky Package earlier.", "19:30"),
                DirectMessage("d2", true, "Always supporting! Your voice sounded great.", "19:32"),
                DirectMessage("d3", false, "Are you joining my room for the PK battle?", "19:35")
            )
        ),
        Message(
            id = "msg_2",
            peer = users[2],
            lastMessage = "Sent you an invite to Abyssinia acoustic night",
            timestamp = "19m",
            unreadCount = 12,
            isOnline = true,
            history = listOf(
                DirectMessage("d4", false, "Sent you an invite to Abyssinia acoustic night", "19:15")
            )
        ),
        Message(
            id = "msg_3",
            peer = users[3],
            lastMessage = "Our CP level is almost Lv.8!",
            timestamp = "1h",
            unreadCount = 8,
            isOnline = true,
            history = listOf(
                DirectMessage("d5", false, "Our CP level is almost Lv.8!", "18:40"),
                DirectMessage("d6", true, "Let's send Promise Rings tonight!", "18:42")
            )
        ),
        Message(
            id = "msg_4",
            peer = users[5],
            lastMessage = "Family Ranking Battle starts soon!",
            timestamp = "3h",
            unreadCount = 4,
            isOnline = false,
            history = listOf(
                DirectMessage("d7", false, "Family Ranking Battle starts soon!", "16:20")
            )
        )
    )

    override suspend fun fetchEvents(): List<Event> = defaultEvents()

    fun defaultEvents(): List<Event> = listOf(
        Event(
            id = "ev_1",
            title = "Addis Starlight Carnival",
            description = "Send Festival Drums & Starlight Lanterns to earn exclusive VIP points and coin rebates.",
            countdownLabel = "06h 42m left",
            isUpcoming = false,
            progress = 0.68f,
            rewardLabel = "VIP 4 Trial + 25,000 Coins",
            isJoined = true
        ),
        Event(
            id = "ev_2",
            title = "Family Ranking Battle",
            description = "Top 3 families share a 2,000,000 virtual coin prize pool and golden family crest.",
            countdownLabel = "Starts in 2h",
            isUpcoming = true,
            progress = 0.35f,
            rewardLabel = "Golden Family Crest"
        ),
        Event(
            id = "ev_3",
            title = "Weekend $1 Gift Package",
            description = "Recharge $1 in the Wallet to unlock the $30 Starter Gift Package.",
            countdownLabel = "23h 59m left",
            isUpcoming = false,
            progress = 0.90f,
            rewardLabel = "$30 Virtual Gift Bundle"
        )
    )

    override suspend fun fetchNotifications(): List<Notification> = defaultNotifications()

    fun defaultNotifications(): List<Notification> = listOf(
        Notification("n1", "Gift", "Beka Beats sent you Royal Jewels", "Your charm increased by +100,000!", "3m ago", false),
        Notification("n2", "Ranking", "Royal Addis reached #1 Family", "Congratulations to all 38 family members.", "18m ago", false),
        Notification("n3", "Room Invite", "jalane invited you to seat #1", "Tap to jump straight into Addis Midnight Chill.", "35m ago", false),
        Notification("n4", "VIP", "VIP 4 Royal Prism is 65% unlocked", "Send gifts or recharge to unlock multi-layer glow.", "2h ago", true),
        Notification("n5", "Follower", "Susii Getinet followed you back", "Send a greeting message to say hello.", "5h ago", true)
    )

    override suspend fun submitReport(targetName: String, reason: String): ModerationReport =
        ModerationReport("rep_${System.currentTimeMillis()}", targetName, reason, "Queued for review")

    override suspend fun fetchAdminConfig(): AdminConfig = AdminConfig()
}
