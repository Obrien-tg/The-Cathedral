package com.obrien.thecathedral.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import com.obrien.core.focus.PillarProgressState
import com.obrien.core.model.PillarStatus
import com.obrien.thecathedral.ui.theme.*
import kotlin.math.sin

private data class Particle(
    val xRatio: Float,
    var yRatio: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float
)

@Composable
fun GoldDustPillarContainer(
    progressState: PillarProgressState,
    modifier: Modifier = Modifier,
    onSwirl: () -> Unit = {},
    content: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var swirlBoost by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(swirlBoost) {
        if (swirlBoost > 0f) {
            val startTime = System.currentTimeMillis()
            while (swirlBoost > 0f) {
                val elapsed = System.currentTimeMillis() - startTime
                swirlBoost = (1f - (elapsed / 800f)).coerceAtLeast(0f)
                kotlinx.coroutines.delay(16)
            }
        }
    }

    val particles = remember {
        List(30) { index ->
            Particle(
                xRatio = (index * 0.033f + (index * 17 % 100) / 1000f).coerceIn(0.05f, 0.95f),
                yRatio = (index % 10) / 10f,
                radius = (index % 4 + 1.5f),
                speed = 0.002f + (index % 5) * 0.001f,
                phase = index.toFloat()
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "GoldDustTransition")
    val animationTime by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "AnimationTime"
    )

    val isActive = progressState.status == PillarStatus.ACTIVE
    val fillFraction = progressState.fillFraction.coerceIn(0f, 1f)

    val borderAlpha = when (progressState.status) {
        PillarStatus.ACTIVE -> 0.65f
        PillarStatus.COMPLETE -> 0.35f
        else -> 0.25f
    }

    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .border(width = 1.dp, color = CathedralGold.copy(alpha = borderAlpha), shape = shape)
            .pointerInput(Unit) {
                detectTapGestures {
                    swirlBoost = 1f
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSwirl()
                }
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val width = size.width
            val height = size.height

            if (fillFraction > 0f) {
                val topY = height * (1f - fillFraction)

                // Layer 1: Sediment Gradient Fill
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            ChampagneGold.copy(alpha = 0.28f),
                            MonasticGold.copy(alpha = 0.22f),
                            AntiqueGold.copy(alpha = 0.35f)
                        ),
                        startY = topY,
                        endY = height
                    ),
                    topLeft = Offset(0f, topY),
                    size = Size(width, height - topY)
                )

                // Layer 2: Glowing Meniscus Line
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            ChampagneGold.copy(alpha = 0.2f),
                            ChampagneGold.copy(alpha = 0.85f),
                            ChampagneGold.copy(alpha = 0.2f)
                        )
                    ),
                    start = Offset(0f, topY),
                    end = Offset(width, topY),
                    strokeWidth = 2.dp.toPx()
                )

                // Layer 3: Animated Floating Gold Dust Particles
                clipRect(top = topY, bottom = height) {
                    particles.forEach { p ->
                        val speedFactor = if (isActive) (1f + swirlBoost * 2f) else 0.2f
                        val currentYRatio = (p.yRatio + (animationTime * p.speed * speedFactor)) % 1.0f
                        val particleY = topY + currentYRatio * (height - topY)
                        val wobbleX = sin(animationTime * 0.05f + p.phase) * 8.dp.toPx()
                        val particleX = (p.xRatio * width + wobbleX).coerceIn(0f, width)

                        drawCircle(
                            color = ChampagneGold.copy(alpha = (0.4f + 0.4f * swirlBoost).coerceAtMost(0.9f)),
                            radius = p.radius.dp.toPx() * (1f + swirlBoost * 0.5f),
                            center = Offset(particleX, particleY)
                        )
                    }
                }
            }
        }

        // Dark glass surface wrapper for content legibility
        Surface(
            color = MonasteryBlack.copy(alpha = 0.72f),
            modifier = Modifier.fillMaxWidth()
        ) {
            content()
        }
    }
}
