package com.example.game

object LevelGenerator {
    val BIOMES = listOf(
        BiomeInfo(0, "مرج الفراولة", 1, 20),
        BiomeInfo(1, "بستان الليمون", 21, 40),
        BiomeInfo(2, "غيوم التوت", 41, 60),
        BiomeInfo(3, "وادي الكراميل", 61, 80),
        BiomeInfo(4, "قصر السكر الملكي", 81, 100),
    )

    fun biomeForLevel(levelId: Int): BiomeInfo {
        return BIOMES.firstOrNull { levelId in it.startLevel..it.endLevel } ?: BIOMES.last()
    }

    fun getLevelConfig(levelId: Int): LevelConfig {
        val id = levelId.coerceIn(1, 100)
        val biome = biomeForLevel(id)
        val colorsCount = when {
            id <= 8 -> 4
            id <= 35 -> 5
            else -> 6
        }

        val obstacles = mutableMapOf<GridPos, ObstacleType>()
        val inactive = mutableSetOf<GridPos>()

        // Subtle board shape variety on milestone levels
        if (id >= 18 && id % 10 == 0) {
            inactive += listOf(
                GridPos(0, 0), GridPos(0, 8),
                GridPos(8, 0), GridPos(8, 8),
            )
        } else if (id >= 32 && id % 12 == 0) {
            inactive += listOf(GridPos(4, 0), GridPos(4, 8))
        }

        val frostTargets = mutableListOf<GridPos>()
        if (id >= 4) {
            val pattern = id % 5
            when (pattern) {
                0 -> { // Center square
                    val rad = if (id >= 25) 2 else 1
                    for (r in (4 - rad)..(4 + rad)) {
                        for (c in (4 - rad)..(4 + rad)) {
                            frostTargets += GridPos(r, c)
                        }
                    }
                }
                1 -> { // Cross
                    for (i in 2..6) {
                        frostTargets += GridPos(4, i)
                        frostTargets += GridPos(i, 4)
                    }
                }
                2 -> { // Twin bands
                    for (c in 1..7) {
                        frostTargets += GridPos(3, c)
                        if (id >= 12) frostTargets += GridPos(5, c)
                    }
                }
                3 -> { // Corners diamonds
                    val coords = listOf(
                        GridPos(2, 2), GridPos(2, 3), GridPos(3, 2),
                        GridPos(2, 6), GridPos(2, 5), GridPos(3, 6),
                        GridPos(6, 2), GridPos(6, 3), GridPos(5, 2),
                        GridPos(6, 6), GridPos(6, 5), GridPos(5, 6),
                    )
                    frostTargets += coords
                }
                else -> { // Checkered inner box
                    for (r in 2..6) {
                        for (c in 2..6) {
                            if ((r + c) % 2 == 0) frostTargets += GridPos(r, c)
                        }
                    }
                }
            }
            val useDoubleFrost = id >= 14
            frostTargets.distinct().filter { it !in inactive }.forEachIndexed { idx, pos ->
                obstacles[pos] = if (useDoubleFrost && idx % 3 == 0) {
                    ObstacleType.FROST_2
                } else {
                    ObstacleType.FROST_1
                }
            }
        }

        // Add locked candies starting level 10
        if (id >= 10 && id % 3 == 1) {
            val lockCandidates = listOf(
                GridPos(1, 2), GridPos(1, 6),
                GridPos(7, 2), GridPos(7, 6),
                GridPos(4, 1), GridPos(4, 7),
            ).filter { it !in inactive && it !in obstacles }
            val lockCount = (2 + id / 25).coerceAtMost(lockCandidates.size)
            lockCandidates.take(lockCount).forEach { obstacles[it] = ObstacleType.LOCKED }
        }

        // Add chocolate blockers starting level 22
        var chocolateCount = 0
        if (id >= 22 && id % 2 == 0) {
            val chocoCandidates = listOf(
                GridPos(0, 4), GridPos(8, 4),
                GridPos(2, 4), GridPos(6, 4),
                GridPos(4, 2), GridPos(4, 6),
                GridPos(1, 1), GridPos(1, 7),
                GridPos(7, 1), GridPos(7, 7),
            ).filter { it !in inactive }
            val count = (2 + (id - 20) / 18).coerceAtMost(6)
            chocoCandidates.take(count).forEach { pos ->
                obstacles[pos] = ObstacleType.CHOCOLATE
                chocolateCount++
            }
        }

        val totalFrostLayers = obstacles.values.sumOf {
            when (it) {
                ObstacleType.FROST_1 -> 1
                ObstacleType.FROST_2 -> 2
                else -> 0
            }
        }

        val objectives = mutableListOf<LevelObjective>()
        val colorPool = CandyColor.entries.take(colorsCount)
        val primaryColor = colorPool[(id * 3) % colorPool.size]
        val secondaryColor = colorPool[(id * 3 + 2) % colorPool.size]

        val baseScore = 1000 + (id - 1) * 180 + (if (id >= 40) (id - 40) * 60 else 0)
        when {
            id <= 3 -> {
                objectives += LevelObjective(ObjectiveType.SCORE, null, baseScore)
            }
            id % 4 == 0 && totalFrostLayers > 0 -> {
                objectives += LevelObjective(ObjectiveType.CLEAR_FROST, null, totalFrostLayers)
                if (chocolateCount > 0) {
                    objectives += LevelObjective(ObjectiveType.CLEAR_CHOCOLATE, null, chocolateCount)
                }
            }
            id % 4 == 1 -> {
                val target = (16 + id / 4).coerceAtMost(42)
                objectives += LevelObjective(ObjectiveType.COLLECT_COLOR, primaryColor, target)
                if (id >= 15) {
                    objectives += LevelObjective(ObjectiveType.COLLECT_COLOR, secondaryColor, (12 + id / 5).coerceAtMost(32))
                }
            }
            id % 4 == 2 && totalFrostLayers > 0 -> {
                objectives += LevelObjective(ObjectiveType.CLEAR_FROST, null, totalFrostLayers)
                objectives += LevelObjective(ObjectiveType.COLLECT_COLOR, primaryColor, (12 + id / 6).coerceAtMost(28))
            }
            else -> {
                objectives += LevelObjective(ObjectiveType.SCORE, null, baseScore + 400)
                if (chocolateCount > 0) {
                    objectives += LevelObjective(ObjectiveType.CLEAR_CHOCOLATE, null, chocolateCount)
                }
            }
        }

        if (objectives.isEmpty()) {
            objectives += LevelObjective(ObjectiveType.SCORE, null, baseScore)
        }

        val moves = when {
            id <= 5 -> 20
            id <= 15 -> 22
            id <= 35 -> 24
            id <= 60 -> 26
            id <= 85 -> 28
            else -> 30
        } + (if (id % 10 == 0) 3 else 0) + (if (totalFrostLayers > 16) 2 else 0)

        val star1 = baseScore
        val star2 = (baseScore * 1.45f).toInt()
        val star3 = (baseScore * 2.0f).toInt()
        val coinsReward = 35 + (id / 5) * 5 + (if (id % 10 == 0) 30 else 0)

        return LevelConfig(
            id = id,
            moves = moves,
            colorsCount = colorsCount,
            star1 = star1,
            star2 = star2,
            star3 = star3,
            objectives = objectives,
            biome = biome,
            initialObstacles = obstacles,
            inactiveCells = inactive,
            coinsReward = coinsReward,
        )
    }

    val allLevels: List<LevelConfig> by lazy {
        (1..100).map { getLevelConfig(it) }
    }
}
