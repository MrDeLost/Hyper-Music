package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MediaStoreScanner
import com.example.data.model.MainTab
import com.example.data.model.Track
import com.example.i18n.LocalHyperStrings
import com.example.i18n.stringsFor
import com.example.media.HyperMusicService
import com.example.ui.HyperMusicViewModel
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.AuroraBackground
import com.example.ui.components.FloatingIslandCapsule
import com.example.ui.components.FloatingNavBar
import com.example.ui.components.GlassSurface
import com.example.ui.components.HyperLaunchSplash
import com.example.ui.components.LocalUiThemeStyle
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.ProfileAvatarImage
import com.example.ui.screens.FullPlayerOverlay
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.ProfileOverlay
import com.example.ui.screens.SettingsOverlay
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.HyperMusicTheme
import com.example.ui.theme.TextPrimary

class MainActivity : ComponentActivity() {

    private val viewModel: HyperMusicViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        handleOpenPlayerIntent(intent)
        setContent {
            HyperMusicTheme {
                HyperMusicRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleOpenPlayerIntent(intent)
    }

    private fun handleOpenPlayerIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(HyperMusicService.EXTRA_OPEN_PLAYER, false) == true) {
            viewModel.setPlayerExpanded(true)
        }
    }
}

@Composable
private fun HyperMusicRoot(viewModel: HyperMusicViewModel) {
    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val strings = remember(prefs.language) { stringsFor(prefs.language) }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val openPlaylistId by viewModel.openPlaylistId.collectAsStateWithLifecycle()
    val isPlayerExpanded by viewModel.isPlayerExpanded.collectAsStateWithLifecycle()
    val isProfileOpen by viewModel.isProfileOpen.collectAsStateWithLifecycle()
    val isSettingsOpen by viewModel.isSettingsOpen.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val hasAudioPermission by viewModel.hasAudioPermission.collectAsStateWithLifecycle()
    val allTracks by viewModel.allTracks.collectAsStateWithLifecycle()
    val filteredTracks by viewModel.filteredTracks.collectAsStateWithLifecycle()
    val deviceTracksCount by viewModel.deviceTracksCount.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val monthlyTopTracks by viewModel.monthlyTopTracks.collectAsStateWithLifecycle()
    val monthlyPlayCount by viewModel.monthlyPlayCount.collectAsStateWithLifecycle()
    val favoritesCount by viewModel.favoritesCount.collectAsStateWithLifecycle()

    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    var showLaunchSplash by remember { mutableStateOf(true) }
    var trackForPlaylistDialog by remember { mutableStateOf<Track?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Flagship depth scale when any full curtain (player, profile, settings) is open
    val anyOverlayOpen = isPlayerExpanded || isProfileOpen || isSettingsOpen
    val contentDepthScale by animateFloatAsState(
        targetValue = if (anyOverlayOpen) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow),
        label = "root_depth_scale"
    )
    val contentDepthAlpha by animateFloatAsState(
        targetValue = if (anyOverlayOpen) 0.72f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "root_depth_alpha"
    )

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.onPermissionUpdated()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.setAvatarUri(uri.toString())
        }
    }

    val audioFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.importAudioUri(uri)
        }
    }

    val currentTrack = playerState.currentTrack?.let { ct ->
        allTracks.firstOrNull { it.id == ct.id } ?: ct
    }
    val hasMiniPlayer = currentTrack != null
    val listBottomPadding = if (hasMiniPlayer) 184.dp else 108.dp

    CompositionLocalProvider(
        LocalHyperStrings provides strings,
        LocalUiThemeStyle provides prefs.uiThemeStyle
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AuroraBackground()

            // Main shell with smooth flagship depth scale when curtains slide over it
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = contentDepthScale
                        scaleY = contentDepthScale
                        alpha = contentDepthAlpha
                    }
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FloatingIslandCapsule(
                        visible = prefs.islandEnabled && currentTrack != null && !isPlayerExpanded,
                        track = currentTrack,
                        isPlaying = playerState.isPlaying,
                        onClick = { viewModel.setPlayerExpanded(true) }
                    )
                }

                // Top Header: Profile Avatar LEFT | Hyper Music Title CENTER | Settings Gear RIGHT
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { viewModel.setProfileOpen(true) }
                            .testTag("open_profile_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        ProfileAvatarImage(
                            avatarUri = prefs.avatarUri,
                            contentDescription = strings.profileTitle,
                            modifier = Modifier.size(42.dp)
                        )
                    }

                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )

                    GlassSurface(
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = { viewModel.setSettingsOpen(true) },
                            modifier = Modifier.testTag("open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = strings.settingsTitle,
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .align(Alignment.CenterHorizontally)
                ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            if (targetState == MainTab.PLAYLISTS) {
                                (slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) { it / 3 } +
                                    fadeIn() + scaleIn(initialScale = 0.96f)) togetherWith
                                    (slideOutHorizontally { -it / 4 } + fadeOut() + scaleOut(targetScale = 0.96f))
                            } else {
                                (slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) { -it / 3 } +
                                    fadeIn() + scaleIn(initialScale = 0.96f)) togetherWith
                                    (slideOutHorizontally { it / 4 } + fadeOut() + scaleOut(targetScale = 0.96f))
                            }
                        },
                        label = "main_tab_content"
                    ) { tab ->
                        when (tab) {
                            MainTab.LIBRARY -> LibraryScreen(
                                tracks = filteredTracks,
                                deviceTracksCount = deviceTracksCount,
                                searchQuery = searchQuery,
                                hasAudioPermission = hasAudioPermission,
                                currentTrackId = currentTrack?.id,
                                isPlaying = playerState.isPlaying,
                                bottomPadding = listBottomPadding,
                                onSearchQueryChange = viewModel::setSearchQuery,
                                onTrackClick = { track, queue -> viewModel.playTrack(track, queue) },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onAddToPlaylist = { trackForPlaylistDialog = it },
                                onRequestAudioPermission = {
                                    audioPermissionLauncher.launch(MediaStoreScanner.requiredAudioPermission())
                                },
                                onImportAudioClick = {
                                    audioFilePickerLauncher.launch(arrayOf("audio/*"))
                                }
                            )

                            MainTab.PLAYLISTS -> PlaylistsScreen(
                                playlists = playlists,
                                allTracks = allTracks,
                                openPlaylistId = openPlaylistId,
                                currentTrackId = currentTrack?.id,
                                bottomPadding = listBottomPadding,
                                onOpenPlaylist = viewModel::setOpenPlaylistId,
                                onCreatePlaylist = { name -> viewModel.createPlaylist(name) },
                                onRenamePlaylist = viewModel::renamePlaylist,
                                onDeletePlaylist = viewModel::deletePlaylist,
                                onAddTrackToPlaylist = { pid, tid -> viewModel.addTrackToPlaylist(pid, tid) },
                                onRemoveTrackFromPlaylist = viewModel::removeTrackFromPlaylist,
                                onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) }
                            )
                        }
                    }
                }
            }

            // Bottom Floating Stack: Mini-Player + Floating Nav Bar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .graphicsLayer {
                        scaleX = contentDepthScale
                        scaleY = contentDepthScale
                        alpha = contentDepthAlpha
                    }
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = Color(0xEE181F3D),
                        contentColor = TextPrimary,
                        actionColor = AuroraViolet,
                        shape = RoundedCornerShape(18.dp)
                    )
                }

                AnimatedVisibility(
                    visible = currentTrack != null,
                    enter = slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow)
                    ) + fadeIn() + scaleIn(initialScale = 0.92f),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut() + scaleOut(targetScale = 0.92f)
                ) {
                    currentTrack?.let { track ->
                        val progress = if (playerState.durationMs > 0L) {
                            playerState.positionMs.toFloat() / playerState.durationMs.toFloat()
                        } else {
                            0f
                        }
                        MiniPlayerBar(
                            track = track,
                            isPlaying = playerState.isPlaying,
                            progress = progress,
                            onExpand = { viewModel.setPlayerExpanded(true) },
                            onPrevious = viewModel::skipPrevious,
                            onPlayPause = viewModel::togglePlayPause,
                            onNext = viewModel::skipNext
                        )
                    }
                }

                FloatingNavBar(
                    selectedTab = selectedTab,
                    onSelectTab = viewModel::setSelectedTab
                )
            }

            // Left-side Profile Curtain
            AnimatedVisibility(
                visible = isProfileOpen,
                enter = slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeIn(),
                exit = slideOutHorizontally(
                    targetOffsetX = { -it },
                    animationSpec = spring(dampingRatio = 0.90f, stiffness = Spring.StiffnessMedium)
                ) + fadeOut()
            ) {
                ProfileOverlay(
                    nickname = prefs.nickname,
                    avatarUri = prefs.avatarUri,
                    monthlyTopTracks = monthlyTopTracks,
                    monthlyPlayCount = monthlyPlayCount,
                    favoritesCount = favoritesCount,
                    playlistsCount = playlists.size,
                    allTracks = allTracks,
                    onPickAvatar = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onUpdateNickname = viewModel::setNickname,
                    onPlayTrack = { track ->
                        viewModel.playTrack(track, allTracks)
                        viewModel.setProfileOpen(false)
                        viewModel.setPlayerExpanded(true)
                    },
                    onDismiss = { viewModel.setProfileOpen(false) }
                )
            }

            // Right-side Settings Curtain
            AnimatedVisibility(
                visible = isSettingsOpen,
                enter = slideInHorizontally(
                    initialOffsetX = { it },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeIn(),
                exit = slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = spring(dampingRatio = 0.90f, stiffness = Spring.StiffnessMedium)
                ) + fadeOut()
            ) {
                SettingsOverlay(
                    selectedLanguage = prefs.language,
                    islandEnabled = prefs.islandEnabled,
                    uiThemeStyle = prefs.uiThemeStyle,
                    onSelectLanguage = viewModel::setLanguage,
                    onToggleIsland = viewModel::setIslandEnabled,
                    onSelectUiThemeStyle = viewModel::setUiThemeStyle,
                    onRescanLibrary = {
                        viewModel.refreshAudioLibrary(showToast = strings.libraryRescanned)
                    },
                    onImportAudio = {
                        audioFilePickerLauncher.launch(arrayOf("audio/*"))
                    },
                    onDismiss = { viewModel.setSettingsOpen(false) }
                )
            }

            // Full-Screen Expandable Player Curtain with flagship spring + scale physics
            AnimatedVisibility(
                visible = isPlayerExpanded && currentTrack != null,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 280f)
                ) + fadeIn(spring(stiffness = Spring.StiffnessLow)) + scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 280f)
                ),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = spring(dampingRatio = 0.90f, stiffness = 320f)
                ) + fadeOut() + scaleOut(targetScale = 0.94f)
            ) {
                currentTrack?.let { track ->
                    FullPlayerOverlay(
                        track = track,
                        isPlaying = playerState.isPlaying,
                        positionMs = playerState.positionMs,
                        durationMs = playerState.durationMs,
                        shuffleEnabled = prefs.shuffleEnabled,
                        repeatMode = prefs.repeatMode,
                        onCollapse = { viewModel.setPlayerExpanded(false) },
                        onPrevious = viewModel::skipPrevious,
                        onPlayPause = viewModel::togglePlayPause,
                        onNext = viewModel::skipNext,
                        onSeekTo = viewModel::seekTo,
                        onToggleShuffle = viewModel::toggleShuffle,
                        onCycleRepeat = viewModel::cycleRepeatMode,
                        onToggleFavorite = { viewModel.toggleFavorite(track) },
                        onAddToPlaylist = { trackForPlaylistDialog = track }
                    )
                }
            }

            trackForPlaylistDialog?.let { track ->
                AddToPlaylistDialog(
                    track = track,
                    playlists = playlists,
                    onDismiss = { trackForPlaylistDialog = null },
                    onSelectPlaylist = { playlist ->
                        viewModel.addTrackToPlaylist(
                            playlist.id,
                            track.id,
                            strings.addedToPlaylist(playlist.name)
                        )
                    },
                    onCreateAndAdd = { newName ->
                        viewModel.createPlaylist(newName) { newId ->
                            viewModel.addTrackToPlaylist(
                                newId,
                                track.id,
                                strings.addedToPlaylist(newName)
                            )
                        }
                    }
                )
            }

            // Lightweight 3.2s vector launch animation on cold start
            if (showLaunchSplash) {
                HyperLaunchSplash(
                    onFinished = { showLaunchSplash = false }
                )
            }
        }
    }
}
