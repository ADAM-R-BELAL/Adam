package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

enum class BoosterKind(val costCoins: Int, val titleAr: String, val descAr: String) {
    HAMMER(60, "مطرقة الحلوى", "تحطم قطعة أو عائقاً واحداً فوراً"),
    COLOR_BOMB(120, "قنبلة ملونة", "تزرع قنبلة ألوان على اللوحة"),
    SHUFFLE(50, "خلط ذكي", "يعيد ترتيب الحلوى لضمان أفضل حركة"),
    EXTRA_MOVES(90, "+5 حركات", "يضيف 5 حركات إضافية في أي وقت"),
}

data class DailyRewardDef(
    val day: Int,
    val coins: Int,
    val booster: BoosterKind? = null,
    val boosterCount: Int = 0,
    val labelAr: String,
)

object EconomyConfig {
    const val TOTAL_LEVELS = 100
    const val MAX_LIVES = 5
    const val LIFE_REGEN_MINUTES = 15L
    val LIFE_REGEN_MS = TimeUnit.MINUTES.toMillis(LIFE_REGEN_MINUTES)
    const val REFILL_LIVES_COST = 50
    const val CONTINUE_MOVES_COST = 80
    const val BUNDLE_COST = 240

    val DAILY_REWARDS = listOf(
        DailyRewardDef(1, 50, null, 0, "50 عملة"),
        DailyRewardDef(2, 75, BoosterKind.SHUFFLE, 1, "75 عملة + خلط"),
        DailyRewardDef(3, 100, null, 0, "100 عملة"),
        DailyRewardDef(4, 90, BoosterKind.HAMMER, 1, "90 عملة + مطرقة"),
        DailyRewardDef(5, 140, BoosterKind.EXTRA_MOVES, 1, "140 عملة + 5 حركات"),
        DailyRewardDef(6, 180, BoosterKind.COLOR_BOMB, 1, "180 عملة + قنبلة"),
        DailyRewardDef(7, 300, BoosterKind.COLOR_BOMB, 2, "300 عملة + قنبلتان"),
    )
}

class GameRepository(private val dao: GameDao) {
    val profileFlow: Flow<PlayerProfileEntity> = dao.observeProfile().map { it ?: PlayerProfileEntity() }
    val levelsFlow: Flow<List<LevelProgressEntity>> = dao.observeAllLevels()

    suspend fun ensureInitialized() {
        val existingProfile = dao.getProfileOnce()
        if (existingProfile == null) {
            dao.upsertProfile(PlayerProfileEntity(lastLifeRegenMs = System.currentTimeMillis()))
        }
        val count = dao.getLevelCount()
        if (count < EconomyConfig.TOTAL_LEVELS) {
            val missing = ((count + 1)..EconomyConfig.TOTAL_LEVELS).map { levelId ->
                LevelProgressEntity(
                    levelId = levelId,
                    stars = 0,
                    bestScore = 0,
                    unlocked = levelId == 1,
                )
            }
            dao.upsertLevels(missing)
        }
        refreshLivesIfNeeded()
    }

    suspend fun refreshLivesIfNeeded(nowMs: Long = System.currentTimeMillis()): PlayerProfileEntity {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity(lastLifeRegenMs = nowMs)
        if (current.lives >= current.maxLives) {
            return current
        }
        val elapsed = (nowMs - current.lastLifeRegenMs).coerceAtLeast(0L)
        val gained = (elapsed / EconomyConfig.LIFE_REGEN_MS).toInt()
        return if (gained > 0) {
            val newLives = (current.lives + gained).coerceAtMost(current.maxLives)
            val newTimestamp = if (newLives >= current.maxLives) {
                nowMs
            } else {
                current.lastLifeRegenMs + gained * EconomyConfig.LIFE_REGEN_MS
            }
            val updated = current.copy(lives = newLives, lastLifeRegenMs = newTimestamp)
            dao.upsertProfile(updated)
            updated
        } else {
            current
        }
    }

    fun millisUntilNextLife(profile: PlayerProfileEntity, nowMs: Long = System.currentTimeMillis()): Long {
        if (profile.lives >= profile.maxLives) return 0L
        val elapsed = (nowMs - profile.lastLifeRegenMs).coerceAtLeast(0L)
        return (EconomyConfig.LIFE_REGEN_MS - (elapsed % EconomyConfig.LIFE_REGEN_MS)).coerceAtLeast(0L)
    }

    suspend fun consumeLife(): Boolean {
        val current = refreshLivesIfNeeded()
        if (current.lives <= 0) return false
        val newTimestamp = if (current.lives >= current.maxLives) {
            System.currentTimeMillis()
        } else {
            current.lastLifeRegenMs
        }
        dao.upsertProfile(current.copy(lives = current.lives - 1, lastLifeRegenMs = newTimestamp))
        return true
    }

    suspend fun refillLivesWithCoins(): Boolean {
        val current = dao.getProfileOnce() ?: return false
        if (current.coins < EconomyConfig.REFILL_LIVES_COST || current.lives >= current.maxLives) return false
        dao.upsertProfile(
            current.copy(
                coins = current.coins - EconomyConfig.REFILL_LIVES_COST,
                lives = current.maxLives,
                lastLifeRegenMs = System.currentTimeMillis(),
            ),
        )
        return true
    }

    suspend fun recordLevelVictory(levelId: Int, score: Int, stars: Int, coinsReward: Int) {
        val clampedStars = stars.coerceIn(1, 3)
        val existingLevel = dao.getLevelOnce(levelId) ?: LevelProgressEntity(levelId = levelId, unlocked = true)
        dao.upsertLevel(
            existingLevel.copy(
                stars = maxOf(existingLevel.stars, clampedStars),
                bestScore = maxOf(existingLevel.bestScore, score),
                unlocked = true,
            ),
        )
        if (levelId < EconomyConfig.TOTAL_LEVELS) {
            val nextLevel = dao.getLevelOnce(levelId + 1) ?: LevelProgressEntity(levelId = levelId + 1)
            if (!nextLevel.unlocked) {
                dao.upsertLevel(nextLevel.copy(unlocked = true))
            }
        }
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + coinsReward,
                totalScore = profile.totalScore + score,
                bestSingleScore = maxOf(profile.bestSingleScore, score),
            ),
        )
    }

    suspend fun recordLevelScoreOnDefeat(levelId: Int, score: Int) {
        val existingLevel = dao.getLevelOnce(levelId) ?: LevelProgressEntity(levelId = levelId, unlocked = true)
        if (score > existingLevel.bestScore) {
            dao.upsertLevel(existingLevel.copy(bestScore = score))
        }
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (score > profile.bestSingleScore) {
            dao.upsertProfile(profile.copy(bestSingleScore = score))
        }
    }

    suspend fun buyBooster(kind: BoosterKind): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        if (profile.coins < kind.costCoins) return false
        val updated = when (kind) {
            BoosterKind.HAMMER -> profile.copy(coins = profile.coins - kind.costCoins, hammerCount = profile.hammerCount + 1)
            BoosterKind.COLOR_BOMB -> profile.copy(coins = profile.coins - kind.costCoins, bombCount = profile.bombCount + 1)
            BoosterKind.SHUFFLE -> profile.copy(coins = profile.coins - kind.costCoins, shuffleCount = profile.shuffleCount + 1)
            BoosterKind.EXTRA_MOVES -> profile.copy(coins = profile.coins - kind.costCoins, extraMovesCount = profile.extraMovesCount + 1)
        }
        dao.upsertProfile(updated)
        return true
    }

    suspend fun buyMegaBundle(): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        if (profile.coins < EconomyConfig.BUNDLE_COST) return false
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins - EconomyConfig.BUNDLE_COST,
                hammerCount = profile.hammerCount + 2,
                bombCount = profile.bombCount + 1,
                shuffleCount = profile.shuffleCount + 2,
                extraMovesCount = profile.extraMovesCount + 1,
            ),
        )
        return true
    }

    suspend fun spendCoinsForContinue(): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        if (profile.coins < EconomyConfig.CONTINUE_MOVES_COST) return false
        dao.upsertProfile(profile.copy(coins = profile.coins - EconomyConfig.CONTINUE_MOVES_COST))
        return true
    }

    suspend fun consumeBooster(kind: BoosterKind): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        val updated = when (kind) {
            BoosterKind.HAMMER -> if (profile.hammerCount > 0) profile.copy(hammerCount = profile.hammerCount - 1) else return false
            BoosterKind.COLOR_BOMB -> if (profile.bombCount > 0) profile.copy(bombCount = profile.bombCount - 1) else return false
            BoosterKind.SHUFFLE -> if (profile.shuffleCount > 0) profile.copy(shuffleCount = profile.shuffleCount - 1) else return false
            BoosterKind.EXTRA_MOVES -> if (profile.extraMovesCount > 0) profile.copy(extraMovesCount = profile.extraMovesCount - 1) else return false
        }
        dao.upsertProfile(updated)
        return true
    }

    suspend fun claimDailyReward(): DailyRewardDef? {
        val today = currentEpochDay()
        val profile = dao.getProfileOnce() ?: return null
        if (profile.lastDailyClaimDay == today) return null
        val newStreak = if (profile.lastDailyClaimDay == today - 1L) {
            (profile.currentStreak % 7) + 1
        } else {
            1
        }
        val reward = EconomyConfig.DAILY_REWARDS[newStreak - 1]
        var updated = profile.copy(
            coins = profile.coins + reward.coins,
            currentStreak = newStreak,
            lastDailyClaimDay = today,
        )
        if (reward.booster != null && reward.boosterCount > 0) {
            updated = when (reward.booster) {
                BoosterKind.HAMMER -> updated.copy(hammerCount = updated.hammerCount + reward.boosterCount)
                BoosterKind.COLOR_BOMB -> updated.copy(bombCount = updated.bombCount + reward.boosterCount)
                BoosterKind.SHUFFLE -> updated.copy(shuffleCount = updated.shuffleCount + reward.boosterCount)
                BoosterKind.EXTRA_MOVES -> updated.copy(extraMovesCount = updated.extraMovesCount + reward.boosterCount)
            }
        }
        dao.upsertProfile(updated)
        return reward
    }

    suspend fun canSpinWheel(): Boolean {
        val profile = dao.getProfileOnce() ?: return true
        return profile.lastSpinDay != currentEpochDay()
    }

    suspend fun grantWheelReward(sliceIndex: Int) {
        val today = currentEpochDay()
        val profile = dao.getProfileOnce() ?: return
        val updated = when (sliceIndex % 6) {
            0 -> profile.copy(coins = profile.coins + 80, lastSpinDay = today)
            1 -> profile.copy(hammerCount = profile.hammerCount + 1, lastSpinDay = today)
            2 -> profile.copy(coins = profile.coins + 150, lastSpinDay = today)
            3 -> profile.copy(lives = profile.maxLives, lastLifeRegenMs = System.currentTimeMillis(), lastSpinDay = today)
            4 -> profile.copy(bombCount = profile.bombCount + 1, lastSpinDay = today)
            else -> profile.copy(shuffleCount = profile.shuffleCount + 2, lastSpinDay = today)
        }
        dao.upsertProfile(updated)
    }

    suspend fun updateDisplayName(name: String) {
        val cleaned = name.trim().take(20).ifEmpty { "بطل السكر" }
        val profile = dao.getProfileOnce() ?: return
        dao.upsertProfile(profile.copy(displayName = cleaned))
    }

    suspend fun updateAudioSettings(sound: Boolean? = null, music: Boolean? = null, vibration: Boolean? = null) {
        val profile = dao.getProfileOnce() ?: return
        dao.upsertProfile(
            profile.copy(
                soundEnabled = sound ?: profile.soundEnabled,
                musicEnabled = music ?: profile.musicEnabled,
                vibrationEnabled = vibration ?: profile.vibrationEnabled,
            ),
        )
    }

    suspend fun resetAllProgress() {
        dao.clearLevels()
        dao.upsertProfile(PlayerProfileEntity(lastLifeRegenMs = System.currentTimeMillis()))
        val fresh = (1..EconomyConfig.TOTAL_LEVELS).map {
            LevelProgressEntity(levelId = it, stars = 0, bestScore = 0, unlocked = it == 1)
        }
        dao.upsertLevels(fresh)
    }

    fun currentEpochDay(): Long = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
}
