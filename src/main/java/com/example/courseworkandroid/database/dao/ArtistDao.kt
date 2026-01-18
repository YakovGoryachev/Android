package com.example.courseworkandroid.database.dao

import androidx.room.*
import com.example.courseworkandroid.database.entities.ArtistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArtistDao {
    @Query("SELECT DISTINCT * FROM artists")
    fun getAllArtists(): Flow<List<ArtistEntity>>
    
    @Query("SELECT * FROM artists WHERE id = :id")
    suspend fun getArtistById(id: Int): ArtistEntity?
    
    @Query("SELECT * FROM artists WHERE name = :name LIMIT 1")
    suspend fun getArtistByName(name: String): ArtistEntity?
    
    @Query("SELECT DISTINCT * FROM artists WHERE name LIKE '%' || :query || '%' COLLATE NOCASE")
    fun searchArtists(query: String): Flow<List<ArtistEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtist(artist: ArtistEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtists(artists: List<ArtistEntity>)
    
    @Update
    suspend fun updateArtist(artist: ArtistEntity)
    
    @Delete
    suspend fun deleteArtist(artist: ArtistEntity)
    
    @Query("DELETE FROM artists WHERE id = :id")
    suspend fun deleteArtistById(id: Int)
}
