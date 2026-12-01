package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ActiveGiftPlay
import com.example.data.model.BottomTab
import com.example.data.model.Family
import com.example.data.model.Game
import com.example.data.model.Moment
import com.example.data.model.Notification
import com.example.data.model.Room
import com.example.data.model.SystemBannerEvent
import com.example.data.model.User
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.FlagBlack
import com.example.ui.theme.FlagBlueEt
import com.example.ui.theme.FlagGreen
import com.example.ui.theme.FlagRedEt
import com.example.ui.theme.FlagWhite
import com.example.ui.theme.FlagYellow
import com.example.ui.theme.HomeCanvasLight
import com.example.ui.theme.HomeCardWhite
import com.example.ui.theme.HomeHeaderYellowTop
import com.example.ui.theme.HomeSubtleBorder
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSoft
import com.example.ui.theme.LuxuryGoldBright
import com.example.ui.theme.LuxuryGoldMid
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RoomBorderViolet
import com.example.ui.theme.RoomCardPlum
import com.example.ui.theme.RoomDarkPurple
import com.example.ui.theme.RoomGlassBlack
import com.example.ui.theme.RoomObsidian
import com.example.ui.theme.RoomTextPrimary
import com.example.ui.theme.RoomTextSecondary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TealNavActive
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun formatCoins(value: Long): String = when {
    value >= 1_000_000L -> String.format(Locale.US, "%.1fM", value / 1_000_000f)
    value >= 10_000L -> String.format(Locale.US, "%.1fk", value / 1_000f)
    else -> NumberFormat.getNumberInstance(Locale.US).format(value)
}

fun formatCount(value: Int): String = when {
    value >= 1_000_000 -> String.format(Locale.US, "%.1fM", value / 1_000_000f)
    value >= 1_000 -> String.format(Locale.US, "%.1fk", value / 1_000f)
    else -> value.toString()
}

@Composable
fun CountryFlagBadge(
    countryCode: String,
    modifier: Modifier = Modifier
) {
    val stripes: List<Color> = when (countryCode.uppercase()) {
        "ET" -> listOf(FlagGreen, FlagYellow, FlagRedEt)
        "EG" -> listOf(FlagRedEt, FlagWhite, FlagBlack)
        "ID" -> listOf(FlagRedEt, FlagWhite)
        "SA" -> listOf(FlagGreen, FlagGreen)
        "AE" -> listOf(FlagGreen, FlagWhite, FlagBlack)
        "JO" -> listOf(FlagBlack, FlagWhite, FlagGreen)
        "DZ" -> listOf(FlagGreen, FlagWhite)
        "TN" -> listOf(FlagRedEt, FlagRedEt)
        "BH" -> listOf(FlagWhite, FlagRedEt)
        else -> listOf(RoyalPurple, CyanNeon, LuxuryGoldMid)
    }

    Box(
        modifier = modifier
            .size(width = 22.dp, height = 14.dp)
            .clip(RoundedCornerShape(3.dp))
            .border(0.6.dp, Color.Black.copy(alpha = 0.2f), RoundedCornerShape(3.dp))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            stripes.forEach { col ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(col)
                )
            }
        }
        if (countryCode.uppercase() == "ET") {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(FlagBlueEt)
            )
        } else if (countryCode.uppercase() in listOf("TN", "SA", "DZ")) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(FlagWhite)
            )
        }
    }
}

@Composable
fun AnuMainBottomNav(
    selectedTab: BottomTab,
    unreadMessages: Int,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = HomeCardWhite,
        shadowElevation = 10.dp,
        border = BorderStroke(0.8.dp, HomeSubtleBorder)
    ) {
        NavigationBar(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
            containerColor = HomeCardWhite,
            windowInsets = WindowInsets(0, 0, 0, 0)
        ) {
            val items = listOf(
                Triple(BottomTab.HOME, stringResource(R.string.nav_home), Pair(Icons.Filled.Home, Icons.Outlined.Home)),
                Triple(BottomTab.MESSAGE, stringResource(R.string.nav_message), Pair(Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline)),
                Triple(BottomTab.ME, stringResource(R.string.nav_me), Pair(Icons.Filled.Person, Icons.Outlined.Person))
            )

            items.forEach { (tab, label, icons) ->
                val selected = selectedTab == tab
                val tag = "bottom_tab_${tab.name.lowercase()}"
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.testTag(tag),
                    icon = {
                        val iconVec = if (selected) icons.first else icons.second
                        if (tab == BottomTab.MESSAGE && unreadMessages > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = CrimsonRose,
                                        contentColor = HomeCardWhite
                                    ) {
                                        Text("$unreadMessages")
                                    }
                                }
                            ) {
                                Icon(imageVector = iconVec, contentDescription = label)
                            }
                        } else {
                            Icon(imageVector = iconVec, contentDescription = label)
                        }
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TealNavActive,
                        selectedTextColor = TealNavActive,
                        indicatorColor = HomeHeaderYellowTop.copy(alpha = 0.28f),
                        unselectedIconColor = InkMuted,
                        unselectedTextColor = InkMuted
                    )
                )
            }
        }
    }
}

@Composable
fun SystemAnnouncementBanner(
    banner: SystemBannerEvent?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = banner != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (banner != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = RoomGlassBlack,
                border = BorderStroke(1.5.dp, banner.accentColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = LuxuryGoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(banner.title, style = MaterialTheme.typography.labelLarge, color = LuxuryGoldBright)
                        Text(banner.subtitle, style = MaterialTheme.typography.bodySmall, color = RoomTextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun FullScreenGiftAnimationOverlay(
    play: ActiveGiftPlay?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = play != null,
        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.85f),
        exit = fadeOut(tween(280)),
        modifier = modifier
    ) {
        if (play != null) {
            val progress = remember(play.id) { Animatable(0f) }
            LaunchedEffect(play.id) {
                progress.animateTo(1f, animationSpec = tween(2200, easing = FastOutSlowInEasing))
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (play.gift.isFullScreenAnimation) RoomGlassBlack.copy(alpha = 0.55f)
                        else Color.Transparent
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Fireworks, Gold Particles & Floating Hearts
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.44f
                    val spread = size.minDimension * 0.45f * progress.value
                    val fade = (1f - progress.value * 0.7f).coerceIn(0f, 1f)

                    val count = if (play.gift.isFullScreenAnimation) 28 else 14
                    for (i in 0 until count) {
                        val angle = (i * (2 * PI / count)).toFloat() + progress.value * 1.4f
                        val dist = spread * (0.4f + (i % 4) * 0.2f)
                        val px = cx + dist * cos(angle)
                        val py = cy + dist * sin(angle)
                        val color = when (i % 3) {
                            0 -> LuxuryGoldBright
                            1 -> play.gift.accentColor
                            else -> EmeraldBright
                        }
                        drawCircle(
                            color = color.copy(alpha = fade),
                            radius = (8f - progress.value * 4f).coerceAtLeast(2.5f),
                            center = Offset(px, py)
                        )
                    }
                }

                // 3D-style Gift Pop Card + Sender/Receiver Banner
                val popScale = 0.85f + kotlin.math.sin(progress.value * PI).toFloat() * 0.25f
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.scale(popScale)
                ) {
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(play.gift.accentColor, play.gift.secondaryColor, RoomObsidian)
                                )
                            )
                            .border(2.5.dp, LuxuryGoldBright, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = play.gift.name,
                            tint = LuxuryGoldBright,
                            modifier = Modifier.size(54.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RoomDarkPurple.copy(alpha = 0.94f),
                        border = BorderStroke(1.5.dp, LuxuryGoldBright)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VIPFrame(
                                level = play.sender.vipLevel,
                                initials = play.sender.initials,
                                startColor = play.sender.avatarColorStart,
                                endColor = play.sender.avatarColorEnd,
                                size = 38.dp
                            )
                            Column {
                                Text(
                                    text = "${play.sender.username} → ${play.receiverName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RoomTextPrimary
                                )
                                Text(
                                    text = "${play.gift.name} x${play.quantity} • ${formatCoins(play.gift.priceCoins * play.quantity)} coins",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LuxuryGoldBright
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileDetailSheet(
    user: User,
    canModerateSeat: Boolean,
    onToggleFollow: () -> Unit,
    onMessage: () -> Unit,
    onGift: () -> Unit,
    onKickFromSeat: () -> Unit,
    onReport: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = RoomDarkPurple,
        contentColor = RoomTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("user_detail_sheet"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VIPFrame(
                level = user.vipLevel,
                initials = user.initials,
                startColor = user.avatarColorStart,
                endColor = user.avatarColorEnd,
                size = 96.dp,
                showBadgePill = true
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(user.username, style = MaterialTheme.typography.headlineSmall, color = RoomTextPrimary)
                CountryFlagBadge(user.countryCode)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("ID:${user.uid}", style = MaterialTheme.typography.bodySmall, color = RoomTextSecondary)
                Text(
                    text = "LV.${user.level}",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoomObsidian,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(CyanNeon)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                VIPBadge(level = user.vipLevel)
            }

            Text(user.bio, style = MaterialTheme.typography.bodyMedium, color = RoomTextSecondary)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(RoomCardPlum)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MiniStat(formatCount(user.followersCount), "Followers")
                MiniStat(formatCount(user.followingCount), "Following")
                MiniStat(formatCoins(user.receivedGifts), "Gifts")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleFollow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (user.isFollowing) RoomCardPlum else NeonPink,
                        contentColor = RoomTextPrimary
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    if (user.isFollowing) Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (user.isFollowing) "Following" else "Follow")
                }
                Button(
                    onClick = onMessage,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = RoomTextPrimary),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Message")
                }
                Button(
                    onClick = onGift,
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryGoldMid, contentColor = RoomObsidian),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Gift", fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReport,
                    border = BorderStroke(1.dp, CrimsonRose),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonRose),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Report")
                }
                if (canModerateSeat) {
                    OutlinedButton(
                        onClick = onKickFromSeat,
                        border = BorderStroke(1.dp, LuxuryGoldMid),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = LuxuryGoldMid),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(Icons.Filled.PersonRemove, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Kick Seat")
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = RoomTextPrimary)
        Text(label, style = MaterialTheme.typography.bodySmall, color = RoomTextSecondary)
    }
}

@Composable
fun GlobalSearchScreen(
    query: String,
    rooms: List<Room>,
    users: List<User>,
    families: List<Family>,
    games: List<Game>,
    moments: List<Moment>,
    onQueryChange: (String) -> Unit,
    onOpenRoom: (String) -> Unit,
    onInspectUser: (User) -> Unit,
    onOpenFamily: () -> Unit,
    onOpenMoments: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val q = query.trim()

    val matchedUsers = users.filter {
        q.isEmpty() || it.username.contains(q, true) || it.uid.contains(q, true)
    }
    val matchedRooms = rooms.filter {
        q.isEmpty() || it.title.contains(q, true) || it.host.username.contains(q, true)
    }
    val matchedFamilies = families.filter {
        q.isEmpty() || it.name.contains(q, true)
    }
    val matchedGames = games.filter {
        q.isEmpty() || it.name.contains(q, true)
    }
    val matchedMoments = moments.filter {
        q.isEmpty() || it.caption.contains(q, true)
    }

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
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = InkDark)
            }
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text(stringResource(R.string.home_search_hint), color = InkSoft) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = RoyalPurple) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalPurple,
                    unfocusedBorderColor = HomeSubtleBorder,
                    focusedContainerColor = HomeCanvasLight,
                    unfocusedContainerColor = HomeCanvasLight,
                    focusedTextColor = InkDark,
                    unfocusedTextColor = InkDark
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .testTag("global_search_input")
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item { Text("Live Rooms (${matchedRooms.size})", style = MaterialTheme.typography.titleMedium, color = InkDark) }
            items(matchedRooms, key = { "sr_${it.id}" }) { room ->
                Surface(
                    onClick = { onOpenRoom(room.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = HomeCardWhite,
                    border = BorderStroke(1.dp, HomeSubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VIPFrame(room.host.vipLevel, room.host.initials, room.host.avatarColorStart, room.host.avatarColorEnd, size = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(room.title, style = MaterialTheme.typography.titleSmall, color = InkDark)
                            Text("${room.host.username} • ${room.viewerCount} watching", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                        CountryFlagBadge(room.host.countryCode)
                    }
                }
            }

            item { Text("Users (${matchedUsers.size})", style = MaterialTheme.typography.titleMedium, color = InkDark) }
            items(matchedUsers, key = { "su_${it.id}" }) { user ->
                Surface(
                    onClick = { onInspectUser(user) },
                    shape = RoundedCornerShape(16.dp),
                    color = HomeCardWhite,
                    border = BorderStroke(1.dp, HomeSubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VIPFrame(user.vipLevel, user.initials, user.avatarColorStart, user.avatarColorEnd, size = 46.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.username, style = MaterialTheme.typography.titleSmall, color = InkDark)
                            Text("ID:${user.uid} • LV.${user.level}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                        VIPBadge(user.vipLevel)
                    }
                }
            }

            item { Text("Families (${matchedFamilies.size}) & Games (${matchedGames.size}) & Moments (${matchedMoments.size})", style = MaterialTheme.typography.titleMedium, color = InkDark) }
            items(matchedFamilies, key = { "sf_${it.id}" }) { fam ->
                Surface(
                    onClick = onOpenFamily,
                    shape = RoundedCornerShape(14.dp),
                    color = HomeCardWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Family: ${fam.name} (Lv.${fam.level})", modifier = Modifier.padding(14.dp), color = InkDark)
                }
            }
            items(matchedGames.take(4), key = { "sg_${it.id}" }) { game ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HomeCardWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Game: ${game.name} • ${game.tag}", modifier = Modifier.padding(14.dp), color = InkDark)
                }
            }
            items(matchedMoments.take(3), key = { "sm_${it.id}" }) { moment ->
                Surface(
                    onClick = onOpenMoments,
                    shape = RoundedCornerShape(14.dp),
                    color = HomeCardWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Moment by ${moment.author.username}: ${moment.caption}", maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(14.dp), color = InkDark)
                }
            }
        }
    }
}

@Composable
fun NotificationCenterScreen(
    notifications: List<Notification>,
    onMarkAllRead: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = InkDark)
                }
                Text("Notifications", style = MaterialTheme.typography.titleLarge, color = InkDark)
            }
            Surface(
                onClick = onMarkAllRead,
                shape = RoundedCornerShape(50),
                color = RoyalPurple.copy(alpha = 0.12f),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(
                    text = "Mark all read",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoyalPurple,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(notifications, key = { it.id }) { notif ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = HomeCardWhite,
                    border = BorderStroke(1.dp, if (!notif.isRead) NeonPink.copy(alpha = 0.5f) else HomeSubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(RoyalPurple.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Notifications, contentDescription = null, tint = RoyalPurple)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(notif.type.uppercase(), style = MaterialTheme.typography.labelSmall, color = NeonPink)
                                Text("• ${notif.timeAgo}", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                            }
                            Text(notif.title, style = MaterialTheme.typography.titleSmall, color = InkDark)
                            Text(notif.body, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                        if (!notif.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonRose)
                            )
                        }
                    }
                }
            }
        }
    }
}
