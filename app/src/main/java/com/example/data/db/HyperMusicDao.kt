package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class MonthlyTopTuple(
    val trackId: String,
    val title: String,
    val artist: String,
    val playCount: Int,
    val totalPlayedMs: Long
)

@Dao
interface HyperMusicDao {

    // Playlists
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlist_tracks ORDER BY position ASC, addedAt ASC")
    fun observeAllPlaylistTrackRefs(): Flow<List<PlaylistTrackCrossRef>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :name WHERE id = :id")
    suspend fun renamePlaylist(id: Long, name: String)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deletePlaylist(id: Long)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun clearPlaylistTracks(playlistId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addTrackToPlaylist(ref: PlaylistTrackCrossRef)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: String)

    // Favorites
    @Query("SELECT trackId FROM favorite_tracks")
    fun observeFavoriteIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(fav: FavoriteTrackEntity)

    @Query("DELETE FROM favorite_tracks WHERE trackId = :trackId")
    suspend fun deleteFavorite(trackId: String)

    // Play events / Top songs of the month
    @Insert
    suspend fun insertPlayEvent(event: PlayEventEntity)

    @Query(
        """
        SELECT trackId, MAX(title) AS title, MAX(artist) AS artist,
               COUNT(*) AS playCount, SUM(durationPlayedMs) AS totalPlayedMs
        FROM play_events
        WHERE playedAt >= :sinceEpochMs
        GROUP BY trackId
        ORDER BY playCount DESC, totalPlayedMs DESC
        LIMIT :limit
        """
    )
    fun observeTopTracksSince(sinceEpochMs: Long, limit: Int = 10): Flow<List<MonthlyTopTuple>>

    @Query("SELECT COUNT(*) FROM play_events WHERE playedAt >= :sinceEpochMs")
    fun observeMonthlyPlayCount(sinceEpochMs: Long): Flow<Int>

    // SAF-imported audio tracks
    @Query("SELECT * FROM imported_tracks ORDER BY addedAt DESC")
    fun observeImportedTracks(): Flow<List<ImportedTrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImportedTrack(track: ImportedTrackEntity)

    @Query("DELETE FROM imported_tracks WHERE id = :id")
    suspend fun deleteImportedTrack(id: String)
}
