package com.example.courseworkandroid.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.courseworkandroid.database.dao.*
import com.example.courseworkandroid.database.entities.*

@Database(
    entities = [
        GroupEntity::class,
        ArtistEntity::class,
        AlbumEntity::class,
        TrackEntity::class,
        UserEntity::class,
        PlaylistEntity::class,
        ArtistGroupEntity::class,
        PlaylistTrackEntity::class,
        QueueEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MusicDatabase : RoomDatabase() {
    abstract fun groupDao(): GroupDao
    abstract fun artistDao(): ArtistDao
    abstract fun albumDao(): AlbumDao
    abstract fun trackDao(): TrackDao
    abstract fun userDao(): UserDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun artistGroupDao(): ArtistGroupDao
    abstract fun playlistTrackDao(): PlaylistTrackDao
    abstract fun queueDao(): QueueDao
}
