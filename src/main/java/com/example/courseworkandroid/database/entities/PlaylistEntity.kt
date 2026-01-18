package com.example.courseworkandroid.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "playlists",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int, // код пользователя
    val name: String,
    val description: String? = null, // описание
    val isPublic: Boolean = false, // публичный ли плейлист
    val photoUrl: String? = null, // фото url
    val creationDate: Long = System.currentTimeMillis() // дата создания
)
