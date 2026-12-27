package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.game.BOARD_SIZE
import com.example.game.BlastBeam
import com.example.game.CandyColor
import com.example.ui.theme.DisplayFontFamily
import kotlin.math.cos
import kotlin.math.sin

@Immutable
data class ParticleItem(
    val x: Float,       // normalized 0..1 of board width
    val y: Float,       // normalized 0..1 of board height
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color,
    val progress: Float, // 0..1
)

@Immutable
data class FloatingTextItem(
    val id: Long,
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val progress: Float,
    val isBig: Boolean = false,
)

@Immutable
data class ActiveShockwave(
    val x: Float,
    val y: Float,
    val color: Color,
    val progress: Float,
)

@Composable
fun BoardEffectsOverlay(
    particles: List<ParticleItem>,
    beams: List<BlastBeam>,
    beamProgress: Float,
    shockwaves: List<ActiveShockwave>,
    floatingTexts: List<FloatingTextItem>,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cellW = w / BOARD_SIZE
        val cellH = h / BOARD_SIZE

        // Laser beams for Striped Candy / Super Candy
        if (beamProgress in 0.01f..0.99f && beams.isNotEmpty()) {
            val alpha = (1f - beamProgress).coerceIn(0f, 1f)
            val thickness = cellW * (0.65f * (1f - beamProgress * 0.45f))
            beams.forEach { beam ->
                val (_, mainCol, _) = candyPalette(beam.color)
                if (beam.isHorizontal) {
                    val cy = (beam.index + 0.5f) * cellH
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, mainCol.copy(alpha = alpha * 0.9f), Color.White.copy(alpha = alpha), mainCol.copy(alpha = alpha * 0.9f), Color.Transparent),
                            startY = cy - thickness,
                            endY = cy + thickness,
                        ),
                        topLeft = Offset(0f, cy - thickness),
                        size = Size(w, thickness * 2f),
                    )
                } else {
                    val cx = (beam.index + 0.5f) * cellW
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, mainCol.copy(alpha = alpha * 0.9f), Color.White.copy(alpha = alpha), mainCol.copy(alpha = alpha * 0.9f), Color.Transparent),
                            startX = cx - thickness,
                            endX = cx + thickness,
                        ),
                        topLeft = Offset(cx - thickness, 0f),
                        size = Size(thickness * 2f, h),
                    )
                }
            }
        }

        // Shockwave rings for explosions
        shockwaves.forEach { sw ->
            val p = sw.progress.coerceIn(0f, 1f)
            val radius = cellW * (0.4f + p * 2.6f)
            drawCircle(
                color = sw.color.copy(alpha = (1f - p) * 0.9f),
                radius = radius,
                center = Offset(sw.x * w, sw.y * h),
                style = Stroke(width = cellW * 0.22f * (1f - p * 0.7f)),
            )
            drawCircle(
                color = Color.White.copy(alpha = (1f - p) * 0.7f),
                radius = radius * 0.72f,
                center = Offset(sw.x * w, sw.y * h),
                style = Stroke(width = cellW * 0.08f * (1f - p)),
            )
        }

        // Bursting candy shards and sparkles
        particles.forEach { pt ->
            val p = pt.progress.coerceIn(0f, 1f)
            val px = (pt.x + pt.vx * p) * w
            val py = (pt.y + pt.vy * p + 0.14f * p * p) * h
            val rad = pt.size * cellW * (1f - p * 0.75f)
            drawCircle(
                color = pt.color.copy(alpha = 1f - p),
                radius = rad.coerceAtLeast(1f),
                center = Offset(px, py),
            )
            drawCircle(
                color = Color.White.copy(alpha = (1f - p) * 0.7f),
                radius = (rad * 0.4f).coerceAtLeast(0.5f),
                center = Offset(px - rad * 0.2f, py - rad * 0.2f),
            )
        }

        // Floating Arabic combo banners & score popups
        floatingTexts.forEach { ft ->
            val p = ft.progress.coerceIn(0f, 1f)
            val alpha = if (p < 0.7f) 1f else (1f - (p - 0.7f) / 0.3f)
            val fontSize = if (ft.isBig) 28.sp else 16.sp
            val style = TextStyle(
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSize,
                color = ft.color.copy(alpha = alpha),
            )
            val strokeStyle = TextStyle(
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSize,
                color = Color(0xFF2B0F47).copy(alpha = alpha),
                drawStyle = Stroke(width = if (ft.isBig) 6f else 4f),
            )
            val layout = textMeasurer.measure(ft.text, style)
            val strokeLayout = textMeasurer.measure(ft.text, strokeStyle)
            val tx = (ft.x * w - layout.size.width / 2f).coerceIn(8f, (w - layout.size.width - 8f).coerceAtLeast(8f))
            val ty = (ft.y * h - p * h * 0.14f - layout.size.height / 2f).coerceIn(8f, h - layout.size.height)
            drawText(strokeLayout, topLeft = Offset(tx, ty))
            drawText(layout, topLeft = Offset(tx, ty))
        }
    }
}

fun spawnBurstParticles(
    normX: Float,
    normY: Float,
    color: CandyColor,
    count: Int = 8,
): List<ParticleItem> {
    val (light, main, _) = candyPalette(color)
    return List(count) { i ->
        val angle = (i.toFloat() / count) * 2f * Math.PI.toFloat() + (normX * 3.1f)
        val speed = 0.08f + (i % 3) * 0.055f
        ParticleItem(
            x = normX,
            y = normY,
            vx = cos(angle) * speed,
            vy = sin(angle) * speed - 0.04f,
            size = if (i % 2 == 0) 0.14f else 0.09f,
            color = if (i % 3 == 0) Color.White else if (i % 2 == 0) light else main,
            progress = 0f,
        )
    }
}
