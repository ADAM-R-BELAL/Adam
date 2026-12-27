package com.example

import com.example.game.BOARD_SIZE
import com.example.game.Candy
import com.example.game.CandyColor
import com.example.game.Cell
import com.example.game.GridPos
import com.example.game.LevelGenerator
import com.example.game.MatchEngine
import com.example.game.ObstacleType
import com.example.game.SpecialType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MatchEngineTest {

    private fun emptyBoard(fillColor: CandyColor = CandyColor.SAPPHIRE): List<List<Cell>> {
        var id = 1L
        return List(BOARD_SIZE) { r ->
            List(BOARD_SIZE) { c ->
                // Alternate colors so no accidental 3-in-a-row exists
                val col = when ((r * 2 + c) % 4) {
                    0 -> CandyColor.SAPPHIRE
                    1 -> CandyColor.EMERALD
                    2 -> CandyColor.BERRY
                    else -> fillColor
                }
                Cell(r, c, Candy(id++, col))
            }
        }
    }

    @Test
    fun all100LevelsGeneratePlayableBoardsWithValidMoves() {
        val engine = MatchEngine()
        val rng = Random(42)
        for (levelId in 1..100) {
            val cfg = LevelGenerator.getLevelConfig(levelId)
            assertTrue("Level $levelId moves must be positive", cfg.moves > 0)
            assertTrue("Level $levelId must have objectives", cfg.objectives.isNotEmpty())
            val board = engine.createPlayableBoard(cfg, rng)
            assertEquals(BOARD_SIZE, board.size)
            assertEquals(BOARD_SIZE, board[0].size)
            assertTrue("Level $levelId initial board should have 0 matches", engine.findMatchRuns(board).isEmpty())
            assertNotNull("Level $levelId must have at least 1 valid move", engine.findValidMove(board))
        }
    }

    @Test
    fun fourInARowSpawnsStripedCandy() {
        val engine = MatchEngine()
        val m = emptyBoard().map { it.toMutableList() }.toMutableList()
        for (c in 1..4) {
            m[3][c] = m[3][c].copy(candy = Candy(100L + c, CandyColor.RUBY))
        }
        val res = engine.resolveMatches(m, preferredPivot = GridPos(3, 2))
        assertNotNull(res)
        assertTrue(res!!.spawnedSpecials.any { it.special == SpecialType.STRIPED_H && it.pos == GridPos(3, 2) })
    }

    @Test
    fun fiveInARowSpawnsColorBomb() {
        val engine = MatchEngine()
        val m = emptyBoard().map { it.toMutableList() }.toMutableList()
        for (c in 2..6) {
            m[4][c] = m[4][c].copy(candy = Candy(200L + c, CandyColor.AMBER))
        }
        val res = engine.resolveMatches(m, preferredPivot = GridPos(4, 4))
        assertNotNull(res)
        assertTrue(res!!.spawnedSpecials.any { it.special == SpecialType.COLOR_BOMB })
    }

    @Test
    fun lShapeIntersectionSpawnsWrappedCandy() {
        val engine = MatchEngine()
        val m = emptyBoard().map { it.toMutableList() }.toMutableList()
        val coords = listOf(GridPos(2, 2), GridPos(2, 3), GridPos(2, 4), GridPos(3, 2), GridPos(4, 2))
        coords.forEachIndexed { idx, p ->
            m[p.row][p.col] = m[p.row][p.col].copy(candy = Candy(300L + idx, CandyColor.TANGERINE))
        }
        val res = engine.resolveMatches(m)
        assertNotNull(res)
        assertTrue(res!!.spawnedSpecials.any { it.special == SpecialType.WRAPPED })
    }

    @Test
    fun doubleColorBombClearsEntireBoard() {
        val engine = MatchEngine()
        val m = emptyBoard().map { it.toMutableList() }.toMutableList()
        m[4][4] = m[4][4].copy(candy = Candy(501L, CandyColor.RUBY, SpecialType.COLOR_BOMB))
        m[4][5] = m[4][5].copy(candy = Candy(502L, CandyColor.SAPPHIRE, SpecialType.COLOR_BOMB))
        val res = engine.resolveSpecialSwapCombo(m, GridPos(4, 4), GridPos(4, 5))
        assertEquals(BOARD_SIZE * BOARD_SIZE, res.clearedPositions.size)
    }

    @Test
    fun stripedPlusStripedClearsRowAndColumn() {
        val engine = MatchEngine()
        val m = emptyBoard().map { it.toMutableList() }.toMutableList()
        m[4][4] = m[4][4].copy(candy = Candy(601L, CandyColor.RUBY, SpecialType.STRIPED_H))
        m[4][5] = m[4][5].copy(candy = Candy(602L, CandyColor.RUBY, SpecialType.STRIPED_V))
        val res = engine.resolveSpecialSwapCombo(m, GridPos(4, 4), GridPos(4, 5))
        for (i in 0 until BOARD_SIZE) {
            assertTrue(GridPos(4, i) in res.clearedPositions)
            assertTrue(GridPos(i, 5) in res.clearedPositions)
        }
    }

    @Test
    fun obstaclesFrostAndChocolateRespondProperly() {
        val engine = MatchEngine()
        val m = emptyBoard().map { it.toMutableList() }.toMutableList()
        // 3 ruby candies in row 3 cols 1..3, Frost 2 at (3,2), Chocolate adjacent at (2,2)
        for (c in 1..3) {
            m[3][c] = m[3][c].copy(candy = Candy(700L + c, CandyColor.RUBY))
        }
        m[3][2] = m[3][2].copy(obstacle = ObstacleType.FROST_2)
        m[2][2] = m[2][2].copy(obstacle = ObstacleType.CHOCOLATE, candy = null)
        // Locked candy cannot be swapped
        m[7][7] = m[7][7].copy(obstacle = ObstacleType.LOCKED)
        assertFalse(engine.canSwapCells(m, GridPos(7, 7), GridPos(7, 6)))

        val res = engine.resolveMatches(m)!!
        assertEquals(ObstacleType.FROST_1, res.boardAfterClear[3][2].obstacle)
        assertEquals(ObstacleType.NONE, res.boardAfterClear[2][2].obstacle)
        assertEquals(1, res.frostClearedCount)
        assertEquals(1, res.chocolateClearedCount)
    }

    @Test
    fun gravityAndRefillFillAllEmptyCells() {
        val engine = MatchEngine()
        val m = emptyBoard().map { it.toMutableList() }.toMutableList()
        m[6][3] = m[6][3].copy(candy = null)
        m[5][3] = m[5][3].copy(candy = null)
        m[4][3] = m[4][3].copy(candy = null)
        val refilled = engine.applyGravityAndRefill(m, colorsCount = 5, rng = Random(7))
        for (r in 0 until BOARD_SIZE) {
            assertNotNull("Cell ($r, 3) should be refilled", refilled[r][3].candy)
        }
    }
}
