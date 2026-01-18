package com.example.courseworkandroid.database

import android.content.Context
import androidx.room.Room

object DatabaseModule {
    @Volatile
    private var INSTANCE: MusicDatabase? = null

    fun getDatabase(context: Context): MusicDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                MusicDatabase::class.java,
                "music_database"
            )
                .fallbackToDestructiveMigration() // Для разработки - удаляет БД при изменении схемы
                .build()
            INSTANCE = instance
            instance
        }
    }
}
