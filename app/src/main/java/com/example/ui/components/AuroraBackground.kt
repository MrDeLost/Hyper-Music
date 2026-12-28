package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraOrchid
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.ObsidianNight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Calm, smooth, continuously shifting blue-violet-pink aurora background.
 * Intentionally does NOT react to music playback, and defers all animation reads
 * to the draw phase using cached Brushes for silky 60/120fps performance.
 */
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "aurora_mesh")
    val phaseA = transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phaseA"
    )
    val phaseB = transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 25000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phaseB"
    )
    val phaseC = transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 21000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phaseC"
    )

    val baseStops = remember { listOf(Color(0xFF050814), ObsidianNight, Color(0xFF090617)) }

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val maxDim = maxOf(w, h)
                val baseBrush = Brush.verticalGradient(colors = baseStops)

                val blueR = maxDim * 0.60f
                val blueBrush = Brush.radialGradient(
                    colors = listOf(
                        AuroraBlue.copy(alpha = 0.40f),
                        AuroraCyan.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = blueR
                )

                val violetR = maxDim * 0.64f
                val violetBrush = Brush.radialGradient(
                    colors = listOf(
                        AuroraViolet.copy(alpha = 0.38f),
                        AuroraOrchid.copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = violetR
                )

                val pinkR = maxDim * 0.56f
                val pinkBrush = Brush.radialGradient(
                    colors = listOf(
                        AuroraPink.copy(alpha = 0.32f),
                        AuroraOrchid.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = pinkR
                )

                val vignetteBrush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x66040610)),
                    center = Offset(w * 0.5f, h * 0.46f),
                    radius = maxDim * 0.85f
                )

                onDrawBehind {
                    val a = phaseA.value
                    val b = phaseB.value
                    val c = phaseC.value

                    drawRect(brush = baseBrush)

                    withTransform({
                        translate(
                            left = w * (0.24f + 0.22f * cos(a)),
                            top = h * (0.18f + 0.15f * sin(b))
                        )
                    }) {
                        drawCircle(brush = blueBrush, radius = blueR, center = Offset.Zero)
                    }

                    withTransform({
                        translate(
                            left = w * (0.62f + 0.24f * sin(b + 1.2f)),
                            top = h * (0.45f + 0.20f * cos(a + 0.6f))
                        )
                    }) {
                        drawCircle(brush = violetBrush, radius = violetR, center = Offset.Zero)
                    }

                    withTransform({
                        translate(
                            left = w * (0.34f + 0.28f * sin(c + 2.4f)),
                            top = h * (0.78f + 0.13f * cos(b + 1.8f))
                        )
                    }) {
                        drawCircle(brush = pinkBrush, radius = pinkR, center = Offset.Zero)
                    }

                    drawRect(brush = vignetteBrush)
                }
            }
    )
}
