package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppRoute
import com.example.data.model.HomeCategoryTab
import com.example.data.model.HomeFeedFilter
import com.example.data.model.Room
import com.example.ui.components.CountryFlagBadge
import com.example.ui.components.VIPFrame
import com.example.ui.components.formatCount
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DeepPurpleAccent
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.HomeCanvasLight
import com.example.ui.theme.HomeCardWhite
import com.example.ui.theme.HomeHeaderAmber
import com.example.ui.theme.HomeHeaderYellowBottom
import com.example.ui.theme.HomeHeaderYellowTop
import com.example.ui.theme.HomeSubtleBorder
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSoft
import com.example.ui.theme.LuxuryGoldBright
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldMid
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RoomGlassBlack
import com.example.ui.theme.RoomObsidian
import com.example.ui.theme.RoomTextPrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TealNavActive
import com.example.viewmodel.AnuLiveUiState
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    uiState: AnuLiveUiState,
    onSelectFeedFilter: (HomeFeedFilter) -> Unit,
    onSelectCategoryTab: (HomeCategoryTab) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onOpenRoom: (String) -> Unit,
    onOpenRecharge: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rooms = uiState.filteredRooms
    val slides = uiState.heroSlides
    val pagerState = rememberPagerState(pageCount = { slides.size.coerceAtLeast(1) })

    LaunchedEffect(slides.size) {
        if (slides.size > 1) {
            while (true) {
                delay(3800L)
                val next = (pagerState.currentPage + 1) % slides.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeCanvasLight)
    ) {
        // Sunny Yellow Modern Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(HomeHeaderYellowTop, HomeHeaderYellowBottom, HomeCanvasLight)
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(RoyalPurple, NeonPink))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.LiveTv, contentDescription = stringResource(R.string.app_name), tint = HomeCardWhite, modifier = Modifier.size(18.dp))
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HeaderTabLabel(
                            text = stringResource(R.string.home_mine),
                            selected = uiState.homeFeedFilter == HomeFeedFilter.MINE,
                            onClick = { onSelectFeedFilter(HomeFeedFilter.MINE) },
                            tag = "home_filter_mine"
                        )
                        HeaderTabLabel(
                            text = stringResource(R.string.home_popular),
                            selected = uiState.homeFeedFilter == HomeFeedFilter.POPULAR,
                            onClick = { onSelectFeedFilter(HomeFeedFilter.POPULAR) },
                            tag = "home_filter_popular"
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_search_button")
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = "Search", tint = InkDark)
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.totalUnreadNotifications > 0) {
                                    Badge(containerColor = CrimsonRose, contentColor = HomeCardWhite) {
                                        Text("${uiState.totalUnreadNotifications}")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = InkDark)
                        }
                    }
                }
            }
        }

        // Scrollable Body with Carousel, 3 Feature Cards, Category Tabs & 2-Column Room Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_rooms_grid")
        ) {
            // Auto-Sliding Hero Promotional Banner Carousel
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .testTag("home_hero_carousel")
                    ) { page ->
                        val slide = slides.getOrNull(page) ?: return@HorizontalPager
                        Surface(
                            onClick = { onNavigate(slide.targetRoute) },
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.5.dp, LuxuryGoldBright),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(listOf(slide.startColor, slide.endColor)))
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = slide.badge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = RoomObsidian,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(LuxuryGoldBright)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                    Text(
                                        text = slide.title,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = RoomTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = slide.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RoomTextPrimary.copy(alpha = 0.88f),
                                        maxLines = 2
                                    )
                                }
                                VIPFrame(
                                    level = if (page == 0) 8 else if (page == 1) 6 else 5,
                                    initials = uiState.currentUser.initials,
                                    size = 70.dp
                                )
                            }
                        }
                    }

                    // Dots Indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(slides.size) { index ->
                            val active = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(width = if (active) 18.dp else 6.dp, height = 6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) RoyalPurple else InkSoft.copy(alpha = 0.4f))
                            )
                        }
                    }
                }
            }

            // Three Large Feature Cards: Ranking, CP, Family
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val topHosts = uiState.rooms.take(2).map { it.host }
                    FeatureRankingCard(
                        topHosts = topHosts,
                        onClick = { onNavigate(AppRoute.RANKING) },
                        modifier = Modifier.weight(1f)
                    )
                    FeatureCpCard(
                        leftUser = uiState.cpPairs.firstOrNull()?.partnerLeft ?: uiState.currentUser,
                        rightUser = uiState.cpPairs.firstOrNull()?.partnerRight ?: uiState.currentUser,
                        onClick = { onNavigate(AppRoute.CP_SPACE) },
                        modifier = Modifier.weight(1f)
                    )
                    FeatureFamilyCard(
                        familyName = uiState.families.firstOrNull()?.name ?: "Royal Addis",
                        members = uiState.families.firstOrNull()?.members?.map { it.user } ?: emptyList(),
                        onClick = { onNavigate(AppRoute.FAMILY_HUB) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick Access Strip for Moments, Events, VIP 1-8, Recharge
            item(span = { GridItemSpan(maxLineSpan) }) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        QuickAccessChip("Moments", Icons.Filled.PlayCircle, NeonPink) {
                            onNavigate(AppRoute.MOMENTS_FEED)
                        }
                    }
                    item {
                        QuickAccessChip("Events", Icons.Filled.AutoAwesome, EmeraldDeep) {
                            onNavigate(AppRoute.EVENTS_CENTER)
                        }
                    }
                    item {
                        QuickAccessChip("VIP 1–8", Icons.Filled.WorkspacePremium, LuxuryGoldDeep) {
                            onNavigate(AppRoute.VIP_CENTER)
                        }
                    }
                    item {
                        QuickAccessChip("Recharge", Icons.Filled.MonetizationOn, HomeHeaderAmber) {
                            onOpenRecharge()
                        }
                    }
                }
            }

            // Category Tabs: Popular (default), Game, Video/Music
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HomeCategoryTab.entries.forEach { cat ->
                        val selected = uiState.homeCategoryTab == cat
                        Surface(
                            onClick = { onSelectCategoryTab(cat) },
                            shape = RoundedCornerShape(50),
                            color = if (selected) InkDark else HomeCardWhite,
                            border = BorderStroke(1.dp, if (selected) InkDark else HomeSubtleBorder),
                            modifier = Modifier.testTag("home_category_${cat.name.lowercase()}")
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) HomeCardWhite else InkMuted,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Two-Column Live Room Grid
            items(rooms, key = { it.id }) { room ->
                LiveRoomGridItem(
                    room = room,
                    onClick = { onOpenRoom(room.id) }
                )
            }
        }
    }
}

@Composable
private fun HeaderTabLabel(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.testTag(tag)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = if (selected) 20.sp else 16.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                ),
                color = if (selected) InkDark else InkDark.copy(alpha = 0.6f)
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(width = 20.dp, height = 3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(InkDark)
                )
            }
        }
    }
}

@Composable
private fun FeatureRankingCard(
    topHosts: List<com.example.data.model.User>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, LuxuryGoldBright),
        modifier = modifier
            .height(108.dp)
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .testTag("feature_card_ranking")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(LuxuryGoldDeep, LuxuryGoldMid)))
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = RoomObsidian, modifier = Modifier.size(16.dp))
                Text(stringResource(R.string.feature_ranking), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = RoomObsidian)
            }
            Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                topHosts.forEachIndexed { idx, user ->
                    VIPFrame(
                        level = if (idx == 0) 8 else 6,
                        initials = user.initials,
                        startColor = user.avatarColorStart,
                        endColor = user.avatarColorEnd,
                        size = 42.dp
                    )
                }
            }
            Text("Top 1–3 Live", style = MaterialTheme.typography.labelSmall, color = RoomObsidian)
        }
    }
}

@Composable
private fun FeatureCpCard(
    leftUser: com.example.data.model.User,
    rightUser: com.example.data.model.User,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, NeonPink),
        modifier = modifier
            .height(108.dp)
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .testTag("feature_card_cp")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(DeepPurpleAccent, NeonPink)))
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = LuxuryGoldBright, modifier = Modifier.size(15.dp))
                Text(stringResource(R.string.feature_cp), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = RoomTextPrimary)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                VIPFrame(leftUser.vipLevel, leftUser.initials, leftUser.avatarColorStart, leftUser.avatarColorEnd, size = 38.dp)
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = LuxuryGoldBright, modifier = Modifier.size(14.dp))
                VIPFrame(rightUser.vipLevel, rightUser.initials, rightUser.avatarColorStart, rightUser.avatarColorEnd, size = 38.dp)
            }
            Text("Couple Nest", style = MaterialTheme.typography.labelSmall, color = RoomTextPrimary)
        }
    }
}

@Composable
private fun FeatureFamilyCard(
    familyName: String,
    members: List<com.example.data.model.User>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, CyanNeon),
        modifier = modifier
            .height(108.dp)
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .testTag("feature_card_family")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(EmeraldDeep, TealNavActive)))
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = LuxuryGoldBright, modifier = Modifier.size(16.dp))
                Text(stringResource(R.string.feature_family), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = RoomTextPrimary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                members.take(3).forEach { m ->
                    VIPFrame(m.vipLevel, m.initials, m.avatarColorStart, m.avatarColorEnd, size = 34.dp)
                }
            }
            Text(familyName, style = MaterialTheme.typography.labelSmall, color = LuxuryGoldBright, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickAccessChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = HomeCardWhite,
        border = BorderStroke(1.dp, HomeSubtleBorder),
        modifier = Modifier.testTag("quick_chip_${label.lowercase().replace(" ", "_")}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = InkDark)
        }
    }
}

@Composable
private fun LiveRoomGridItem(
    room: Room,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = HomeCardWhite,
        border = BorderStroke(
            width = if (room.host.vipLevel >= 6) 1.5.dp else 0.8.dp,
            color = if (room.host.vipLevel >= 6) LuxuryGoldMid else HomeSubtleBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .testTag("home_room_card_${room.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.86f)
        ) {
            Image(
                painter = painterResource(id = room.coverImageRes),
                contentDescription = room.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to RoomGlassBlack.copy(alpha = 0.42f),
                            0.45f to Color.Transparent,
                            1.0f to RoomObsidian.copy(alpha = 0.92f)
                        )
                    )
            )

            // Top: LIVE indicator & viewer count
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(CrimsonRose)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(HomeCardWhite))
                    Text("LIVE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RoomTextPrimary)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(RoomGlassBlack)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Icon(Icons.Filled.Visibility, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(11.dp))
                    Text(formatCount(room.viewerCount), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = RoomTextPrimary)
                }
            }

            // Bottom: Host Avatar with VIP Frame + Username + Country Flag
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = room.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = RoomTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VIPFrame(
                        level = room.host.vipLevel,
                        initials = room.host.initials,
                        startColor = room.host.avatarColorStart,
                        endColor = room.host.avatarColorEnd,
                        size = 34.dp
                    )
                    Text(
                        text = room.host.username,
                        style = MaterialTheme.typography.labelMedium,
                        color = LuxuryGoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    CountryFlagBadge(countryCode = room.host.countryCode)
                }
            }
        }
    }
}
