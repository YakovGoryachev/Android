package com.example.courseworkandroid.database.dao

import androidx.room.*
import com.example.courseworkandroid.database.entities.PlaylistTrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistTrackDao {
    @Query("SELECT * FROM playlist_tracks")
    fun getAllPlaylistTracks(): Flow<List<PlaylistTrackEntity>>
    
    @Query("SELECT * FROM playlist_tracks WHERE playlistId = :playlistId")
    fun getTracksByPlaylistId(playlistId: Int): Flow<List<PlaylistTrackEntity>>
    
    @Query("SELECT * FROM playlist_tracks WHERE trackId = :trackId")
    fun getPlaylistsByTrackId(trackId: Int): Flow<List<PlaylistTrackEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistTrack(playlistTrack: PlaylistTrackEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistTracks(playlistTracks: List<PlaylistTrackEntity>)
    
    @Delete
    suspend fun deletePlaylistTrack(playlistTrack: PlaylistTrackEntity)
    
    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun deletePlaylistTrack(playlistId: Int, trackId: Int)
    
    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun deleteAllTracksFromPlaylist(playlistId: Int)
}
