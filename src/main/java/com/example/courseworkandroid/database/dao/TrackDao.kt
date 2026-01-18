package com.example.courseworkandroid.database.dao

import androidx.room.*
import com.example.courseworkandroid.database.entities.TrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Query("SELECT DISTINCT * FROM tracks")
    fun getAllTracks(): Flow<List<TrackEntity>>
    
    @Query("SELECT * FROM tracks WHERE id = :id")
    suspend fun getTrackById(id: Int): TrackEntity?
    
    @Query("SELECT DISTINCT * FROM tracks WHERE albumId = :albumId")
    fun getTracksByAlbumId(albumId: Int): Flow<List<TrackEntity>>
    
    @Query("SELECT DISTINCT * FROM tracks WHERE albumId = :albumId")
    suspend fun getTracksByAlbumIdSync(albumId: Int): List<TrackEntity>
    
    @Query("SELECT * FROM tracks WHERE fileUrl = :fileUrl LIMIT 1")
    suspend fun getTrackByFileUrl(fileUrl: String): TrackEntity?
    
    @Query("""
        SELECT DISTINCT tracks.* FROM tracks
        INNER JOIN albums ON tracks.albumId = albums.id
        INNER JOIN groups ON albums.groupId = groups.id
        WHERE tracks.name LIKE '%' || :query || '%' COLLATE NOCASE
           OR groups.name LIKE '%' || :query || '%' COLLATE NOCASE
           OR albums.title LIKE '%' || :query || '%' COLLATE NOCASE
    """)
    fun searchTracks(query: String): Flow<List<TrackEntity>>
    
    @Query("UPDATE tracks SET playCount = playCount + 1 WHERE id = :id")
    suspend fun incrementPlayCount(id: Int)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrack(track: TrackEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracks(tracks: List<TrackEntity>)
    
    @Update
    suspend fun updateTrack(track: TrackEntity)
    
    @Delete
    suspend fun deleteTrack(track: TrackEntity)
    
    @Query("DELETE FROM tracks WHERE id = :id")
    suspend fun deleteTrackById(id: Int)
}
