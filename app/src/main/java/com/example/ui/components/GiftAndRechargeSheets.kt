package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CoinPackage
import com.example.data.model.Game
import com.example.data.model.Gift
import com.example.data.model.GiftCategory
import com.example.data.model.Transaction
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.HomeHeaderYellowTop
import com.example.ui.theme.LuxuryGoldBright
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldMid
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RoomBorderViolet
import com.example.ui.theme.RoomCardPlum
import com.example.ui.theme.RoomDarkPurple
import com.example.ui.theme.RoomObsidian
import com.example.ui.theme.RoomTextPrimary
import com.example.ui.theme.RoomTextSecondary
import com.example.ui.theme.RoyalPurple

@Composable
private fun AnuBottomSheet(
    containerColor: Color,
    contentColor: Color,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    BackHandler(onBack = onDismiss)
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = containerColor,
            contentColor = contentColor,
            border = BorderStroke(1.dp, RoomBorderViolet),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) { detectTapGestures { } }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 10.dp, bottom = 8.dp)
                        .size(width = 38.dp, height = 4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(RoomTextSecondary.copy(alpha = 0.45f))
                )
                content()
            }
        }
    }
}

@Composable
fun GiftBottomSheet(
    targetName: String,
    coinBalance: Long,
    gifts: List<Gift>,
    selectedCategory: GiftCategory,
    selectedGiftId: String?,
    quantity: Int,
    onSelectCategory: (GiftCategory) -> Unit,
    onSelectGift: (String) -> Unit,
    onSelectQuantity: (Int) -> Unit,
    onOpenRecharge: () -> Unit,
    onSendGift: () -> Unit,
    onDismiss: () -> Unit
) {
    val categoryGifts = remember(gifts, selectedCategory) {
        gifts.filter { it.category == selectedCategory }
    }

    AnuBottomSheet(
        onDismiss = onDismiss,
        containerColor = RoomObsidian,
        contentColor = RoomTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 390.dp)
                .padding(bottom = 12.dp)
                .testTag("gift_bottom_sheet")
        ) {
            // Header: Target + Balance + Recharge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Send Gift", style = MaterialTheme.typography.titleLarge, color = RoomTextPrimary)
                    Text("To: $targetName", style = MaterialTheme.typography.bodySmall, color = CyanNeon)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(RoomCardPlum)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = LuxuryGoldMid, modifier = Modifier.size(16.dp))
                        Text(formatCoins(coinBalance), style = MaterialTheme.typography.labelLarge, color = LuxuryGoldBright)
                    }
                    Surface(
                        onClick = onOpenRecharge,
                        shape = RoundedCornerShape(50),
                        color = HomeHeaderYellowTop,
                        modifier = Modifier.testTag("gift_sheet_recharge_button")
                    ) {
                        Text(
                            text = stringResource(R.string.gift_recharge),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = RoomObsidian,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Horizontal Category Tabs
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(GiftCategory.entries) { category ->
                    val selected = category == selectedCategory
                    Surface(
                        onClick = { onSelectCategory(category) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) RoyalPurple else RoomCardPlum,
                        border = BorderStroke(1.dp, if (selected) LuxuryGoldBright else RoomBorderViolet),
                        modifier = Modifier.testTag("gift_tab_${category.name.lowercase()}")
                    ) {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) RoomTextPrimary else RoomTextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4-Column Gift Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .heightIn(min = 110.dp, max = 196.dp)
            ) {
                items(categoryGifts, key = { it.id }) { gift ->
                    val isSelected = gift.id == selectedGiftId
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.04f else 1f,
                        animationSpec = spring(),
                        label = "gift_select"
                    )
                    Surface(
                        onClick = { onSelectGift(gift.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) RoomCardPlum else RoomDarkPurple,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 0.8.dp,
                            color = if (isSelected) LuxuryGoldBright else RoomBorderViolet
                        ),
                        modifier = Modifier
                            .scale(scale)
                            .testTag("gift_cell_${gift.id}")
                    ) {
                        Box(modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (gift.countryCode != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(RoomCardPlum),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CountryFlagBadge(countryCode = gift.countryCode)
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(gift.accentColor, gift.secondaryColor))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = giftIconVector(gift),
                                            contentDescription = gift.name,
                                            tint = RoomTextPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = gift.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoomTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = LuxuryGoldMid, modifier = Modifier.size(11.dp))
                                    Text(
                                        text = formatCoins(gift.priceCoins),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = LuxuryGoldBright,
                                        maxLines = 1
                                    )
                                }
                            }

                            if (gift.isPro || gift.vipRequired > 0) {
                                Text(
                                    text = if (gift.isPro) "PRO" else "VIP${gift.vipRequired}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.ExtraBold),
                                    color = RoomObsidian,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (gift.isPro) LuxuryGoldBright else EmeraldBright)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Quantity Selector & Send Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1, 5, 10, 99).forEach { qty ->
                        val active = quantity == qty
                        Surface(
                            onClick = { onSelectQuantity(qty) },
                            shape = RoundedCornerShape(50),
                            color = if (active) NeonPink else RoomCardPlum,
                            border = BorderStroke(1.dp, if (active) LuxuryGoldBright else RoomBorderViolet)
                        ) {
                            Text(
                                text = "x$qty",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoomTextPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = onSendGift,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LuxuryGoldMid,
                        contentColor = RoomObsidian
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("gift_send_confirm_button")
                ) {
                    Text(
                        text = stringResource(R.string.gift_send),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

private fun giftIconVector(gift: Gift): ImageVector = when {
    gift.id.contains("heart") -> Icons.Filled.Favorite
    gift.id.contains("corgi") || gift.id.contains("cat") -> Icons.Filled.Pets
    gift.id.contains("crown") || gift.id.contains("top1") -> Icons.Filled.WorkspacePremium
    gift.countryCode != null -> Icons.Filled.Public
    gift.isFullScreenAnimation -> Icons.Filled.AutoAwesome
    else -> Icons.Filled.CardGiftcard
}

@Composable
fun RechargeBottomSheet(
    coinBalance: Long,
    packages: List<CoinPackage>,
    transactions: List<Transaction>,
    onPurchasePackage: (CoinPackage, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedPayment by remember { mutableStateOf("Virtual Card") }
    val paymentMethods = listOf("Virtual Card", "Mobile Wallet", "Gift Voucher")

    AnuBottomSheet(
        onDismiss = onDismiss,
        containerColor = RoomDarkPurple,
        contentColor = RoomTextPrimary
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
                .testTag("recharge_bottom_sheet")
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Coin Recharge", style = MaterialTheme.typography.headlineSmall, color = RoomTextPrimary)
                        Text("Virtual entertainment coins (Demo)", style = MaterialTheme.typography.bodySmall, color = RoomTextSecondary)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(RoomCardPlum)
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = LuxuryGoldBright, modifier = Modifier.size(18.dp))
                        Text(formatCoins(coinBalance), style = MaterialTheme.typography.titleMedium, color = LuxuryGoldBright)
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, LuxuryGoldBright),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(LuxuryGoldDeep, NeonPink)))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = LuxuryGoldBright)
                        Text(
                            text = stringResource(R.string.recharge_promo_banner),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = RoomTextPrimary
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    paymentMethods.forEach { method ->
                        val active = method == selectedPayment
                        Surface(
                            onClick = { selectedPayment = method },
                            shape = RoundedCornerShape(50),
                            color = if (active) RoyalPurple else RoomCardPlum,
                            border = BorderStroke(1.dp, if (active) CyanNeon else RoomBorderViolet)
                        ) {
                            Text(
                                text = method,
                                style = MaterialTheme.typography.labelMedium,
                                color = RoomTextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            items(packages, key = { it.id }) { pack ->
                Surface(
                    onClick = { onPurchasePackage(pack, selectedPayment) },
                    shape = RoundedCornerShape(16.dp),
                    color = RoomCardPlum,
                    border = BorderStroke(1.dp, if (pack.promoTag != null) LuxuryGoldMid else RoomBorderViolet),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recharge_pack_${pack.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("${formatCoins(pack.baseCoins)} Coins", style = MaterialTheme.typography.titleMedium, color = RoomTextPrimary)
                                if (pack.promoTag != null) {
                                    Text(
                                        text = pack.promoTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoomObsidian,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(LuxuryGoldBright)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text("+${formatCoins(pack.bonusCoins)} bonus coins", style = MaterialTheme.typography.bodySmall, color = EmeraldBright)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(HomeHeaderYellowTop)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(pack.priceUsd, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = RoomObsidian)
                        }
                    }
                }
            }

            item {
                Text("Recent Transactions", style = MaterialTheme.typography.titleMedium, color = RoomTextPrimary)
            }
            items(transactions.take(5), key = { it.id }) { tx ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(RoomObsidian.copy(alpha = 0.65f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tx.title, style = MaterialTheme.typography.bodySmall, color = RoomTextPrimary)
                        Text("${tx.type} • ${tx.timestamp}", style = MaterialTheme.typography.labelSmall, color = RoomTextSecondary)
                    }
                    Text(
                        text = if (tx.amountDelta >= 0) "+${formatCoins(tx.amountDelta)}" else formatCoins(tx.amountDelta),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (tx.amountDelta >= 0) EmeraldBright else CrimsonRose
                    )
                }
            }
        }
    }
}

@Composable
fun VirtualGameModal(
    game: Game,
    coinBalance: Long,
    lastResultText: String?,
    onPlay: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    AnuBottomSheet(
        onDismiss = onDismiss,
        containerColor = RoomDarkPurple,
        contentColor = RoomTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("virtual_game_modal"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(game.accentColor, game.secondaryColor))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (game.name.contains("Dragon") || game.name.contains("Roulette")) Icons.Filled.Casino else Icons.Filled.SportsEsports,
                    contentDescription = game.name,
                    tint = RoomTextPrimary,
                    modifier = Modifier.size(36.dp)
                )
            }
            Text(game.name, style = MaterialTheme.typography.headlineSmall, color = RoomTextPrimary)
            Text(
                text = "Virtual Entertainment Mode • Balance: ${formatCoins(coinBalance)} coins",
                style = MaterialTheme.typography.bodySmall,
                color = CyanNeon
            )

            if (lastResultText != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoomCardPlum,
                    border = BorderStroke(1.dp, EmeraldBright),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = lastResultText,
                        style = MaterialTheme.typography.titleSmall,
                        color = LuxuryGoldBright,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(100L, 500L, 2000L).forEach { entry ->
                    Button(
                        onClick = { onPlay(entry) },
                        colors = ButtonDefaults.buttonColors(containerColor = game.accentColor, contentColor = RoomObsidian),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("play_game_${entry}")
                    ) {
                        Text("Play ${formatCoins(entry)}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
