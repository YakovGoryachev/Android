package com.example.courseworkandroid.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "queue")
data class QueueEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val trackId: Int,
    val position: Int // Позиция в очереди
)
