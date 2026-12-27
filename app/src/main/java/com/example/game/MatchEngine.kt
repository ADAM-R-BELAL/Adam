package com.example.game

import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

data class MatchRun(
    val cells: List<GridPos>,
    val color: CandyColor,
    val horizontal: Boolean,
)

class MatchEngine(private val idGenerator: AtomicLong = AtomicLong(1L)) {

    private fun nextId(): Long = idGenerator.getAndIncrement()

    private fun randomColor(colorsCount: Int, rng: Random): CandyColor {
        val count = colorsCount.coerceIn(3, CandyColor.entries.size)
        return CandyColor.entries[rng.nextInt(count)]
    }

    fun createPlayableBoard(config: LevelConfig, rng: Random = Random.Default): List<List<Cell>> {
        repeat(40) {
            val board = buildInitialBoard(config, rng)
            if (findMatchRuns(board).isEmpty() && findValidMove(board) != null) {
                return board
            }
        }
        val fallback = buildInitialBoard(config, rng)
        return if (findValidMove(fallback) == null) shuffleBoard(fallback, config.colorsCount, rng) else fallback
    }

    private fun buildInitialBoard(config: LevelConfig, rng: Random): List<List<Cell>> {
        val grid = MutableList(BOARD_SIZE) { r ->
            MutableList(BOARD_SIZE) { c ->
                val pos = GridPos(r, c)
                val active = pos !in config.inactiveCells
                val obstacle = if (active) config.initialObstacles[pos] ?: ObstacleType.NONE else ObstacleType.NONE
                Cell(row = r, col = c, candy = null, obstacle = obstacle, active = active)
            }
        }

        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val cell = grid[r][c]
                if (!cell.active || cell.obstacle == ObstacleType.CHOCOLATE) continue
                val forbidden = mutableSetOf<CandyColor>()
                if (c >= 2) {
                    val c1 = grid[r][c - 1].candy?.color
                    val c2 = grid[r][c - 2].candy?.color
                    if (c1 != null && c1 == c2) forbidden += c1
                }
                if (r >= 2) {
                    val c1 = grid[r - 1][c].candy?.color
                    val c2 = grid[r - 2][c].candy?.color
                    if (c1 != null && c1 == c2) forbidden += c1
                }
                val allowed = CandyColor.entries.take(config.colorsCount.coerceIn(3, 6)).filter { it !in forbidden }
                val chosen = if (allowed.isNotEmpty()) allowed[rng.nextInt(allowed.size)] else randomColor(config.colorsCount, rng)
                grid[r][c] = cell.copy(candy = Candy(nextId(), chosen, SpecialType.NONE))
            }
        }
        return grid
    }

    fun canSwapCells(board: List<List<Cell>>, a: GridPos, b: GridPos): Boolean {
        if (!inBounds(a) || !inBounds(b)) return false
        val dist = kotlin.math.abs(a.row - b.row) + kotlin.math.abs(a.col - b.col)
        if (dist != 1) return false
        val ca = board[a.row][a.col]
        val cb = board[b.row][b.col]
        if (!ca.active || !cb.active) return false
        if (ca.candy == null || cb.candy == null) return false
        if (ca.obstacle == ObstacleType.LOCKED || cb.obstacle == ObstacleType.LOCKED) return false
        if (ca.obstacle == ObstacleType.CHOCOLATE || cb.obstacle == ObstacleType.CHOCOLATE) return false
        return true
    }

    fun swap(board: List<List<Cell>>, a: GridPos, b: GridPos): List<List<Cell>> {
        val mutable = board.map { it.toMutableList() }.toMutableList()
        val ca = mutable[a.row][a.col]
        val cb = mutable[b.row][b.col]
        mutable[a.row][a.col] = ca.copy(candy = cb.candy)
        mutable[b.row][b.col] = cb.copy(candy = ca.candy)
        return mutable
    }

    fun isSpecialCombo(a: Candy?, b: Candy?): Boolean {
        if (a == null || b == null) return false
        if (a.special == SpecialType.COLOR_BOMB || b.special == SpecialType.COLOR_BOMB) return true
        if (a.special == SpecialType.SUPER_CANDY || b.special == SpecialType.SUPER_CANDY) return true
        return a.special != SpecialType.NONE && b.special != SpecialType.NONE
    }

    fun isValidMove(board: List<List<Cell>>, a: GridPos, b: GridPos): Boolean {
        if (!canSwapCells(board, a, b)) return false
        val candyA = board[a.row][a.col].candy
        val candyB = board[b.row][b.col].candy
        if (isSpecialCombo(candyA, candyB)) return true
        val swapped = swap(board, a, b)
        return findMatchRuns(swapped).isNotEmpty()
    }

    fun findMatchRuns(board: List<List<Cell>>): List<MatchRun> {
        val runs = mutableListOf<MatchRun>()

        // Horizontal runs
        for (r in 0 until BOARD_SIZE) {
            var c = 0
            while (c < BOARD_SIZE) {
                val color = matchableColor(board[r][c])
                if (color == null) {
                    c++
                    continue
                }
                var end = c + 1
                while (end < BOARD_SIZE && matchableColor(board[r][end]) == color) {
                    end++
                }
                if (end - c >= 3) {
                    runs += MatchRun(
                        cells = (c until end).map { GridPos(r, it) },
                        color = color,
                        horizontal = true,
                    )
                }
                c = end
            }
        }

        // Vertical runs
        for (c in 0 until BOARD_SIZE) {
            var r = 0
            while (r < BOARD_SIZE) {
                val color = matchableColor(board[r][c])
                if (color == null) {
                    r++
                    continue
                }
                var end = r + 1
                while (end < BOARD_SIZE && matchableColor(board[end][c]) == color) {
                    end++
                }
                if (end - r >= 3) {
                    runs += MatchRun(
                        cells = (r until end).map { GridPos(it, c) },
                        color = color,
                        horizontal = false,
                    )
                }
                r = end
            }
        }

        return runs
    }

    private fun matchableColor(cell: Cell): CandyColor? {
        if (!cell.active || cell.obstacle == ObstacleType.CHOCOLATE) return null
        val candy = cell.candy ?: return null
        if (candy.special == SpecialType.COLOR_BOMB) return null
        return candy.color
    }

    fun resolveSpecialSwapCombo(
        board: List<List<Cell>>,
        posA: GridPos,
        posB: GridPos,
        comboStep: Int = 1,
    ): ClearStepResult {
        val candyA = board[posA.row][posA.col].candy!!
        val candyB = board[posB.row][posB.col].candy!!
        val sA = candyA.special
        val sB = candyB.special

        val initialClear = mutableSetOf(posA, posB)
        val beams = mutableListOf<BlastBeam>()
        val explosions = mutableListOf<Pair<GridPos, CandyColor>>()
        var shake = 10f
        var label = "انفجار خارق!"

        val mutable = board.map { it.toMutableList() }.toMutableList()

        when {
            // Color Bomb + Color Bomb => clear ENTIRE board!
            sA == SpecialType.COLOR_BOMB && sB == SpecialType.COLOR_BOMB -> {
                for (r in 0 until BOARD_SIZE) {
                    for (c in 0 until BOARD_SIZE) {
                        if (mutable[r][c].active && mutable[r][c].candy != null) {
                            initialClear += GridPos(r, c)
                        }
                    }
                }
                explosions += posB to CandyColor.RUBY
                shake = 18f
                label = "انفجار كوني!"
            }

            // Super Candy + anything => colossal 5x5 + cross + color sweep
            sA == SpecialType.SUPER_CANDY || sB == SpecialType.SUPER_CANDY -> {
                val targetColor = if (sA == SpecialType.SUPER_CANDY) candyB.color else candyA.color
                val center = posB
                for (r in (center.row - 2)..(center.row + 2)) {
                    for (c in (center.col - 2)..(center.col + 2)) {
                        val p = GridPos(r, c)
                        if (inBounds(p) && mutable[r][c].active) initialClear += p
                    }
                }
                for (i in 0 until BOARD_SIZE) {
                    if (mutable[center.row][i].active) initialClear += GridPos(center.row, i)
                    if (mutable[i][center.col].active) initialClear += GridPos(i, center.col)
                }
                beams += BlastBeam(true, center.row, targetColor)
                beams += BlastBeam(false, center.col, targetColor)
                for (r in 0 until BOARD_SIZE) {
                    for (c in 0 until BOARD_SIZE) {
                        if (mutable[r][c].candy?.color == targetColor) {
                            initialClear += GridPos(r, c)
                        }
                    }
                }
                explosions += center to targetColor
                shake = 16f
                label = "حلوى خارقة!"
            }

            // Color Bomb + Striped or Wrapped or Normal
            sA == SpecialType.COLOR_BOMB || sB == SpecialType.COLOR_BOMB -> {
                val other = if (sA == SpecialType.COLOR_BOMB) candyB else candyA
                val targetColor = other.color
                val convertTo = other.special
                for (r in 0 until BOARD_SIZE) {
                    for (c in 0 until BOARD_SIZE) {
                        val cellCandy = mutable[r][c].candy
                        if (cellCandy != null && cellCandy.color == targetColor) {
                            val pos = GridPos(r, c)
                            if (convertTo == SpecialType.STRIPED_H || convertTo == SpecialType.STRIPED_V) {
                                val stripe = if ((r + c) % 2 == 0) SpecialType.STRIPED_H else SpecialType.STRIPED_V
                                mutable[r][c] = mutable[r][c].copy(candy = cellCandy.copy(special = stripe))
                            } else if (convertTo == SpecialType.WRAPPED) {
                                mutable[r][c] = mutable[r][c].copy(candy = cellCandy.copy(special = SpecialType.WRAPPED))
                            }
                            initialClear += pos
                        }
                    }
                }
                explosions += posB to targetColor
                shake = if (convertTo != SpecialType.NONE) 15f else 12f
                label = "عاصفة ألوان!"
            }

            // Wrapped + Wrapped => 5x5 blast
            sA == SpecialType.WRAPPED && sB == SpecialType.WRAPPED -> {
                for (r in (posB.row - 2)..(posB.row + 2)) {
                    for (c in (posB.col - 2)..(posB.col + 2)) {
                        val p = GridPos(r, c)
                        if (inBounds(p) && mutable[r][c].active) initialClear += p
                    }
                }
                explosions += posB to candyB.color
                shake = 15f
                label = "انفجار مضاعف!"
            }

            // Striped + Wrapped => 3-row + 3-col mega cross
            (sA == SpecialType.WRAPPED && isStriped(sB)) || (sB == SpecialType.WRAPPED && isStriped(sA)) -> {
                for (d in -1..1) {
                    val rr = posB.row + d
                    val cc = posB.col + d
                    if (rr in 0 until BOARD_SIZE) {
                        beams += BlastBeam(true, rr, candyB.color)
                        for (c in 0 until BOARD_SIZE) {
                            if (mutable[rr][c].active) initialClear += GridPos(rr, c)
                        }
                    }
                    if (cc in 0 until BOARD_SIZE) {
                        beams += BlastBeam(false, cc, candyA.color)
                        for (r in 0 until BOARD_SIZE) {
                            if (mutable[r][cc].active) initialClear += GridPos(r, cc)
                        }
                    }
                }
                explosions += posB to candyB.color
                shake = 14f
                label = "صليب عملاق!"
            }

            // Striped + Striped => full cross (row + col)
            else -> {
                beams += BlastBeam(true, posB.row, candyA.color)
                beams += BlastBeam(false, posB.col, candyB.color)
                for (i in 0 until BOARD_SIZE) {
                    if (mutable[posB.row][i].active) initialClear += GridPos(posB.row, i)
                    if (mutable[i][posB.col].active) initialClear += GridPos(i, posB.col)
                }
                shake = 11f
                label = "ليزر متقاطع!"
            }
        }

        return finalizeClear(
            board = mutable,
            initialPositions = initialClear,
            spawnedSpecials = emptyList(),
            comboStep = comboStep,
            extraBeams = beams,
            extraExplosions = explosions,
            baseShake = shake,
            overrideLabel = label,
            forceChocolateInInitial = true,
        )
    }

    fun resolveMatches(
        board: List<List<Cell>>,
        preferredPivot: GridPos? = null,
        secondaryPivot: GridPos? = null,
        comboStep: Int = 1,
    ): ClearStepResult? {
        val runs = findMatchRuns(board)
        if (runs.isEmpty()) return null

        val allMatchedPositions = mutableSetOf<GridPos>()
        runs.forEach { allMatchedPositions.addAll(it.cells) }

        // Group intersecting runs of same color into connected clusters
        val visited = BooleanArray(runs.size)
        val spawnedSpecials = mutableListOf<SpawnSpecial>()

        for (i in runs.indices) {
            if (visited[i]) continue
            val clusterRuns = mutableListOf<MatchRun>()
            val queue = ArrayDeque<Int>()
            queue.add(i)
            visited[i] = true
            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                val rCurr = runs[curr]
                clusterRuns += rCurr
                for (j in runs.indices) {
                    if (!visited[j] && runs[j].color == rCurr.color &&
                        runs[j].cells.any { it in rCurr.cells }
                    ) {
                        visited[j] = true
                        queue.add(j)
                    }
                }
            }

            val uniqueCells = clusterRuns.flatMap { it.cells }.toSet()
            val maxRunLen = clusterRuns.maxOf { it.cells.size }
            val hasH = clusterRuns.any { it.horizontal }
            val hasV = clusterRuns.any { !it.horizontal }
            val color = clusterRuns.first().color

            val specialToCreate = when {
                maxRunLen >= 6 || (hasH && hasV && uniqueCells.size >= 7) -> SpecialType.SUPER_CANDY
                maxRunLen == 5 -> SpecialType.COLOR_BOMB
                hasH && hasV -> SpecialType.WRAPPED
                maxRunLen == 4 -> {
                    val run = clusterRuns.first { it.cells.size == 4 }
                    if (run.horizontal) SpecialType.STRIPED_H else SpecialType.STRIPED_V
                }
                else -> SpecialType.NONE
            }

            if (specialToCreate != SpecialType.NONE) {
                val pivot = when {
                    preferredPivot != null && preferredPivot in uniqueCells -> preferredPivot
                    secondaryPivot != null && secondaryPivot in uniqueCells -> secondaryPivot
                    else -> {
                        val intersection = uniqueCells.firstOrNull { pos ->
                            clusterRuns.count { pos in it.cells } >= 2
                        }
                        intersection ?: uniqueCells.elementAt(uniqueCells.size / 2)
                    }
                }
                spawnedSpecials += SpawnSpecial(pivot, color, specialToCreate)
            }
        }

        val label = when {
            spawnedSpecials.any { it.special == SpecialType.SUPER_CANDY } -> "حلوى خارقة!"
            spawnedSpecials.any { it.special == SpecialType.COLOR_BOMB } -> "قنبلة ألوان!"
            comboStep >= 5 -> "أسطوري!"
            comboStep == 4 -> "خرافي!"
            comboStep == 3 -> "مذهل!"
            comboStep == 2 -> "رائع!"
            allMatchedPositions.size >= 5 -> "ممتاز!"
            else -> null
        }

        val shake = when {
            comboStep >= 4 -> 11f
            comboStep == 3 -> 7f
            spawnedSpecials.isNotEmpty() -> 6f
            else -> 0f
        }

        return finalizeClear(
            board = board,
            initialPositions = allMatchedPositions,
            spawnedSpecials = spawnedSpecials,
            comboStep = comboStep,
            extraBeams = emptyList(),
            extraExplosions = emptyList(),
            baseShake = shake,
            overrideLabel = label,
            forceChocolateInInitial = false,
        )
    }

    fun clearSingleCellHammer(board: List<List<Cell>>, target: GridPos): ClearStepResult? {
        if (!inBounds(target)) return null
        val cell = board[target.row][target.col]
        if (!cell.active) return null
        if (cell.candy == null && cell.obstacle == ObstacleType.NONE) return null
        return finalizeClear(
            board = board,
            initialPositions = setOf(target),
            spawnedSpecials = emptyList(),
            comboStep = 1,
            extraBeams = emptyList(),
            extraExplosions = listOf(target to (cell.candy?.color ?: CandyColor.AMBER)),
            baseShake = 6f,
            overrideLabel = "ضربة مطرقة!",
            forceChocolateInInitial = true,
        )
    }

    fun plantColorBomb(board: List<List<Cell>>, target: GridPos): List<List<Cell>> {
        if (!inBounds(target)) return board
        val cell = board[target.row][target.col]
        if (!cell.active || cell.obstacle == ObstacleType.CHOCOLATE) return board
        val mutable = board.map { it.toMutableList() }.toMutableList()
        val color = cell.candy?.color ?: CandyColor.RUBY
        mutable[target.row][target.col] = cell.copy(
            candy = Candy(nextId(), color, SpecialType.COLOR_BOMB),
            obstacle = if (cell.obstacle == ObstacleType.LOCKED) ObstacleType.NONE else cell.obstacle,
        )
        return mutable
    }

    private fun finalizeClear(
        board: List<List<Cell>>,
        initialPositions: Set<GridPos>,
        spawnedSpecials: List<SpawnSpecial>,
        comboStep: Int,
        extraBeams: List<BlastBeam>,
        extraExplosions: List<Pair<GridPos, CandyColor>>,
        baseShake: Float,
        overrideLabel: String?,
        forceChocolateInInitial: Boolean,
    ): ClearStepResult {
        val toClear = initialPositions.toMutableSet()
        val processedSpecials = mutableSetOf<GridPos>()
        val beams = extraBeams.toMutableList()
        val explosions = extraExplosions.toMutableList()
        var shake = baseShake

        // Recursive chain reaction for any special candies caught inside toClear
        val queue = ArrayDeque<GridPos>()
        queue.addAll(initialPositions)
        while (queue.isNotEmpty()) {
            val pos = queue.removeFirst()
            if (pos in processedSpecials) continue
            val cell = board[pos.row][pos.col]
            val candy = cell.candy ?: continue
            if (candy.special == SpecialType.NONE) continue
            processedSpecials += pos

            when (candy.special) {
                SpecialType.STRIPED_H -> {
                    beams += BlastBeam(true, pos.row, candy.color)
                    shake = maxOf(shake, 6f)
                    for (c in 0 until BOARD_SIZE) {
                        val np = GridPos(pos.row, c)
                        if (board[np.row][np.col].active && toClear.add(np)) queue.add(np)
                    }
                }
                SpecialType.STRIPED_V -> {
                    beams += BlastBeam(false, pos.col, candy.color)
                    shake = maxOf(shake, 6f)
                    for (r in 0 until BOARD_SIZE) {
                        val np = GridPos(r, pos.col)
                        if (board[np.row][np.col].active && toClear.add(np)) queue.add(np)
                    }
                }
                SpecialType.WRAPPED -> {
                    explosions += pos to candy.color
                    shake = maxOf(shake, 9f)
                    for (r in (pos.row - 1)..(pos.row + 1)) {
                        for (c in (pos.col - 1)..(pos.col + 1)) {
                            val np = GridPos(r, c)
                            if (inBounds(np) && board[r][c].active && toClear.add(np)) queue.add(np)
                        }
                    }
                }
                SpecialType.SUPER_CANDY -> {
                    explosions += pos to candy.color
                    beams += BlastBeam(true, pos.row, candy.color)
                    beams += BlastBeam(false, pos.col, candy.color)
                    shake = maxOf(shake, 13f)
                    for (r in (pos.row - 2)..(pos.row + 2)) {
                        for (c in (pos.col - 2)..(pos.col + 2)) {
                            val np = GridPos(r, c)
                            if (inBounds(np) && board[r][c].active && toClear.add(np)) queue.add(np)
                        }
                    }
                    for (i in 0 until BOARD_SIZE) {
                        val hp = GridPos(pos.row, i)
                        val vp = GridPos(i, pos.col)
                        if (board[hp.row][hp.col].active && toClear.add(hp)) queue.add(hp)
                        if (board[vp.row][vp.col].active && toClear.add(vp)) queue.add(vp)
                    }
                }
                SpecialType.COLOR_BOMB -> {
                    // Only chain if caught inside a blast (not freshly formed)
                    if (pos in initialPositions && processedSpecials.size > 1) {
                        val sampleColor = CandyColor.entries[pos.row % CandyColor.entries.size]
                        explosions += pos to sampleColor
                        shake = maxOf(shake, 10f)
                        for (r in 0 until BOARD_SIZE) {
                            for (c in 0 until BOARD_SIZE) {
                                if (board[r][c].candy?.color == sampleColor) {
                                    val np = GridPos(r, c)
                                    if (toClear.add(np)) queue.add(np)
                                }
                            }
                        }
                    }
                }
                SpecialType.NONE -> Unit
            }
        }

        val spawnByPos = spawnedSpecials.associateBy { it.pos }
        val mutable = board.map { it.toMutableList() }.toMutableList()
        val clearedCandies = mutableListOf<Pair<GridPos, Candy>>()
        val colorCounts = mutableMapOf<CandyColor, Int>()
        var frostCleared = 0
        var chocolateCleared = 0

        // Damage adjacent chocolate blocks next to normal clears
        val adjacentChocolates = mutableSetOf<GridPos>()
        for (pos in toClear) {
            for (d in listOf(GridPos(-1, 0), GridPos(1, 0), GridPos(0, -1), GridPos(0, 1))) {
                val adj = GridPos(pos.row + d.row, pos.col + d.col)
                if (inBounds(adj) && mutable[adj.row][adj.col].obstacle == ObstacleType.CHOCOLATE) {
                    adjacentChocolates += adj
                }
            }
        }

        for (pos in toClear) {
            val cell = mutable[pos.row][pos.col]
            if (!cell.active) continue

            if (cell.obstacle == ObstacleType.CHOCOLATE) {
                if (forceChocolateInInitial || pos in adjacentChocolates) {
                    mutable[pos.row][pos.col] = cell.copy(obstacle = ObstacleType.NONE)
                    chocolateCleared++
                }
                continue
            }

            if (cell.obstacle == ObstacleType.LOCKED) {
                // Breaking a lock frees the candy inside
                mutable[pos.row][pos.col] = cell.copy(obstacle = ObstacleType.NONE)
                cell.candy?.let { clearedCandies += pos to it }
                continue
            }

            val nextObstacle = when (cell.obstacle) {
                ObstacleType.FROST_2 -> {
                    frostCleared++
                    ObstacleType.FROST_1
                }
                ObstacleType.FROST_1 -> {
                    frostCleared++
                    ObstacleType.NONE
                }
                else -> cell.obstacle
            }

            cell.candy?.let { candy ->
                clearedCandies += pos to candy
                colorCounts[candy.color] = (colorCounts[candy.color] ?: 0) + 1
            }

            val spawn = spawnByPos[pos]
            val nextCandy = if (spawn != null) {
                Candy(nextId(), spawn.color, spawn.special)
            } else {
                null
            }
            mutable[pos.row][pos.col] = cell.copy(candy = nextCandy, obstacle = nextObstacle)
        }

        for (chocoPos in adjacentChocolates) {
            val cell = mutable[chocoPos.row][chocoPos.col]
            if (cell.obstacle == ObstacleType.CHOCOLATE) {
                mutable[chocoPos.row][chocoPos.col] = cell.copy(obstacle = ObstacleType.NONE)
                chocolateCleared++
            }
        }

        val multiplier = (1.0f + (comboStep - 1) * 0.45f)
        val rawPoints = clearedCandies.size * 60 +
            frostCleared * 110 +
            chocolateCleared * 150 +
            spawnedSpecials.size * 180 +
            beams.size * 90
        val points = (rawPoints * multiplier).toInt()

        return ClearStepResult(
            boardAfterClear = mutable,
            clearedPositions = toClear,
            clearedCandies = clearedCandies,
            spawnedSpecials = spawnedSpecials,
            frostClearedCount = frostCleared,
            chocolateClearedCount = chocolateCleared,
            colorCountsCleared = colorCounts,
            pointsEarned = points,
            beams = beams,
            explosionCenters = explosions,
            shakeIntensity = shake,
            labelAr = overrideLabel,
        )
    }

    fun applyGravityAndRefill(
        board: List<List<Cell>>,
        colorsCount: Int,
        rng: Random = Random.Default,
    ): List<List<Cell>> {
        val mutable = board.map { it.toMutableList() }.toMutableList()
        for (c in 0 until BOARD_SIZE) {
            var writeRow = BOARD_SIZE - 1
            for (r in BOARD_SIZE - 1 downTo 0) {
                val cell = mutable[r][c]
                if (!cell.active || cell.obstacle == ObstacleType.CHOCOLATE || cell.obstacle == ObstacleType.LOCKED) {
                    writeRow = r - 1
                    continue
                }
                while (writeRow > r && (!mutable[writeRow][c].active ||
                        mutable[writeRow][c].obstacle == ObstacleType.CHOCOLATE ||
                        mutable[writeRow][c].obstacle == ObstacleType.LOCKED ||
                        mutable[writeRow][c].candy != null)
                ) {
                    writeRow--
                }
                if (cell.candy != null) {
                    if (writeRow > r && mutable[writeRow][c].candy == null &&
                        mutable[writeRow][c].active &&
                        mutable[writeRow][c].obstacle != ObstacleType.CHOCOLATE &&
                        mutable[writeRow][c].obstacle != ObstacleType.LOCKED
                    ) {
                        mutable[writeRow][c] = mutable[writeRow][c].copy(candy = cell.candy)
                        mutable[r][c] = cell.copy(candy = null)
                        writeRow--
                    } else {
                        writeRow = r - 1
                    }
                }
            }
            // Refill remaining empty active unlocked cells
            for (r in 0 until BOARD_SIZE) {
                val cell = mutable[r][c]
                if (cell.active && cell.obstacle != ObstacleType.CHOCOLATE && cell.candy == null) {
                    mutable[r][c] = cell.copy(candy = Candy(nextId(), randomColor(colorsCount, rng), SpecialType.NONE))
                }
            }
        }
        return mutable
    }

    fun findValidMove(board: List<List<Cell>>): Pair<GridPos, GridPos>? {
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val p = GridPos(r, c)
                val right = GridPos(r, c + 1)
                val down = GridPos(r + 1, c)
                if (isValidMove(board, p, right)) return p to right
                if (isValidMove(board, p, down)) return p to down
            }
        }
        return null
    }

    fun shuffleBoard(
        board: List<List<Cell>>,
        colorsCount: Int,
        rng: Random = Random.Default,
    ): List<List<Cell>> {
        val slots = mutableListOf<GridPos>()
        val candies = mutableListOf<Candy>()
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val cell = board[r][c]
                if (cell.active && cell.obstacle != ObstacleType.CHOCOLATE &&
                    cell.obstacle != ObstacleType.LOCKED && cell.candy != null
                ) {
                    slots += GridPos(r, c)
                    candies += cell.candy
                }
            }
        }
        if (slots.size < 2) return board

        repeat(25) {
            val shuffled = candies.shuffled(rng)
            val mutable = board.map { it.toMutableList() }.toMutableList()
            slots.forEachIndexed { idx, pos ->
                mutable[pos.row][pos.col] = mutable[pos.row][pos.col].copy(candy = shuffled[idx])
            }
            if (findMatchRuns(mutable).isEmpty() && findValidMove(mutable) != null) {
                return mutable
            }
        }

        // Guarantee at least one valid matchable swap by crafting a pair+1 pattern
        val mutable = board.map { it.toMutableList() }.toMutableList()
        val chosenColor = CandyColor.entries[rng.nextInt(colorsCount.coerceIn(3, 6))]
        if (slots.size >= 4) {
            val firstRow = slots.groupBy { it.row }.entries.firstOrNull { it.value.size >= 4 }?.value
            if (firstRow != null) {
                val sorted = firstRow.sortedBy { it.col }
                mutable[sorted[0].row][sorted[0].col] = mutable[sorted[0].row][sorted[0].col].copy(
                    candy = Candy(nextId(), chosenColor),
                )
                mutable[sorted[1].row][sorted[1].col] = mutable[sorted[1].row][sorted[1].col].copy(
                    candy = Candy(nextId(), chosenColor),
                )
                val otherRow = sorted[2].row
                val altRow = if (otherRow > 0) otherRow - 1 else otherRow + 1
                val altCol = sorted[2].col
                if (inBounds(GridPos(altRow, altCol)) &&
                    mutable[altRow][altCol].active &&
                    mutable[altRow][altCol].obstacle == ObstacleType.NONE
                ) {
                    mutable[altRow][altCol] = mutable[altRow][altCol].copy(
                        candy = Candy(nextId(), chosenColor),
                    )
                }
            }
        }
        return mutable
    }

    private fun isStriped(type: SpecialType): Boolean =
        type == SpecialType.STRIPED_H || type == SpecialType.STRIPED_V

    private fun inBounds(p: GridPos): Boolean =
        p.row in 0 until BOARD_SIZE && p.col in 0 until BOARD_SIZE
}
