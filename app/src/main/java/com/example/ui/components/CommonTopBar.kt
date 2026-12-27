package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BerryMagenta
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.GoldStarActive
import com.example.ui.theme.HoneyGold

@Composable
fun ResourceHUDRow(
    lives: Int,
    maxLives: Int,
    coins: Int,
    totalStars: Int,
    nextLifeLabel: String?,
    onLivesClick: () -> Unit,
    onCoinsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            HudPill(
                icon = Icons.Filled.Favorite,
                iconTint = BerryMagenta,
                value = if (nextLifeLabel != null && lives < maxLives) "$lives • $nextLifeLabel" else "$lives/$maxLives",
                contentDescription = stringResource(R.string.cd_life),
                onClick = onLivesClick,
                tag = "hud_lives_pill",
            )
            HudPill(
                icon = Icons.Filled.MonetizationOn,
                iconTint = HoneyGold,
                value = coins.toString(),
                contentDescription = stringResource(R.string.cd_coin),
                onClick = onCoinsClick,
                tag = "hud_coins_pill",
            )
            HudPill(
                icon = Icons.Filled.Star,
                iconTint = GoldStarActive,
                value = totalStars.toString(),
                contentDescription = stringResource(R.string.cd_star),
                onClick = null,
                tag = "hud_stars_pill",
            )
        }
        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .clip(CircleShape)
                .background(DeepPlum.copy(alpha = 0.65f))
                .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                .testTag("settings_icon_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = stringResource(R.string.cd_settings),
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
fun HudPill(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    contentDescription: String,
    onClick: (() -> Unit)?,
    tag: String,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(DeepPlum.copy(alpha = 0.72f))
            .border(1.5.dp, Color.White.copy(alpha = 0.35f), shape)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
            )
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(tag),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = value,
                color = Color.White,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
fun ScreenHeaderBar(
    title: String,
    coins: Int? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .clip(CircleShape)
                .background(DeepPlum.copy(alpha = 0.72f))
                .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                .testTag("back_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(DeepPlum.copy(alpha = 0.55f))
                .padding(horizontal = 18.dp, vertical = 4.dp),
        )
        if (coins != null) {
            HudPill(
                icon = Icons.Filled.MonetizationOn,
                iconTint = HoneyGold,
                value = coins.toString(),
                contentDescription = stringResource(R.string.cd_coin),
                onClick = null,
                tag = "header_coins_pill",
            )
        } else {
            Spacer(Modifier.size(48.dp))
        }
    }
}
