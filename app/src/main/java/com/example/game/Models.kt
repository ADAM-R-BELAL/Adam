package com.example.game

const val BOARD_SIZE = 9

enum class CandyColor(val titleAr: String) {
    RUBY("فراولة"),
    AMBER("ليمون"),
    EMERALD("نعناع"),
    SAPPHIRE("توت أزرق"),
    BERRY("عنب"),
    TANGERINE("برتقال"),
}

enum class SpecialType {
    NONE,
    STRIPED_H,
    STRIPED_V,
    WRAPPED,
    COLOR_BOMB,
    SUPER_CANDY,
}

enum class ObstacleType {
    NONE,
    FROST_1,
    FROST_2,
    LOCKED,
    CHOCOLATE,
}

data class GridPos(val row: Int, val col: Int)

data class Candy(
    val id: Long,
    val color: CandyColor,
    val special: SpecialType = SpecialType.NONE,
)

data class Cell(
    val row: Int,
    val col: Int,
    val candy: Candy? = null,
    val obstacle: ObstacleType = ObstacleType.NONE,
    val active: Boolean = true,
)

enum class ObjectiveType {
    SCORE,
    CLEAR_FROST,
    COLLECT_COLOR,
    CLEAR_CHOCOLATE,
}

data class LevelObjective(
    val type: ObjectiveType,
    val targetColor: CandyColor? = null,
    val targetCount: Int,
)

data class BiomeInfo(
    val id: Int,
    val nameAr: String,
    val startLevel: Int,
    val endLevel: Int,
)

data class LevelConfig(
    val id: Int,
    val moves: Int,
    val colorsCount: Int,
    val star1: Int,
    val star2: Int,
    val star3: Int,
    val objectives: List<LevelObjective>,
    val biome: BiomeInfo,
    val initialObstacles: Map<GridPos, ObstacleType> = emptyMap(),
    val inactiveCells: Set<GridPos> = emptySet(),
    val coinsReward: Int = 40,
)

data class SpawnSpecial(
    val pos: GridPos,
    val color: CandyColor,
    val special: SpecialType,
)

data class BlastBeam(
    val isHorizontal: Boolean,
    val index: Int,
    val color: CandyColor,
)

data class ClearStepResult(
    val boardAfterClear: List<List<Cell>>,
    val clearedPositions: Set<GridPos>,
    val clearedCandies: List<Pair<GridPos, Candy>>,
    val spawnedSpecials: List<SpawnSpecial>,
    val frostClearedCount: Int,
    val chocolateClearedCount: Int,
    val colorCountsCleared: Map<CandyColor, Int>,
    val pointsEarned: Int,
    val beams: List<BlastBeam>,
    val explosionCenters: List<Pair<GridPos, CandyColor>>,
    val shakeIntensity: Float,
    val labelAr: String?,
)

enum class BoosterTool {
    NONE,
    HAMMER,
    COLOR_BOMB,
}
