package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.BoosterKind
import com.example.data.local.EconomyConfig
import com.example.data.local.PlayerProfileEntity
import com.example.ui.components.GlossyCandyButton
import com.example.ui.components.GoldCandyButton
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.theme.BerryMagenta
import com.example.ui.theme.BerryMagentaDark
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MintEmeraldDark
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SkySapphire
import com.example.ui.theme.VelvetNight

@Composable
fun ShopScreen(
    profile: PlayerProfileEntity,
    onBack: () -> Unit,
    onBuyBooster: (BoosterKind) -> Unit,
    onBuyBundle: () -> Unit,
    onRefillLives: () -> Unit,
    onGoDailyRewards: () -> Unit,
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RoyalPlum, DeepPlum, VelvetNight))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            ScreenHeaderBar(
                title = stringResource(R.string.shop),
                coins = profile.coins,
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Featured Royal Bundle
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                Brush.linearGradient(listOf(BerryMagenta, Color(0xFF7E22CE))),
                            )
                            .border(2.5.dp, HoneyGold, RoundedCornerShape(26.dp))
                            .padding(18.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AutoAwesome, null, tint = HoneyGold, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "الحزمة الملكية الخاصة",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "2 مطرقة + 1 قنبلة ألوان + 2 خلط ذكي + 5 حركات إضافية",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFFFFF3C4),
                        )
                        Spacer(Modifier.height(12.dp))
                        GoldCandyButton(
                            text = "شراء بـ ${EconomyConfig.BUNDLE_COST} عملة",
                            icon = Icons.Filled.MonetizationOn,
                            onClick = onBuyBundle,
                            enabled = profile.coins >= EconomyConfig.BUNDLE_COST,
                            modifier = Modifier.fillMaxWidth(),
                            tag = "shop_buy_bundle",
                        )
                    }
                }

                // Lives Refill card
                item {
                    val needsRefill = profile.lives < profile.maxLives
                    ShopRowCard(
                        icon = Icons.Filled.Favorite,
                        iconTint = BerryMagenta,
                        title = "شحن الأرواح بالكامل",
                        subtitle = "لديك الآن ${profile.lives} من ${profile.maxLives} أرواح",
                        priceText = if (needsRefill) "${EconomyConfig.REFILL_LIVES_COST}" else "ممتلئة",
                        enabled = needsRefill && profile.coins >= EconomyConfig.REFILL_LIVES_COST,
                        onBuy = onRefillLives,
                        tag = "shop_refill_lives",
                    )
                }

                // Boosters
                items(BoosterKind.entries) { kind ->
                    val owned = when (kind) {
                        BoosterKind.HAMMER -> profile.hammerCount
                        BoosterKind.COLOR_BOMB -> profile.bombCount
                        BoosterKind.SHUFFLE -> profile.shuffleCount
                        BoosterKind.EXTRA_MOVES -> profile.extraMovesCount
                    }
                    val icon = when (kind) {
                        BoosterKind.HAMMER -> Icons.Filled.Build
                        BoosterKind.COLOR_BOMB -> Icons.Filled.AutoAwesome
                        BoosterKind.SHUFFLE -> Icons.Filled.Shuffle
                        BoosterKind.EXTRA_MOVES -> Icons.Filled.AddCircle
                    }
                    val tint = when (kind) {
                        BoosterKind.HAMMER -> HoneyGold
                        BoosterKind.COLOR_BOMB -> Color(0xFFD8B4FE)
                        BoosterKind.SHUFFLE -> SkySapphire
                        BoosterKind.EXTRA_MOVES -> MintEmerald
                    }
                    ShopRowCard(
                        icon = icon,
                        iconTint = tint,
                        title = "${kind.titleAr} (×$owned)",
                        subtitle = kind.descAr,
                        priceText = "${kind.costCoins}",
                        enabled = profile.coins >= kind.costCoins,
                        onBuy = { onBuyBooster(kind) },
                        tag = "shop_buy_${kind.name.lowercase()}",
                    )
                }

                // Free Coins daily hint card
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .border(1.5.dp, HoneyGold.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.CardGiftcard, null, tint = HoneyGold, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("هل تحتاج عملات مجانية؟", color = Color.White, style = MaterialTheme.typography.titleMedium)
                                Text("استلم هدية اليوم وأدر عجلة الحظ!", color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        GlossyCandyButton(
                            text = "الهدايا",
                            onClick = onGoDailyRewards,
                            topColor = MintEmerald,
                            bottomColor = MintEmeraldDark,
                            tag = "shop_goto_daily",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopRowCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    priceText: String,
    enabled: Boolean,
    onBuy: () -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(DeepPlum.copy(alpha = 0.8f))
                    .border(2.dp, iconTint.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp), color = Color.White.copy(alpha = 0.78f))
            }
        }
        Spacer(Modifier.width(10.dp))
        GlossyCandyButton(
            text = priceText,
            onClick = onBuy,
            enabled = enabled,
            topColor = BerryMagenta,
            bottomColor = BerryMagentaDark,
            tag = tag,
        )
    }
}
