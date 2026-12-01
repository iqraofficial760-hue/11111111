package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ActiveGiftPlay
import com.example.data.model.Game
import com.example.data.model.Room
import com.example.data.model.RoomChatTab
import com.example.data.model.RoomMessageKind
import com.example.data.model.RoomTheme
import com.example.data.model.Seat
import com.example.data.model.SystemBannerEvent
import com.example.data.model.User
import com.example.ui.components.CountryFlagBadge
import com.example.ui.components.FullScreenGiftAnimationOverlay
import com.example.ui.components.SystemAnnouncementBanner
import com.example.ui.components.VIPBadge
import com.example.ui.components.VIPFrame
import com.example.ui.components.formatCount
import com.example.ui.theme.BossRedGold
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LuxuryGoldBright
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldMid
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RoomBorderViolet
import com.example.ui.theme.RoomCardPlum
import com.example.ui.theme.RoomGlassBlack
import com.example.ui.theme.RoomGlassPlum
import com.example.ui.theme.RoomObsidian
import com.example.ui.theme.RoomTextPrimary
import com.example.ui.theme.RoomTextSecondary
import com.example.ui.theme.RoyalPurple

@Composable
fun LiveRoomScreen(
    room: Room,
    allRooms: List<Room>,
    currentUser: User,
    games: List<Game>,
    roomChatTab: RoomChatTab,
    isSidePanelOpen: Boolean,
    activeGiftPlay: ActiveGiftPlay?,
    systemBanner: SystemBannerEvent?,
    onChangeTheme: (RoomTheme) -> Unit,
    onToggleBossMode: () -> Unit,
    onToggleSeat: (Int) -> Unit,
    onToggleMyMic: () -> Unit,
    onSelectChatTab: (RoomChatTab) -> Unit,
    onSendChat: (String) -> Unit,
    onOpenGiftSheet: (String?) -> Unit,
    onOpenGameModal: (Game) -> Unit,
    onToggleSidePanel: (Boolean) -> Unit,
    onSwitchRoom: (String) -> Unit,
    onInspectUser: (User) -> Unit,
    onFollowHost: () -> Unit,
    onShareRoom: () -> Unit,
    onReportRoom: () -> Unit,
    onExitRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onExitRoom)

    var showThemeBar by remember { mutableStateOf(false) }
    var showGamesDrawer by remember { mutableStateOf(false) }
    var chatDraft by remember { mutableStateOf("") }
    val chatScrollState = rememberLazyListState()
    val mySeat = room.seats.firstOrNull { it.occupant?.id == currentUser.id }

    val filteredMessages = remember(room.messages, roomChatTab) {
        if (roomChatTab == RoomChatTab.ALL) room.messages
        else room.messages.filter { it.kind == RoomMessageKind.USER_CHAT }
    }

    LaunchedEffect(filteredMessages.size) {
        if (filteredMessages.isNotEmpty()) {
            chatScrollState.animateScrollToItem(filteredMessages.lastIndex)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RoomObsidian)
    ) {
        // Immersive Customizable Atmospheric Backdrop
        RoomAtmosphericBackdrop(
            theme = room.theme,
            isBossMode = room.isBossMode,
            modifier = Modifier.fillMaxSize()
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            val isCompactHeight = maxHeight < 520.dp
            val hostAvatarSize = if (isCompactHeight) 48.dp else 70.dp
            val seatTouchSize = if (isCompactHeight) 48.dp else 58.dp
            val seatFrameSize = if (isCompactHeight) 44.dp else 54.dp
            val seatEmptySize = if (isCompactHeight) 42.dp else 48.dp
            val sectionSpacing = if (isCompactHeight) 4.dp else 6.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(sectionSpacing)
        ) {
            // Top Area: Host Info + Daily Ranking + Top-Right Controls
            Column(verticalArrangement = Arrangement.spacedBy(sectionSpacing)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { onInspectUser(room.host) },
                        shape = RoundedCornerShape(50),
                        color = RoomGlassPlum,
                        border = BorderStroke(1.dp, if (room.isBossMode) LuxuryGoldBright else RoomBorderViolet),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 4.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            VIPFrame(
                                level = room.host.vipLevel,
                                initials = room.host.initials,
                                startColor = room.host.avatarColorStart,
                                endColor = room.host.avatarColorEnd,
                                size = 40.dp
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = room.host.username,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = RoomTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    VIPBadge(room.host.vipLevel)
                                }
                                Text(
                                    text = "ID:${room.host.uid} • LV.${room.host.level}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = RoomTextSecondary
                                )
                            }
                            Surface(
                                onClick = onFollowHost,
                                shape = RoundedCornerShape(50),
                                color = if (room.host.isFollowing) RoomCardPlum else NeonPink
                            ) {
                                Text(
                                    text = if (room.host.isFollowing) "✓" else "+",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = RoomTextPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = { showThemeBar = !showThemeBar },
                            modifier = Modifier.size(40.dp).testTag("room_theme_button")
                        ) {
                            Icon(Icons.Filled.Palette, contentDescription = "Background", tint = LuxuryGoldBright, modifier = Modifier.size(19.dp))
                        }
                        IconButton(
                            onClick = onReportRoom,
                            modifier = Modifier.size(40.dp).testTag("room_report_button")
                        ) {
                            Icon(Icons.Filled.Flag, contentDescription = stringResource(R.string.action_report), tint = RoomTextSecondary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = onShareRoom,
                            modifier = Modifier.size(40.dp).testTag("room_share_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.action_share), tint = RoomTextPrimary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { onToggleSidePanel(true) },
                            modifier = Modifier.size(40.dp).testTag("room_more_activities_button")
                        ) {
                            Icon(Icons.Filled.Apps, contentDescription = stringResource(R.string.room_more_activities), tint = CyanNeon, modifier = Modifier.size(20.dp))
                        }
                        IconButton(
                            onClick = onExitRoom,
                            modifier = Modifier.size(40.dp).testTag("room_exit_button")
                        ) {
                            Icon(Icons.Filled.PowerSettingsNew, contentDescription = "Exit Room", tint = CrimsonRose, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // Second Header Row: Daily Ranking, Popularity, CP Heart Badge & BOSS Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RoomStatChip(Icons.Filled.EmojiEvents, "Daily #${room.dailyRank}", LuxuryGoldBright)
                        RoomStatChip(Icons.Filled.Whatshot, formatCount(room.popularityScore), NeonPink)
                        RoomStatChip(Icons.Filled.Favorite, "CP Lv.7", CrimsonRose)
                    }

                    Surface(
                        onClick = onToggleBossMode,
                        shape = RoundedCornerShape(50),
                        color = if (room.isBossMode) BossRedGold else RoomGlassPlum,
                        border = BorderStroke(1.dp, if (room.isBossMode) LuxuryGoldBright else RoomBorderViolet),
                        modifier = Modifier.testTag("room_boss_toggle")
                    ) {
                        Text(
                            text = if (room.isBossMode) "BOSS ON" else "BOSS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (room.isBossMode) LuxuryGoldBright else RoomTextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Customizable Room Background Theme Selector
                AnimatedVisibility(visible = showThemeBar) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(RoomTheme.entries) { theme ->
                            val selected = theme == room.theme
                            Surface(
                                onClick = { onChangeTheme(theme) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) RoyalPurple else RoomGlassBlack,
                                border = BorderStroke(1.dp, if (selected) LuxuryGoldBright else RoomBorderViolet)
                            ) {
                                Text(
                                    text = theme.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoomTextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                SystemAnnouncementBanner(banner = systemBanner)
            }

            // Flexible Middle: Host + 8 Seats + Room Chat
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .then(if (isCompactHeight) Modifier.verticalScroll(rememberScrollState()) else Modifier),
                verticalArrangement = Arrangement.spacedBy(sectionSpacing)
            ) {
            // Center Area: Host Seat + 8 Guest Seats (No.1 to No.8)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(sectionSpacing)
            ) {
                // Host Seat
                Surface(
                    onClick = { onInspectUser(room.host) },
                    color = Color.Transparent,
                    modifier = Modifier.testTag("room_host_seat")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        VIPFrame(
                            level = room.host.vipLevel,
                            initials = room.host.initials,
                            startColor = room.host.avatarColorStart,
                            endColor = room.host.avatarColorEnd,
                            size = hostAvatarSize,
                            showBadgePill = true
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.room_host_label),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = RoomObsidian,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(LuxuryGoldBright)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                            Text(room.host.username, style = MaterialTheme.typography.labelMedium, color = RoomTextPrimary)
                            Text("♥ ${formatCount(room.host.charmScore.toInt())}", style = MaterialTheme.typography.labelSmall, color = NeonPink)
                        }
                    }
                }

                // 8 Guest Seats (4x2 Grid)
                Column(verticalArrangement = Arrangement.spacedBy(sectionSpacing)) {
                    room.seats.chunked(4).forEach { rowSeats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rowSeats.forEach { seat ->
                                GuestSeatItem(
                                    seat = seat,
                                    isMe = seat.occupant?.id == currentUser.id,
                                    touchSize = seatTouchSize,
                                    frameSize = seatFrameSize,
                                    emptySize = seatEmptySize,
                                    onClick = { onToggleSeat(seat.number) }
                                )
                            }
                        }
                    }
                }
            }

            // Room Chat (All / Chat tabs) + Game Activity Strip
            Column(
                modifier = if (isCompactHeight) Modifier.fillMaxWidth() else Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Toggleable Games & Recommendations Panel inside room
                AnimatedVisibility(visible = showGamesDrawer) {
                    RoomGamesOverlayPanel(
                        games = games,
                        onSelectGame = onOpenGameModal,
                        onClose = { showGamesDrawer = false }
                    )
                }

                // Chat Filter Tabs (All / Chat)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RoomChatTab.entries.forEach { tab ->
                            val active = tab == roomChatTab
                            Surface(
                                onClick = { onSelectChatTab(tab) },
                                shape = RoundedCornerShape(50),
                                color = if (active) RoyalPurple else RoomGlassBlack,
                                border = BorderStroke(0.8.dp, if (active) CyanNeon else RoomBorderViolet)
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoomTextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = { showGamesDrawer = !showGamesDrawer },
                        shape = RoundedCornerShape(50),
                        color = RoomGlassPlum,
                        border = BorderStroke(1.dp, LuxuryGoldMid),
                        modifier = Modifier.testTag("room_games_toggle_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = LuxuryGoldBright, modifier = Modifier.size(14.dp))
                            Text(stringResource(R.string.room_games_title), style = MaterialTheme.typography.labelSmall, color = LuxuryGoldBright)
                        }
                    }
                }

                // Scrolling Animated Chat Bubbles
                LazyColumn(
                    state = chatScrollState,
                    modifier = if (isCompactHeight) {
                        Modifier.fillMaxWidth().height(110.dp)
                    } else {
                        Modifier.fillMaxWidth().weight(1f)
                    },
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items(filteredMessages, key = { it.id }) { msg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (msg.kind == RoomMessageKind.GIFT_EVENT || msg.kind == RoomMessageKind.GAME_WIN) {
                                msg.highlightColor.copy(alpha = 0.22f)
                            } else {
                                RoomGlassBlack
                            },
                            border = BorderStroke(
                                0.6.dp,
                                if (msg.kind == RoomMessageKind.SYSTEM_ANNOUNCEMENT) LuxuryGoldMid.copy(alpha = 0.6f)
                                else RoomBorderViolet.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (msg.senderVipLevel > 0) {
                                    VIPBadge(level = msg.senderVipLevel)
                                }
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(color = msg.highlightColor, fontWeight = FontWeight.Bold)) {
                                            append("${msg.senderName}: ")
                                        }
                                        withStyle(SpanStyle(color = RoomTextPrimary)) {
                                            append(msg.text)
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
            }

            // Pinned Bottom Controls: Input + Mic + Games + Gift
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RoomGlassBlack,
                        border = BorderStroke(1.dp, RoomBorderViolet),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 14.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                if (chatDraft.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.room_say_something),
                                        color = RoomTextSecondary,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = chatDraft,
                                    onValueChange = { chatDraft = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodySmall.copy(color = RoomTextPrimary),
                                    cursorBrush = SolidColor(CyanNeon),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("room_chat_input")
                                )
                            }
                            IconButton(
                                onClick = {
                                    onSendChat(chatDraft)
                                    chatDraft = ""
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("room_send_chat_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = CyanNeon, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    if (mySeat != null) {
                        Surface(
                            onClick = onToggleMyMic,
                            shape = CircleShape,
                            color = if (mySeat.isMuted) CrimsonRose else EmeraldBright,
                            modifier = Modifier.size(46.dp).testTag("room_mic_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (mySeat.isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                    contentDescription = "Mic",
                                    tint = RoomObsidian
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = { showGamesDrawer = !showGamesDrawer },
                        shape = CircleShape,
                        color = RoomCardPlum,
                        border = BorderStroke(1.dp, CyanNeon),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Casino, contentDescription = "Games", tint = CyanNeon)
                        }
                    }

                    Surface(
                        onClick = { onOpenGiftSheet(room.host.username) },
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.5.dp, LuxuryGoldBright),
                        modifier = Modifier.size(48.dp).testTag("room_gift_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(NeonPink, LuxuryGoldDeep))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = "Send Gift", tint = LuxuryGoldBright)
                        }
                    }
                }
            }
        }

        // Slide-Out Right Side Activity Panel ("More activities")
        AnimatedVisibility(
            visible = isSidePanelOpen,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            SideActivityPanel(
                rooms = allRooms,
                activeRoomId = room.id,
                onSelectRoom = onSwitchRoom,
                onClose = { onToggleSidePanel(false) },
                onExitRoom = onExitRoom
            )
        }

        // Full-Screen Gift Particle & 3D Banner Overlay
        FullScreenGiftAnimationOverlay(play = activeGiftPlay)
    }
}

@Composable
private fun RoomAtmosphericBackdrop(
    theme: RoomTheme,
    isBossMode: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "room_stars")
    val twinkle by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "twinkle"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    if (isBossMode) BossRedGold.copy(alpha = 0.45f) else theme.topColor,
                    theme.midColor,
                    theme.bottomColor
                )
            )
        )
        // Crescent Moon
        drawCircle(color = LuxuryGoldBright.copy(alpha = 0.25f), radius = 48f, center = Offset(w * 0.82f, h * 0.16f))
        drawCircle(color = theme.topColor, radius = 42f, center = Offset(w * 0.85f, h * 0.15f))

        // Hanging decorative lanterns
        listOf(w * 0.16f, w * 0.88f).forEach { lx ->
            drawLine(LuxuryGoldMid.copy(alpha = 0.5f), Offset(lx, 0f), Offset(lx, h * 0.11f), strokeWidth = 2f)
            drawCircle(LuxuryGoldBright.copy(alpha = 0.35f * twinkle), radius = 16f, center = Offset(lx, h * 0.12f))
        }

        // Drifting soft nebula / cloud glows
        drawCircle(
            brush = Brush.radialGradient(listOf(RoyalPurple.copy(alpha = 0.24f), Color.Transparent)),
            radius = w * 0.45f,
            center = Offset(w * 0.2f, h * 0.48f)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(EmeraldBright.copy(alpha = 0.16f), Color.Transparent)),
            radius = w * 0.42f,
            center = Offset(w * 0.8f, h * 0.56f)
        )

        // Twinkling stars
        val stars = listOf(
            Offset(w * 0.28f, h * 0.18f),
            Offset(w * 0.55f, h * 0.12f),
            Offset(w * 0.72f, h * 0.26f),
            Offset(w * 0.12f, h * 0.34f),
            Offset(w * 0.91f, h * 0.38f)
        )
        stars.forEach { st ->
            drawCircle(LuxuryGoldBright.copy(alpha = twinkle), radius = 3.2f, center = st)
        }
    }
}

@Composable
private fun RoomStatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(RoomGlassPlum)
            .border(0.8.dp, RoomBorderViolet, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(12.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = RoomTextPrimary)
    }
}

@Composable
private fun GuestSeatItem(
    seat: Seat,
    isMe: Boolean,
    touchSize: androidx.compose.ui.unit.Dp = 52.dp,
    frameSize: androidx.compose.ui.unit.Dp = 50.dp,
    emptySize: androidx.compose.ui.unit.Dp = 46.dp,
    onClick: () -> Unit
) {
    val occupant = seat.occupant
    val infinite = rememberInfiniteTransition(label = "seat_${seat.number}")
    val speakPulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "speak"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .width(70.dp)
            .testTag("room_seat_${seat.number}")
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = Color.Transparent,
            modifier = Modifier.size(touchSize)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (occupant != null) {
                    Box(modifier = Modifier.scale(if (seat.isSpeaking && !seat.isMuted) speakPulse else 1f)) {
                        VIPFrame(
                            level = occupant.vipLevel,
                            initials = occupant.initials,
                            startColor = occupant.avatarColorStart,
                            endColor = occupant.avatarColorEnd,
                            size = frameSize
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (seat.isMuted) CrimsonRose else EmeraldBright),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (seat.isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = null,
                            tint = RoomObsidian,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(emptySize)
                            .clip(CircleShape)
                            .background(RoomGlassPlum)
                            .border(1.2.dp, LuxuryGoldMid.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Join seat ${seat.number}", tint = LuxuryGoldBright, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Text(
            text = when {
                isMe -> "You ♥${seat.heartCount}"
                occupant != null -> "${occupant.username.substringBefore(" ")} ♥${seat.heartCount}"
                else -> "No.${seat.number}"
            },
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = if (occupant != null) RoomTextPrimary else RoomTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RoomGamesOverlayPanel(
    games: List<Game>,
    onSelectGame: (Game) -> Unit,
    onClose: () -> Unit
) {
    val recentGames = remember(games) { games.filter { it.isRecent } }
    val recommendedGames = remember(games) { games.filter { !it.isRecent } }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = RoomGlassBlack.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, LuxuryGoldMid),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("room_games_panel")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.room_recently_played), style = MaterialTheme.typography.labelLarge, color = LuxuryGoldBright)
                IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Close games", tint = RoomTextSecondary, modifier = Modifier.size(16.dp))
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(recentGames, key = { it.id }) { game ->
                    Surface(
                        onClick = { onSelectGame(game) },
                        shape = RoundedCornerShape(14.dp),
                        color = RoomCardPlum,
                        border = BorderStroke(1.dp, game.accentColor),
                        modifier = Modifier.testTag("game_card_${game.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = game.accentColor, modifier = Modifier.size(16.dp))
                            Text(game.name, style = MaterialTheme.typography.labelMedium, color = RoomTextPrimary)
                        }
                    }
                }
            }

            Text(stringResource(R.string.room_recommendations), style = MaterialTheme.typography.labelLarge, color = CyanNeon)

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
            ) {
                items(recommendedGames, key = { it.id }) { game ->
                    Surface(
                        onClick = { onSelectGame(game) },
                        shape = RoundedCornerShape(12.dp),
                        color = RoomCardPlum,
                        border = BorderStroke(0.8.dp, game.accentColor.copy(alpha = 0.65f)),
                        modifier = Modifier.testTag("game_card_${game.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(game.accentColor, game.secondaryColor))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Casino, contentDescription = game.name, tint = RoomTextPrimary, modifier = Modifier.size(15.dp))
                            }
                            Text(
                                text = game.name,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = RoomTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SideActivityPanel(
    rooms: List<Room>,
    activeRoomId: String,
    onSelectRoom: (String) -> Unit,
    onClose: () -> Unit,
    onExitRoom: () -> Unit
) {
    Surface(
        color = RoomObsidian.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, RoomBorderViolet),
        shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp),
        modifier = Modifier
            .fillMaxHeight()
            .width(235.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("side_activity_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.room_more_activities), style = MaterialTheme.typography.titleMedium, color = LuxuryGoldBright)
                Row {
                    IconButton(onClick = onExitRoom, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Filled.PowerSettingsNew, contentDescription = "Exit", tint = CrimsonRose, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(34.dp).testTag("close_side_panel_button")) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = RoomTextPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(rooms, key = { "side_${it.id}" }) { item ->
                    val isCurrent = item.id == activeRoomId
                    Surface(
                        onClick = { onSelectRoom(item.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = RoomCardPlum,
                        border = BorderStroke(1.dp, if (isCurrent) EmeraldBright else RoomBorderViolet),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = item.coverImageRes),
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp)
                            )
                            Column(
                                modifier = Modifier.padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(item.title, style = MaterialTheme.typography.labelLarge, color = RoomTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        CountryFlagBadge(item.host.countryCode)
                                        Text(item.host.username, style = MaterialTheme.typography.labelSmall, color = RoomTextSecondary)
                                    }
                                    Text("${formatCount(item.viewerCount)}", style = MaterialTheme.typography.labelSmall, color = CyanNeon)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
