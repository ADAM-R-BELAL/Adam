package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.local.DailyRewardDef
import com.example.data.local.EconomyConfig
import com.example.data.local.PlayerProfileEntity
import com.example.ui.components.GlossyCandyButton
import com.example.ui.components.GoldCandyButton
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.theme.BerryMagenta
import com.example.ui.theme.CandyAmberMain
import com.example.ui.theme.CandyBerryMain
import com.example.ui.theme.CandyEmeraldMain
import com.example.ui.theme.CandyRubyMain
import com.example.ui.theme.CandySapphireMain
import com.example.ui.theme.CandyTangerineMain
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MintEmeraldDark
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.VelvetNight
import com.example.viewmodel.WheelPrizeInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun DailyRewardsScreen(
    profile: PlayerProfileEntity,
    isDailyAvailable: Boolean,
    isWheelAvailable: Boolean,
    wheelSlices: List<String>,
    claimedDailyDialog: DailyRewardDef?,
    wheelPrizeDialog: WheelPrizeInfo?,
    onBack: () -> Unit,
    onClaimDaily: () -> Unit,
    onDismissDailyDialog: () -> Unit,
    onWheelTick: () -> Unit,
    onWheelFinished: (Int) -> Unit,
    onDismissWheelPrize: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }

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
                title = stringResource(R.string.daily_rewards),
                coins = profile.coins,
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // 7-Day Daily Streak Card
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(2.dp, HoneyGold.copy(alpha = 0.7f), RoundedCornerShape(26.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CardGiftcard, null, tint = HoneyGold, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "مكافأة الدخول اليومي",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "سلسلتك الحالية: ${profile.currentStreak} أيام",
                            style = MaterialTheme.typography.bodyMedium,
                            color = HoneyGold,
                        )
                        Spacer(Modifier.height(12.dp))

                        // 2 rows covering 7 days cleanly
                        val firstRow = EconomyConfig.DAILY_REWARDS.take(4)
                        val secondRow = EconomyConfig.DAILY_REWARDS.drop(4)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            firstRow.forEach { dayDef ->
                                DayBox(
                                    dayDef = dayDef,
                                    claimed = dayDef.day <= profile.currentStreak && !isDailyAvailable || dayDef.day < profile.currentStreak,
                                    isToday = isDailyAvailable && dayDef.day == (profile.currentStreak % 7) + 1,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            secondRow.forEach { dayDef ->
                                DayBox(
                                    dayDef = dayDef,
                                    claimed = dayDef.day <= profile.currentStreak && !isDailyAvailable || dayDef.day < profile.currentStreak,
                                    isToday = isDailyAvailable && dayDef.day == (profile.currentStreak % 7) + 1,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        GlossyCandyButton(
                            text = if (isDailyAvailable) stringResource(R.string.claim_reward) else stringResource(R.string.claimed),
                            icon = if (isDailyAvailable) Icons.Filled.CardGiftcard else Icons.Filled.CheckCircle,
                            enabled = isDailyAvailable,
                            onClick = onClaimDaily,
                            topColor = MintEmerald,
                            bottomColor = MintEmeraldDark,
                            modifier = Modifier.fillMaxWidth(),
                            tag = "claim_daily_button",
                        )
                    }
                }

                // Spinning Lucky Wheel Card
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .border(2.dp, BerryMagenta.copy(alpha = 0.7f), RoundedCornerShape(26.dp))
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Casino, null, tint = HoneyGold, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "عجلة الحظ اليومية",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                        }
                        Spacer(Modifier.height(14.dp))

                        Box(
                            modifier = Modifier.size(264.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            LuckyWheelCanvas(
                                slices = wheelSlices,
                                modifier = Modifier
                                    .size(246.dp)
                                    .rotate(rotation.value),
                            )
                            // Top pointer arrow
                            Canvas(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .size(34.dp),
                            ) {
                                val path = Path().apply {
                                    moveTo(size.width / 2f, size.height)
                                    lineTo(0f, 0f)
                                    lineTo(size.width, 0f)
                                    close()
                                }
                                drawPath(path, HoneyGold)
                                drawPath(path, DeepPlum, style = Stroke(width = 4f))
                            }
                            // Center hub
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(HoneyGold)
                                    .border(3.dp, Color.White, CircleShape),
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        GoldCandyButton(
                            text = if (isWheelAvailable) stringResource(R.string.spin_wheel) else "عد غداً لدورة جديدة",
                            icon = Icons.Filled.Casino,
                            enabled = isWheelAvailable && !isSpinning,
                            onClick = {
                                if (isSpinning || !isWheelAvailable) return@GoldCandyButton
                                isSpinning = true
                                val targetSlice = Random.nextInt(wheelSlices.size)
                                val sliceAngle = 360f / wheelSlices.size
                                val pointerTarget = 270f - (targetSlice * sliceAngle + sliceAngle / 2f)
                                val currentMod = rotation.value % 360f
                                val delta = (pointerTarget - currentMod + 720f) % 360f
                                val finalAngle = rotation.value + 360f * 5f + delta

                                scope.launch {
                                    val tickJob = launch {
                                        repeat(14) {
                                            onWheelTick()
                                            delay(160L + it * 18L)
                                        }
                                    }
                                    rotation.animateTo(
                                        targetValue = finalAngle,
                                        animationSpec = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
                                    )
                                    tickJob.cancel()
                                    isSpinning = false
                                    onWheelFinished(targetSlice)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            tag = "spin_wheel_button",
                        )
                    }
                }
            }
        }
    }

    if (claimedDailyDialog != null) {
        PrizePopupDialog(
            title = "مكافأة اليوم ${claimedDailyDialog.day}!",
            prizeText = claimedDailyDialog.labelAr,
            onDismiss = onDismissDailyDialog,
        )
    }
    if (wheelPrizeDialog != null) {
        PrizePopupDialog(
            title = "مبروك!",
            prizeText = "ربحت: ${wheelPrizeDialog.titleAr}",
            onDismiss = onDismissWheelPrize,
        )
    }
}

@Composable
private fun DayBox(
    dayDef: DailyRewardDef,
    claimed: Boolean,
    isToday: Boolean,
    modifier: Modifier = Modifier,
) {
    val bg = when {
        isToday -> HoneyGold
        claimed -> MintEmerald.copy(alpha = 0.7f)
        else -> Color.White.copy(alpha = 0.14f)
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(
                width = if (isToday) 2.5.dp else 1.dp,
                color = if (isToday) Color.White else Color.White.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp),
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "يوم ${dayDef.day}",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = if (isToday) DeepPlum else Color.White,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (claimed) "✓" else "${dayDef.coins}",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
            color = if (isToday) DeepPlum else Color.White,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun LuckyWheelCanvas(
    slices: List<String>,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val colors = listOf(
        CandyRubyMain, CandyAmberMain, CandyEmeraldMain,
        CandySapphireMain, CandyBerryMain, CandyTangerineMain,
    )

    Canvas(modifier = modifier) {
        val sweep = 360f / slices.size
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        slices.forEachIndexed { idx, label ->
            val start = idx * sweep
            drawArc(
                color = colors[idx % colors.size],
                startAngle = start,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = Offset.Zero,
                size = Size(size.width, size.height),
            )
            drawArc(
                color = Color.White,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = true,
                style = Stroke(width = 4f),
            )

            // Slice label centered along angle bisector
            val midRad = ((start + sweep / 2f) * PI / 180.0)
            val tx = center.x + (cos(midRad) * radius * 0.56f).toFloat()
            val ty = center.y + (sin(midRad) * radius * 0.56f).toFloat()
            val measured = measurer.measure(
                text = label,
                style = TextStyle(
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = Color.White,
                ),
            )
            drawText(
                measured,
                topLeft = Offset(tx - measured.size.width / 2f, ty - measured.size.height / 2f),
            )
        }
        drawCircle(color = HoneyGold, radius = radius, center = center, style = Stroke(width = 10f))
    }
}

@Composable
private fun PrizePopupDialog(
    title: String,
    prizeText: String,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(RoyalPlum, DeepPlum)))
                .border(3.dp, HoneyGold, RoundedCornerShape(28.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Filled.CardGiftcard, null, tint = HoneyGold, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.headlineLarge, color = HoneyGold)
            Spacer(Modifier.height(6.dp))
            Text(prizeText, style = MaterialTheme.typography.titleLarge, color = Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.height(18.dp))
            GoldCandyButton(
                text = "رائع!",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                tag = "prize_ok_button",
            )
        }
    }
}
