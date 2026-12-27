package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelId: Int,
    val stars: Int = 0,
    val bestScore: Int = 0,
    val unlocked: Boolean = false,
)

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "بطل السكر",
    val coins: Int = 250,
    val lives: Int = 5,
    val maxLives: Int = 5,
    val lastLifeRegenMs: Long = System.currentTimeMillis(),
    val totalScore: Long = 0L,
    val bestSingleScore: Int = 0,
    val currentStreak: Int = 0,
    val lastDailyClaimDay: Long = -1L,
    val lastSpinDay: Long = -1L,
    val hammerCount: Int = 2,
    val bombCount: Int = 1,
    val shuffleCount: Int = 2,
    val extraMovesCount: Int = 1,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
)
