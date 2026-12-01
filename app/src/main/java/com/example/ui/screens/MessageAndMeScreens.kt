package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppRoute
import com.example.data.model.Message
import com.example.ui.components.CountryFlagBadge
import com.example.ui.components.VIPBadge
import com.example.ui.components.VIPFrame
import com.example.ui.components.formatCoins
import com.example.ui.components.formatCount
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DeepPurpleAccent
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.HomeCanvasLight
import com.example.ui.theme.HomeCardWhite
import com.example.ui.theme.HomeHeaderYellowTop
import com.example.ui.theme.HomeSubtleBorder
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSoft
import com.example.ui.theme.LuxuryGoldBright
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldMid
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RoomCardPlum
import com.example.ui.theme.RoomDarkPurple
import com.example.ui.theme.RoomObsidian
import com.example.ui.theme.RoomTextPrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TealNavActive
import com.example.viewmodel.AnuLiveUiState

@Composable
fun MessageHubScreen(
    uiState: AnuLiveUiState,
    onSearchChange: (String) -> Unit,
    onOpenThread: (String) -> Unit,
    onCloseThread: () -> Unit,
    onSendDirectMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeThread = uiState.activeMessageThread
    if (activeThread != null) {
        BackHandler(onBack = onCloseThread)
        DirectChatThreadView(
            thread = activeThread,
            onSend = onSendDirectMessage,
            onBack = onCloseThread
        )
        return
    }

    val filtered = remember(uiState.messages, uiState.messageSearchQuery) {
        val q = uiState.messageSearchQuery.trim()
        if (q.isEmpty()) uiState.messages
        else uiState.messages.filter {
            it.peer.username.contains(q, true) || it.lastMessage.contains(q, true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeCanvasLight)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HomeCardWhite)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Messages", style = MaterialTheme.typography.headlineSmall, color = InkDark)
            if (uiState.totalUnreadMessages > 0) {
                Text(
                    text = "${uiState.totalUnreadMessages} unread",
                    style = MaterialTheme.typography.labelMedium,
                    color = HomeCardWhite,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(CrimsonRose)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        OutlinedTextField(
            value = uiState.messageSearchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search chats...", color = InkSoft) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = RoyalPurple) },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalPurple,
                unfocusedBorderColor = HomeSubtleBorder,
                focusedContainerColor = HomeCardWhite,
                unfocusedContainerColor = HomeCardWhite,
                focusedTextColor = InkDark,
                unfocusedTextColor = InkDark
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("message_hub_search")
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { item ->
                Surface(
                    onClick = { onOpenThread(item.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = HomeCardWhite,
                    border = BorderStroke(1.dp, if (item.unreadCount > 0) RoyalPurple.copy(alpha = 0.45f) else HomeSubtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("message_item_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box {
                            VIPFrame(
                                level = item.peer.vipLevel,
                                initials = item.peer.initials,
                                startColor = item.peer.avatarColorStart,
                                endColor = item.peer.avatarColorEnd,
                                size = 54.dp
                            )
                            if (item.isOnline) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldGlow)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(item.peer.username, style = MaterialTheme.typography.titleSmall, color = InkDark)
                                CountryFlagBadge(item.peer.countryCode)
                                VIPBadge(item.peer.vipLevel)
                            }
                            Text(item.lastMessage, style = MaterialTheme.typography.bodySmall, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.timestamp, style = MaterialTheme.typography.labelSmall, color = InkSoft)
                            if (item.unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(CrimsonRose)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text("${item.unreadCount}", style = MaterialTheme.typography.labelSmall, color = HomeCardWhite)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DirectChatThreadView(
    thread: Message,
    onSend: (String) -> Unit,
    onBack: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeCanvasLight)
            .statusBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HomeCardWhite)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkDark)
            }
            VIPFrame(thread.peer.vipLevel, thread.peer.initials, thread.peer.avatarColorStart, thread.peer.avatarColorEnd, size = 42.dp)
            Column {
                Text(thread.peer.username, style = MaterialTheme.typography.titleMedium, color = InkDark)
                Text(if (thread.isOnline) "Online now" else "Offline", style = MaterialTheme.typography.bodySmall, color = TealNavActive)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(thread.history, key = { it.id }) { dm ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (dm.fromMe) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (dm.fromMe) RoyalPurple else HomeCardWhite,
                        border = if (dm.fromMe) null else BorderStroke(1.dp, HomeSubtleBorder),
                        modifier = Modifier.widthIn(max = 270.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(dm.text, color = if (dm.fromMe) HomeCardWhite else InkDark)
                            Text(dm.timestamp, style = MaterialTheme.typography.labelSmall, color = if (dm.fromMe) HomeCardWhite.copy(alpha = 0.7f) else InkSoft)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HomeCardWhite)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Type a message...", color = InkSoft) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                trailingIcon = {
                    IconButton(onClick = {
                        onSend(draft)
                        draft = ""
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = RoyalPurple)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeCenterScreen(
    uiState: AnuLiveUiState,
    onOpenRecharge: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onSaveProfile: (String, String, String) -> Unit,
    onDismissEditProfile: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val user = uiState.currentUser

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .background(HomeCanvasLight)
    ) {
        // Top Luxury Profile Header Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(DeepPurpleAccent, RoomDarkPurple, HomeCanvasLight)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    VIPFrame(
                        level = user.vipLevel,
                        initials = user.initials,
                        startColor = user.avatarColorStart,
                        endColor = user.avatarColorEnd,
                        size = 92.dp,
                        showBadgePill = true
                    )

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(user.username, style = MaterialTheme.typography.headlineSmall, color = RoomTextPrimary, modifier = Modifier.testTag("me_username"))
                            CountryFlagBadge(user.countryCode)
                        }
                        Text("UID:${user.uid} • ${user.countryName} • ${user.gender}", style = MaterialTheme.typography.bodySmall, color = CyanNeon)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            VIPBadge(user.vipLevel)
                            Text(
                                text = "LV.${user.level}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoomObsidian,
                                modifier = Modifier.clip(RoundedCornerShape(50)).background(LuxuryGoldBright).padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Text(user.bio, style = MaterialTheme.typography.bodySmall, color = RoomTextPrimary.copy(alpha = 0.85f), maxLines = 2)
                    }

                    IconButton(onClick = onOpenEditProfile, modifier = Modifier.size(48.dp).testTag("me_edit_profile_button")) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = LuxuryGoldBright)
                    }
                }

                // Stats Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = HomeCardWhite,
                    border = BorderStroke(1.dp, HomeSubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileNumStat(formatCount(user.followersCount), "Followers")
                        ProfileNumStat(formatCount(user.followingCount), "Following")
                        ProfileNumStat(formatCoins(user.receivedGifts), "Received")
                        ProfileNumStat(formatCoins(user.sentGifts), "Sent")
                    }
                }
            }
        }

        // Wallet & Gold Recharge Card
        item {
            Surface(
                onClick = onOpenRecharge,
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                border = BorderStroke(1.5.dp, LuxuryGoldBright),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("me_wallet_banner")
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.horizontalGradient(listOf(LuxuryGoldDeep, LuxuryGoldMid, HomeHeaderYellowTop)))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = RoomObsidian, modifier = Modifier.size(34.dp))
                        Column {
                            Text("Wallet & Virtual Coins", style = MaterialTheme.typography.labelMedium, color = RoomObsidian)
                            Text("${formatCoins(uiState.wallet.balance)} Coins • ${formatCoins(uiState.wallet.diamonds)} Charm", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = RoomObsidian)
                        }
                    }
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(RoomObsidian).padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text("Recharge", style = MaterialTheme.typography.labelMedium, color = LuxuryGoldBright)
                    }
                }
            }
        }

        // Achievements & Badges Strip
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = HomeCardWhite,
                border = BorderStroke(1.dp, HomeSubtleBorder),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Badges & Achievements", style = MaterialTheme.typography.titleSmall, color = InkDark)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (user.badges + user.achievements).take(4).forEach { badge ->
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalPurple,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(RoyalPurple.copy(alpha = 0.12f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // Interconnected System Menu Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = HomeCardWhite,
                border = BorderStroke(1.dp, HomeSubtleBorder),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Column {
                    MeNavigationRow("VIP Privilege Center (1–8)", "Active: VIP ${user.vipLevel}", Icons.Filled.WorkspacePremium, LuxuryGoldDeep) {
                        onNavigate(AppRoute.VIP_CENTER)
                    }
                    MeNavigationRow("Rankings", "Daily, Weekly, Monthly", Icons.Filled.EmojiEvents, RoyalPurple) {
                        onNavigate(AppRoute.RANKING)
                    }
                    MeNavigationRow("Family Hub", user.familyName ?: "Join a Family", Icons.Filled.Groups, TealNavActive) {
                        onNavigate(AppRoute.FAMILY_HUB)
                    }
                    MeNavigationRow("CP Space", user.cpPartnerName?.let { "Partner: $it" } ?: "Find a CP", Icons.Filled.Favorite, NeonPink) {
                        onNavigate(AppRoute.CP_SPACE)
                    }
                    MeNavigationRow("Moments & Video", "Share clips & music", Icons.Filled.PlayCircle, CrimsonRose) {
                        onNavigate(AppRoute.MOMENTS_FEED)
                    }
                    MeNavigationRow("Events Center", "Carnivals & bonus packs", Icons.Filled.AutoAwesome, EmeraldGlow) {
                        onNavigate(AppRoute.EVENTS_CENTER)
                    }
                    MeNavigationRow("Admin & Safety Moderation", "Reports, Filters & Room Config", Icons.Filled.AdminPanelSettings, InkDark) {
                        onNavigate(AppRoute.ADMIN_MODERATION)
                    }
                    MeNavigationRow(
                        title = "Sign Out",
                        subtitle = "Switch Google account",
                        icon = Icons.AutoMirrored.Filled.Logout,
                        tint = CrimsonRose,
                        modifier = Modifier.testTag("me_sign_out_button"),
                        onClick = onSignOut
                    )
                }
            }
        }
    }

    if (uiState.isEditProfileOpen) {
        var nameDraft by remember { mutableStateOf(user.username) }
        var bioDraft by remember { mutableStateOf(user.bio) }
        var countryDraft by remember { mutableStateOf(user.countryCode) }
        ModalBottomSheet(
            onDismissRequest = onDismissEditProfile,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = HomeCardWhite
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Edit Profile", style = MaterialTheme.typography.titleLarge, color = InkDark)
                OutlinedTextField(value = nameDraft, onValueChange = { nameDraft = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bioDraft, onValueChange = { bioDraft = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ET", "EG", "AE", "SA").forEach { code ->
                        Surface(
                            onClick = { countryDraft = code },
                            shape = RoundedCornerShape(50),
                            color = if (countryDraft == code) RoyalPurple else HomeCanvasLight
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CountryFlagBadge(code)
                                Text(code, color = if (countryDraft == code) HomeCardWhite else InkDark)
                            }
                        }
                    }
                }
                Button(
                    onClick = { onSaveProfile(nameDraft, bioDraft, countryDraft) },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Save Changes")
                }
            }
        }
    }
}

@Composable
private fun ProfileNumStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkDark)
        Text(label, style = MaterialTheme.typography.bodySmall, color = InkMuted)
    }
}

@Composable
private fun MeNavigationRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = InkDark)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = InkSoft)
        }
    }
}

@Composable
fun AdminModerationScreen(
    uiState: AnuLiveUiState,
    onUpdateConfig: (Boolean, Boolean, Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val cfg = uiState.adminConfig

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeCanvasLight)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HomeCardWhite)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkDark)
            }
            Text("Admin & Safety Moderation", style = MaterialTheme.typography.titleLarge, color = InkDark)
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = HomeCardWhite,
                    border = BorderStroke(1.dp, HomeSubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Safety & Room Controls", style = MaterialTheme.typography.titleMedium, color = InkDark)
                        AdminSwitchRow("Banned Words Chat Filter", cfg.bannedWordsFilterEnabled) {
                            onUpdateConfig(it, cfg.autoMuteSpamEnabled, cfg.roomLockEnabled)
                        }
                        AdminSwitchRow("Auto-Mute Spam Flood", cfg.autoMuteSpamEnabled) {
                            onUpdateConfig(cfg.bannedWordsFilterEnabled, it, cfg.roomLockEnabled)
                        }
                        AdminSwitchRow("VIP-Only Room Lock", cfg.roomLockEnabled) {
                            onUpdateConfig(cfg.bannedWordsFilterEnabled, cfg.autoMuteSpamEnabled, it)
                        }
                    }
                }
            }

            item {
                Text("Submitted Reports (${uiState.moderationReports.size})", style = MaterialTheme.typography.titleMedium, color = InkDark)
            }

            if (uiState.moderationReports.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = HomeCardWhite, modifier = Modifier.fillMaxWidth()) {
                        Text("No open reports. Use the Report flag inside any room or profile to test moderation logging.", style = MaterialTheme.typography.bodySmall, color = InkMuted, modifier = Modifier.padding(16.dp))
                    }
                }
            } else {
                items(uiState.moderationReports, key = { it.id }) { rep ->
                    Surface(shape = RoundedCornerShape(16.dp), color = HomeCardWhite, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(rep.targetName, style = MaterialTheme.typography.titleSmall, color = InkDark)
                                Text(rep.reason, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                            }
                            Text(rep.status, style = MaterialTheme.typography.labelSmall, color = TealNavActive)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkDark)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
