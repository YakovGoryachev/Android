package com.example.courseworkandroid.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val login: String,
    val email: String,
    val password: String,
    val registrationDate: Long = System.currentTimeMillis(), // дата регистрации
    val avatarUrl: String? = null // аватар url
)
