package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.EconomyConfig
import com.example.ui.components.GlossyCandyButton
import com.example.ui.components.GoldCandyButton
import com.example.ui.theme.BerryMagenta
import com.example.ui.theme.BerryMagentaDark
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.GoldStarActive
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MintEmeraldDark
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SkySapphire
import com.example.ui.theme.SkySapphireDark
import com.example.viewmodel.ActiveGameState
import kotlinx.coroutines.delay

@Composable
fun PauseDialog(
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMap: () -> Unit,
    onHome: () -> Unit,
) {
    Dialog(onDismissRequest = onResume) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(RoyalPlum, DeepPlum)))
                .border(3.dp, HoneyGold, RoundedCornerShape(28.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.paused),
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
            )
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.sound_effects), color = Color.White, style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = soundEnabled,
                    onCheckedChange = onToggleSound,
                    colors = SwitchDefaults.colors(checkedThumbColor = HoneyGold, checkedTrackColor = BerryMagenta),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.background_music), color = Color.White, style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = musicEnabled,
                    onCheckedChange = onToggleMusic,
                    colors = SwitchDefaults.colors(checkedThumbColor = HoneyGold, checkedTrackColor = BerryMagenta),
                )
            }

            Spacer(Modifier.height(18.dp))

            GlossyCandyButton(
                text = stringResource(R.string.resume),
                icon = Icons.Filled.PlayArrow,
                onClick = onResume,
                topColor = MintEmerald,
                bottomColor = MintEmeraldDark,
                modifier = Modifier.fillMaxWidth(),
                tag = "pause_resume_button",
            )
            Spacer(Modifier.height(10.dp))
            GlossyCandyButton(
                text = stringResource(R.string.restart),
                icon = Icons.Filled.Refresh,
                onClick = onRestart,
                topColor = SkySapphire,
                bottomColor = SkySapphireDark,
                modifier = Modifier.fillMaxWidth(),
                tag = "pause_restart_button",
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GlossyCandyButton(
                    text = "الخريطة",
                    icon = Icons.Filled.Map,
                    onClick = onMap,
                    modifier = Modifier.weight(1f),
                    tag = "pause_map_button",
                )
                GlossyCandyButton(
                    text = "الرئيسية",
                    icon = Icons.Filled.Home,
                    onClick = onHome,
                    topColor = Color(0xFF9333EA),
                    bottomColor = Color(0xFF581C87),
                    modifier = Modifier.weight(1f),
                    tag = "pause_home_button",
                )
            }
        }
    }
}

@Composable
fun VictoryDialog(
    state: ActiveGameState,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onMap: () -> Unit,
) {
    val starScales = remember { List(3) { Animatable(0f) } }
    val confettiFall = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        for (i in 0 until state.earnedStars.coerceIn(0, 3)) {
            starScales[i].animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 260f))
            delay(120L)
        }
        confettiFall.animateTo(1f, spring(stiffness = 45f))
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle celebratory confetti overlay
            Canvas(modifier = Modifier.matchParentSize()) {
                val colors = listOf(GoldStarActive, BerryMagenta, SkySapphire, MintEmerald, Color.White)
                for (i in 0 until 24) {
                    val x = ((i * 53) % 100) / 100f * size.width
                    val y = (((i * 29) % 100) / 100f + confettiFall.value * 0.25f) * size.height
                    drawCircle(
                        color = colors[i % colors.size].copy(alpha = 0.7f),
                        radius = if (i % 3 == 0) 7f else 5f,
                        center = Offset(x, y % size.height),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF6B21A8), DeepPlum)))
                    .border(3.5.dp, HoneyGold, RoundedCornerShape(30.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.victory_title),
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 30.sp),
                    color = HoneyGold,
                )
                Text(
                    text = "أنهيت المرحلة ${state.levelConfig.id}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.9f),
                )
                if (state.isNewBest) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "رقم قياسي جديد!",
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepPlum,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(HoneyGold)
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                    )
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(3) { i ->
                        val earned = i < state.earnedStars
                        val scale = if (earned) starScales[i].value.coerceAtLeast(0.1f) else 0.85f
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (earned) GoldStarActive else Color.White.copy(alpha = 0.22f),
                            modifier = Modifier
                                .size(if (i == 1) 58.dp else 46.dp)
                                .scale(scale),
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.score_label), color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
                        Text(state.score.toString(), color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("العملات", color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.MonetizationOn, null, tint = HoneyGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("+${state.earnedCoins}", color = HoneyGold, style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                if (state.levelConfig.id < EconomyConfig.TOTAL_LEVELS) {
                    GlossyCandyButton(
                        text = stringResource(R.string.next_level),
                        icon = Icons.Filled.PlayArrow,
                        onClick = onNextLevel,
                        topColor = MintEmerald,
                        bottomColor = MintEmeraldDark,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "victory_next_button",
                    )
                    Spacer(Modifier.height(10.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GlossyCandyButton(
                        text = "إعادة",
                        icon = Icons.Filled.Refresh,
                        onClick = onReplay,
                        topColor = SkySapphire,
                        bottomColor = SkySapphireDark,
                        modifier = Modifier.weight(1f),
                        tag = "victory_replay_button",
                    )
                    GlossyCandyButton(
                        text = "الخريطة",
                        icon = Icons.Filled.Map,
                        onClick = onMap,
                        modifier = Modifier.weight(1f),
                        tag = "victory_map_button",
                    )
                }
            }
        }
    }
}

@Composable
fun DefeatDialog(
    state: ActiveGameState,
    userCoins: Int,
    onContinueMoves: () -> Unit,
    onRetry: () -> Unit,
    onMap: () -> Unit,
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF881337), DeepPlum)))
                .border(3.dp, BerryMagenta, RoundedCornerShape(30.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.defeat_title),
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 28.sp),
                color = Color.White,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "اقتربت كثيراً! يمكنك إضافة 5 حركات والمتابعة الآن",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("النتيجة: ", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.titleMedium)
                Text(state.score.toString(), color = HoneyGold, style = MaterialTheme.typography.headlineMedium)
            }

            Spacer(Modifier.height(18.dp))
            GoldCandyButton(
                text = "+5 حركات (${EconomyConfig.CONTINUE_MOVES_COST} عملة)",
                icon = Icons.Filled.AddCircle,
                onClick = onContinueMoves,
                enabled = userCoins >= EconomyConfig.CONTINUE_MOVES_COST,
                modifier = Modifier.fillMaxWidth(),
                tag = "defeat_continue_button",
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GlossyCandyButton(
                    text = stringResource(R.string.try_again),
                    icon = Icons.Filled.Refresh,
                    onClick = onRetry,
                    topColor = BerryMagenta,
                    bottomColor = BerryMagentaDark,
                    modifier = Modifier.weight(1f),
                    tag = "defeat_retry_button",
                )
                GlossyCandyButton(
                    text = "الخريطة",
                    icon = Icons.Filled.Map,
                    onClick = onMap,
                    topColor = SkySapphire,
                    bottomColor = SkySapphireDark,
                    modifier = Modifier.weight(1f),
                    tag = "defeat_map_button",
                )
            }
        }
    }
}

@Composable
fun NoLivesDialog(
    nextLifeLabel: String?,
    userCoins: Int,
    onRefill: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(RoyalPlum, DeepPlum)))
                .border(3.dp, BerryMagenta, RoundedCornerShape(28.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(BerryMagenta.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Favorite, null, tint = BerryMagenta, modifier = Modifier.size(42.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.no_lives_title),
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.no_lives_desc),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
            )
            if (nextLifeLabel != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "الروح القادمة خلال: $nextLifeLabel",
                    style = MaterialTheme.typography.titleMedium,
                    color = HoneyGold,
                )
            }
            Spacer(Modifier.height(18.dp))
            GoldCandyButton(
                text = stringResource(R.string.refill_lives),
                icon = Icons.Filled.Favorite,
                onClick = onRefill,
                enabled = userCoins >= EconomyConfig.REFILL_LIVES_COST,
                modifier = Modifier.fillMaxWidth(),
                tag = "no_lives_refill_button",
            )
            Spacer(Modifier.height(10.dp))
            GlossyCandyButton(
                text = "حسناً",
                onClick = onDismiss,
                topColor = Color(0xFF64748B),
                bottomColor = Color(0xFF334155),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
