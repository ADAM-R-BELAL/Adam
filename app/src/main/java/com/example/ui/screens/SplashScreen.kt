package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.Candy
import com.example.game.CandyColor
import com.example.game.SpecialType
import com.example.ui.components.drawCandyPiece
import com.example.ui.theme.BerryMagenta
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.HoneyGold
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val logoScale = remember { Animatable(0.4f) }
    val progress = remember { Animatable(0f) }
    val infinite = rememberInfiniteTransition(label = "splash_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse",
    )

    LaunchedEffect(Unit) {
        logoScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.55f, stiffness = 260f))
        progress.animateTo(1f, animationSpec = tween(1100, easing = FastOutSlowInEasing))
        delay(220L)
        onFinished()
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_bg_home_1798336220761)
    } else null

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = R.drawable.img_bg_home_1798336220761,
            contentDescription = stringResource(R.string.cd_home_bg),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DeepPlum.copy(alpha = 0.35f),
                            DeepPlum.copy(alpha = 0.15f),
                            DeepPlum.copy(alpha = 0.65f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(148.dp)
                    .scale(logoScale.value)
                    .shadow(16.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.92f), Color(0xFFFFD6EB)),
                        ),
                    )
                    .border(4.dp, HoneyGold, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(110.dp)) {
                    drawCandyPiece(
                        candy = Candy(1L, CandyColor.RUBY, SpecialType.NONE),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.minDimension * 0.4f,
                        pulsePhase = pulse,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 52.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = Color.White,
                modifier = Modifier
                    .scale(logoScale.value)
                    .clip(RoundedCornerShape(28.dp))
                    .background(DeepPlum.copy(alpha = 0.55f))
                    .border(2.dp, HoneyGold.copy(alpha = 0.7f), RoundedCornerShape(28.dp))
                    .padding(horizontal = 28.dp, vertical = 6.dp),
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFFFFF3C4),
            )

            Spacer(Modifier.height(56.dp))

            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .size(width = 210.dp, height = 10.dp)
                    .clip(RoundedCornerShape(10.dp)),
                color = BerryMagenta,
                trackColor = Color.White.copy(alpha = 0.4f),
                strokeCap = StrokeCap.Round,
            )
        }
    }
}
