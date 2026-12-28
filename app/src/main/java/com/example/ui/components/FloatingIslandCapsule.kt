package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Track
import com.example.data.model.UiThemeStyle
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TextPrimary

/**
 * Clean Hyper Island floating capsule hovering beneath the status bar.
 * No heavy visualizer bars — displays cover art, track title, and a crisp status indicator.
 */
@Composable
fun FloatingIslandCapsule(
    visible: Boolean,
    track: Track?,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMorphism = LocalUiThemeStyle.current == UiThemeStyle.MORPHISM

    AnimatedVisibility(
        visible = visible && track != null,
        enter = scaleIn(
            initialScale = 0.72f,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)
        ) + fadeIn(),
        exit = scaleOut(targetScale = 0.72f) + fadeOut(),
        modifier = modifier
    ) {
        if (track == null) return@AnimatedVisibility
        val bg = if (isMorphism) Color(0x88141A36) else Color(0xEE04060E)
        val border = if (isMorphism) LiquidGlassBorderBrush else HyperSoftBorderBrush

        Row(
            modifier = Modifier
                .widthIn(min = 152.dp, max = 256.dp)
                .height(38.dp)
                .clip(CircleShape)
                .background(bg)
                .liquidGlassSheen(isMorphism)
                .border(width = if (isMorphism) 1.25.dp else 1.dp, brush = border, shape = CircleShape)
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp)
                .testTag("floating_island_capsule"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            TrackArtwork(
                track = track,
                cornerRadius = 11.dp,
                contentDescription = track.title,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = track.title,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (isPlaying) AuroraPink.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = if (isPlaying) AuroraPink else SuccessMint,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}
