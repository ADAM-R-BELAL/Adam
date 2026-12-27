package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LevelProgressEntity::class, PlayerProfileEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SugarBloomDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: SugarBloomDatabase? = null

        fun getInstance(context: Context): SugarBloomDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SugarBloomDatabase::class.java,
                    "sugar_bloom.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
