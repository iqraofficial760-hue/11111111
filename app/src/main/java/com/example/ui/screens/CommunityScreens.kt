package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CP
import com.example.data.model.Event
import com.example.data.model.Family
import com.example.data.model.Moment
import com.example.data.model.Ranking
import com.example.data.model.RankingCategory
import com.example.data.model.RankingPeriod
import com.example.data.model.User
import com.example.data.model.VIP
import com.example.ui.components.CountryFlagBadge
import com.example.ui.components.VIPBadge
import com.example.ui.components.VIPFrame
import com.example.ui.components.formatCoins
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DeepPurpleAccent
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LuxuryGoldBright
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldMid
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RoomBorderViolet
import com.example.ui.theme.RoomCardPlum
import com.example.ui.theme.RoomDarkPurple
import com.example.ui.theme.RoomDeepNavy
import com.example.ui.theme.RoomObsidian
import com.example.ui.theme.RoomTextPrimary
import com.example.ui.theme.RoomTextSecondary
import com.example.ui.theme.RoyalPurple

@Composable
private fun DarkSubScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailingAction: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(RoomDeepNavy)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = RoomTextPrimary)
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge, color = RoomTextPrimary)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CyanNeon)
                }
            }
        }
        trailingAction?.invoke()
    }
}

@Composable
fun RankingScreen(
    rankings: List<Ranking>,
    selectedPeriod: RankingPeriod,
    selectedCategory: RankingCategory,
    onSelectPeriod: (RankingPeriod) -> Unit,
    onSelectCategory: (RankingCategory) -> Unit,
    onInspectUser: (User) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val visible = remember(rankings, selectedPeriod, selectedCategory) {
        rankings.filter { it.period == selectedPeriod && it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RoomDarkPurple, RoomObsidian)))
    ) {
        DarkSubScreenHeader("Rankings", "Top Hosts, Gifts, Families & CP", onBack)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RankingPeriod.entries.forEach { period ->
                val active = period == selectedPeriod
                Surface(
                    onClick = { onSelectPeriod(period) },
                    shape = RoundedCornerShape(50),
                    color = if (active) LuxuryGoldMid else RoomCardPlum,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = period.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) RoomObsidian else RoomTextSecondary,
                        modifier = Modifier.padding(vertical = 8.dp).let { it },
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(RankingCategory.entries) { cat ->
                val active = cat == selectedCategory
                Surface(
                    onClick = { onSelectCategory(cat) },
                    shape = RoundedCornerShape(50),
                    color = if (active) RoyalPurple else RoomCardPlum,
                    border = BorderStroke(1.dp, if (active) LuxuryGoldBright else RoomBorderViolet)
                ) {
                    Text(
                        text = "${cat.label} Ranking",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoomTextPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(visible, key = { "${it.period}_${it.category}_${it.rank}" }) { entry ->
                Surface(
                    onClick = { onInspectUser(entry.user) },
                    shape = RoundedCornerShape(18.dp),
                    color = RoomCardPlum,
                    border = BorderStroke(
                        width = if (entry.rank <= 3) 1.5.dp else 0.8.dp,
                        color = if (entry.rank == 1) LuxuryGoldBright else if (entry.rank <= 3) NeonPink else RoomBorderViolet
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (entry.rank <= 3) Brush.linearGradient(listOf(LuxuryGoldBright, LuxuryGoldDeep))
                                    else Brush.linearGradient(listOf(RoomDarkPurple, RoomBorderViolet))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${entry.rank}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (entry.rank <= 3) RoomObsidian else RoomTextPrimary
                            )
                        }
                        VIPFrame(
                            level = entry.user.vipLevel,
                            initials = entry.user.initials,
                            startColor = entry.user.avatarColorStart,
                            endColor = entry.user.avatarColorEnd,
                            size = 54.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(entry.user.username, style = MaterialTheme.typography.titleMedium, color = RoomTextPrimary)
                                CountryFlagBadge(entry.user.countryCode)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VIPBadge(entry.user.vipLevel)
                                Text("LV.${entry.user.level}", style = MaterialTheme.typography.labelSmall, color = CyanNeon)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = LuxuryGoldBright, modifier = Modifier.size(16.dp))
                            Text(entry.scoreLabel, style = MaterialTheme.typography.titleSmall, color = LuxuryGoldBright)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FamilyHubScreen(
    families: List<Family>,
    selectedFamily: Family?,
    onSelectFamily: (String) -> Unit,
    onCreateFamily: (String, String) -> Unit,
    onSendFamilyChat: (String) -> Unit,
    onInspectUser: (User) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showCreate by remember { mutableStateOf(false) }
    var newFamName by remember { mutableStateOf("") }
    var newFamTag by remember { mutableStateOf("ANU") }
    var chatDraft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RoomDarkPurple, RoomObsidian)))
    ) {
        DarkSubScreenHeader(
            title = "Family Hub",
            subtitle = "Crests, Members, Ranking & Chat",
            onBack = onBack,
            trailingAction = {
                Surface(
                    onClick = { showCreate = !showCreate },
                    shape = RoundedCornerShape(50),
                    color = EmeraldGlow,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = RoomObsidian, modifier = Modifier.size(16.dp))
                        Text("Create", style = MaterialTheme.typography.labelMedium, color = RoomObsidian)
                    }
                }
            }
        )

        if (showCreate) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = RoomCardPlum,
                border = BorderStroke(1.dp, EmeraldBright),
                modifier = Modifier.padding(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Create New Family", style = MaterialTheme.typography.titleMedium, color = RoomTextPrimary)
                    OutlinedTextField(
                        value = newFamName,
                        onValueChange = { newFamName = it },
                        label = { Text("Family Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = RoomTextPrimary, unfocusedTextColor = RoomTextPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newFamTag,
                        onValueChange = { newFamTag = it },
                        label = { Text("Badge Tag") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = RoomTextPrimary, unfocusedTextColor = RoomTextPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onCreateFamily(newFamName, newFamTag)
                            newFamName = ""
                            showCreate = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryGoldMid, contentColor = RoomObsidian),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Launch Family")
                    }
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(families, key = { it.id }) { fam ->
                val active = fam.id == selectedFamily?.id
                Surface(
                    onClick = { onSelectFamily(fam.id) },
                    shape = RoundedCornerShape(50),
                    color = if (active) RoyalPurple else RoomCardPlum,
                    border = BorderStroke(1.dp, if (active) LuxuryGoldBright else RoomBorderViolet)
                ) {
                    Text(
                        text = "#${fam.rank} ${fam.name}",
                        style = MaterialTheme.typography.labelLarge,
                        color = RoomTextPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (selectedFamily != null) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = RoomCardPlum,
                        border = BorderStroke(1.5.dp, LuxuryGoldBright),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.linearGradient(listOf(EmeraldGlow, RoyalPurple))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Groups, contentDescription = null, tint = LuxuryGoldBright, modifier = Modifier.size(32.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${selectedFamily.name} [${selectedFamily.badgeTag}]", style = MaterialTheme.typography.titleLarge, color = LuxuryGoldBright)
                                Text("Rank #${selectedFamily.rank} • Level ${selectedFamily.level} • Leader: ${selectedFamily.leaderName}", style = MaterialTheme.typography.bodySmall, color = RoomTextSecondary)
                                Text("Total Points: ${formatCoins(selectedFamily.totalPoints)}", style = MaterialTheme.typography.labelMedium, color = EmeraldBright)
                            }
                        }
                    }
                }

                item { Text("Members & Contributions", style = MaterialTheme.typography.titleMedium, color = RoomTextPrimary) }
                items(selectedFamily.members, key = { it.user.id }) { member ->
                    Surface(
                        onClick = { onInspectUser(member.user) },
                        shape = RoundedCornerShape(14.dp),
                        color = RoomCardPlum,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VIPFrame(member.user.vipLevel, member.user.initials, member.user.avatarColorStart, member.user.avatarColorEnd, size = 46.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.user.username, style = MaterialTheme.typography.titleSmall, color = RoomTextPrimary)
                                Text(member.role, style = MaterialTheme.typography.labelSmall, color = CyanNeon)
                            }
                            Text("+${formatCoins(member.contribution)} pts", style = MaterialTheme.typography.labelLarge, color = LuxuryGoldBright)
                        }
                    }
                }

                item { Text("Family Chat", style = MaterialTheme.typography.titleMedium, color = RoomTextPrimary) }
                items(selectedFamily.chatMessages, key = { it.id }) { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoomObsidian.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${msg.senderName}: ${msg.text}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoomTextPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoomDeepNavy)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = chatDraft,
                    onValueChange = { chatDraft = it },
                    placeholder = { Text("Message family...", color = RoomTextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = RoomTextPrimary,
                        unfocusedTextColor = RoomTextPrimary,
                        focusedBorderColor = EmeraldBright,
                        unfocusedBorderColor = RoomBorderViolet
                    ),
                    trailingIcon = {
                        IconButton(onClick = {
                            onSendFamilyChat(chatDraft)
                            chatDraft = ""
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = EmeraldBright)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun CpSpaceScreen(
    cpPairs: List<CP>,
    onSendCpHeart: () -> Unit,
    onInspectUser: (User) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val infinite = rememberInfiniteTransition(label = "cp_heart")
    val heartBeat by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "beat"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepPurpleAccent, RoomObsidian)))
    ) {
        DarkSubScreenHeader("CP Space", "Couple Relationship Frames & Ranking", onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(cpPairs, key = { it.id }) { cp ->
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = RoomCardPlum,
                    border = BorderStroke(1.5.dp, NeonPink),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("CP Rank #${cp.rank}", style = MaterialTheme.typography.labelLarge, color = LuxuryGoldBright)
                            Text(cp.frameTitle, style = MaterialTheme.typography.labelMedium, color = CyanNeon)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(onClick = { onInspectUser(cp.partnerLeft) }, color = Color.Transparent) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    VIPFrame(cp.partnerLeft.vipLevel, cp.partnerLeft.initials, cp.partnerLeft.avatarColorStart, cp.partnerLeft.avatarColorEnd, size = 76.dp, showBadgePill = true)
                                    Text(cp.partnerLeft.username, style = MaterialTheme.typography.titleSmall, color = RoomTextPrimary)
                                }
                            }

                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "CP Heart",
                                tint = CrimsonRose,
                                modifier = Modifier
                                    .size(36.dp)
                                    .scale(heartBeat)
                            )

                            Surface(onClick = { onInspectUser(cp.partnerRight) }, color = Color.Transparent) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    VIPFrame(cp.partnerRight.vipLevel, cp.partnerRight.initials, cp.partnerRight.avatarColorStart, cp.partnerRight.avatarColorEnd, size = 76.dp, showBadgePill = true)
                                    Text(cp.partnerRight.username, style = MaterialTheme.typography.titleSmall, color = RoomTextPrimary)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Text("CP Lv.${cp.cpLevel}", style = MaterialTheme.typography.titleSmall, color = NeonPink)
                            Text("Score: ${formatCoins(cp.cpScore)}", style = MaterialTheme.typography.titleSmall, color = LuxuryGoldBright)
                            Text("${cp.giftsExchanged} Gifts", style = MaterialTheme.typography.titleSmall, color = CyanNeon)
                        }

                        Button(
                            onClick = onSendCpHeart,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPink, contentColor = RoomTextPrimary),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Send CP Heart (520 Coins)")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MomentsFeedScreen(
    moments: List<Moment>,
    activeCommentMoment: Moment?,
    onToggleLike: (String) -> Unit,
    onOpenComments: (String?) -> Unit,
    onAddComment: (String) -> Unit,
    onShareMoment: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    onInspectUser: (User) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RoomDarkPurple, RoomObsidian)))
    ) {
        DarkSubScreenHeader("Moments & Video", "Music, Reels & Creator Updates", onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(moments, key = { it.id }) { post ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = RoomCardPlum,
                    border = BorderStroke(1.dp, RoomBorderViolet),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(onClick = { onInspectUser(post.author) }, color = Color.Transparent, modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    VIPFrame(post.author.vipLevel, post.author.initials, post.author.avatarColorStart, post.author.avatarColorEnd, size = 48.dp)
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Text(post.author.username, style = MaterialTheme.typography.titleSmall, color = RoomTextPrimary)
                                            CountryFlagBadge(post.author.countryCode)
                                        }
                                        Text(post.timeAgo, style = MaterialTheme.typography.bodySmall, color = RoomTextSecondary)
                                    }
                                }
                            }
                            Surface(
                                onClick = { onToggleFollow(post.author.id) },
                                shape = RoundedCornerShape(50),
                                color = if (post.author.isFollowing) RoomObsidian else NeonPink
                            ) {
                                Text(
                                    text = if (post.author.isFollowing) "Following" else "+ Follow",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoomTextPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Text(post.caption, style = MaterialTheme.typography.bodyMedium, color = RoomTextPrimary)

                        Image(
                            painter = painterResource(id = post.mediaRes),
                            contentDescription = post.caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(185.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(RoomObsidian.copy(alpha = 0.65f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(Icons.Filled.MusicNote, contentDescription = null, tint = CyanNeon, modifier = Modifier.size(14.dp))
                            Text(post.musicTitle, style = MaterialTheme.typography.labelSmall, color = CyanNeon)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(onClick = { onToggleLike(post.id) }, color = Color.Transparent) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(
                                        imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Like",
                                        tint = if (post.isLiked) CrimsonRose else RoomTextSecondary
                                    )
                                    Text("${post.likes}", color = RoomTextPrimary)
                                }
                            }
                            Surface(onClick = { onOpenComments(post.id) }, color = Color.Transparent) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Filled.ChatBubbleOutline, contentDescription = "Comments", tint = CyanNeon)
                                    Text("${post.comments.size}", color = RoomTextPrimary)
                                }
                            }
                            Surface(onClick = { onShareMoment(post.id) }, color = Color.Transparent) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Filled.Share, contentDescription = "Share", tint = LuxuryGoldBright)
                                    Text("${post.shares}", color = RoomTextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (activeCommentMoment != null) {
        var commentInput by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { onOpenComments(null) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = RoomDarkPurple,
            contentColor = RoomTextPrimary
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Comments (${activeCommentMoment.comments.size})", style = MaterialTheme.typography.titleLarge)
                activeCommentMoment.comments.forEach { c ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        VIPFrame(c.author.vipLevel, c.author.initials, c.author.avatarColorStart, c.author.avatarColorEnd, size = 34.dp)
                        Column {
                            Text(c.author.username, style = MaterialTheme.typography.labelMedium, color = LuxuryGoldBright)
                            Text(c.text, style = MaterialTheme.typography.bodySmall, color = RoomTextPrimary)
                        }
                    }
                }
                OutlinedTextField(
                    value = commentInput,
                    onValueChange = { commentInput = it },
                    placeholder = { Text("Add a comment...", color = RoomTextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = RoomTextPrimary, unfocusedTextColor = RoomTextPrimary),
                    trailingIcon = {
                        IconButton(onClick = {
                            onAddComment(commentInput)
                            commentInput = ""
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = CyanNeon)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun EventsCenterScreen(
    events: List<Event>,
    onJoinEvent: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RoomDarkPurple, RoomObsidian)))
    ) {
        DarkSubScreenHeader("Events Center", "Current & Upcoming Festivals", onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(events, key = { it.id }) { ev ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = RoomCardPlum,
                    border = BorderStroke(1.dp, if (ev.isUpcoming) CyanNeon else LuxuryGoldMid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (ev.isUpcoming) "UPCOMING" else "LIVE EVENT",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoomObsidian,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (ev.isUpcoming) CyanNeon else LuxuryGoldBright)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                            Text(ev.countdownLabel, style = MaterialTheme.typography.labelMedium, color = EmeraldBright)
                        }
                        Text(ev.title, style = MaterialTheme.typography.titleLarge, color = RoomTextPrimary)
                        Text(ev.description, style = MaterialTheme.typography.bodySmall, color = RoomTextSecondary)
                        LinearProgressIndicator(
                            progress = { ev.progress },
                            color = EmeraldBright,
                            trackColor = RoomObsidian,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Reward: ${ev.rewardLabel}", style = MaterialTheme.typography.labelMedium, color = LuxuryGoldBright)
                            Button(
                                onClick = { onJoinEvent(ev.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (ev.isJoined) EmeraldGlow else NeonPink,
                                    contentColor = RoomObsidian
                                ),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(if (ev.isJoined) "Joined" else "Participate")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VipCenterScreen(
    currentUser: User,
    vipCatalog: List<VIP>,
    onSelectVipLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val currentVip = vipCatalog.firstOrNull { it.level == currentUser.vipLevel } ?: vipCatalog.first()
    val nextVip = vipCatalog.firstOrNull { it.level == currentUser.vipLevel + 1 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RoomDarkPurple, RoomObsidian)))
    ) {
        DarkSubScreenHeader(stringResource(R.string.vip_center_title), "Royal Emerald Frames 1–8 & VIP 9", onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = RoomCardPlum,
                    border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(LuxuryGoldBright, EmeraldBright))),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VIPFrame(
                            level = currentUser.vipLevel,
                            initials = currentUser.initials,
                            startColor = currentUser.avatarColorStart,
                            endColor = currentUser.avatarColorEnd,
                            size = 112.dp,
                            showBadgePill = true
                        )
                        Text("${currentUser.username} • ${currentVip.name}", style = MaterialTheme.typography.titleLarge, color = LuxuryGoldBright)
                        if (nextVip != null) {
                            val ratio = (currentVip.currentPoints.toFloat() / nextVip.requiredPoints.coerceAtLeast(1).toFloat()).coerceIn(0.05f, 1f)
                            Text("Next: ${nextVip.name} (${formatCoins(nextVip.requiredPoints)} pts)", style = MaterialTheme.typography.bodySmall, color = CyanNeon)
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = EmeraldBright,
                                trackColor = RoomObsidian,
                                modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }

            items(vipCatalog, key = { it.level }) { vip ->
                val isCurrent = vip.level == currentUser.vipLevel
                Surface(
                    onClick = { onSelectVipLevel(vip.level) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isCurrent) EmeraldDeepCompat else RoomCardPlum,
                    border = BorderStroke(
                        width = if (isCurrent) 2.dp else 1.dp,
                        color = if (vip.isComingSoon) Color.Gray else if (isCurrent) EmeraldBright else LuxuryGoldMid.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vip_tier_card_${vip.level}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        VIPFrame(
                            level = if (vip.isComingSoon) 8 else vip.level,
                            initials = currentUser.initials,
                            startColor = currentUser.avatarColorStart,
                            endColor = currentUser.avatarColorEnd,
                            size = 76.dp,
                            isLocked = vip.isComingSoon
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("${vip.name} • ${vip.frame.name}", style = MaterialTheme.typography.titleMedium, color = RoomTextPrimary)
                                VIPBadge(vip.level)
                            }
                            vip.perks.forEach { perk ->
                                Text("• $perk", style = MaterialTheme.typography.bodySmall, color = RoomTextSecondary)
                            }
                            Text(
                                text = if (vip.isComingSoon) "Coming Soon • Future Elite Tier" else "Requires ${formatCoins(vip.requiredPoints)} pts",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (vip.isComingSoon) RoomTextSecondary else LuxuryGoldBright
                            )
                        }
                        if (vip.isComingSoon) {
                            Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = RoomTextSecondary)
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (isCurrent) EmeraldBright else LuxuryGoldMid)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (isCurrent) "Active" else "Apply",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = RoomObsidian
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val EmeraldDeepCompat = Color(0xFF0A2E28)
