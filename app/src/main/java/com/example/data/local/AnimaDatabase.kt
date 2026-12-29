package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CharacterEntity
import com.example.data.model.MissionEntity
import com.example.data.model.PlayerStateEntity

@Database(
    entities = [
        CharacterEntity::class,
        MissionEntity::class,
        PlayerStateEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AnimaDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: AnimaDatabase? = null

        fun getInstance(context: Context): AnimaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AnimaDatabase::class.java,
                    "anima_city.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
