package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.TopTrackStat
import com.example.data.model.Track
import com.example.i18n.LocalHyperStrings
import com.example.ui.components.GlassSurface
import com.example.ui.components.HyperAccentBrush
import com.example.ui.components.ProfileAvatarImage
import com.example.ui.components.TrackArtwork
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraPink
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.GlassSheetFill
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileOverlay(
    nickname: String,
    avatarUri: String?,
    monthlyTopTracks: List<TopTrackStat>,
    monthlyPlayCount: Int,
    favoritesCount: Int,
    playlistsCount: Int,
    allTracks: List<Track>,
    onPickAvatar: () -> Unit,
    onUpdateNickname: (String) -> Unit,
    onPlayTrack: (Track) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalHyperStrings.current
    var showNicknameDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF2050816))
            .pointerInput(Unit) { detectTapGestures { } }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("profile_overlay")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item(key = "profile_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.profileTitle,
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.close,
                            tint = TextPrimary
                        )
                    }
                }
            }

            // Hero Avatar + Nickname Card
            item(key = "profile_hero") {
                GlassSurface(
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .clickable(onClick = onPickAvatar)
                                .testTag("change_avatar_button"),
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            ProfileAvatarImage(
                                avatarUri = avatarUri,
                                contentDescription = strings.changeAvatar,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(HyperAccentBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = strings.changeAvatar,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = nickname,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { showNicknameDialog = true },
                                modifier = Modifier.testTag("edit_nickname_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = strings.editNickname,
                                    tint = AuroraBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SuccessMint.copy(alpha = 0.14f))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = null,
                                tint = SuccessMint,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.offlineBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessMint
                            )
                        }
                    }
                }
            }

            // Monthly stats row
            item(key = "stats_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        value = "$monthlyPlayCount",
                        label = strings.totalPlaysLabel,
                        accent = AuroraBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = "$favoritesCount",
                        label = strings.favoritesCountLabel,
                        accent = AuroraPink,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = "$playlistsCount",
                        label = strings.playlistsCountLabel,
                        accent = AuroraViolet,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Monthly Top Tracks header
            item(key = "top_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, start = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = AuroraPink,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.topMonthTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                }
            }

            if (monthlyTopTracks.isEmpty()) {
                item(key = "top_empty") {
                    GlassSurface(
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.topMonthEmpty,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(22.dp)
                        )
                    }
                }
            } else {
                val maxPlays = monthlyTopTracks.maxOf { it.playCount }.coerceAtLeast(1)
                itemsIndexed(monthlyTopTracks, key = { _, stat -> stat.trackId }) { index, stat ->
                    val matchedTrack = allTracks.firstOrNull { it.id == stat.trackId }
                    val ratio = (stat.playCount.toFloat() / maxPlays.toFloat()).coerceIn(0.12f, 1f)
                    GlassSurface(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(enabled = matchedTrack != null) {
                                matchedTrack?.let(onPlayTrack)
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "#${index + 1}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = when (index) {
                                        0 -> AuroraPink
                                        1 -> AuroraViolet
                                        2 -> AuroraBlue
                                        else -> TextSecondary
                                    },
                                    modifier = Modifier.width(32.dp)
                                )
                                TrackArtwork(
                                    track = matchedTrack,
                                    cornerRadius = 12.dp,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stat.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stat.artist.ifBlank { strings.unknownArtist },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = strings.playsLabel(stat.playCount),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.horizontalGradient(listOf(AuroraBlue, AuroraViolet, AuroraPink))
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNicknameDialog) {
        var input by remember { mutableStateOf(nickname) }
        Dialog(onDismissRequest = { showNicknameDialog = false }) {
            GlassSurface(
                shape = RoundedCornerShape(28.dp),
                containerColor = GlassSheetFill.copy(alpha = 0.96f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = strings.editNickname,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = input,
                        onValueChange = { if (it.length <= 32) input = it },
                        label = { Text(strings.nicknameLabel, color = TextSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AuroraViolet,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = AuroraPink
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nickname_input")
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showNicknameDialog = false }) {
                            Text(strings.cancel, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onUpdateNickname(input)
                                showNicknameDialog = false
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AuroraViolet),
                            modifier = Modifier.testTag("nickname_save_button")
                        ) {
                            Text(strings.save)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassSurface(
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
