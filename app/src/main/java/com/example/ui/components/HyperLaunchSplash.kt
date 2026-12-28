package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Lightweight ~3.2s vector launch animation using pure Compose Canvas PathMeasure.
 * Zero video/Lottie overhead, runs at 120fps, tap anywhere to skip.
 */
@Composable
fun HyperLaunchSplash(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strokeProgress = remember { Animatable(0f) }
    val rippleProgress = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(24f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    val strokeBrush = remember {
        Brush.linearGradient(
            colors = listOf(AuroraCyan, AuroraBlue, AuroraViolet, AuroraPink)
        )
    }

    LaunchedEffect(Unit) {
        // Phase 1: trace the stylized H-note vector stroke (0 -> 1.15s)
        launch {
            strokeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
            )
        }
        // Phase 2: soft expanding halo ring (0.55s -> 2.1s)
        launch {
            delay(550L)
            rippleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1550, easing = FastOutSlowInEasing)
            )
        }
        // Phase 3: wordmark & version badge float up (1.05s -> 1.85s)
        launch {
            delay(1050L)
            launch {
                textAlpha.animateTo(1f, tween(durationMillis = 700, easing = FastOutSlowInEasing))
            }
            launch {
                textOffsetY.animateTo(0f, tween(durationMillis = 750, easing = FastOutSlowInEasing))
            }
        }
        // Hold briefly, then dissolve cleanly at ~3.0s -> 3.45s
        delay(2950L)
        launch {
            exitScale.animateTo(1.06f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
        }
        exitAlpha.animateTo(0f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
        onFinished()
    }

    val logoPath = remember { Path() }
    val drawnPath = remember { Path() }
    val pathMeasure = remember { PathMeasure() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            }
            .background(ObsidianNight)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle calm radial glow behind the vector logo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height * 0.45f)
            val glowR = minOf(size.width, size.height) * 0.48f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuroraViolet.copy(alpha = 0.24f),
                        AuroraBlue.copy(alpha = 0.14f),
                        AuroraPink.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = glowR
                ),
                radius = glowR,
                center = c
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(164.dp)) {
                val w = size.width
                val h = size.height
                val center = Offset(w / 2f, h / 2f)

                // Expanding concentric ripple ring
                val rp = rippleProgress.value
                if (rp > 0f && rp < 1f) {
                    val ringRadius = w * (0.30f + rp * 0.48f)
                    drawCircle(
                        brush = strokeBrush,
                        radius = ringRadius,
                        center = center,
                        alpha = (1f - rp) * 0.55f,
                        style = Stroke(width = (3.5f * (1f - rp) + 0.8f).dp.toPx())
                    )
                }

                // Stylized "H" beamed musical note vector outline
                logoPath.reset()
                // Left stem rising from left notehead
                logoPath.moveTo(w * 0.28f, h * 0.72f)
                logoPath.cubicTo(
                    w * 0.14f, h * 0.74f,
                    w * 0.14f, h * 0.90f,
                    w * 0.27f, h * 0.88f
                )
                logoPath.cubicTo(
                    w * 0.36f, h * 0.86f,
                    w * 0.36f, h * 0.74f,
                    w * 0.36f, h * 0.62f
                )
                logoPath.lineTo(w * 0.36f, h * 0.26f)
                // Cross-beam sweeping smoothly upward forming the "H"
                logoPath.moveTo(w * 0.36f, h * 0.52f)
                logoPath.cubicTo(
                    w * 0.48f, h * 0.42f,
                    w * 0.58f, h * 0.46f,
                    w * 0.68f, h * 0.34f
                )
                // Right stem down to second notehead + curving tail flag
                logoPath.moveTo(w * 0.68f, h * 0.19f)
                logoPath.cubicTo(
                    w * 0.82f, h * 0.22f,
                    w * 0.88f, h * 0.34f,
                    w * 0.81f, h * 0.43f
                )
                logoPath.moveTo(w * 0.68f, h * 0.19f)
                logoPath.lineTo(w * 0.68f, h * 0.62f)
                logoPath.cubicTo(
                    w * 0.55f, h * 0.60f,
                    w * 0.52f, h * 0.76f,
                    w * 0.65f, h * 0.75f
                )
                logoPath.cubicTo(
                    w * 0.74f, h * 0.74f,
                    w * 0.74f, h * 0.64f,
                    w * 0.68f, h * 0.62f
                )

                val progress = strokeProgress.value
                pathMeasure.setPath(logoPath, false)
                drawnPath.reset()
                pathMeasure.getSegment(0f, pathMeasure.length * progress, drawnPath, true)

                // Soft glow under-stroke
                drawPath(
                    path = drawnPath,
                    brush = strokeBrush,
                    alpha = 0.28f,
                    style = Stroke(
                        width = 13.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                // Crisp luminous vector stroke
                drawPath(
                    path = drawnPath,
                    brush = strokeBrush,
                    style = Stroke(
                        width = 4.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = textOffsetY.value
                }
            ) {
                Text(
                    text = "Hyper Music",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(HyperAccentBrush)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        }
    }
}
