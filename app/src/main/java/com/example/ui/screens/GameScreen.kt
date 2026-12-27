package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.BoosterKind
import com.example.data.local.PlayerProfileEntity
import com.example.game.BOARD_SIZE
import com.example.game.BoosterTool
import com.example.game.CandyColor
import com.example.game.GridPos
import com.example.game.LevelObjective
import com.example.game.ObjectiveType
import com.example.game.ObstacleType
import com.example.ui.components.BoardEffectsOverlay
import com.example.ui.components.candyPalette
import com.example.ui.components.drawCandyPiece
import com.example.ui.components.drawObstacleBadge
import com.example.ui.theme.BerryMagenta
import com.example.ui.theme.BoardCellDark
import com.example.ui.theme.BoardCellLight
import com.example.ui.theme.BoardFrameInner
import com.example.ui.theme.BoardFrameOuter
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.GoldStarActive
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SkySapphire
import com.example.ui.theme.VelvetNight
import com.example.viewmodel.ActiveGameState
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameScreen(
    state: ActiveGameState,
    profile: PlayerProfileEntity,
    onCellTap: (GridPos) -> Unit,
    onSwap: (GridPos, GridPos) -> Unit,
    onPauseClick: () -> Unit,
    onBoosterClick: (BoosterKind) -> Unit,
) {
    BackHandler {
        onPauseClick()
    }

    val shakeX = remember { Animatable(0f) }
    val shakeY = remember { Animatable(0f) }

    LaunchedEffect(state.shakeTrigger) {
        if (state.shakeIntensity > 0f && state.shakeTrigger > 0L) {
            val mag = state.shakeIntensity
            repeat(5) { i ->
                val dir = if (i % 2 == 0) 1f else -1f
                shakeX.animateTo(mag * dir, tween(30))
                shakeY.animateTo(mag * dir * 0.6f, tween(30))
            }
            shakeX.animateTo(0f, tween(40))
            shakeY.animateTo(0f, tween(40))
        }
    }

    val infinite = rememberInfiniteTransition(label = "board_fx")
    val pulsePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse_phase",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        VelvetNight,
                        DeepPlum,
                        RoyalPlum,
                        Color(0xFF4C1D5F),
                    ),
                ),
            ),
    ) {
        // Subtle animated starry candy bokeh backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0 until 28) {
                val sx = ((i * 73) % 100) / 100f * w
                val sy = ((i * 41) % 100) / 100f * h
                val twinkle = 0.2f + 0.55f * ((sin(pulsePhase * 6.28f + i) + 1f) / 2f)
                val rad = if (i % 4 == 0) 4.5f else 2.5f
                drawCircle(
                    color = if (i % 3 == 0) HoneyGold.copy(alpha = twinkle) else Color.White.copy(alpha = twinkle),
                    radius = rad,
                    center = Offset(sx, sy),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Game HUD
            GameTopHud(
                state = state,
                onPauseClick = onPauseClick,
            )

            // Active Booster Targeting Hint Banner
            if (state.activeTool != BoosterTool.NONE) {
                Text(
                    text = if (state.activeTool == BoosterTool.HAMMER) {
                        "وضع المطرقة: اضغط على أي حلوى أو عائق لتحطيمه"
                    } else {
                        "وضع القنبلة: اضغط على خلية لزرع قنبلة الألوان"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepPlum,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(HoneyGold)
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                )
            }

            // Responsive 9x9 Playable Candy Board
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                val boardSide = minOf(maxWidth, maxHeight)
                Box(
                    modifier = Modifier
                        .offset { IntOffset(shakeX.value.roundToInt(), shakeY.value.roundToInt()) }
                        .size(boardSide)
                        .shadow(16.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(listOf(BoardFrameOuter, BoardFrameInner)),
                        )
                        .border(3.5.dp, HoneyGold.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
                        .padding(6.dp),
                ) {
                    InteractiveCandyBoard(
                        state = state,
                        pulsePhase = pulsePhase,
                        onCellTap = onCellTap,
                        onSwap = onSwap,
                        modifier = Modifier.fillMaxSize().aspectRatio(1f),
                    )
                    BoardEffectsOverlay(
                        particles = state.particles,
                        beams = state.beams,
                        beamProgress = state.beamProgress,
                        shockwaves = state.shockwaves,
                        floatingTexts = state.floatingTexts,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Bottom Booster Bar
            BoosterBottomBar(
                profile = profile,
                activeTool = state.activeTool,
                onBoosterClick = onBoosterClick,
            )
        }
    }
}

@Composable
private fun GameTopHud(
    state: ActiveGameState,
    onPauseClick: () -> Unit,
) {
    val starsEarned = state.currentStarsEarned()
    val scoreFrac = (state.score.toFloat() / state.levelConfig.star3.coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(DeepPlum.copy(alpha = 0.78f))
            .border(2.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(24.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Moves badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (state.movesLeft <= 5) BerryMagenta else SkySapphire,
                    )
                    .border(2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("game_moves_badge"),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.movesLeft.toString(),
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                        color = Color.White,
                    )
                    Text(
                        text = stringResource(R.string.moves_label),
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
            }

            // Center Level + Score progress bar
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "مرحلة ${state.levelConfig.id}",
                        style = MaterialTheme.typography.titleMedium,
                        color = HoneyGold,
                    )
                    Text(
                        text = state.score.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        modifier = Modifier.testTag("game_score_text"),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(scoreFrac)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.horizontalGradient(listOf(BerryMagenta, HoneyGold)),
                            ),
                    )
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Spacer(Modifier.width(1.dp))
                        repeat(3) { i ->
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = if (i < starsEarned) GoldStarActive else Color.White.copy(alpha = 0.35f),
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onPauseClick,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                    .testTag("game_pause_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Pause,
                    contentDescription = stringResource(R.string.cd_pause),
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Objectives chips row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            state.levelConfig.objectives.forEachIndexed { idx, obj ->
                val remaining = state.objectivesProgressText(idx)
                ObjectiveChip(obj = obj, remaining = remaining)
                if (idx < state.levelConfig.objectives.lastIndex) {
                    Spacer(Modifier.width(8.dp))
                }
            }
        }
    }
}

@Composable
private fun ObjectiveChip(obj: LevelObjective, remaining: Int) {
    val done = remaining <= 0
    val swatchColor = when (obj.type) {
        ObjectiveType.SCORE -> HoneyGold
        ObjectiveType.CLEAR_FROST -> Color(0xFF93C5FD)
        ObjectiveType.CLEAR_CHOCOLATE -> Color(0xFF8D5524)
        ObjectiveType.COLLECT_COLOR -> candyPalette(obj.targetColor ?: CandyColor.RUBY).second
    }
    val label = when (obj.type) {
        ObjectiveType.SCORE -> "نقاط"
        ObjectiveType.CLEAR_FROST -> "جليد"
        ObjectiveType.CLEAR_CHOCOLATE -> "شوكو"
        ObjectiveType.COLLECT_COLOR -> obj.targetColor?.titleAr ?: "حلوى"
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (done) MintEmerald.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f))
            .border(1.dp, if (done) Color.White else swatchColor.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(swatchColor)
                .border(1.dp, Color.White, CircleShape),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = if (done) "$label ✓" else "$label: $remaining",
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
            color = Color.White,
        )
    }
}

@Composable
private fun InteractiveCandyBoard(
    state: ActiveGameState,
    pulsePhase: Float,
    onCellTap: (GridPos) -> Unit,
    onSwap: (GridPos, GridPos) -> Unit,
    modifier: Modifier = Modifier,
) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var dragStartCell by remember { mutableStateOf<GridPos?>(null) }
    var dragAccumulated by remember { mutableStateOf(Offset.Zero) }
    var dragTriggered by remember { mutableStateOf(false) }

    val thresholdPx = with(LocalDensity.current) { 18.dp.toPx() }

    Canvas(
        modifier = modifier
            .onSizeChanged { canvasSize = it }
            .pointerInput(state.board, state.isBusy, state.isPaused, state.outcome, state.activeTool) {
                detectTapGestures { offset ->
                    if (canvasSize.width == 0 || canvasSize.height == 0) return@detectTapGestures
                    val cellW = canvasSize.width.toFloat() / BOARD_SIZE
                    val cellH = canvasSize.height.toFloat() / BOARD_SIZE
                    val col = (offset.x / cellW).toInt().coerceIn(0, BOARD_SIZE - 1)
                    val row = (offset.y / cellH).toInt().coerceIn(0, BOARD_SIZE - 1)
                    onCellTap(GridPos(row, col))
                }
            }
            .pointerInput(state.board, state.isBusy, state.isPaused, state.outcome, state.activeTool) {
                detectDragGestures(
                    onDragStart = { offset ->
                        if (canvasSize.width == 0 || state.activeTool != BoosterTool.NONE) return@detectDragGestures
                        val cellW = canvasSize.width.toFloat() / BOARD_SIZE
                        val cellH = canvasSize.height.toFloat() / BOARD_SIZE
                        val col = (offset.x / cellW).toInt().coerceIn(0, BOARD_SIZE - 1)
                        val row = (offset.y / cellH).toInt().coerceIn(0, BOARD_SIZE - 1)
                        dragStartCell = GridPos(row, col)
                        dragAccumulated = Offset.Zero
                        dragTriggered = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (dragTriggered || dragStartCell == null) return@detectDragGestures
                        dragAccumulated += dragAmount
                        val dx = dragAccumulated.x
                        val dy = dragAccumulated.y
                        if (abs(dx) >= thresholdPx || abs(dy) >= thresholdPx) {
                            val start = dragStartCell ?: return@detectDragGestures
                            val target = if (abs(dx) > abs(dy)) {
                                GridPos(start.row, start.col + if (dx > 0) 1 else -1)
                            } else {
                                GridPos(start.row + if (dy > 0) 1 else -1, start.col)
                            }
                            if (target.row in 0 until BOARD_SIZE && target.col in 0 until BOARD_SIZE) {
                                dragTriggered = true
                                onSwap(start, target)
                            }
                        }
                    },
                    onDragEnd = {
                        dragStartCell = null
                        dragTriggered = false
                    },
                    onDragCancel = {
                        dragStartCell = null
                        dragTriggered = false
                    },
                )
            }
            .testTag("match3_board_canvas"),
    ) {
        val cellSize = size.width / BOARD_SIZE
        val swapAnim = state.swapAnim

        // 1. Checkerboard cell tiles & frost base
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val cell = state.board[r][c]
                if (!cell.active) continue
                val tl = Offset(c * cellSize, r * cellSize)
                val bg = if ((r + c) % 2 == 0) BoardCellLight else BoardCellDark
                drawRoundRect(
                    color = bg,
                    topLeft = Offset(tl.x + 1.5f, tl.y + 1.5f),
                    size = Size(cellSize - 3f, cellSize - 3f),
                    cornerRadius = CornerRadius(cellSize * 0.16f, cellSize * 0.16f),
                )
                if (cell.obstacle == ObstacleType.FROST_1 || cell.obstacle == ObstacleType.FROST_2) {
                    drawObstacleBadge(cell.obstacle, tl, cellSize)
                }
            }
        }

        // 2. Candy pieces + chocolates + locks
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val cell = state.board[r][c]
                if (!cell.active) continue
                val pos = GridPos(r, c)
                val tl = Offset(c * cellSize, r * cellSize)

                if (cell.obstacle == ObstacleType.CHOCOLATE) {
                    drawObstacleBadge(ObstacleType.CHOCOLATE, tl, cellSize)
                    continue
                }

                val candy = cell.candy ?: continue
                var cx = tl.x + cellSize / 2f
                var cy = tl.y + cellSize / 2f

                // Smooth swap offset interpolation
                if (swapAnim != null) {
                    if (pos == swapAnim.from) {
                        cx += (swapAnim.to.col - swapAnim.from.col) * cellSize * swapAnim.progress
                        cy += (swapAnim.to.row - swapAnim.from.row) * cellSize * swapAnim.progress
                    } else if (pos == swapAnim.to) {
                        cx += (swapAnim.from.col - swapAnim.to.col) * cellSize * swapAnim.progress
                        cy += (swapAnim.from.row - swapAnim.to.row) * cellSize * swapAnim.progress
                    }
                }

                // Subtle bounce drop when falling
                if (state.fallingOffset > 0f) {
                    cy -= state.fallingOffset * cellSize * 0.35f
                }

                val isClearing = pos in state.clearingCells
                val scale = if (isClearing) state.clearScale.coerceIn(0.05f, 1f) else 1f
                val isSelected = state.selectedCell == pos
                val isHinted = state.hintPair?.first == pos || state.hintPair?.second == pos

                drawCandyPiece(
                    candy = candy,
                    center = Offset(cx, cy),
                    radius = cellSize * 0.42f * scale,
                    pulsePhase = pulsePhase,
                    isSelected = isSelected,
                    isHinted = isHinted,
                )

                if (cell.obstacle == ObstacleType.LOCKED) {
                    drawObstacleBadge(ObstacleType.LOCKED, tl, cellSize)
                }
            }
        }
    }
}

@Composable
private fun BoosterBottomBar(
    profile: PlayerProfileEntity,
    activeTool: BoosterTool,
    onBoosterClick: (BoosterKind) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(DeepPlum.copy(alpha = 0.82f))
            .border(2.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoosterChip(
            label = "مطرقة",
            count = profile.hammerCount,
            icon = Icons.Filled.Build,
            selected = activeTool == BoosterTool.HAMMER,
            onClick = { onBoosterClick(BoosterKind.HAMMER) },
            tag = "booster_hammer",
        )
        BoosterChip(
            label = "قنبلة",
            count = profile.bombCount,
            icon = Icons.Filled.AutoAwesome,
            selected = activeTool == BoosterTool.COLOR_BOMB,
            onClick = { onBoosterClick(BoosterKind.COLOR_BOMB) },
            tag = "booster_bomb",
        )
        BoosterChip(
            label = "خلط",
            count = profile.shuffleCount,
            icon = Icons.Filled.Shuffle,
            selected = false,
            onClick = { onBoosterClick(BoosterKind.SHUFFLE) },
            tag = "booster_shuffle",
        )
        BoosterChip(
            label = "+5 حركات",
            count = profile.extraMovesCount,
            icon = Icons.Filled.AddCircle,
            selected = false,
            onClick = { onBoosterClick(BoosterKind.EXTRA_MOVES) },
            tag = "booster_moves",
        )
    }
}

@Composable
private fun BoosterChip(
    label: String,
    count: Int,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    val bg = when {
        selected -> Brush.verticalGradient(listOf(HoneyGold, Color(0xFFD97706)))
        count > 0 -> Brush.verticalGradient(listOf(BerryMagenta, Color(0xFF9D174D)))
        else -> Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF334155)))
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(
                width = if (selected) 2.5.dp else 1.5.dp,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.45f),
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(tag),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) DeepPlum else Color.White,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "×$count",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (selected) DeepPlum else HoneyGold,
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = if (selected) DeepPlum else Color.White,
                maxLines = 1,
            )
        }
    }
}
