package com.example.courseworkandroid.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "artist_group",
    foreignKeys = [
        ForeignKey(
            entity = GroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ArtistEntity::class,
            parentColumns = ["id"],
            childColumns = ["artistId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ArtistGroupEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val groupId: Int, // код группы
    val artistId: Int, // код артиста
    val artistRole: String? = null // роль артиста
)
