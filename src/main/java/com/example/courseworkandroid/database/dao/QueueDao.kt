package com.example.courseworkandroid.database.dao

import androidx.room.*
import com.example.courseworkandroid.database.entities.QueueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QueueDao {
    @Query("SELECT * FROM queue ORDER BY position ASC")
    fun getAllQueueItems(): Flow<List<QueueEntity>>
    
    @Query("SELECT * FROM queue ORDER BY position ASC")
    suspend fun getAllQueueItemsSync(): List<QueueEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueItem(item: QueueEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueItems(items: List<QueueEntity>)
    
    @Delete
    suspend fun deleteQueueItem(item: QueueEntity)
    
    @Query("DELETE FROM queue WHERE trackId = :trackId")
    suspend fun deleteQueueItemByTrackId(trackId: Int)
    
    @Query("DELETE FROM queue")
    suspend fun clearQueue()
    
    @Query("UPDATE queue SET position = :newPosition WHERE id = :id")
    suspend fun updatePosition(id: Int, newPosition: Int)
}
