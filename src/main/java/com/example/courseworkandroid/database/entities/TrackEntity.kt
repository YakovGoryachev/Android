package com.example.courseworkandroid.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "tracks",
    foreignKeys = [
        ForeignKey(
            entity = AlbumEntity::class,
            parentColumns = ["id"],
            childColumns = ["albumId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TrackEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String, // название трека
    val albumId: Int, // код альбома
    val duration: String, // продолжительность
    val fileUrl: String? = null, // файл url
    val filepath: String? = null,
    val playCount: Int = 0, // кол-во прослушиваний
    val avatar: String? = null, // аватар (обложка трека)
    val genre: String? = null // жанр
)
