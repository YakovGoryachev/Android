package com.example.courseworkandroid.database.dao

import androidx.room.*
import com.example.courseworkandroid.database.entities.ArtistGroupEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArtistGroupDao {
    @Query("SELECT * FROM artist_group")
    fun getAllArtistGroups(): Flow<List<ArtistGroupEntity>>
    
    @Query("SELECT * FROM artist_group WHERE groupId = :groupId")
    fun getArtistsByGroupId(groupId: Int): Flow<List<ArtistGroupEntity>>
    
    @Query("SELECT * FROM artist_group WHERE artistId = :artistId")
    fun getGroupsByArtistId(artistId: Int): Flow<List<ArtistGroupEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtistGroup(artistGroup: ArtistGroupEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtistGroups(artistGroups: List<ArtistGroupEntity>)
    
    @Delete
    suspend fun deleteArtistGroup(artistGroup: ArtistGroupEntity)
    
    @Query("DELETE FROM artist_group WHERE groupId = :groupId AND artistId = :artistId")
    suspend fun deleteArtistGroup(groupId: Int, artistId: Int)
}
