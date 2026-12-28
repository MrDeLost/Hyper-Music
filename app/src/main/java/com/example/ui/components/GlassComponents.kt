package com.example.ui.components

import android.net.Uri
import android.os.Build
import android.util.Size
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.Track
import com.example.data.model.UiThemeStyle
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.GlassBarFill
import com.example.ui.theme.GlassCardFill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val LocalUiThemeStyle = staticCompositionLocalOf { UiThemeStyle.INFINITY }

val HyperAccentBrush = Brush.linearGradient(
    colors = listOf(AuroraBlue, AuroraViolet, AuroraPink)
)

val HyperSoftBorderBrush = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.22f),
        AuroraViolet.copy(alpha = 0.18f),
        AuroraPink.copy(alpha = 0.14f),
        Color.White.copy(alpha = 0.07f)
    )
)

/**
 * Refractive dual-tone specular rim border used in "Морфизм" (Liquid Glass) mode.
 */
val LiquidGlassBorderBrush = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.62f),
        AuroraCyan.copy(alpha = 0.38f),
        Color.White.copy(alpha = 0.12f),
        AuroraViolet.copy(alpha = 0.32f),
        AuroraPink.copy(alpha = 0.46f)
    )
)

private val CoverFallbackBrush = Brush.linearGradient(
    colors = listOf(
        AuroraBlue.copy(alpha = 0.72f),
        AuroraViolet.copy(alpha = 0.78f),
        AuroraPink.copy(alpha = 0.72f)
    )
)

/**
 * Adds a glossy meniscus sheen across the top curve when "Морфизм" (Liquid Glass) mode is active.
 */
fun Modifier.liquidGlassSheen(enabled: Boolean): Modifier {
    if (!enabled) return this
    return this.drawWithCache {
        val topHighlight = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.20f),
                Color.White.copy(alpha = 0.06f),
                Color.Transparent
            ),
            startY = 0f,
            endY = size.height * 0.56f
        )
        val innerCaustic = Brush.radialGradient(
            colors = listOf(
                AuroraCyan.copy(alpha = 0.10f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.18f, 0f),
            radius = maxOf(size.width, size.height) * 0.62f
        )
        val bottomCaustic = Brush.radialGradient(
            colors = listOf(
                AuroraPink.copy(alpha = 0.10f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.88f, size.height),
            radius = maxOf(size.width, size.height) * 0.55f
        )
        onDrawBehind {
            drawRect(brush = topHighlight)
            drawRect(brush = innerCaustic)
            drawRect(brush = bottomCaustic)
        }
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    containerColor: Color = GlassCardFill.copy(alpha = 0.64f),
    borderBrush: Brush = HyperSoftBorderBrush,
    borderWidth: Dp = 1.dp,
    tonalElevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    val isMorphism = LocalUiThemeStyle.current == UiThemeStyle.MORPHISM
    val targetFill = if (isMorphism) {
        Color(0xFF1A2144).copy(alpha = 0.34f)
    } else {
        containerColor
    }
    val animatedFill by animateColorAsState(
        targetValue = targetFill,
        animationSpec = tween(durationMillis = 320),
        label = "glass_fill"
    )
    val effectiveBorder = if (isMorphism) LiquidGlassBorderBrush else borderBrush
    val effectiveBorderWidth = if (isMorphism) 1.35.dp else borderWidth

    Surface(
        modifier = modifier,
        shape = shape,
        color = animatedFill,
        tonalElevation = tonalElevation,
        border = BorderStroke(effectiveBorderWidth, effectiveBorder)
    ) {
        Box(modifier = Modifier.liquidGlassSheen(isMorphism)) {
            content()
        }
    }
}

@Composable
fun FloatingGlassPill(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(32.dp),
    containerColor: Color = GlassBarFill.copy(alpha = 0.86f),
    borderBrush: Brush = HyperSoftBorderBrush,
    content: @Composable () -> Unit
) {
    val isMorphism = LocalUiThemeStyle.current == UiThemeStyle.MORPHISM
    val targetFill = if (isMorphism) {
        Color(0xFF192042).copy(alpha = 0.42f)
    } else {
        containerColor
    }
    val animatedFill by animateColorAsState(
        targetValue = targetFill,
        animationSpec = tween(durationMillis = 320),
        label = "pill_fill"
    )
    val effectiveBorder = if (isMorphism) LiquidGlassBorderBrush else borderBrush
    val effectiveBorderWidth = if (isMorphism) 1.4.dp else 1.dp

    Surface(
        modifier = modifier,
        shape = shape,
        color = animatedFill,
        shadowElevation = if (isMorphism) 10.dp else 5.dp,
        border = BorderStroke(effectiveBorderWidth, effectiveBorder)
    ) {
        Box(modifier = Modifier.liquidGlassSheen(isMorphism)) {
            content()
        }
    }
}

/**
 * Simple in-memory LRU cache for embedded audio thumbnails loaded via ContentResolver.loadThumbnail.
 */
private object AudioThumbnailCache {
    private val map = object : LinkedHashMap<String, ImageBitmap?>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap?>?): Boolean =
            size > 80
    }

    @Synchronized
    fun contains(key: String): Boolean = map.containsKey(key)

    @Synchronized
    fun get(key: String): ImageBitmap? = map[key]

    @Synchronized
    fun put(key: String, bmp: ImageBitmap?) {
        map[key] = bmp
    }
}

/**
 * Displays the track's real embedded/album artwork when available.
 * Otherwise shows a clean blue-violet-pink gradient square with a centered music note icon.
 */
@Composable
fun TrackArtwork(
    track: Track?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    contentDescription: String? = null
) {
    val shape = RoundedCornerShape(cornerRadius)
    val context = LocalContext.current

    var resolvedThumb by remember(track?.id) {
        mutableStateOf(track?.id?.let { if (AudioThumbnailCache.contains(it)) AudioThumbnailCache.get(it) else null })
    }
    var thumbChecked by remember(track?.id) {
        mutableStateOf(track?.id?.let { AudioThumbnailCache.contains(it) } ?: true)
    }

    LaunchedEffect(track?.id, track?.contentUri) {
        if (track == null || thumbChecked) return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching {
                    context.contentResolver.loadThumbnail(
                        track.contentUri,
                        Size(512, 512),
                        null
                    ).asImageBitmap()
                }.getOrNull()
            } else {
                null
            }
        }
        AudioThumbnailCache.put(track.id, loaded)
        resolvedThumb = loaded
        thumbChecked = true
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(CoverFallbackBrush),
        contentAlignment = Alignment.Center
    ) {
        when {
            resolvedThumb != null -> {
                Image(
                    bitmap = resolvedThumb!!,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            track?.artworkUri != null -> {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(track.artworkUri)
                        .crossfade(false)
                        .build(),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        MusicNotePlaceholder(modifier = Modifier.fillMaxSize())
                    },
                    error = {
                        MusicNotePlaceholder(modifier = Modifier.fillMaxSize())
                    }
                )
            }
            else -> {
                MusicNotePlaceholder(
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun MusicNotePlaceholder(
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Box(
        modifier = modifier.background(CoverFallbackBrush),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.fillMaxSize(0.46f)
        )
    }
}

@Composable
fun ProfileAvatarImage(
    avatarUri: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    showGradientRing: Boolean = true
) {
    val context = LocalContext.current
    val ringModifier = if (showGradientRing) {
        modifier
            .border(1.8.dp, HyperAccentBrush, CircleShape)
            .clip(CircleShape)
    } else {
        modifier.clip(CircleShape)
    }

    Box(
        modifier = ringModifier.background(GlassCardFill),
        contentAlignment = Alignment.Center
    ) {
        if (!avatarUri.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(Uri.parse(avatarUri))
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = {
                    Image(
                        painter = painterResource(R.drawable.img_avatar_default_1797890574283),
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            )
        } else {
            Image(
                painter = painterResource(R.drawable.img_avatar_default_1797890574283),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

fun formatDurationMs(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L)) / 1000L
    val minutes = totalSec / 60L
    val seconds = totalSec % 60L
    return "%d:%02d".format(minutes, seconds)
}
