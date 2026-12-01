package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.FirestoreAnuLiveRepository
import com.example.data.model.AppRoute
import com.example.data.model.BottomTab
import com.example.ui.auth.signOutWithCleanup
import com.example.ui.components.AnuMainBottomNav
import com.example.ui.components.GiftBottomSheet
import com.example.ui.components.GlobalSearchScreen
import com.example.ui.components.NotificationCenterScreen
import com.example.ui.components.RechargeBottomSheet
import com.example.ui.components.UserProfileDetailSheet
import com.example.ui.components.VIPLevelUpAnimation
import com.example.ui.components.VirtualGameModal
import com.example.ui.screens.AdminModerationScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CpSpaceScreen
import com.example.ui.screens.EventsCenterScreen
import com.example.ui.screens.FamilyHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveRoomScreen
import com.example.ui.screens.MeCenterScreen
import com.example.ui.screens.MessageHubScreen
import com.example.ui.screens.MomentsFeedScreen
import com.example.ui.screens.RankingScreen
import com.example.ui.screens.VipCenterScreen
import com.example.ui.theme.AnuLiveTheme
import com.example.ui.theme.HomeCanvasLight
import com.example.ui.theme.HomeCardWhite
import com.example.ui.theme.InkDark
import com.example.ui.theme.LuxuryGoldBright
import com.example.ui.theme.RoomDarkPurple
import com.example.ui.theme.RoomTextPrimary
import com.example.viewmodel.AnuLiveViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        setContent {
            AnuLiveTheme {
                AnuLiveAuthGate()
            }
        }
    }
}

@Composable
fun AnuLiveAuthGate(
    auth: FirebaseAuth? = null
) {
    val context = LocalContext.current
    val resolvedAuth = remember(auth, context) {
        auth ?: run {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            FirebaseAuth.getInstance()
        }
    }
    var currentUser by remember(resolvedAuth) { mutableStateOf(resolvedAuth.currentUser) }

    DisposableEffect(resolvedAuth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        resolvedAuth.addAuthStateListener(listener)
        onDispose { resolvedAuth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = resolvedAuth.currentUser }
        )
    } else {
        key(user.uid) {
            AuthenticatedAnuLiveRoot(
                currentUserId = user.uid,
                authDisplayName = user.displayName,
                auth = resolvedAuth
            )
        }
    }
}

@Composable
fun AuthenticatedAnuLiveRoot(
    currentUserId: String,
    authDisplayName: String?,
    auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: AnuLiveViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AnuLiveViewModel(
                    currentUserId = currentUserId,
                    authDisplayName = authDisplayName,
                    firestoreRepo = FirestoreAnuLiveRepository(db, auth)
                )
            }
        }
    )

    AnuLiveRootApp(
        viewModel = viewModel,
        onSignOut = {
            signOutWithCleanup(
                credentialManager = credentialManager,
                scope = scope,
                onBeforeSignOut = { viewModel.cancelRealtimeListeners() },
                auth = auth
            )
        }
    )
}

@Composable
fun AnuLiveRootApp(
    viewModel: AnuLiveViewModel = viewModel(),
    onSignOut: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.currentRoute != AppRoute.MAIN_TABS || uiState.selectedBottomTab != BottomTab.HOME) {
        BackHandler {
            viewModel.navigateBack()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val currentRoute = uiState.currentRoute
        if (currentRoute == AppRoute.MAIN_TABS) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = HomeCanvasLight,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    AnuMainBottomNav(
                        selectedTab = uiState.selectedBottomTab,
                        unreadMessages = uiState.totalUnreadMessages,
                        onSelectTab = viewModel::selectBottomTab
                    )
                }
            ) { innerPadding ->
                AnimatedContent(
                    targetState = uiState.selectedBottomTab,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                    },
                    label = "main_tab_transition",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) { tab ->
                    when (tab) {
                        BottomTab.HOME -> HomeScreen(
                            uiState = uiState,
                            onSelectFeedFilter = viewModel::setHomeFeedFilter,
                            onSelectCategoryTab = viewModel::setHomeCategoryTab,
                            onOpenSearch = { viewModel.navigateTo(AppRoute.SEARCH) },
                            onOpenNotifications = { viewModel.navigateTo(AppRoute.NOTIFICATIONS) },
                            onNavigate = viewModel::navigateTo,
                            onOpenRoom = viewModel::openRoom,
                            onOpenRecharge = viewModel::openRechargeSheet
                        )
                        BottomTab.MESSAGE -> MessageHubScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateMessageSearch,
                            onOpenThread = viewModel::openMessageThread,
                            onCloseThread = { viewModel.openMessageThread(null) },
                            onSendDirectMessage = viewModel::sendDirectMessage
                        )
                        BottomTab.ME -> MeCenterScreen(
                            uiState = uiState,
                            onOpenRecharge = viewModel::openRechargeSheet,
                            onOpenEditProfile = { viewModel.openEditProfile(true) },
                            onSaveProfile = viewModel::saveProfileEdits,
                            onDismissEditProfile = { viewModel.openEditProfile(false) },
                            onNavigate = viewModel::navigateTo,
                            onSignOut = onSignOut
                        )
                    }
                }
            }
        } else {
            AnimatedContent(
                targetState = currentRoute,
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                },
                label = "sub_route_transition",
                modifier = Modifier.fillMaxSize()
            ) { route ->
                when (route) {
                    AppRoute.LIVE_ROOM -> {
                        val room = uiState.activeRoom ?: uiState.rooms.firstOrNull()
                        if (room != null) {
                            LiveRoomScreen(
                                room = room,
                                allRooms = uiState.rooms,
                                currentUser = uiState.currentUser,
                                games = uiState.games,
                                roomChatTab = uiState.roomChatTab,
                                isSidePanelOpen = uiState.isSideActivityPanelOpen,
                                activeGiftPlay = uiState.activeGiftPlay,
                                systemBanner = uiState.systemBanner,
                                onChangeTheme = viewModel::changeRoomTheme,
                                onToggleBossMode = viewModel::toggleBossMode,
                                onToggleSeat = viewModel::toggleSeat,
                                onToggleMyMic = viewModel::toggleMySeatMic,
                                onSelectChatTab = viewModel::setRoomChatTab,
                                onSendChat = viewModel::sendRoomChat,
                                onOpenGiftSheet = viewModel::openGiftSheet,
                                onOpenGameModal = viewModel::openGameModal,
                                onToggleSidePanel = viewModel::toggleSideActivityPanel,
                                onSwitchRoom = viewModel::openRoom,
                                onInspectUser = viewModel::inspectUser,
                                onFollowHost = { viewModel.toggleFollowUser(room.host.id) },
                                onShareRoom = { viewModel.showToast("Shared ${room.title} room link!") },
                                onReportRoom = { viewModel.reportTarget(room.host.username, "Room conduct review") },
                                onExitRoom = viewModel::navigateBack
                            )
                        }
                    }
                    AppRoute.RANKING -> RankingScreen(
                        rankings = uiState.rankings,
                        selectedPeriod = uiState.selectedRankingPeriod,
                        selectedCategory = uiState.selectedRankingCategory,
                        onSelectPeriod = viewModel::setRankingPeriod,
                        onSelectCategory = viewModel::setRankingCategory,
                        onInspectUser = viewModel::inspectUser,
                        onBack = viewModel::navigateBack
                    )
                    AppRoute.CP_SPACE -> CpSpaceScreen(
                        cpPairs = uiState.cpPairs,
                        onSendCpHeart = viewModel::sendCpHeartGift,
                        onInspectUser = viewModel::inspectUser,
                        onBack = viewModel::navigateBack
                    )
                    AppRoute.FAMILY_HUB -> FamilyHubScreen(
                        families = uiState.families,
                        selectedFamily = uiState.selectedFamily,
                        onSelectFamily = viewModel::selectFamily,
                        onCreateFamily = viewModel::createFamily,
                        onSendFamilyChat = viewModel::sendFamilyChat,
                        onInspectUser = viewModel::inspectUser,
                        onBack = viewModel::navigateBack
                    )
                    AppRoute.MOMENTS_FEED -> MomentsFeedScreen(
                        moments = uiState.moments,
                        activeCommentMoment = uiState.activeMomentForComments,
                        onToggleLike = viewModel::toggleMomentLike,
                        onOpenComments = viewModel::openMomentComments,
                        onAddComment = viewModel::addMomentComment,
                        onShareMoment = viewModel::shareMoment,
                        onToggleFollow = viewModel::toggleFollowUser,
                        onInspectUser = viewModel::inspectUser,
                        onBack = viewModel::navigateBack
                    )
                    AppRoute.EVENTS_CENTER -> EventsCenterScreen(
                        events = uiState.events,
                        onJoinEvent = viewModel::joinEvent,
                        onBack = viewModel::navigateBack
                    )
                    AppRoute.VIP_CENTER -> VipCenterScreen(
                        currentUser = uiState.currentUser,
                        vipCatalog = uiState.vipCatalog,
                        onSelectVipLevel = viewModel::selectOrUpgradeVip,
                        onBack = viewModel::navigateBack
                    )
                    AppRoute.SEARCH -> GlobalSearchScreen(
                        query = uiState.searchQuery,
                        rooms = uiState.rooms,
                        users = uiState.allUsers,
                        families = uiState.families,
                        games = uiState.games,
                        moments = uiState.moments,
                        onQueryChange = viewModel::updateSearchQuery,
                        onOpenRoom = viewModel::openRoom,
                        onInspectUser = viewModel::inspectUser,
                        onOpenFamily = { viewModel.navigateTo(AppRoute.FAMILY_HUB) },
                        onOpenMoments = { viewModel.navigateTo(AppRoute.MOMENTS_FEED) },
                        onBack = viewModel::navigateBack
                    )
                    AppRoute.NOTIFICATIONS -> NotificationCenterScreen(
                        notifications = uiState.notifications,
                        onMarkAllRead = viewModel::markAllNotificationsRead,
                        onBack = viewModel::navigateBack
                    )
                    AppRoute.ADMIN_MODERATION -> AdminModerationScreen(
                        uiState = uiState,
                        onUpdateConfig = { banned, autoMute, lock ->
                            viewModel.updateAdminConfig(banned, autoMute, lock)
                        },
                        onBack = viewModel::navigateBack
                    )
                    AppRoute.MAIN_TABS -> Unit
                }
            }
        }

        // Gift Bottom Sheet
        if (uiState.isGiftSheetOpen) {
            GiftBottomSheet(
                targetName = uiState.giftTargetName ?: uiState.activeRoom?.host?.username ?: "Host",
                coinBalance = uiState.wallet.balance,
                gifts = uiState.gifts,
                selectedCategory = uiState.selectedGiftCategory,
                selectedGiftId = uiState.selectedGiftId,
                quantity = uiState.giftQuantity,
                onSelectCategory = viewModel::selectGiftCategory,
                onSelectGift = viewModel::selectGift,
                onSelectQuantity = viewModel::setGiftQuantity,
                onOpenRecharge = {
                    viewModel.closeGiftSheet()
                    viewModel.openRechargeSheet()
                },
                onSendGift = viewModel::sendSelectedGift,
                onDismiss = viewModel::closeGiftSheet
            )
        }

        // Recharge & Wallet Bottom Sheet
        if (uiState.isRechargeSheetOpen) {
            RechargeBottomSheet(
                coinBalance = uiState.wallet.balance,
                packages = uiState.coinPackages,
                transactions = uiState.wallet.transactions,
                onPurchasePackage = viewModel::purchaseCoinPackage,
                onDismiss = viewModel::closeRechargeSheet
            )
        }

        // Virtual Mini-Game Modal
        val activeGame = uiState.activeGameModal
        if (activeGame != null) {
            VirtualGameModal(
                game = activeGame,
                coinBalance = uiState.wallet.balance,
                lastResultText = uiState.lastGameResultText,
                onPlay = { entryCoins -> viewModel.playVirtualGame(activeGame, entryCoins) },
                onDismiss = viewModel::closeGameModal
            )
        }

        // User Profile Detail Sheet
        val inspected = uiState.inspectedUser
        if (inspected != null) {
            val isOnSeatInActiveRoom = uiState.activeRoom?.seats?.any { it.occupant?.id == inspected.id } == true
            UserProfileDetailSheet(
                user = inspected,
                canModerateSeat = isOnSeatInActiveRoom && inspected.id != uiState.currentUser.id,
                onToggleFollow = { viewModel.toggleFollowUser(inspected.id) },
                onMessage = { viewModel.openMessageWithUser(inspected) },
                onGift = {
                    viewModel.inspectUser(null)
                    viewModel.openGiftSheet(inspected.username)
                },
                onKickFromSeat = { viewModel.kickUserFromSeat(inspected.id) },
                onReport = {
                    viewModel.reportTarget(inspected.username, "User behavior review")
                    viewModel.inspectUser(null)
                },
                onDismiss = { viewModel.inspectUser(null) }
            )
        }

        // VIP Level-Up Celebration Overlay
        val levelUp = uiState.vipLevelUpNotice
        if (levelUp != null) {
            VIPLevelUpAnimation(
                fromLevel = levelUp.fromLevel,
                toLevel = levelUp.toLevel,
                initials = uiState.currentUser.initials,
                onDismiss = viewModel::dismissVipLevelUp
            )
        }

        // Top Floating Toast Banner
        AnimatedVisibility(
            visible = uiState.toastMessage != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 20.dp, end = 20.dp)
        ) {
            val toast = uiState.toastMessage
            if (toast != null) {
                Surface(
                    onClick = viewModel::dismissToast,
                    shape = RoundedCornerShape(50),
                    color = if (currentRoute == AppRoute.LIVE_ROOM) RoomDarkPurple else HomeCardWhite,
                    border = BorderStroke(1.2.dp, LuxuryGoldBright),
                    shadowElevation = 8.dp
                ) {
                    Text(
                        text = toast,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (currentRoute == AppRoute.LIVE_ROOM) RoomTextPrimary else InkDark,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
