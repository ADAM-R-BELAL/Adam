package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PlayerProfileEntity
import com.example.ui.components.GlossyCandyButton
import com.example.ui.components.ResourceHUDRow
import com.example.ui.theme.BerryMagenta
import com.example.ui.theme.BerryMagentaDark
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldDark
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MintEmeraldDark
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SkySapphire
import com.example.ui.theme.SkySapphireDark

@Suppress("UNUSED_PARAMETER")
@Composable
fun HomeScreen(
    profile: PlayerProfileEntity,
    totalStars: Int,
    highestLevel: Int,
    nextLifeLabel: String?,
    hasDailyGift: Boolean,
    hasWheelSpin: Boolean,
    onPlayNow: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenDaily: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onRefillLivesClick: () -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "home_btn_pulse")
    val playPulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Reverse),
        label = "play_pulse",
    )

    val bgPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_bg_home_1798336220761)
    } else null
    val avatarPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_avatar_1798336222844)
    } else null

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = R.drawable.img_bg_home_1798336220761,
            contentDescription = stringResource(R.string.cd_home_bg),
            placeholder = bgPreview,
            error = bgPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DeepPlum.copy(alpha = 0.28f),
                            Color.Transparent,
                            DeepPlum.copy(alpha = 0.62f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ResourceHUDRow(
                lives = profile.lives,
                maxLives = profile.maxLives,
                coins = profile.coins,
                totalStars = totalStars,
                nextLifeLabel = nextLifeLabel,
                onLivesClick = onRefillLivesClick,
                onCoinsClick = onOpenShop,
                onSettingsClick = onOpenSettings,
            )

            // Quick player chip
            Row(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(DeepPlum.copy(alpha = 0.62f))
                    .border(1.5.dp, HoneyGold.copy(alpha = 0.65f), RoundedCornerShape(28.dp))
                    .clickable(onClick = onOpenProfile)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("home_profile_chip"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_avatar_1798336222844,
                    contentDescription = stringResource(R.string.cd_avatar),
                    placeholder = avatarPreview,
                    error = avatarPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, HoneyGold, CircleShape),
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "المرحلة الحالية: $highestLevel",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFFF3C4),
                    )
                }
            }

            Spacer(Modifier.weight(0.6f))

            // Hero Title Badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(RoyalPlum.copy(alpha = 0.85f), DeepPlum.copy(alpha = 0.9f)),
                        ),
                    )
                    .border(3.dp, HoneyGold, RoundedCornerShape(32.dp))
                    .padding(horizontal = 28.dp, vertical = 14.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = Color.White,
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.titleMedium,
                    color = HoneyGold,
                )
            }

            Spacer(Modifier.weight(0.8f))

            // Primary Play CTA
            GlossyCandyButton(
                text = "العب المرحلة $highestLevel",
                icon = Icons.Filled.PlayArrow,
                onClick = onPlayNow,
                topColor = MintEmerald,
                bottomColor = MintEmeraldDark,
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth(0.78f)
                    .scale(playPulse),
                tag = "home_play_button",
            )

            Spacer(Modifier.height(18.dp))

            // Quick navigation tiles grid
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HomeNavCard(
                        title = stringResource(R.string.level_map),
                        subtitle = "100 مرحلة",
                        icon = Icons.Filled.Map,
                        topColor = SkySapphire,
                        bottomColor = SkySapphireDark,
                        badge = false,
                        onClick = onOpenMap,
                        tag = "nav_map_card",
                        modifier = Modifier.weight(1f),
                    )
                    HomeNavCard(
                        title = stringResource(R.string.daily_rewards),
                        subtitle = "عجلة الحظ",
                        icon = Icons.Filled.CardGiftcard,
                        topColor = HoneyGold,
                        bottomColor = HoneyGoldDark,
                        contentColor = DeepPlum,
                        badge = hasDailyGift || hasWheelSpin,
                        onClick = onOpenDaily,
                        tag = "nav_daily_card",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HomeNavCard(
                        title = stringResource(R.string.shop),
                        subtitle = "التعزيزات",
                        icon = Icons.Filled.Storefront,
                        topColor = BerryMagenta,
                        bottomColor = BerryMagentaDark,
                        badge = false,
                        onClick = onOpenShop,
                        tag = "nav_shop_card",
                        modifier = Modifier.weight(1f),
                    )
                    HomeNavCard(
                        title = stringResource(R.string.profile),
                        subtitle = "الإنجازات",
                        icon = Icons.Filled.Person,
                        topColor = Color(0xFFA855F7),
                        bottomColor = Color(0xFF6B21A8),
                        badge = false,
                        onClick = onOpenProfile,
                        tag = "nav_profile_card",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun HomeNavCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    contentColor: Color = Color.White,
    badge: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .shadow(6.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(2.dp, Color.White.copy(alpha = 0.5f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag(tag),
    ) {
        if (badge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF1744))
                    .border(1.5.dp, Color.White, CircleShape),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                    ),
                    color = contentColor,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.85f),
                    maxLines = 1,
                )
            }
        }
    }
}

@Suppress("unused")
private val unusedIcon = Icons.Filled.Settings
@Suppress("unused")
private val unusedInsets = WindowInsets(0)
