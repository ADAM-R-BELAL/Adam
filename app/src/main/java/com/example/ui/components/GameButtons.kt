package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BerryMagenta
import com.example.ui.theme.BerryMagentaDark
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldDark

@Composable
fun GlossyCandyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topColor: Color = BerryMagenta,
    bottomColor: Color = BerryMagentaDark,
    contentColor: Color = Color.White,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    tag: String = "candy_button",
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
        label = "btn_scale",
    )

    val shape = RoundedCornerShape(26.dp)
    val bgTop = if (enabled) topColor else Color(0xFF94A3B8)
    val bgBottom = if (enabled) bottomColor else Color(0xFF64748B)

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(elevation = if (pressed) 2.dp else 8.dp, shape = shape, clip = false)
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(listOf(bgTop, bgBottom)),
            )
            .border(
                width = 2.dp,
                color = Color.White.copy(alpha = if (enabled) 0.55f else 0.25f),
                shape = shape,
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .heightIn(min = 52.dp)
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        // Glossy top highlight strip
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.86f)
                .padding(top = 1.dp)
                .size(height = 10.dp, width = 100.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.38f), Color.Transparent),
                    ),
                ),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun GoldCandyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    tag: String = "gold_button",
) {
    GlossyCandyButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        topColor = HoneyGold,
        bottomColor = HoneyGoldDark,
        contentColor = DeepPlum,
        icon = icon,
        enabled = enabled,
        tag = tag,
    )
}
