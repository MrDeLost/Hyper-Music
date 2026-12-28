package com.example.ui

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.HyperMusicApp
import com.example.data.MediaStoreScanner
import com.example.data.model.AppLanguage
import com.example.data.model.AppPreferences
import com.example.data.model.MainTab
import com.example.data.model.Playlist
import com.example.data.model.RepeatModeState
import com.example.data.model.TopTrackStat
import com.example.data.model.Track
import com.example.data.model.UiThemeStyle
import com.example.media.HyperMusicService
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlayerUiState(
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val queueIds: List<String> = emptyList()
)

class HyperMusicViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as HyperMusicApp
    private val prefsRepo = app.preferencesRepository
    private val musicRepo = app.musicRepository

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var positionPollJob: Job? = null
    private var lastRecordedTrackId: String? = null

    val preferences: StateFlow<AppPreferences> = prefsRepo.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    private val _selectedTab = MutableStateFlow(MainTab.LIBRARY)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _openPlaylistId = MutableStateFlow<Long?>(null)
    val openPlaylistId: StateFlow<Long?> = _openPlaylistId.asStateFlow()

    private val _isPlayerExpanded = MutableStateFlow(false)
    val isPlayerExpanded: StateFlow<Boolean> = _isPlayerExpanded.asStateFlow()

    private val _isProfileOpen = MutableStateFlow(false)
    val isProfileOpen: StateFlow<Boolean> = _isProfileOpen.asStateFlow()

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _hasAudioPermission = MutableStateFlow(MediaStoreScanner.hasAudioPermission(application))
    val hasAudioPermission: StateFlow<Boolean> = _hasAudioPermission.asStateFlow()

    private val _deviceTracks = MutableStateFlow<List<Track>>(emptyList())

    val allTracks: StateFlow<List<Track>> = combine(
        _deviceTracks,
        musicRepo.importedTracksFlow,
        musicRepo.favoritesFlow
    ) { device, imported, favs ->
        (device + imported).map { it.copy(isFavorite = it.id in favs) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredTracks: StateFlow<List<Track>> = combine(
        allTracks,
        _searchQuery
    ) { tracks, query ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) tracks
        else tracks.filter {
            it.title.lowercase().contains(q) ||
                it.artist.lowercase().contains(q) ||
                it.album.lowercase().contains(q)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deviceTracksCount: StateFlow<Int> = _deviceTracks
        .combine(_searchQuery) { tracks, _ -> tracks.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val playlists: StateFlow<List<Playlist>> = musicRepo.playlistsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthlyTopTracks: StateFlow<List<TopTrackStat>> = musicRepo.monthlyTopTracksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthlyPlayCount: StateFlow<Int> = musicRepo.monthlyPlayCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val favoritesCount: StateFlow<Int> = musicRepo.favoritesFlow
        .combine(_searchQuery) { favs, _ -> favs.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _playerState = MutableStateFlow(PlayerUiState())
    val playerState: StateFlow<PlayerUiState> = _playerState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        refreshAudioLibrary()
        connectMediaController()
    }

    private fun connectMediaController() {
        val context = getApplication<Application>()
        val token = SessionToken(context, ComponentName(context, HyperMusicService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener({
            val controller = runCatching { future.get() }.getOrNull() ?: return@addListener
            mediaController = controller
            applyPreferencesToController(controller, preferences.value)

            controller.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    syncControllerState(controller)
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    syncControllerState(controller)
                    val trackId = mediaItem?.mediaId ?: return
                    if (trackId != lastRecordedTrackId) {
                        lastRecordedTrackId = trackId
                        allTracks.value.firstOrNull { it.id == trackId }?.let { track ->
                            viewModelScope.launch { musicRepo.recordPlay(track) }
                        }
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    syncControllerState(controller)
                }
            })

            syncControllerState(controller)
            startPositionPolling()
        }, ContextCompat.getMainExecutor(context))
    }

    private fun startPositionPolling() {
        positionPollJob?.cancel()
        positionPollJob = viewModelScope.launch {
            while (isActive) {
                mediaController?.let { controller ->
                    if (controller.isPlaying || _playerState.value.currentTrack != null) {
                        val pos = controller.currentPosition.coerceAtLeast(0L)
                        val dur = controller.duration.takeIf { it > 0L }
                            ?: _playerState.value.currentTrack?.durationMs
                            ?: 0L
                        _playerState.value = _playerState.value.copy(
                            positionMs = pos,
                            durationMs = dur,
                            isPlaying = controller.isPlaying
                        )
                    }
                }
                delay(350L)
            }
        }
    }

    private fun syncControllerState(controller: MediaController) {
        val mediaId = controller.currentMediaItem?.mediaId
        val matchedTrack = allTracks.value.firstOrNull { it.id == mediaId }
            ?: _playerState.value.currentTrack
        val dur = controller.duration.takeIf { it > 0L } ?: matchedTrack?.durationMs ?: 0L
        _playerState.value = _playerState.value.copy(
            currentTrack = matchedTrack,
            isPlaying = controller.isPlaying,
            positionMs = controller.currentPosition.coerceAtLeast(0L),
            durationMs = dur
        )
    }

    private fun applyPreferencesToController(controller: MediaController, prefs: AppPreferences) {
        controller.shuffleModeEnabled = prefs.shuffleEnabled
        controller.repeatMode = when (prefs.repeatMode) {
            RepeatModeState.OFF -> Player.REPEAT_MODE_OFF
            RepeatModeState.ALL -> Player.REPEAT_MODE_ALL
            RepeatModeState.ONE -> Player.REPEAT_MODE_ONE
        }
    }

    fun onPermissionUpdated() {
        _hasAudioPermission.value = MediaStoreScanner.hasAudioPermission(getApplication())
        refreshAudioLibrary()
    }

    fun refreshAudioLibrary(showToast: ((Int) -> String)? = null) {
        _hasAudioPermission.value = MediaStoreScanner.hasAudioPermission(getApplication())
        viewModelScope.launch {
            val scanned = musicRepo.scanDeviceTracks()
            _deviceTracks.value = scanned
            if (showToast != null) {
                _toastMessage.value = showToast(scanned.size)
            }
        }
    }

    fun importAudioUri(uri: Uri) {
        viewModelScope.launch {
            val imported = musicRepo.importAudioUri(uri)
            playTrack(imported, listOf(imported) + allTracks.value.filter { it.id != imported.id })
        }
    }

    fun playTrack(track: Track, queue: List<Track> = allTracks.value) {
        val effectiveQueue = if (queue.any { it.id == track.id }) queue else listOf(track) + queue
        val startIndex = effectiveQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)

        _playerState.value = _playerState.value.copy(
            currentTrack = track,
            isPlaying = true,
            positionMs = 0L,
            durationMs = track.durationMs,
            queueIds = effectiveQueue.map { it.id }
        )

        val controller = mediaController
        if (controller != null) {
            val mediaItems = effectiveQueue.map { item ->
                MediaItem.Builder()
                    .setMediaId(item.id)
                    .setUri(item.contentUri)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(item.title)
                            .setArtist(item.artist.ifBlank { "Hyper Music" })
                            .setAlbumTitle(item.album)
                            .setArtworkUri(item.artworkUri)
                            .build()
                    )
                    .build()
            }
            controller.setMediaItems(mediaItems, startIndex, 0L)
            applyPreferencesToController(controller, preferences.value)
            controller.prepare()
            controller.play()
        }

        if (lastRecordedTrackId != track.id) {
            lastRecordedTrackId = track.id
            viewModelScope.launch { musicRepo.recordPlay(track) }
        }
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.mediaItemCount == 0) {
                allTracks.value.firstOrNull()?.let { playTrack(it, allTracks.value) }
                return
            }
            controller.play()
        }
    }

    fun skipNext() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
        } else if (controller.mediaItemCount > 0) {
            controller.seekTo(0, 0L)
        }
        controller.play()
    }

    fun skipPrevious() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 3000L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
        } else if (controller.mediaItemCount > 0) {
            controller.seekTo(controller.mediaItemCount - 1, 0L)
        }
        controller.play()
    }

    fun seekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs.coerceAtLeast(0L))
        _playerState.value = _playerState.value.copy(positionMs = positionMs.coerceAtLeast(0L))
    }

    fun toggleShuffle() {
        val next = !preferences.value.shuffleEnabled
        viewModelScope.launch { prefsRepo.setShuffleEnabled(next) }
        mediaController?.shuffleModeEnabled = next
    }

    fun cycleRepeatMode() {
        val next = when (preferences.value.repeatMode) {
            RepeatModeState.OFF -> RepeatModeState.ALL
            RepeatModeState.ALL -> RepeatModeState.ONE
            RepeatModeState.ONE -> RepeatModeState.OFF
        }
        viewModelScope.launch { prefsRepo.setRepeatMode(next) }
        mediaController?.repeatMode = when (next) {
            RepeatModeState.OFF -> Player.REPEAT_MODE_OFF
            RepeatModeState.ALL -> Player.REPEAT_MODE_ALL
            RepeatModeState.ONE -> Player.REPEAT_MODE_ONE
        }
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch {
            musicRepo.toggleFavorite(track.id, track.isFavorite)
            if (_playerState.value.currentTrack?.id == track.id) {
                _playerState.value = _playerState.value.copy(
                    currentTrack = track.copy(isFavorite = !track.isFavorite)
                )
            }
        }
    }

    fun createPlaylist(name: String, onCreated: ((Long) -> Unit)? = null) {
        viewModelScope.launch {
            val id = musicRepo.createPlaylist(name)
            onCreated?.invoke(id)
        }
    }

    fun renamePlaylist(id: Long, name: String) {
        viewModelScope.launch { musicRepo.renamePlaylist(id, name) }
    }

    fun deletePlaylist(id: Long) {
        viewModelScope.launch { musicRepo.deletePlaylist(id) }
    }

    fun addTrackToPlaylist(playlistId: Long, trackId: String, toastText: String? = null) {
        viewModelScope.launch {
            musicRepo.addTrackToPlaylist(playlistId, trackId)
            if (toastText != null) _toastMessage.value = toastText
        }
    }

    fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        viewModelScope.launch { musicRepo.removeTrackFromPlaylist(playlistId, trackId) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setNickname(nickname: String) {
        viewModelScope.launch { prefsRepo.setNickname(nickname) }
    }

    fun setAvatarUri(uri: String?) {
        viewModelScope.launch { prefsRepo.setAvatarUri(uri) }
    }

    fun setIslandEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setIslandEnabled(enabled) }
    }

    fun setUiThemeStyle(style: UiThemeStyle) {
        viewModelScope.launch { prefsRepo.setUiThemeStyle(style) }
    }

    fun setSelectedTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun setOpenPlaylistId(id: Long?) {
        _openPlaylistId.value = id
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setPlayerExpanded(expanded: Boolean) {
        _isPlayerExpanded.value = expanded
    }

    fun setProfileOpen(open: Boolean) {
        _isProfileOpen.value = open
    }

    fun setSettingsOpen(open: Boolean) {
        _isSettingsOpen.value = open
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    override fun onCleared() {
        positionPollJob?.cancel()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        mediaController = null
        super.onCleared()
    }
}
