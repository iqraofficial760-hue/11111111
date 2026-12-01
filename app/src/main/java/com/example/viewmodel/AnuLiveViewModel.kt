package com.example.viewmodel

import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.MockAnuLiveRepository
import com.example.data.firebase.FirestoreAnuLiveRepository
import com.example.data.firebase.FirestoreFamilyRecord
import com.example.data.model.ActiveGiftPlay
import com.example.data.model.AdminConfig
import com.example.data.model.AppRoute
import com.example.data.model.BottomTab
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
import com.example.data.model.HomeFeedFilter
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
import com.example.data.model.RoomChatTab
import com.example.data.model.RoomMessageKind
import com.example.data.model.RoomTheme
import com.example.data.model.Seat
import com.example.data.model.SystemBannerEvent
import com.example.data.model.Transaction
import com.example.data.model.User
import com.example.data.model.VIP
import com.example.data.model.VipLevelUpNotice
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LuxuryGoldMid
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RoyalPurple
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class AnuLiveUiState(
    val selectedBottomTab: BottomTab = BottomTab.HOME,
    val routeStack: List<AppRoute> = listOf(AppRoute.MAIN_TABS),
    val homeFeedFilter: HomeFeedFilter = HomeFeedFilter.POPULAR,
    val homeCategoryTab: HomeCategoryTab = HomeCategoryTab.POPULAR,
    val heroSlides: List<HeroSlide> = emptyList(),
    val currentUser: User,
    val allUsers: List<User> = emptyList(),
    val wallet: CoinWallet,
    val vipCatalog: List<VIP> = emptyList(),
    val rooms: List<Room> = emptyList(),
    val activeRoomId: String? = null,
    val roomChatTab: RoomChatTab = RoomChatTab.ALL,
    val isSideActivityPanelOpen: Boolean = false,
    val isGiftSheetOpen: Boolean = false,
    val selectedGiftCategory: GiftCategory = GiftCategory.GIFT,
    val selectedGiftId: String? = null,
    val giftQuantity: Int = 1,
    val giftTargetName: String? = null,
    val activeGiftPlay: ActiveGiftPlay? = null,
    val systemBanner: SystemBannerEvent? = null,
    val isRechargeSheetOpen: Boolean = false,
    val coinPackages: List<CoinPackage> = emptyList(),
    val gifts: List<Gift> = emptyList(),
    val games: List<Game> = emptyList(),
    val activeGameModal: Game? = null,
    val lastGameResultText: String? = null,
    val rankings: List<Ranking> = emptyList(),
    val selectedRankingPeriod: RankingPeriod = RankingPeriod.DAILY,
    val selectedRankingCategory: RankingCategory = RankingCategory.HOST,
    val families: List<Family> = emptyList(),
    val selectedFamilyId: String? = null,
    val cpPairs: List<CP> = emptyList(),
    val moments: List<Moment> = emptyList(),
    val activeMomentCommentsId: String? = null,
    val events: List<Event> = emptyList(),
    val messages: List<Message> = emptyList(),
    val activeMessageThreadId: String? = null,
    val messageSearchQuery: String = "",
    val notifications: List<Notification> = emptyList(),
    val searchQuery: String = "",
    val inspectedUser: User? = null,
    val isEditProfileOpen: Boolean = false,
    val vipLevelUpNotice: VipLevelUpNotice? = null,
    val adminConfig: AdminConfig = AdminConfig(),
    val moderationReports: List<ModerationReport> = emptyList(),
    val cloudSyncError: String? = null,
    val toastMessage: String? = null
) {
    val currentRoute: AppRoute get() = routeStack.lastOrNull() ?: AppRoute.MAIN_TABS
    val activeRoom: Room? get() = rooms.find { it.id == activeRoomId }
    val selectedGift: Gift? get() = gifts.find { it.id == selectedGiftId } ?: gifts.firstOrNull { it.category == selectedGiftCategory }
    val activeMessageThread: Message? get() = messages.find { it.id == activeMessageThreadId }
    val activeMomentForComments: Moment? get() = moments.find { it.id == activeMomentCommentsId }
    val totalUnreadMessages: Int get() = messages.sumOf { it.unreadCount }
    val totalUnreadNotifications: Int get() = notifications.count { !it.isRead }
    val selectedFamily: Family? get() = families.find { it.id == selectedFamilyId } ?: families.firstOrNull()

    val filteredRooms: List<Room>
        get() {
            val base = when (homeFeedFilter) {
                HomeFeedFilter.MINE -> rooms.filter { it.host.isFollowing || it.host.id == currentUser.id }
                HomeFeedFilter.POPULAR -> rooms
            }
            return when (homeCategoryTab) {
                HomeCategoryTab.POPULAR -> base
                HomeCategoryTab.GAME -> base.filter { it.category == HomeCategoryTab.GAME }.ifEmpty { base }
                HomeCategoryTab.VIDEO_MUSIC -> base.filter { it.category == HomeCategoryTab.VIDEO_MUSIC }.ifEmpty { base }
            }
        }
}

class AnuLiveViewModel(
    private val repository: MockAnuLiveRepository = MockAnuLiveRepository(),
    private val currentUserId: String? = null,
    private val authDisplayName: String? = null,
    private val firestoreRepo: FirestoreAnuLiveRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<AnuLiveUiState> = _uiState.asStateFlow()

    private var seq = 100L
    private val bannedWords = listOf("spam", "scam", "fraud")

    private var firestoreSyncJobs: MutableList<Job> = mutableListOf()
    private var activeRoomMessagesJob: Job? = null
    private var activeThreadEntriesJob: Job? = null
    private var activeFamilyMessagesJob: Job? = null
    private var cachedFirestoreFamilies: List<FirestoreFamilyRecord> = emptyList()

    init {
        viewModelScope.launch {
            val loadedRooms = repository.fetchLiveRooms()
            val loadedGifts = repository.fetchGifts()
            val loadedGames = repository.fetchGames()
            val loadedPacks = repository.fetchPackages()
            val loadedRankings = repository.fetchRankings()
            val loadedFamilies = repository.fetchFamilies()
            val loadedCp = repository.fetchCpPairs()
            val loadedMoments = repository.fetchMoments()
            val loadedMessages = repository.fetchMessages()
            val loadedEvents = repository.fetchEvents()
            val loadedNotifs = repository.fetchNotifications()
            val adminCfg = repository.fetchAdminConfig()

            _uiState.update { state ->
                state.copy(
                    rooms = loadedRooms,
                    gifts = loadedGifts,
                    selectedGiftId = loadedGifts.firstOrNull()?.id,
                    games = loadedGames,
                    coinPackages = loadedPacks,
                    rankings = loadedRankings,
                    families = loadedFamilies,
                    selectedFamilyId = loadedFamilies.firstOrNull()?.id,
                    cpPairs = loadedCp,
                    moments = loadedMoments,
                    messages = loadedMessages,
                    events = loadedEvents,
                    notifications = loadedNotifs,
                    adminConfig = adminCfg
                )
            }

            if (firestoreRepo != null && !currentUserId.isNullOrBlank()) {
                bootstrapAndObserveFirestore(currentUserId, firestoreRepo)
            }
        }
    }

    private fun <T> collectFirestoreStream(
        label: String,
        flow: Flow<T>,
        onData: (T) -> Unit
    ): Job {
        return viewModelScope.launch {
            flow
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing $label", rootError)
                    _uiState.update { it.copy(cloudSyncError = rootError.message ?: "Cloud sync unavailable") }
                }
                .collect { data ->
                    onData(data)
                }
        }
    }

    private suspend fun bootstrapAndObserveFirestore(
        uid: String,
        repo: FirestoreAnuLiveRepository
    ) {
        val initial = _uiState.value
        val ensureResult = repo.ensureUserProfile(initial.currentUser, initial.wallet, authDisplayName)
        if (ensureResult.isFailure) {
            _uiState.update {
                it.copy(cloudSyncError = ensureResult.exceptionOrNull()?.message)
            }
        }

        firestoreSyncJobs += collectFirestoreStream("userProfile", repo.observeUserProfile(uid)) { profile ->
            if (profile != null) {
                _uiState.update { state ->
                    val updatedUser = state.currentUser.copy(
                        uid = profile.uid.ifEmpty { state.currentUser.uid },
                        username = profile.username.ifEmpty { state.currentUser.username },
                        initials = profile.initials.ifEmpty { state.currentUser.initials },
                        countryCode = profile.countryCode.ifEmpty { state.currentUser.countryCode },
                        countryName = profile.countryName.ifEmpty { state.currentUser.countryName },
                        bio = profile.bio,
                        level = profile.level.toInt().coerceIn(1, 200),
                        vipLevel = profile.vipLevel.toInt().coerceIn(0, 8),
                        followersCount = profile.followersCount.toInt().coerceAtLeast(0),
                        followingCount = profile.followingCount.toInt().coerceAtLeast(0),
                        receivedGifts = profile.receivedGifts.coerceAtLeast(0L),
                        sentGifts = profile.sentGifts.coerceAtLeast(0L),
                        charmScore = profile.charmScore.coerceAtLeast(0L),
                        familyName = profile.familyName ?: state.currentUser.familyName,
                        cpPartnerName = profile.cpPartnerName ?: state.currentUser.cpPartnerName
                    )
                    state.copy(
                        currentUser = updatedUser,
                        wallet = state.wallet.copy(
                            balance = profile.coinBalance.coerceAtLeast(0L),
                            diamonds = profile.diamonds.coerceAtLeast(0L)
                        ),
                        cloudSyncError = null
                    )
                }
            }
        }

        firestoreSyncJobs += collectFirestoreStream("transactions", repo.observeTransactions(uid)) { cloudTxs ->
            if (cloudTxs.isNotEmpty()) {
                val mapped = cloudTxs.map { tx ->
                    Transaction(
                        id = tx.id.ifEmpty { "tx_${tx.hashCode()}" },
                        title = tx.title,
                        amountDelta = tx.amountDelta,
                        timestamp = tx.timestampLabel,
                        type = tx.type
                    )
                }
                _uiState.update { state ->
                    val existingIds = mapped.map { it.id }.toSet()
                    val defaults = repository.initialWallet().transactions.filter { it.id !in existingIds }
                    state.copy(wallet = state.wallet.copy(transactions = (mapped + defaults).take(30)))
                }
            }
        }

        firestoreSyncJobs += collectFirestoreStream("follows", repo.observeFollows(uid)) { follows ->
            val followedIds = follows.map { it.targetUserId }.toSet()
            _uiState.update { state ->
                fun applyFollow(u: User): User = u.copy(isFollowing = u.id in followedIds)
                state.copy(
                    rooms = state.rooms.map { r ->
                        r.copy(
                            host = applyFollow(r.host),
                            seats = r.seats.map { s -> s.copy(occupant = s.occupant?.let(::applyFollow)) }
                        )
                    },
                    moments = state.moments.map { m -> m.copy(author = applyFollow(m.author)) },
                    rankings = state.rankings.map { rk -> rk.copy(user = applyFollow(rk.user)) },
                    inspectedUser = state.inspectedUser?.let(::applyFollow)
                )
            }
        }

        firestoreSyncJobs += collectFirestoreStream("reports", repo.observeReports(uid)) { reports ->
            if (reports.isNotEmpty()) {
                _uiState.update { state ->
                    state.copy(
                        moderationReports = reports.map {
                            ModerationReport(
                                id = it.id,
                                targetName = it.targetName,
                                reason = it.reason,
                                status = it.status
                            )
                        }
                    )
                }
            }
        }

        firestoreSyncJobs += collectFirestoreStream("settings", repo.observeModerationSettings(uid)) { cfg ->
            if (cfg != null) {
                _uiState.update { state ->
                    state.copy(
                        adminConfig = state.adminConfig.copy(
                            bannedWordsFilterEnabled = cfg.bannedWordsFilterEnabled,
                            autoMuteSpamEnabled = cfg.autoMuteSpamEnabled,
                            roomLockEnabled = cfg.roomLockEnabled
                        )
                    )
                }
            }
        }

        firestoreSyncJobs += collectFirestoreStream("joinedEvents", repo.observeJoinedEvents(uid)) { joinedList ->
            if (joinedList.isNotEmpty()) {
                val byId = joinedList.associateBy { it.eventId }
                _uiState.update { state ->
                    state.copy(
                        events = state.events.map { ev ->
                            val remote = byId[ev.id]
                            if (remote != null) {
                                ev.copy(
                                    isJoined = remote.joined,
                                    progress = remote.progress.toFloat().coerceIn(0f, 1f)
                                )
                            } else ev
                        }
                    )
                }
            }
        }

        firestoreSyncJobs += collectFirestoreStream("directMessages", repo.observeDirectMessageThreads(uid)) { threads ->
            if (threads.isNotEmpty()) {
                val byId = threads.associateBy { it.id }
                _uiState.update { state ->
                    val updatedExisting = state.messages.map { m ->
                        val remote = byId[m.id]
                        if (remote != null) {
                            m.copy(
                                lastMessage = remote.lastMessage,
                                unreadCount = remote.unreadCount.toInt().coerceAtLeast(0)
                            )
                        } else m
                    }
                    val existingIds = updatedExisting.map { it.id }.toSet()
                    val additional = threads.filter { it.id !in existingIds }.map { remote ->
                        val peer = state.allUsers.firstOrNull { it.id == remote.peerId }
                            ?: state.currentUser.copy(
                                id = remote.peerId,
                                username = remote.peerUsername,
                                initials = remote.peerUsername.take(2).uppercase()
                            )
                        Message(
                            id = remote.id,
                            peer = peer,
                            lastMessage = remote.lastMessage,
                            timestamp = "Synced",
                            unreadCount = remote.unreadCount.toInt().coerceAtLeast(0),
                            isOnline = true,
                            history = emptyList()
                        )
                    }
                    state.copy(messages = additional + updatedExisting)
                }
            }
        }

        firestoreSyncJobs += collectFirestoreStream("roomStates", repo.observeRoomStates(uid)) { states ->
            if (states.isNotEmpty()) {
                val byRoom = states.associateBy { it.roomId }
                _uiState.update { state ->
                    state.copy(
                        rooms = state.rooms.map { room ->
                            val remote = byRoom[room.id]
                            if (remote != null) {
                                val resolvedTheme = RoomTheme.entries.firstOrNull { it.name == remote.themeName }
                                    ?: room.theme
                                room.copy(theme = resolvedTheme, isBossMode = remote.bossMode)
                            } else room
                        }
                    )
                }
            }
        }

        firestoreSyncJobs += collectFirestoreStream("families", repo.observeFamilies(uid)) { cloudFamilies ->
            cachedFirestoreFamilies = cloudFamilies
            if (cloudFamilies.isNotEmpty()) {
                _uiState.update { state ->
                    val me = state.currentUser
                    val mappedCloud = cloudFamilies.map { rec ->
                        val existing = state.families.firstOrNull { it.id == rec.id }
                        Family(
                            id = rec.id,
                            name = rec.name,
                            badgeTag = rec.badgeTag,
                            level = rec.level.toInt().coerceAtLeast(1),
                            rank = existing?.rank ?: (state.families.size + 1),
                            totalPoints = rec.totalPoints,
                            leaderName = rec.leaderName,
                            members = existing?.members ?: listOf(FamilyMember(me, "Leader", rec.totalPoints)),
                            chatMessages = existing?.chatMessages ?: emptyList()
                        )
                    }
                    val cloudIds = mappedCloud.map { it.id }.toSet()
                    val defaults = repository.defaultFamilies().filter { it.id !in cloudIds }
                    state.copy(families = mappedCloud + defaults)
                }
            }
        }
    }

    fun cancelRealtimeListeners() {
        firestoreSyncJobs.forEach { it.cancel() }
        firestoreSyncJobs.clear()
        activeRoomMessagesJob?.cancel()
        activeRoomMessagesJob = null
        activeThreadEntriesJob?.cancel()
        activeThreadEntriesJob = null
        activeFamilyMessagesJob?.cancel()
        activeFamilyMessagesJob = null
    }

    override fun onCleared() {
        super.onCleared()
        cancelRealtimeListeners()
    }

    private fun createInitialState(): AnuLiveUiState {
        val currentUser = repository.users.first()
        val initialRooms = repository.defaultLiveRooms()
        val initialGifts = repository.defaultGifts()
        val initialFamilies = repository.defaultFamilies()
        return AnuLiveUiState(
            currentUser = currentUser,
            allUsers = repository.users,
            wallet = repository.initialWallet(),
            vipCatalog = repository.vipCatalog,
            heroSlides = repository.heroSlides,
            rooms = initialRooms,
            gifts = initialGifts,
            selectedGiftId = initialGifts.firstOrNull()?.id,
            games = repository.defaultGames(),
            coinPackages = repository.defaultPackages(),
            rankings = repository.defaultRankings(),
            families = initialFamilies,
            selectedFamilyId = initialFamilies.firstOrNull()?.id,
            cpPairs = repository.defaultCpPairs(),
            moments = repository.defaultMoments(),
            messages = repository.defaultMessages(),
            events = repository.defaultEvents(),
            notifications = repository.defaultNotifications(),
            adminConfig = AdminConfig()
        )
    }

    // Navigation
    fun selectBottomTab(tab: BottomTab) {
        _uiState.update {
            it.copy(
                selectedBottomTab = tab,
                routeStack = listOf(AppRoute.MAIN_TABS),
                activeMessageThreadId = null
            )
        }
    }

    fun navigateTo(route: AppRoute) {
        _uiState.update { state ->
            if (state.currentRoute == route) state
            else state.copy(routeStack = state.routeStack + route)
        }
    }

    fun navigateBack() {
        _uiState.update { state ->
            when {
                state.activeMessageThreadId != null -> state.copy(activeMessageThreadId = null)
                state.isSideActivityPanelOpen -> state.copy(isSideActivityPanelOpen = false)
                state.routeStack.size > 1 -> {
                    val popped = state.routeStack.dropLast(1)
                    state.copy(
                        routeStack = popped,
                        activeRoomId = if (popped.lastOrNull() == AppRoute.LIVE_ROOM) state.activeRoomId else null
                    )
                }
                state.selectedBottomTab != BottomTab.HOME -> state.copy(selectedBottomTab = BottomTab.HOME)
                else -> state
            }
        }
    }

    // Home Controls
    fun setHomeFeedFilter(filter: HomeFeedFilter) {
        _uiState.update { it.copy(homeFeedFilter = filter) }
    }

    fun setHomeCategoryTab(tab: HomeCategoryTab) {
        _uiState.update { it.copy(homeCategoryTab = tab) }
    }

    // Room Entry & Controls
    fun openRoom(roomId: String) {
        val user = _uiState.value.currentUser
        val joinId = "join_${++seq}"
        val joinText = "${user.username} enters the room"
        _uiState.update { state ->
            val updatedRooms = state.rooms.map { room ->
                if (room.id == roomId) {
                    val joinMsg = RoomChatMessage(
                        id = joinId,
                        kind = RoomMessageKind.JOIN_EVENT,
                        senderName = user.username,
                        senderVipLevel = user.vipLevel,
                        text = joinText,
                        highlightColor = CyanNeon
                    )
                    room.copy(messages = (room.messages + joinMsg).takeLast(40))
                } else room
            }
            val nextStack = if (state.routeStack.lastOrNull() == AppRoute.LIVE_ROOM) {
                state.routeStack
            } else {
                state.routeStack + AppRoute.LIVE_ROOM
            }
            state.copy(
                rooms = updatedRooms,
                activeRoomId = roomId,
                isSideActivityPanelOpen = false,
                routeStack = nextStack
            )
        }

        val uid = currentUserId
        val repo = firestoreRepo
        if (repo != null && !uid.isNullOrBlank()) {
            activeRoomMessagesJob?.cancel()
            activeRoomMessagesJob = collectFirestoreStream("roomMessages:$roomId", repo.observeRoomMessages(uid, roomId)) { cloudMsgs ->
                if (cloudMsgs.isNotEmpty()) {
                    _uiState.update { state ->
                        val mapped = cloudMsgs.map { entry ->
                            val kind = RoomMessageKind.entries.firstOrNull { it.name == entry.kind } ?: RoomMessageKind.USER_CHAT
                            RoomChatMessage(
                                id = entry.id.ifEmpty { "rc_${entry.hashCode()}" },
                                kind = kind,
                                senderName = entry.senderName,
                                senderVipLevel = entry.senderVipLevel.toInt(),
                                text = entry.text,
                                highlightColor = when (kind) {
                                    RoomMessageKind.GIFT_EVENT -> LuxuryGoldMid
                                    RoomMessageKind.GAME_WIN -> EmeraldBright
                                    else -> CyanNeon
                                }
                            )
                        }
                        state.copy(
                            rooms = state.rooms.map { r ->
                                if (r.id == roomId) {
                                    val cloudIds = mapped.map { it.id }.toSet()
                                    val baseMsgs = repository.defaultLiveRooms()
                                        .firstOrNull { it.id == roomId }?.messages
                                        ?.filter { it.id !in cloudIds }
                                        ?: emptyList()
                                    r.copy(messages = (baseMsgs + mapped).takeLast(40))
                                } else r
                            }
                        )
                    }
                }
            }
        }
    }

    fun changeRoomTheme(theme: RoomTheme) {
        val roomId = _uiState.value.activeRoomId ?: return
        var currentBossMode = false
        _uiState.update { state ->
            state.copy(
                rooms = state.rooms.map { r ->
                    if (r.id == roomId) {
                        currentBossMode = r.isBossMode
                        r.copy(theme = theme)
                    } else r
                }
            )
        }
        showToast("Room theme: ${theme.title}")
        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repo.saveRoomState(roomId, theme.name, currentBossMode)
            }
        }
    }

    fun toggleBossMode() {
        val roomId = _uiState.value.activeRoomId ?: return
        var enabled = false
        var activeTheme = RoomTheme.ROYAL_VELVET
        _uiState.update { state ->
            val updated = state.rooms.map { r ->
                if (r.id == roomId) {
                    enabled = !r.isBossMode
                    activeTheme = r.theme
                    val notice = RoomChatMessage(
                        id = "boss_${++seq}",
                        kind = RoomMessageKind.SYSTEM_ANNOUNCEMENT,
                        senderName = "BOSS",
                        text = if (enabled) "BOSS MODE activated! Room energy boosted." else "BOSS MODE turned off.",
                        highlightColor = LuxuryGoldMid
                    )
                    r.copy(isBossMode = enabled, messages = (r.messages + notice).takeLast(40))
                } else r
            }
            state.copy(rooms = updated)
        }
        if (enabled) {
            emitSystemBanner("BOSS MODE ACTIVE", "Room aura upgraded to Royal Boss tier", LuxuryGoldMid)
        }
        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repo.saveRoomState(roomId, activeTheme.name, enabled)
            }
        }
    }

    fun setRoomChatTab(tab: RoomChatTab) {
        _uiState.update { it.copy(roomChatTab = tab) }
    }

    fun toggleSideActivityPanel(open: Boolean) {
        _uiState.update { it.copy(isSideActivityPanelOpen = open) }
    }

    fun toggleSeat(seatNumber: Int) {
        val roomId = _uiState.value.activeRoomId ?: return
        val me = _uiState.value.currentUser
        _uiState.update { state ->
            val updatedRooms = state.rooms.map { room ->
                if (room.id != roomId) return@map room
                val currentSelfIdx = room.seats.indexOfFirst { it.occupant?.id == me.id }
                val targetSeat = room.seats.firstOrNull { it.number == seatNumber } ?: return@map room

                when {
                    targetSeat.occupant?.id == me.id -> {
                        val nextSeats = room.seats.map {
                            if (it.number == seatNumber) Seat(number = seatNumber) else it
                        }
                        room.copy(seats = nextSeats)
                    }
                    !targetSeat.isOccupied -> {
                        val nextSeats = room.seats.map { s ->
                            when {
                                currentSelfIdx >= 0 && s.number == room.seats[currentSelfIdx].number -> Seat(number = s.number)
                                s.number == seatNumber -> Seat(
                                    number = seatNumber,
                                    occupant = me,
                                    isMuted = false,
                                    isSpeaking = true,
                                    heartCount = 12
                                )
                                else -> s
                            }
                        }
                        val seatMsg = RoomChatMessage(
                            id = "seat_${++seq}",
                            kind = RoomMessageKind.JOIN_EVENT,
                            senderName = me.username,
                            senderVipLevel = me.vipLevel,
                            text = "${me.username} took Seat No.$seatNumber",
                            highlightColor = EmeraldBright
                        )
                        room.copy(seats = nextSeats, messages = (room.messages + seatMsg).takeLast(40))
                    }
                    else -> {
                        return@map room
                    }
                }
            }
            val tappedOccupant = state.activeRoom?.seats?.firstOrNull { it.number == seatNumber }?.occupant
            val nextInspected = if (tappedOccupant != null && tappedOccupant.id != me.id) tappedOccupant else state.inspectedUser
            state.copy(rooms = updatedRooms, inspectedUser = nextInspected)
        }
    }

    fun toggleMySeatMic() {
        val roomId = _uiState.value.activeRoomId ?: return
        val meId = _uiState.value.currentUser.id
        _uiState.update { state ->
            state.copy(
                rooms = state.rooms.map { room ->
                    if (room.id != roomId) room
                    else room.copy(
                        seats = room.seats.map { s ->
                            if (s.occupant?.id == meId) {
                                val nextMuted = !s.isMuted
                                s.copy(isMuted = nextMuted, isSpeaking = !nextMuted)
                            } else s
                        }
                    )
                }
            )
        }
    }

    fun sendRoomChat(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val state = _uiState.value
        val roomId = state.activeRoomId ?: return
        val filteredText = if (state.adminConfig.bannedWordsFilterEnabled) {
            var clean = text
            bannedWords.forEach { word ->
                clean = clean.replace(word, "***", ignoreCase = true)
            }
            clean
        } else text

        val me = state.currentUser
        val msgId = "rc_${++seq}"
        val msg = RoomChatMessage(
            id = msgId,
            kind = RoomMessageKind.USER_CHAT,
            senderName = me.username,
            senderVipLevel = me.vipLevel,
            text = filteredText,
            highlightColor = CyanNeon
        )
        _uiState.update { s ->
            s.copy(
                rooms = s.rooms.map { r ->
                    if (r.id == roomId) r.copy(messages = (r.messages + msg).takeLast(40)) else r
                }
            )
        }

        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repo.addRoomMessage(
                    roomId = roomId,
                    msgId = msgId,
                    kind = RoomMessageKind.USER_CHAT.name,
                    senderName = me.username,
                    senderVipLevel = me.vipLevel,
                    text = filteredText
                )
            }
        }
    }

    // Gift System
    fun openGiftSheet(targetName: String? = null) {
        val defaultTarget = targetName ?: _uiState.value.activeRoom?.host?.username ?: "Host"
        _uiState.update {
            it.copy(
                isGiftSheetOpen = true,
                giftTargetName = defaultTarget
            )
        }
    }

    fun closeGiftSheet() {
        _uiState.update { it.copy(isGiftSheetOpen = false) }
    }

    fun selectGiftCategory(category: GiftCategory) {
        val firstInCat = _uiState.value.gifts.firstOrNull { it.category == category }
        _uiState.update {
            it.copy(
                selectedGiftCategory = category,
                selectedGiftId = firstInCat?.id ?: it.selectedGiftId
            )
        }
    }

    fun selectGift(giftId: String) {
        _uiState.update { it.copy(selectedGiftId = giftId) }
    }

    fun setGiftQuantity(qty: Int) {
        _uiState.update { it.copy(giftQuantity = qty) }
    }

    fun sendSelectedGift() {
        val state = _uiState.value
        val gift = state.selectedGift ?: return
        val qty = state.giftQuantity.coerceAtLeast(1)
        val totalCost = gift.priceCoins * qty

        if (state.wallet.balance < totalCost) {
            _uiState.update {
                it.copy(
                    isGiftSheetOpen = false,
                    isRechargeSheetOpen = true,
                    toastMessage = "Insufficient coins for ${gift.name}. Please recharge."
                )
            }
            scheduleToastClear()
            return
        }

        val sender = state.currentUser
        val receiver = state.giftTargetName ?: state.activeRoom?.host?.username ?: "Host"
        val playId = ++seq
        val txId = "tx_$playId"
        val txTitle = "Sent ${gift.name} x$qty to $receiver"
        val tx = Transaction(
            id = txId,
            title = txTitle,
            amountDelta = -totalCost,
            timestamp = "Just now",
            type = "Gift"
        )
        val nextBalance = state.wallet.balance - totalCost
        val nextSentGifts = state.currentUser.sentGifts + totalCost
        val giftMsgText = "sent ${gift.name} x$qty ($totalCost coins) to $receiver!"
        val activeRoomId = state.activeRoomId

        _uiState.update { s ->
            val updatedRooms = s.rooms.map { room ->
                if (room.id == s.activeRoomId) {
                    val giftMsg = RoomChatMessage(
                        id = "gift_msg_$playId",
                        kind = RoomMessageKind.GIFT_EVENT,
                        senderName = sender.username,
                        senderVipLevel = sender.vipLevel,
                        text = giftMsgText,
                        highlightColor = LuxuryGoldMid
                    )
                    room.copy(
                        popularityScore = room.popularityScore + (totalCost / 10).toInt().coerceAtLeast(10),
                        host = room.host.copy(
                            receivedGifts = room.host.receivedGifts + totalCost,
                            charmScore = room.host.charmScore + (totalCost / 5)
                        ),
                        seats = room.seats.map { seat ->
                            if (seat.occupant?.username == receiver) {
                                seat.copy(heartCount = seat.heartCount + qty * 5)
                            } else seat
                        },
                        messages = (room.messages + giftMsg).takeLast(40)
                    )
                } else room
            }

            s.copy(
                rooms = updatedRooms,
                isGiftSheetOpen = false,
                wallet = s.wallet.copy(
                    balance = nextBalance,
                    transactions = (listOf(tx) + s.wallet.transactions).take(20)
                ),
                currentUser = s.currentUser.copy(sentGifts = nextSentGifts),
                activeGiftPlay = ActiveGiftPlay(
                    id = playId,
                    gift = gift,
                    quantity = qty,
                    sender = sender,
                    receiverName = receiver
                )
            )
        }

        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repo.updateWalletAndStats(coinBalance = nextBalance, sentGifts = nextSentGifts)
                repo.recordTransaction(txId, txTitle, -totalCost, "Gift", "Just now")
                if (activeRoomId != null) {
                    repo.addRoomMessage(
                        roomId = activeRoomId,
                        msgId = "gift_msg_$playId",
                        kind = RoomMessageKind.GIFT_EVENT.name,
                        senderName = sender.username,
                        senderVipLevel = sender.vipLevel,
                        text = giftMsgText
                    )
                }
            }
        }

        if (gift.isFullScreenAnimation || totalCost >= 50000) {
            emitSystemBanner(
                "${sender.username} → $receiver",
                "Sent ${gift.name} x$qty • $totalCost Coins!",
                gift.accentColor
            )
        }

        viewModelScope.launch {
            delay(if (gift.isFullScreenAnimation) 3200L else 2200L)
            _uiState.update { s ->
                if (s.activeGiftPlay?.id == playId) s.copy(activeGiftPlay = null) else s
            }
        }
    }

    // Recharge & Virtual Coin System
    fun openRechargeSheet() {
        _uiState.update { it.copy(isRechargeSheetOpen = true) }
    }

    fun closeRechargeSheet() {
        _uiState.update { it.copy(isRechargeSheetOpen = false) }
    }

    fun purchaseCoinPackage(pack: CoinPackage, paymentLabel: String) {
        val added = pack.baseCoins + pack.bonusCoins
        val txId = "tx_${++seq}"
        val txTitle = "Recharged ${pack.priceUsd} ($paymentLabel)"
        val tx = Transaction(
            id = txId,
            title = txTitle,
            amountDelta = added,
            timestamp = "Just now",
            type = "Recharge"
        )
        val nextBalance = _uiState.value.wallet.balance + added
        _uiState.update { s ->
            s.copy(
                isRechargeSheetOpen = false,
                wallet = s.wallet.copy(
                    balance = nextBalance,
                    transactions = (listOf(tx) + s.wallet.transactions).take(20)
                )
            )
        }
        showToast("Demo Recharge Confirmed: +$added Coins")

        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repo.updateWalletAndStats(coinBalance = nextBalance)
                repo.recordTransaction(txId, txTitle, added, "Recharge", "Just now")
            }
        }
    }

    // Virtual Games inside Room (Virtual Coins Only)
    fun openGameModal(game: Game) {
        _uiState.update { it.copy(activeGameModal = game, lastGameResultText = null) }
    }

    fun closeGameModal() {
        _uiState.update { it.copy(activeGameModal = null, lastGameResultText = null) }
    }

    fun playVirtualGame(game: Game, entryCoins: Long) {
        val state = _uiState.value
        if (state.wallet.balance < entryCoins) {
            _uiState.update {
                it.copy(
                    activeGameModal = null,
                    isRechargeSheetOpen = true,
                    toastMessage = "Not enough virtual coins. Recharge to play."
                )
            }
            scheduleToastClear()
            return
        }

        val won = Random.nextBoolean()
        val reward = if (won) entryCoins * Random.nextInt(2, 5) else 0L
        val netDelta = reward - entryCoins
        val resultMsg = if (won) {
            "Congrats! You won $reward virtual coins in ${game.name}!"
        } else {
            "Nice try in ${game.name}! Spin again with virtual coins."
        }

        val txId = "tx_${++seq}"
        val txTitle = "${game.name} (Virtual Fun)"
        val tx = Transaction(
            id = txId,
            title = txTitle,
            amountDelta = netDelta,
            timestamp = "Just now",
            type = "Game"
        )
        val nextBalance = (state.wallet.balance + netDelta).coerceAtLeast(0L)
        val activeRoomId = state.activeRoomId

        _uiState.update { s ->
            val updatedRooms = if (won && s.activeRoomId != null) {
                s.rooms.map { r ->
                    if (r.id == s.activeRoomId) {
                        val winMsg = RoomChatMessage(
                            id = "win_${++seq}",
                            kind = RoomMessageKind.GAME_WIN,
                            senderName = s.currentUser.username,
                            senderVipLevel = s.currentUser.vipLevel,
                            text = "won $reward virtual coins in ${game.name}!",
                            highlightColor = EmeraldBright
                        )
                        r.copy(messages = (r.messages + winMsg).takeLast(40))
                    } else r
                }
            } else s.rooms

            s.copy(
                rooms = updatedRooms,
                wallet = s.wallet.copy(
                    balance = nextBalance,
                    transactions = (listOf(tx) + s.wallet.transactions).take(20)
                ),
                lastGameResultText = resultMsg
            )
        }

        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repo.updateWalletAndStats(coinBalance = nextBalance)
                repo.recordTransaction(txId, txTitle, netDelta, "Game", "Just now")
                if (won && activeRoomId != null) {
                    repo.addRoomMessage(
                        roomId = activeRoomId,
                        msgId = "win_${++seq}",
                        kind = RoomMessageKind.GAME_WIN.name,
                        senderName = state.currentUser.username,
                        senderVipLevel = state.currentUser.vipLevel,
                        text = "won $reward virtual coins in ${game.name}!"
                    )
                }
            }
        }

        if (won) {
            emitSystemBanner(
                "${_uiState.value.currentUser.username} Won in ${game.name}!",
                "+$reward virtual coins",
                EmeraldBright
            )
        }
    }

    // VIP 1–8 Selection & Level Up Animation
    fun selectOrUpgradeVip(targetLevel: Int) {
        if (targetLevel == 9) {
            showToast("VIP 9 Mythic Tier is Coming Soon!")
            return
        }
        val clamped = targetLevel.coerceIn(0, 8)
        val current = _uiState.value.currentUser.vipLevel
        _uiState.update { state ->
            val updatedUser = state.currentUser.copy(vipLevel = clamped)
            val updatedRooms = state.rooms.map { room ->
                room.copy(
                    seats = room.seats.map { seat ->
                        if (seat.occupant?.id == updatedUser.id) seat.copy(occupant = updatedUser) else seat
                    }
                )
            }
            state.copy(
                currentUser = updatedUser,
                rooms = updatedRooms,
                vipLevelUpNotice = if (clamped != current) VipLevelUpNotice(current, clamped) else null
            )
        }

        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repo.updateWalletAndStats(vipLevel = clamped)
            }
        }
    }

    fun dismissVipLevelUp() {
        _uiState.update { it.copy(vipLevelUpNotice = null) }
    }

    // Ranking, Family, CP, Moments, Events, Messages, Notifications, Search
    fun setRankingPeriod(period: RankingPeriod) {
        _uiState.update { it.copy(selectedRankingPeriod = period) }
    }

    fun setRankingCategory(category: RankingCategory) {
        _uiState.update { it.copy(selectedRankingCategory = category) }
    }

    fun selectFamily(familyId: String) {
        _uiState.update { it.copy(selectedFamilyId = familyId) }
        val uid = currentUserId
        val repo = firestoreRepo
        val cloudFamily = cachedFirestoreFamilies.firstOrNull { it.id == familyId }
        if (repo != null && !uid.isNullOrBlank() && cloudFamily != null) {
            activeFamilyMessagesJob?.cancel()
            activeFamilyMessagesJob = collectFirestoreStream(
                "familyMessages:$familyId",
                repo.observeFamilyMessages(uid, familyId)
            ) { entries ->
                if (entries.isNotEmpty()) {
                    _uiState.update { state ->
                        state.copy(
                            families = state.families.map { f ->
                                if (f.id == familyId) {
                                    f.copy(
                                        chatMessages = entries.map { e ->
                                            val kind = if (e.kind == RoomMessageKind.SYSTEM_ANNOUNCEMENT.name) {
                                                RoomMessageKind.SYSTEM_ANNOUNCEMENT
                                            } else RoomMessageKind.USER_CHAT
                                            RoomChatMessage(
                                                id = e.id.ifEmpty { "fc_${e.hashCode()}" },
                                                kind = kind,
                                                senderName = e.senderName,
                                                senderVipLevel = e.senderVipLevel.toInt(),
                                                text = e.text,
                                                highlightColor = if (kind == RoomMessageKind.SYSTEM_ANNOUNCEMENT) LuxuryGoldMid else CyanNeon
                                            )
                                        }
                                    )
                                } else f
                            }
                        )
                    }
                }
            }
        }
    }

    fun createFamily(name: String, badgeTag: String) {
        val cleanName = name.trim().take(40)
        if (cleanName.isEmpty()) return
        val cleanBadge = badgeTag.trim().uppercase().take(6).ifEmpty { "ANU" }
        val me = _uiState.value.currentUser
        val famId = "fam_${System.currentTimeMillis()}_${++seq}"
        val newFamily = Family(
            id = famId,
            name = cleanName,
            badgeTag = cleanBadge,
            level = 1,
            rank = _uiState.value.families.size + 1,
            totalPoints = 1000L,
            leaderName = me.username,
            members = listOf(FamilyMember(me, "Leader", 1000L)),
            chatMessages = listOf(
                RoomChatMessage("fc_${++seq}", RoomMessageKind.SYSTEM_ANNOUNCEMENT, "System", 0, "$cleanName family created!", LuxuryGoldMid)
            )
        )
        _uiState.update {
            it.copy(
                families = listOf(newFamily) + it.families,
                selectedFamilyId = newFamily.id,
                currentUser = it.currentUser.copy(familyName = cleanName)
            )
        }
        showToast("Family '$cleanName' created!")

        val repo = firestoreRepo
        val uid = currentUserId
        if (repo != null && !uid.isNullOrBlank()) {
            viewModelScope.launch {
                val created = repo.createFamily(famId, cleanName, cleanBadge, me.username)
                if (created.isSuccess) {
                    repo.updateWalletAndStats(familyName = cleanName)
                    repo.sendFamilyMessage(
                        familyId = famId,
                        msgId = "fc_${++seq}",
                        memberUids = listOf(uid),
                        senderName = "System",
                        senderVipLevel = 0,
                        text = "$cleanName family created!",
                        kind = RoomMessageKind.SYSTEM_ANNOUNCEMENT.name
                    )
                }
            }
        }
    }

    fun sendFamilyChat(text: String) {
        val clean = text.trim()
        val famId = _uiState.value.selectedFamilyId ?: return
        if (clean.isEmpty()) return
        val me = _uiState.value.currentUser
        val msgId = "fc_${++seq}"
        val msg = RoomChatMessage(msgId, RoomMessageKind.USER_CHAT, me.username, me.vipLevel, clean, CyanNeon)
        _uiState.update { s ->
            s.copy(
                families = s.families.map { f ->
                    if (f.id == famId) f.copy(chatMessages = f.chatMessages + msg) else f
                }
            )
        }

        val repo = firestoreRepo
        val uid = currentUserId
        val cloudFamily = cachedFirestoreFamilies.firstOrNull { it.id == famId }
        if (repo != null && !uid.isNullOrBlank() && cloudFamily != null) {
            viewModelScope.launch {
                repo.sendFamilyMessage(
                    familyId = famId,
                    msgId = msgId,
                    memberUids = cloudFamily.memberUids,
                    senderName = me.username,
                    senderVipLevel = me.vipLevel,
                    text = clean
                )
            }
        }
    }

    fun sendCpHeartGift() {
        val cost = 520L
        if (_uiState.value.wallet.balance < cost) {
            openRechargeSheet()
            return
        }
        val nextBalance = _uiState.value.wallet.balance - cost
        val txId = "tx_${++seq}"
        val tx = Transaction(txId, "Sent CP Heart (+520 CP Score)", -cost, "Just now", "CP")
        _uiState.update { s ->
            s.copy(
                wallet = s.wallet.copy(
                    balance = nextBalance,
                    transactions = (listOf(tx) + s.wallet.transactions).take(20)
                ),
                cpPairs = s.cpPairs.mapIndexed { index, cp ->
                    if (index == 0) cp.copy(cpScore = cp.cpScore + 520, giftsExchanged = cp.giftsExchanged + 1) else cp
                }
            )
        }
        showToast("Sent CP Heart (+520 CP Score)")

        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repo.updateWalletAndStats(coinBalance = nextBalance)
                repo.recordTransaction(txId, "Sent CP Heart (+520 CP Score)", -cost, "CP", "Just now")
            }
        }
    }

    fun toggleMomentLike(momentId: String) {
        _uiState.update { s ->
            s.copy(
                moments = s.moments.map { m ->
                    if (m.id == momentId) {
                        val next = !m.isLiked
                        m.copy(isLiked = next, likes = if (next) m.likes + 1 else (m.likes - 1).coerceAtLeast(0))
                    } else m
                }
            )
        }
    }

    fun openMomentComments(momentId: String?) {
        _uiState.update { it.copy(activeMomentCommentsId = momentId) }
    }

    fun addMomentComment(text: String) {
        val clean = text.trim()
        val momentId = _uiState.value.activeMomentCommentsId ?: return
        if (clean.isEmpty()) return
        val me = _uiState.value.currentUser
        val comment = MomentComment("mc_${++seq}", me, clean, "Just now")
        _uiState.update { s ->
            s.copy(
                moments = s.moments.map { m ->
                    if (m.id == momentId) m.copy(comments = m.comments + comment) else m
                }
            )
        }
    }

    fun shareMoment(momentId: String) {
        _uiState.update { s ->
            s.copy(
                moments = s.moments.map { m ->
                    if (m.id == momentId) m.copy(shares = m.shares + 1) else m
                }
            )
        }
        showToast("Moment link shared!")
    }

    fun joinEvent(eventId: String) {
        var nextProgress = 0.15f
        _uiState.update { s ->
            s.copy(
                events = s.events.map { ev ->
                    if (ev.id == eventId) {
                        nextProgress = (ev.progress + 0.15f).coerceAtMost(1f)
                        ev.copy(isJoined = true, progress = nextProgress)
                    } else ev
                }
            )
        }
        showToast("Joined event!")

        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repo.saveJoinedEvent(eventId, joined = true, progress = nextProgress)
            }
        }
    }

    fun updateMessageSearch(query: String) {
        _uiState.update { it.copy(messageSearchQuery = query) }
    }

    fun openMessageThread(threadId: String?) {
        _uiState.update { s ->
            if (threadId == null) s.copy(activeMessageThreadId = null)
            else s.copy(
                activeMessageThreadId = threadId,
                messages = s.messages.map { m -> if (m.id == threadId) m.copy(unreadCount = 0) else m }
            )
        }

        val uid = currentUserId
        val repo = firestoreRepo
        if (threadId == null) {
            activeThreadEntriesJob?.cancel()
            activeThreadEntriesJob = null
        } else if (repo != null && !uid.isNullOrBlank()) {
            activeThreadEntriesJob?.cancel()
            activeThreadEntriesJob = collectFirestoreStream(
                "dmEntries:$threadId",
                repo.observeDirectMessageEntries(uid, threadId)
            ) { entries ->
                if (entries.isNotEmpty()) {
                    _uiState.update { state ->
                        val mapped = entries.map { e ->
                            DirectMessage(
                                id = e.id.ifEmpty { "dm_${e.hashCode()}" },
                                fromMe = e.fromMe,
                                text = e.text,
                                timestamp = e.timestampLabel
                            )
                        }
                        state.copy(
                            messages = state.messages.map { m ->
                                if (m.id == threadId) {
                                    val cloudIds = mapped.map { it.id }.toSet()
                                    val defaults = repository.defaultMessages()
                                        .firstOrNull { it.id == threadId }?.history
                                        ?.filter { it.id !in cloudIds }
                                        ?: emptyList()
                                    m.copy(history = defaults + mapped)
                                } else m
                            }
                        )
                    }
                }
            }
        }
    }

    fun openMessageWithUser(user: User) {
        val existing = _uiState.value.messages.firstOrNull { it.peer.id == user.id }
        if (existing != null) {
            _uiState.update {
                it.copy(
                    inspectedUser = null,
                    selectedBottomTab = BottomTab.MESSAGE,
                    routeStack = listOf(AppRoute.MAIN_TABS)
                )
            }
            openMessageThread(existing.id)
        } else {
            val newThreadId = "msg_${user.id}"
            val newThread = Message(
                id = newThreadId,
                peer = user,
                lastMessage = "Say hi to ${user.username}",
                timestamp = "Now",
                unreadCount = 0,
                isOnline = true,
                history = emptyList()
            )
            _uiState.update {
                it.copy(
                    inspectedUser = null,
                    selectedBottomTab = BottomTab.MESSAGE,
                    routeStack = listOf(AppRoute.MAIN_TABS),
                    messages = listOf(newThread) + it.messages
                )
            }
            openMessageThread(newThreadId)
        }
    }

    fun sendDirectMessage(rawText: String) {
        val text = rawText.trim()
        val thread = _uiState.value.activeMessageThread ?: return
        if (text.isEmpty()) return
        val entryId = "dm_${System.currentTimeMillis()}_${++seq}"
        val dm = DirectMessage(entryId, true, text, "Now")
        _uiState.update { s ->
            s.copy(
                messages = s.messages.map { m ->
                    if (m.id == thread.id) {
                        m.copy(lastMessage = text, timestamp = "Now", history = m.history + dm)
                    } else m
                }
            )
        }

        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repo.saveDirectMessage(
                    threadId = thread.id,
                    peerId = thread.peer.id,
                    peerUsername = thread.peer.username,
                    entryId = entryId,
                    text = text,
                    timestampLabel = "Now"
                )
            }
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { s ->
            s.copy(notifications = s.notifications.map { it.copy(isRead = true) })
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    // Profile Inspection, Follow, Edit & Moderation
    fun inspectUser(user: User?) {
        _uiState.update { it.copy(inspectedUser = user) }
    }

    fun toggleFollowUser(targetUserId: String) {
        var nowFollowing = false
        var targetName = targetUserId
        var nextFollowingCount = _uiState.value.currentUser.followingCount
        _uiState.update { s ->
            var delta = 0
            fun updateU(u: User): User {
                if (u.id != targetUserId) return u
                val next = !u.isFollowing
                nowFollowing = next
                targetName = u.username
                if (delta == 0) delta = if (next) 1 else -1
                return u.copy(
                    isFollowing = next,
                    followersCount = (u.followersCount + if (next) 1 else -1).coerceAtLeast(0)
                )
            }

            val updatedRooms = s.rooms.map { r ->
                r.copy(
                    host = updateU(r.host),
                    seats = r.seats.map { seat ->
                        seat.copy(occupant = seat.occupant?.let(::updateU))
                    }
                )
            }
            val updatedInspected = s.inspectedUser?.let(::updateU)
            nextFollowingCount = (s.currentUser.followingCount + delta).coerceAtLeast(0)
            s.copy(
                rooms = updatedRooms,
                inspectedUser = updatedInspected,
                moments = s.moments.map { m -> m.copy(author = updateU(m.author)) },
                rankings = s.rankings.map { rk -> rk.copy(user = updateU(rk.user)) },
                currentUser = s.currentUser.copy(followingCount = nextFollowingCount)
            )
        }

        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                if (nowFollowing) {
                    repo.setFollow(targetUserId, targetName)
                } else {
                    repo.removeFollow(targetUserId)
                }
                repo.updateWalletAndStats(followingCount = nextFollowingCount)
            }
        }
    }

    fun openEditProfile(open: Boolean) {
        _uiState.update { it.copy(isEditProfileOpen = open) }
    }

    fun saveProfileEdits(username: String, bio: String, countryCode: String) {
        val cleanName = username.trim().take(30).ifEmpty { _uiState.value.currentUser.username }
        val cleanInitials = cleanName.take(2).uppercase().ifEmpty { "AN" }
        val cleanBio = bio.trim().take(200)
        val countryName = when (countryCode) {
            "ET" -> "Ethiopia"
            "EG" -> "Egypt"
            "AE" -> "The UAE"
            "SA" -> "Saudi Arabia"
            else -> "Global"
        }
        _uiState.update { s ->
            s.copy(
                isEditProfileOpen = false,
                currentUser = s.currentUser.copy(
                    username = cleanName,
                    initials = cleanInitials,
                    bio = cleanBio,
                    countryCode = countryCode,
                    countryName = countryName
                )
            )
        }
        showToast("Profile updated!")

        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repo.updateProfile(cleanName, cleanInitials, cleanBio, countryCode, countryName)
            }
        }
    }

    fun reportTarget(targetName: String, reason: String) {
        val reportId = "rep_${System.currentTimeMillis()}_${++seq}"
        val report = ModerationReport(reportId, targetName, reason, "Submitted")
        _uiState.update { s ->
            s.copy(moderationReports = listOf(report) + s.moderationReports)
        }
        showToast("Reported $targetName for review")

        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repo.submitReport(reportId, targetName, reason)
            }
        }
    }

    fun kickUserFromSeat(userId: String) {
        val roomId = _uiState.value.activeRoomId ?: return
        _uiState.update { s ->
            s.copy(
                inspectedUser = null,
                rooms = s.rooms.map { r ->
                    if (r.id == roomId) {
                        r.copy(
                            seats = r.seats.map { seat ->
                                if (seat.occupant?.id == userId) Seat(number = seat.number) else seat
                            }
                        )
                    } else r
                }
            )
        }
        showToast("Removed user from seat")
    }

    fun updateAdminConfig(
        bannedWords: Boolean = _uiState.value.adminConfig.bannedWordsFilterEnabled,
        autoMute: Boolean = _uiState.value.adminConfig.autoMuteSpamEnabled,
        roomLock: Boolean = _uiState.value.adminConfig.roomLockEnabled
    ) {
        _uiState.update {
            it.copy(
                adminConfig = it.adminConfig.copy(
                    bannedWordsFilterEnabled = bannedWords,
                    autoMuteSpamEnabled = autoMute,
                    roomLockEnabled = roomLock
                )
            )
        }

        val repo = firestoreRepo
        if (repo != null && !currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repo.saveModerationSettings(bannedWords, autoMute, roomLock)
            }
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
        scheduleToastClear()
    }

    fun dismissToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun scheduleToastClear() {
        val msg = _uiState.value.toastMessage ?: return
        viewModelScope.launch {
            delay(2200L)
            _uiState.update { s -> if (s.toastMessage == msg) s.copy(toastMessage = null) else s }
        }
    }

    private fun emitSystemBanner(title: String, subtitle: String, color: Color) {
        val id = ++seq
        _uiState.update {
            it.copy(systemBanner = SystemBannerEvent(id, title, subtitle, color))
        }
        viewModelScope.launch {
            delay(2800L)
            _uiState.update { s -> if (s.systemBanner?.id == id) s.copy(systemBanner = null) else s }
        }
    }

    private companion object {
        const val TAG = "AnuLiveVM"
    }
}
