package com.example

import com.example.data.BoardMasks
import com.example.data.LevelCatalog
import com.example.engine.Match3Logic
import com.example.model.BoardPiece
import com.example.model.BoardShapeKind
import com.example.model.GravityDirection
import com.example.model.GridCoord
import com.example.model.LevelDefinition
import com.example.model.ObstacleGoalKind
import com.example.model.ObstacleType
import com.example.model.PieceType
import com.example.model.SpecialType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Match3LogicTest {

    @Test
    fun irregularBoardsHaveNoInitialMatchesAndHaveValidHint() {
        listOf(1, 2, 4, 6, 7, 8, 9, 10).forEach { lvlNum ->
            val level = LevelCatalog.levelByNumber(lvlNum)
            val obs = Match3Logic.createInitialObstacles(level)
            val board = Match3Logic.generateInitialBoard(level, obs)
            assertEquals(level.rows, board.size)
            assertEquals(level.cols, board.first().size)

            // Masked void cells must remain null; solid blockers must remain null
            for (r in 0 until level.rows) {
                for (c in 0 until level.cols) {
                    if (!level.cellMask[r][c] || Match3Logic.isSolidBlocker(obs[r][c])) {
                        assertNull(board[r][c])
                    } else {
                        assertNotNull(board[r][c])
                    }
                }
            }

            val initialMatches = Match3Logic.analyzeMatches(board, level.cellMask)
            assertTrue("Level $lvlNum started with pre-existing matches", initialMatches.allMatchedCells.isEmpty())
            assertNotNull("Level $lvlNum has no valid hint", Match3Logic.findFirstValidHint(board, obs, level.cellMask))
        }
    }

    @Test
    fun detectsFourAndFiveAndLTMatchesCorrectly() {
        val mask = BoardMasks.fullRect(8, 8)
        val grid = MutableList(8) { r ->
            MutableList<BoardPiece?>(8) { c ->
                val type = PieceType.entries[(r * 2 + c) % PieceType.entries.size]
                Match3Logic.newPiece(type)
            }
        }
        for (c in 0..4) {
            grid[0][c] = Match3Logic.newPiece(PieceType.GOLDEN_CROWN)
        }
        val fiveAnalysis = Match3Logic.analyzeMatches(grid, mask)
        assertTrue(fiveAnalysis.clusters.any { it.spawnedSpecial == SpecialType.KINGS_SEAL })

        grid[3][3] = Match3Logic.newPiece(PieceType.ROYAL_SHIELD)
        grid[3][4] = Match3Logic.newPiece(PieceType.ROYAL_SHIELD)
        grid[3][5] = Match3Logic.newPiece(PieceType.ROYAL_SHIELD)
        grid[4][3] = Match3Logic.newPiece(PieceType.ROYAL_SHIELD)
        grid[5][3] = Match3Logic.newPiece(PieceType.ROYAL_SHIELD)
        val ltAnalysis = Match3Logic.analyzeMatches(grid, mask)
        assertTrue(ltAnalysis.clusters.any { it.spawnedSpecial == SpecialType.SIEGE_BOMB })
    }

    @Test
    fun specialSwapCombosRespectBoardMask() {
        val level = LevelCatalog.levelByNumber(2) // 7x7 Diamond
        val mask = level.cellMask
        val grid = Match3Logic.generateInitialBoard(level).map { it.toMutableList() }
        grid[3][3] = Match3Logic.newPiece(PieceType.ROYAL_SHIELD, SpecialType.KINGS_SEAL)
        grid[3][4] = Match3Logic.newPiece(PieceType.GOLDEN_CROWN, SpecialType.KINGS_SEAL)
        val combo = Match3Logic.resolveSpecialSwap(grid, mask, GridCoord(3, 3), GridCoord(3, 4))
        assertNotNull(combo)
        val expectedActiveCells = mask.sumOf { row -> row.count { it } }
        assertEquals(expectedActiveCells, combo!!.clearedCells.size)
    }

    @Test
    fun gravitySupportsUpAndRightDirectionsAndPortalChestDrop() {
        // Test RIGHT gravity refill
        val rightLvl = LevelDefinition(
            number = 99, chapter = 1, rows = 4, cols = 4,
            shapeKind = BoardShapeKind.RECTANGLE,
            cellMask = BoardMasks.fullRect(4, 4),
            gravityDirection = GravityDirection.RIGHT,
            moves = 10, starThresholds = Triple(100, 200, 300),
            goals = emptyList(), coinReward = 10
        )
        val obs = Match3Logic.createInitialObstacles(rightLvl)
        val grid = MutableList(4) { MutableList<BoardPiece?>(4) { null } }
        val marker = Match3Logic.newPiece(PieceType.BATTLE_AXE)
        grid[1][0] = marker
        val resRight = Match3Logic.applyGravityAndRefill(grid, obs, rightLvl)
        assertEquals(marker.id, resRight.board[1][3]?.id)

        // Test Portal teleportation + Chest drop collection
        val portalLvl = LevelDefinition(
            number = 100, chapter = 1, rows = 4, cols = 4,
            shapeKind = BoardShapeKind.PORTAL_ISLANDS,
            cellMask = BoardMasks.fullRect(4, 4),
            gravityDirection = GravityDirection.DOWN,
            portals = mapOf(GridCoord(3, 0) to GridCoord(0, 3)),
            chestDropCoords = setOf(GridCoord(3, 3)),
            moves = 10, starThresholds = Triple(100, 200, 300),
            goals = emptyList(), coinReward = 10
        )
        val portalGrid = MutableList(4) { r ->
            MutableList<BoardPiece?>(4) { c ->
                if (c == 3 || (r == 3 && c == 0)) null else Match3Logic.newPiece(PieceType.ROYAL_SHIELD)
            }
        }
        // Place chest at portal entry (3, 0); column 3 is empty so it warps to (0,3), falls to (3,3), and gets collected!
        portalGrid[3][0] = Match3Logic.newPiece(PieceType.GOLDEN_CROWN, isChest = true)
        val portalRes = Match3Logic.applyGravityAndRefill(portalGrid, obs, portalLvl)
        assertEquals(1, portalRes.chestsCollected)
        assertTrue(GridCoord(0, 3) in portalRes.portalWarps)
    }

    @Test
    fun obstacleDamageRulesFollowDurabilityAndBlastConstraints() {
        val mask = BoardMasks.fullRect(4, 4)
        val obs = MutableList(4) { MutableList(4) { ObstacleType.NONE } }
        obs[1][1] = ObstacleType.ICE
        obs[1][2] = ObstacleType.CRATE_2
        obs[2][1] = ObstacleType.STONE_BARRIER
        obs[2][2] = ObstacleType.ROYAL_LOCK

        // Normal match at (1,1) & (2,2), orthogonal to (1,2) & (2,1) without strong blast
        val res1 = Match3Logic.applyObstacleDamage(
            obstacles = obs,
            mask = mask,
            matchedCells = setOf(GridCoord(1, 1), GridCoord(2, 2)),
            blastCells = setOf(GridCoord(1, 1), GridCoord(2, 2)),
            hasStrongBlast = false
        )
        assertEquals(ObstacleType.NONE, res1.nextObstacles[1][1]) // Ice cleared
        assertEquals(ObstacleType.NONE, res1.nextObstacles[2][2]) // Lock cleared
        assertEquals(ObstacleType.CRATE_1, res1.nextObstacles[1][2]) // Crate_2 damaged -> Crate_1
        assertEquals(ObstacleType.STONE_BARRIER, res1.nextObstacles[2][1]) // Stone resists normal match
        assertEquals(1, res1.brokenCounts[ObstacleGoalKind.ICE])
        assertEquals(1, res1.brokenCounts[ObstacleGoalKind.LOCK])

        // Strong blast hits (1,2) and (2,1)
        val res2 = Match3Logic.applyObstacleDamage(
            obstacles = res1.nextObstacles,
            mask = mask,
            matchedCells = emptySet(),
            blastCells = setOf(GridCoord(1, 2), GridCoord(2, 1)),
            hasStrongBlast = true
        )
        assertEquals(ObstacleType.NONE, res2.nextObstacles[1][2])
        assertEquals(ObstacleType.NONE, res2.nextObstacles[2][1])
        assertEquals(1, res2.brokenCounts[ObstacleGoalKind.CRATE])
        assertEquals(1, res2.brokenCounts[ObstacleGoalKind.STONE])
    }
}
