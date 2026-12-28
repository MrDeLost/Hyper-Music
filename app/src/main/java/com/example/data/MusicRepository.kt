package com.example.data

import android.content.Context
import android.net.Uri
import com.example.data.db.FavoriteTrackEntity
import com.example.data.db.HyperMusicDao
import com.example.data.db.PlayEventEntity
import com.example.data.db.PlaylistEntity
import com.example.data.db.PlaylistTrackCrossRef
import com.example.data.model.Playlist
import com.example.data.model.TopTrackStat
import com.example.data.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.Calendar

class MusicRepository(
    private val context: Context,
    private val dao: HyperMusicDao
) {
    val favoritesFlow: Flow<Set<String>> = dao.observeFavoriteIds().map { it.toSet() }

    val playlistsFlow: Flow<List<Playlist>> = combine(
        dao.observePlaylists(),
        dao.observeAllPlaylistTrackRefs()
    ) { playlists, refs ->
        val grouped = refs.groupBy { it.playlistId }
        playlists.map { entity ->
            Playlist(
                id = entity.id,
                name = entity.name,
                trackIds = grouped[entity.id]?.map { it.trackId } ?: emptyList(),
                createdAt = entity.createdAt
            )
        }
    }

    val importedTracksFlow: Flow<List<Track>> = dao.observeImportedTracks().map { list ->
        list.map { entity ->
            val cachedArt = MediaStoreScanner.cachedArtworkFile(context, entity.id)
            Track(
                id = entity.id,
                title = entity.title,
                artist = entity.artist,
                album = entity.album,
                durationMs = entity.durationMs,
                contentUri = Uri.parse(entity.uriString),
                artworkUri = if (cachedArt.exists()) Uri.fromFile(cachedArt) else null,
                dateAddedSec = entity.addedAt / 1000L
            )
        }
    }

    val monthlyTopTracksFlow: Flow<List<TopTrackStat>> =
        dao.observeTopTracksSince(currentMonthStartEpochMs(), limit = 10).map { list ->
            list.map {
                TopTrackStat(
                    trackId = it.trackId,
                    title = it.title,
                    artist = it.artist,
                    playCount = it.playCount,
                    totalPlayedMs = it.totalPlayedMs
                )
            }
        }

    val monthlyPlayCountFlow: Flow<Int> =
        dao.observeMonthlyPlayCount(currentMonthStartEpochMs())

    suspend fun scanDeviceTracks(): List<Track> = MediaStoreScanner.scanDeviceTracks(context)

    suspend fun importAudioUri(uri: Uri): Track {
        val entity = MediaStoreScanner.extractImportedTrack(context, uri)
        dao.insertImportedTrack(entity)
        val cachedArt = MediaStoreScanner.cachedArtworkFile(context, entity.id)
        return Track(
            id = entity.id,
            title = entity.title,
            artist = entity.artist,
            album = entity.album,
            durationMs = entity.durationMs,
            contentUri = uri,
            artworkUri = if (cachedArt.exists()) Uri.fromFile(cachedArt) else null,
            dateAddedSec = entity.addedAt / 1000L
        )
    }

    suspend fun createPlaylist(name: String): Long =
        dao.insertPlaylist(PlaylistEntity(name = name.trim().take(48)))

    suspend fun renamePlaylist(id: Long, newName: String) {
        val cleaned = newName.trim().take(48)
        if (cleaned.isNotEmpty()) dao.renamePlaylist(id, cleaned)
    }

    suspend fun deletePlaylist(id: Long) {
        dao.clearPlaylistTracks(id)
        dao.deletePlaylist(id)
    }

    suspend fun addTrackToPlaylist(playlistId: Long, trackId: String, position: Int = 0) {
        dao.addTrackToPlaylist(
            PlaylistTrackCrossRef(
                playlistId = playlistId,
                trackId = trackId,
                position = position
            )
        )
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        dao.removeTrackFromPlaylist(playlistId, trackId)
    }

    suspend fun toggleFavorite(trackId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.deleteFavorite(trackId)
        } else {
            dao.insertFavorite(FavoriteTrackEntity(trackId = trackId))
        }
    }

    suspend fun recordPlay(track: Track) {
        dao.insertPlayEvent(
            PlayEventEntity(
                trackId = track.id,
                title = track.title,
                artist = track.artist,
                playedAt = System.currentTimeMillis(),
                durationPlayedMs = track.durationMs.coerceAtLeast(1000L)
            )
        )
    }

    private fun currentMonthStartEpochMs(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
