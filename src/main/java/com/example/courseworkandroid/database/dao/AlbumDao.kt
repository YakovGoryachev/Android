package com.example.courseworkandroid.database.dao

import androidx.room.*
import com.example.courseworkandroid.database.entities.AlbumEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlbumDao {
    @Query("SELECT DISTINCT * FROM albums")
    fun getAllAlbums(): Flow<List<AlbumEntity>>
    
    @Query("SELECT * FROM albums WHERE id = :id")
    suspend fun getAlbumById(id: Int): AlbumEntity?
    
    @Query("SELECT DISTINCT * FROM albums WHERE groupId = :groupId")
    fun getAlbumsByGroupId(groupId: Int): Flow<List<AlbumEntity>>
    
    @Query("SELECT * FROM albums WHERE title = :title AND groupId = :groupId LIMIT 1")
    suspend fun getAlbumByTitleAndGroup(title: String, groupId: Int): AlbumEntity?
    
    @Query("""
        SELECT DISTINCT albums.* FROM albums
        INNER JOIN groups ON albums.groupId = groups.id
        WHERE albums.title LIKE '%' || :query || '%' COLLATE NOCASE
           OR groups.name LIKE '%' || :query || '%' COLLATE NOCASE
    """)
    fun searchAlbums(query: String): Flow<List<AlbumEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlbum(album: AlbumEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlbums(albums: List<AlbumEntity>)
    
    @Update
    suspend fun updateAlbum(album: AlbumEntity)
    
    @Delete
    suspend fun deleteAlbum(album: AlbumEntity)
    
    @Query("DELETE FROM albums WHERE id = :id")
    suspend fun deleteAlbumById(id: Int)
}
