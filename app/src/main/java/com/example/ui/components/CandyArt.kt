package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.Candy
import com.example.game.CandyColor
import com.example.game.ObstacleType
import com.example.game.SpecialType
import com.example.ui.theme.CandyAmberDark
import com.example.ui.theme.CandyAmberLight
import com.example.ui.theme.CandyAmberMain
import com.example.ui.theme.CandyBerryDark
import com.example.ui.theme.CandyBerryLight
import com.example.ui.theme.CandyBerryMain
import com.example.ui.theme.CandyEmeraldDark
import com.example.ui.theme.CandyEmeraldLight
import com.example.ui.theme.CandyEmeraldMain
import com.example.ui.theme.CandyRubyDark
import com.example.ui.theme.CandyRubyLight
import com.example.ui.theme.CandyRubyMain
import com.example.ui.theme.CandySapphireDark
import com.example.ui.theme.CandySapphireLight
import com.example.ui.theme.CandySapphireMain
import com.example.ui.theme.CandyTangerineDark
import com.example.ui.theme.CandyTangerineLight
import com.example.ui.theme.CandyTangerineMain
import com.example.ui.theme.ChocolateDark
import com.example.ui.theme.ChocolateLight
import com.example.ui.theme.ChocolateMain
import com.example.ui.theme.FrostDark
import com.example.ui.theme.FrostLight
import com.example.ui.theme.HoneyGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun candyPalette(color: CandyColor): Triple<Color, Color, Color> = when (color) {
    CandyColor.RUBY -> Triple(CandyRubyLight, CandyRubyMain, CandyRubyDark)
    CandyColor.AMBER -> Triple(CandyAmberLight, CandyAmberMain, CandyAmberDark)
    CandyColor.EMERALD -> Triple(CandyEmeraldLight, CandyEmeraldMain, CandyEmeraldDark)
    CandyColor.SAPPHIRE -> Triple(CandySapphireLight, CandySapphireMain, CandySapphireDark)
    CandyColor.BERRY -> Triple(CandyBerryLight, CandyBerryMain, CandyBerryDark)
    CandyColor.TANGERINE -> Triple(CandyTangerineLight, CandyTangerineMain, CandyTangerineDark)
}

fun DrawScope.drawFrostObstacle(topLeft: Offset, cellSize: Float, isDouble: Boolean) {
    val pad = cellSize * 0.04f
    val rectSize = Size(cellSize - pad * 2, cellSize - pad * 2)
    val tl = Offset(topLeft.x + pad, topLeft.y + pad)
    val corner = CornerRadius(cellSize * 0.18f, cellSize * 0.18f)

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = if (isDouble) {
                listOf(Color(0xF0E0F2FE), Color(0xCC93C5FD), Color(0xDD3B82F6))
            } else {
                listOf(FrostLight.copy(alpha = 0.65f), FrostDark.copy(alpha = 0.48f))
            },
            start = tl,
            end = Offset(tl.x + rectSize.width, tl.y + rectSize.height),
        ),
        topLeft = tl,
        size = rectSize,
        cornerRadius = corner,
    )
    drawRoundRect(
        color = Color.White.copy(alpha = if (isDouble) 0.9f else 0.55f),
        topLeft = tl,
        size = rectSize,
        cornerRadius = corner,
        style = Stroke(width = if (isDouble) cellSize * 0.06f else cellSize * 0.035f),
    )
    if (isDouble) {
        // Crystal sheen lines inside double frost
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = Offset(tl.x + rectSize.width * 0.18f, tl.y + rectSize.height * 0.15f),
            end = Offset(tl.x + rectSize.width * 0.48f, tl.y + rectSize.height * 0.45f),
            strokeWidth = cellSize * 0.045f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color.White.copy(alpha = 0.65f),
            start = Offset(tl.x + rectSize.width * 0.55f, tl.y + rectSize.height * 0.55f),
            end = Offset(tl.x + rectSize.width * 0.82f, tl.y + rectSize.height * 0.82f),
            strokeWidth = cellSize * 0.035f,
            cap = StrokeCap.Round,
        )
    }
}

fun DrawScope.drawChocolateBlock(topLeft: Offset, cellSize: Float) {
    val pad = cellSize * 0.05f
    val size = cellSize - pad * 2
    val tl = Offset(topLeft.x + pad, topLeft.y + pad)
    val cr = CornerRadius(cellSize * 0.16f, cellSize * 0.16f)

    // Shadow
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.35f),
        topLeft = Offset(tl.x, tl.y + cellSize * 0.04f),
        size = Size(size, size),
        cornerRadius = cr,
    )
    // Outer cocoa body
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(ChocolateLight, ChocolateMain, ChocolateDark),
            start = tl,
            end = Offset(tl.x + size, tl.y + size),
        ),
        topLeft = tl,
        size = Size(size, size),
        cornerRadius = cr,
    )
    // Embossed inner square
    val innerPad = size * 0.16f
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(ChocolateLight.copy(alpha = 0.9f), ChocolateMain),
            start = Offset(tl.x + innerPad, tl.y + innerPad),
            end = Offset(tl.x + size - innerPad, tl.y + size - innerPad),
        ),
        topLeft = Offset(tl.x + innerPad, tl.y + innerPad),
        size = Size(size - innerPad * 2, size - innerPad * 2),
        cornerRadius = CornerRadius(cellSize * 0.1f, cellSize * 0.1f),
    )
    drawRoundRect(
        color = Color(0x55FFD7B5),
        topLeft = Offset(tl.x + innerPad, tl.y + innerPad),
        size = Size(size - innerPad * 2, size - innerPad * 2),
        cornerRadius = CornerRadius(cellSize * 0.1f, cellSize * 0.1f),
        style = Stroke(width = cellSize * 0.03f),
    )
}

fun DrawScope.drawLockOverlay(topLeft: Offset, cellSize: Float) {
    val cx = topLeft.x + cellSize / 2f
    val cy = topLeft.y + cellSize / 2f
    val pad = cellSize * 0.1f
    val strokeW = cellSize * 0.09f
    val silverBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8), Color(0xFFE2E8F0)),
        start = topLeft,
        end = Offset(topLeft.x + cellSize, topLeft.y + cellSize),
    )
    drawLine(
        brush = silverBrush,
        start = Offset(topLeft.x + pad, topLeft.y + pad),
        end = Offset(topLeft.x + cellSize - pad, topLeft.y + cellSize - pad),
        strokeWidth = strokeW,
        cap = StrokeCap.Round,
    )
    drawLine(
        brush = silverBrush,
        start = Offset(topLeft.x + cellSize - pad, topLeft.y + pad),
        end = Offset(topLeft.x + pad, topLeft.y + cellSize - pad),
        strokeWidth = strokeW,
        cap = StrokeCap.Round,
    )
    // Center rivet
    drawCircle(color = Color(0xFF475569), radius = cellSize * 0.1f, center = Offset(cx, cy))
    drawCircle(color = Color(0xFFF1F5F9), radius = cellSize * 0.06f, center = Offset(cx, cy - cellSize * 0.01f))
}

fun DrawScope.drawCandyPiece(
    candy: Candy,
    center: Offset,
    radius: Float,
    pulsePhase: Float = 0f,
    isSelected: Boolean = false,
    isHinted: Boolean = false,
) {
    if (radius <= 1f) return

    // Soft ambient shadow beneath every candy for 3D pop
    drawOval(
        color = Color.Black.copy(alpha = 0.28f),
        topLeft = Offset(center.x - radius * 0.78f, center.y + radius * 0.56f),
        size = Size(radius * 1.56f, radius * 0.42f),
    )

    if (isSelected) {
        drawCircle(
            color = HoneyGold.copy(alpha = 0.85f),
            radius = radius * 1.15f,
            center = center,
            style = Stroke(width = radius * 0.14f),
        )
    } else if (isHinted) {
        val alpha = 0.4f + 0.5f * ((sin(pulsePhase * 2f * PI.toFloat()) + 1f) / 2f)
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = radius * (1.06f + 0.08f * sin(pulsePhase * 2f * PI.toFloat())),
            center = center,
            style = Stroke(width = radius * 0.11f),
        )
    }

    when (candy.special) {
        SpecialType.COLOR_BOMB -> {
            drawColorBomb(center, radius, pulsePhase)
            return
        }
        SpecialType.SUPER_CANDY -> {
            drawSuperCandy(center, radius, pulsePhase)
            return
        }
        else -> Unit
    }

    // Wrapped foil glowing aura behind candy
    if (candy.special == SpecialType.WRAPPED) {
        val glow = 0.55f + 0.35f * sin(pulsePhase * 2f * PI.toFloat())
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF59D).copy(alpha = glow), Color(0xFFFF8F00).copy(alpha = glow * 0.5f), Color.Transparent),
                center = center,
                radius = radius * 1.32f,
            ),
            radius = radius * 1.32f,
            center = center,
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.88f),
            topLeft = Offset(center.x - radius * 0.96f, center.y - radius * 0.96f),
            size = Size(radius * 1.92f, radius * 1.92f),
            cornerRadius = CornerRadius(radius * 0.42f, radius * 0.42f),
            style = Stroke(width = radius * 0.12f),
        )
    }

    val (light, main, dark) = candyPalette(candy.color)
    val gradientBrush = Brush.radialGradient(
        colors = listOf(light, main, dark),
        center = Offset(center.x - radius * 0.28f, center.y - radius * 0.3f),
        radius = radius * 1.35f,
    )

    when (candy.color) {
        CandyColor.RUBY -> drawHeartGem(center, radius * 0.92f, gradientBrush, dark)
        CandyColor.AMBER -> drawHexDrop(center, radius * 0.9f, gradientBrush, dark)
        CandyColor.EMERALD -> drawCushionCandy(center, radius * 0.86f, gradientBrush, dark)
        CandyColor.SAPPHIRE -> drawDiamondTear(center, radius * 0.92f, gradientBrush, dark)
        CandyColor.BERRY -> drawBerrySphere(center, radius * 0.88f, gradientBrush, dark)
        CandyColor.TANGERINE -> drawStarburstCandy(center, radius * 0.92f, gradientBrush, dark)
    }

    // Crisp glossy top-left specular highlight
    drawOval(
        color = Color.White.copy(alpha = 0.62f),
        topLeft = Offset(center.x - radius * 0.46f, center.y - radius * 0.54f),
        size = Size(radius * 0.46f, radius * 0.24f),
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.8f),
        radius = radius * 0.08f,
        center = Offset(center.x + radius * 0.22f, center.y - radius * 0.4f),
    )

    // Striped candy bright luminous ribbons
    if (candy.special == SpecialType.STRIPED_H || candy.special == SpecialType.STRIPED_V) {
        val stripeAlpha = 0.88f + 0.12f * sin(pulsePhase * 4f * PI.toFloat())
        val offsets = listOf(-0.42f, 0f, 0.42f)
        if (candy.special == SpecialType.STRIPED_H) {
            offsets.forEach { o ->
                val y = center.y + radius * o
                val halfW = radius * (if (o == 0f) 0.82f else 0.62f)
                drawLine(
                    color = Color.White.copy(alpha = stripeAlpha),
                    start = Offset(center.x - halfW, y),
                    end = Offset(center.x + halfW, y),
                    strokeWidth = radius * 0.16f,
                    cap = StrokeCap.Round,
                )
            }
        } else {
            offsets.forEach { o ->
                val x = center.x + radius * o
                val halfH = radius * (if (o == 0f) 0.82f else 0.62f)
                drawLine(
                    color = Color.White.copy(alpha = stripeAlpha),
                    start = Offset(x, center.y - halfH),
                    end = Offset(x, center.y + halfH),
                    strokeWidth = radius * 0.16f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

private fun DrawScope.drawHeartGem(center: Offset, r: Float, brush: Brush, rim: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + r * 0.86f)
        cubicTo(
            center.x - r * 1.1f, center.y + r * 0.18f,
            center.x - r * 1.05f, center.y - r * 0.82f,
            center.x, center.y - r * 0.25f,
        )
        cubicTo(
            center.x + r * 1.05f, center.y - r * 0.82f,
            center.x + r * 1.1f, center.y + r * 0.18f,
            center.x, center.y + r * 0.86f,
        )
        close()
    }
    drawPath(path, brush)
    drawPath(path, color = rim.copy(alpha = 0.55f), style = Stroke(width = r * 0.08f))
}

private fun DrawScope.drawHexDrop(center: Offset, r: Float, brush: Brush, rim: Color) {
    val path = Path().apply {
        for (i in 0 until 6) {
            val angle = (PI / 3.0 * i - PI / 2.0).toFloat()
            val px = center.x + cos(angle) * r * 0.94f
            val py = center.y + sin(angle) * r * 0.94f
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(path, brush)
    drawPath(path, color = rim.copy(alpha = 0.5f), style = Stroke(width = r * 0.09f))
}

private fun DrawScope.drawCushionCandy(center: Offset, r: Float, brush: Brush, rim: Color) {
    val tl = Offset(center.x - r * 0.92f, center.y - r * 0.92f)
    val sz = Size(r * 1.84f, r * 1.84f)
    val cr = CornerRadius(r * 0.52f, r * 0.52f)
    drawRoundRect(brush, topLeft = tl, size = sz, cornerRadius = cr)
    drawRoundRect(color = rim.copy(alpha = 0.5f), topLeft = tl, size = sz, cornerRadius = cr, style = Stroke(width = r * 0.08f))
}

private fun DrawScope.drawDiamondTear(center: Offset, r: Float, brush: Brush, rim: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - r * 0.98f)
        quadraticTo(center.x + r * 0.95f, center.y, center.x, center.y + r * 0.98f)
        quadraticTo(center.x - r * 0.95f, center.y, center.x, center.y - r * 0.98f)
        close()
    }
    drawPath(path, brush)
    drawPath(path, color = rim.copy(alpha = 0.55f), style = Stroke(width = r * 0.08f))
}

private fun DrawScope.drawBerrySphere(center: Offset, r: Float, brush: Brush, rim: Color) {
    drawCircle(brush, radius = r * 0.95f, center = center)
    drawCircle(color = rim.copy(alpha = 0.5f), radius = r * 0.95f, center = center, style = Stroke(width = r * 0.08f))
    // Cute soft swirl ring inside grape orb
    drawArc(
        color = Color.White.copy(alpha = 0.25f),
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(center.x - r * 0.62f, center.y - r * 0.62f),
        size = Size(r * 1.24f, r * 1.24f),
        style = Stroke(width = r * 0.1f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawStarburstCandy(center: Offset, r: Float, brush: Brush, rim: Color) {
    val path = Path().apply {
        val points = 5
        val outer = r * 0.98f
        val inner = r * 0.64f
        for (i in 0 until points * 2) {
            val rad = if (i % 2 == 0) outer else inner
            val angle = (PI / points * i - PI / 2.0).toFloat()
            val px = center.x + cos(angle) * rad
            val py = center.y + sin(angle) * rad
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(path, brush)
    drawPath(path, color = rim.copy(alpha = 0.5f), style = Stroke(width = r * 0.08f))
}

private fun DrawScope.drawColorBomb(center: Offset, r: Float, pulsePhase: Float) {
    val scale = 1f + 0.05f * sin(pulsePhase * 2f * PI.toFloat())
    val rad = r * 0.92f * scale
    // Iridescent halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x88FF4081), Color(0x5500E5FF), Color.Transparent),
            center = center,
            radius = rad * 1.38f,
        ),
        radius = rad * 1.38f,
        center = center,
    )
    // Rich dark chocolate truffle core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF7B4830), Color(0xFF3E1F10), Color(0xFF1A0B05)),
            center = Offset(center.x - rad * 0.25f, center.y - rad * 0.25f),
            radius = rad * 1.3f,
        ),
        radius = rad,
        center = center,
    )
    // Rainbow sugar sprinkles orbiting the truffle
    val sprinkleColors = listOf(
        CandyRubyLight, CandyAmberLight, CandyEmeraldLight,
        CandySapphireLight, CandyBerryLight, CandyTangerineLight,
    )
    sprinkleColors.forEachIndexed { idx, col ->
        val angle = (pulsePhase * 2f * PI.toFloat()) + (idx * 2f * PI.toFloat() / sprinkleColors.size)
        val dotCenter = Offset(
            center.x + cos(angle) * rad * 0.58f,
            center.y + sin(angle) * rad * 0.58f,
        )
        drawCircle(color = col, radius = rad * 0.17f, center = dotCenter)
        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = rad * 0.06f, center = Offset(dotCenter.x - rad * 0.04f, dotCenter.y - rad * 0.04f))
    }
    drawCircle(color = Color.White, radius = rad * 0.22f, center = center)
    drawCircle(color = HoneyGold, radius = rad * 0.12f, center = center)
}

private fun DrawScope.drawSuperCandy(center: Offset, r: Float, pulsePhase: Float) {
    val rot = pulsePhase * 2f * PI.toFloat()
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF59D), Color(0xAAFF4081), Color.Transparent),
            center = center,
            radius = r * 1.45f,
        ),
        radius = r * 1.45f,
        center = center,
    )
    val star = Path().apply {
        val points = 8
        for (i in 0 until points * 2) {
            val rad = if (i % 2 == 0) r * 1.02f else r * 0.52f
            val angle = rot + (PI / points * i).toFloat()
            val px = center.x + cos(angle) * rad
            val py = center.y + sin(angle) * rad
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(
        path = star,
        brush = Brush.sweepGradient(
            colors = listOf(
                CandyRubyLight, CandyAmberLight, CandyEmeraldLight,
                CandySapphireLight, CandyBerryLight, CandyRubyLight,
            ),
            center = center,
        ),
    )
    drawCircle(color = Color.White, radius = r * 0.36f, center = center)
    drawCircle(color = HoneyGold, radius = r * 0.22f, center = center)
}

fun DrawScope.drawObstacleBadge(obstacle: ObstacleType, topLeft: Offset, cellSize: Float) {
    when (obstacle) {
        ObstacleType.FROST_1 -> drawFrostObstacle(topLeft, cellSize, isDouble = false)
        ObstacleType.FROST_2 -> drawFrostObstacle(topLeft, cellSize, isDouble = true)
        ObstacleType.CHOCOLATE -> drawChocolateBlock(topLeft, cellSize)
        ObstacleType.LOCKED -> drawLockOverlay(topLeft, cellSize)
        ObstacleType.NONE -> Unit
    }
}

@Suppress("unused")
private fun Rect.shrinkBy(amount: Float): Rect = Rect(left + amount, top + amount, right - amount, bottom - amount)
