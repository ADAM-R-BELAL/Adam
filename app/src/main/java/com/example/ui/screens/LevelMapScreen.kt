package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.LevelProgressEntity
import com.example.game.LevelConfig
import com.example.game.LevelGenerator
import com.example.game.ObjectiveType
import com.example.ui.components.GlossyCandyButton
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.theme.BerryMagenta
import com.example.ui.theme.BerryMagentaDark
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.GoldStarActive
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MintEmeraldDark
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SkySapphire
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun LevelMapScreen(
    levels: List<LevelProgressEntity>,
    coins: Int,
    highestUnlocked: Int,
    previewConfig: LevelConfig?,
    onBack: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    onDismissPreview: () -> Unit,
    onStartLevel: (Int) -> Unit,
) {
    BackHandler(onBack = onBack)

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val mapById = levels.associateBy { it.levelId }
    val allIds = (1..100).toList()

    LaunchedEffect(highestUnlocked) {
        val targetIdx = (highestUnlocked - 2).coerceIn(0, 99)
        listState.scrollToItem(targetIdx)
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_bg_map_1798336222323)
    } else null

    val infinite = rememberInfiniteTransition(label = "node_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "pulse",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = R.drawable.img_bg_map_1798336222323,
            contentDescription = stringResource(R.string.cd_map_bg),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepPlum.copy(alpha = 0.22f)),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            ScreenHeaderBar(
                title = stringResource(R.string.level_map),
                coins = coins,
                onBack = onBack,
            )

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val maxW = maxWidth
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 92.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    itemsIndexed(allIds, key = { _, id -> id }) { idx, levelId ->
                        val config = LevelGenerator.getLevelConfig(levelId)
                        val prog = mapById[levelId] ?: LevelProgressEntity(levelId = levelId, unlocked = levelId == 1)
                        val isCurrent = levelId == highestUnlocked

                        // Biome milestone banner at start of each 20-level world
                        if (levelId == config.biome.startLevel) {
                            BiomeBanner(name = config.biome.nameAr, range = "${config.biome.startLevel} - ${config.biome.endLevel}")
                        }

                        // Sinusoidal winding sugar road offset
                        val wave = sin(idx * 0.75).toFloat()
                        val nextWave = sin((idx + 1) * 0.75).toFloat()
                        val maxShift = (maxW * 0.26f)
                        val xOffset = maxShift * wave

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (levelId < 100) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val cx = size.width / 2f
                                    val x1 = cx + (size.width * 0.26f) * wave
                                    val x2 = cx + (size.width * 0.26f) * nextWave
                                    drawLine(
                                        color = if (prog.unlocked) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.35f),
                                        start = Offset(x1, size.height * 0.5f),
                                        end = Offset(x2, size.height * 1.5f),
                                        strokeWidth = 10f,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f)),
                                    )
                                }
                            }

                            LevelNode(
                                levelId = levelId,
                                stars = prog.stars,
                                unlocked = prog.unlocked,
                                isCurrent = isCurrent,
                                scalePulse = if (isCurrent) pulse else 1f,
                                onClick = { onSelectLevel(levelId) },
                                modifier = Modifier.offset(x = xOffset),
                            )
                        }
                    }
                }

                FloatingActionButton(
                    onClick = {
                        scope.launch {
                            listState.animateScrollToItem((highestUnlocked - 2).coerceIn(0, 99))
                        }
                    },
                    containerColor = HoneyGold,
                    contentColor = DeepPlum,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .testTag("map_jump_current_fab"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = "المرحلة الحالية",
                    )
                }
            }
        }
    }

    if (previewConfig != null) {
        val prog = mapById[previewConfig.id]
        LevelPreviewDialog(
            config = previewConfig,
            bestScore = prog?.bestScore ?: 0,
            stars = prog?.stars ?: 0,
            onDismiss = onDismissPreview,
            onPlay = { onStartLevel(previewConfig.id) },
        )
    }
}

@Composable
private fun BiomeBanner(name: String, range: String) {
    Row(
        modifier = Modifier
            .padding(vertical = 10.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(listOf(RoyalPlum.copy(alpha = 0.9f), BerryMagentaDark.copy(alpha = 0.9f))),
            )
            .border(2.dp, HoneyGold, RoundedCornerShape(24.dp))
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = "($range)",
            style = MaterialTheme.typography.labelMedium,
            color = HoneyGold,
        )
    }
}

@Composable
private fun LevelNode(
    levelId: Int,
    stars: Int,
    unlocked: Boolean,
    isCurrent: Boolean,
    scalePulse: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val nodeBg = when {
        isCurrent -> listOf(MintEmerald, MintEmeraldDark)
        unlocked && stars == 3 -> listOf(HoneyGold, Color(0xFFD97706))
        unlocked -> listOf(BerryMagenta, BerryMagentaDark)
        else -> listOf(Color(0xFF94A3B8), Color(0xFF475569))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.scale(scalePulse),
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .shadow(if (isCurrent) 10.dp else 5.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.verticalGradient(nodeBg))
                .border(
                    width = if (isCurrent) 3.5.dp else 2.5.dp,
                    color = if (isCurrent) Color.White else Color.White.copy(alpha = 0.65f),
                    shape = CircleShape,
                )
                .clickable(onClick = onClick)
                .testTag("level_node_$levelId"),
            contentAlignment = Alignment.Center,
        ) {
            if (unlocked) {
                Text(
                    text = levelId.toString(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = if (stars == 3 && !isCurrent) DeepPlum else Color.White,
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "مغلقة",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        if (unlocked) {
            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                repeat(3) { i ->
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = if (i < stars) GoldStarActive else DeepPlum.copy(alpha = 0.45f),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelPreviewDialog(
    config: LevelConfig,
    bestScore: Int,
    stars: Int,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(listOf(RoyalPlum, DeepPlum)),
                )
                .border(3.dp, HoneyGold, RoundedCornerShape(28.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "المرحلة ${config.id}",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
            )
            Text(
                text = config.biome.nameAr,
                style = MaterialTheme.typography.bodyMedium,
                color = HoneyGold,
            )
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { i ->
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = if (i < stars) GoldStarActive else Color.White.copy(alpha = 0.25f),
                        modifier = Modifier.size(32.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "الأهداف:",
                    style = MaterialTheme.typography.titleMedium,
                    color = HoneyGold,
                )
                config.objectives.forEach { obj ->
                    val label = when (obj.type) {
                        ObjectiveType.SCORE -> "احصل على ${obj.targetCount} نقطة"
                        ObjectiveType.CLEAR_FROST -> "أزل ${obj.targetCount} طبقة جليد"
                        ObjectiveType.CLEAR_CHOCOLATE -> "حطّم ${obj.targetCount} قطعة شوكولاتة"
                        ObjectiveType.COLLECT_COLOR -> "اجمع ${obj.targetCount} من حلوى ${obj.targetColor?.titleAr ?: ""}"
                    }
                    Text(
                        text = "• $label",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                    )
                }
                Text(
                    text = "الحركات المتاحة: ${config.moves}",
                    style = MaterialTheme.typography.titleMedium,
                    color = SkySapphire,
                )
                if (bestScore > 0) {
                    Text(
                        text = "أفضل نتيجة: $bestScore",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFFF3C4),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            GlossyCandyButton(
                text = "ابدأ اللعب",
                icon = Icons.Filled.PlayArrow,
                onClick = onPlay,
                topColor = MintEmerald,
                bottomColor = MintEmeraldDark,
                modifier = Modifier.fillMaxWidth(),
                tag = "preview_play_button",
            )
        }
    }
}
