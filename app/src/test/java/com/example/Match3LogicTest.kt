package com.example

import com.example.engine.Match3Logic
import com.example.model.BoardPiece
import com.example.model.GridCoord
import com.example.model.PieceType
import com.example.model.SpecialType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Match3LogicTest {

    @Test
    fun initialBoardHasNoMatchesAndHasValidMove() {
        val board = Match3Logic.generateInitialBoard()
        assertEquals(8, board.size)
        assertTrue(board.all { row -> row.size == 8 && row.all { it != null } })
        val analysis = Match3Logic.analyzeMatches(board)
        assertTrue(analysis.allMatchedCells.isEmpty())
        assertTrue(Match3Logic.hasValidMoves(board))
    }

    @Test
    fun detectsFourAndFiveAndLTMatchesCorrectly() {
        val grid = MutableList(8) { r ->
            MutableList<BoardPiece?>(8) { c ->
                val type = PieceType.entries[(r * 2 + c) % PieceType.entries.size]
                Match3Logic.newPiece(type)
            }
        }
        // Force a 5-in-a-row of GOLDEN_CROWN on row 0
        for (c in 0..4) {
            grid[0][c] = Match3Logic.newPiece(PieceType.GOLDEN_CROWN)
        }
        val fiveAnalysis = Match3Logic.analyzeMatches(grid)
        assertTrue(fiveAnalysis.clusters.any { it.spawnedSpecial == SpecialType.KINGS_SEAL })

        // Force an L-shape of ROYAL_SHIELD
        grid[3][3] = Match3Logic.newPiece(PieceType.ROYAL_SHIELD)
        grid[3][4] = Match3Logic.newPiece(PieceType.ROYAL_SHIELD)
        grid[3][5] = Match3Logic.newPiece(PieceType.ROYAL_SHIELD)
        grid[4][3] = Match3Logic.newPiece(PieceType.ROYAL_SHIELD)
        grid[5][3] = Match3Logic.newPiece(PieceType.ROYAL_SHIELD)
        val ltAnalysis = Match3Logic.analyzeMatches(grid)
        assertTrue(ltAnalysis.clusters.any { it.spawnedSpecial == SpecialType.SIEGE_BOMB })
    }

    @Test
    fun specialSwapCombosClearExpectedArea() {
        val grid = Match3Logic.generateInitialBoard().map { it.toMutableList() }
        grid[2][2] = Match3Logic.newPiece(PieceType.ROYAL_SHIELD, SpecialType.KINGS_SEAL)
        grid[2][3] = Match3Logic.newPiece(PieceType.GOLDEN_CROWN, SpecialType.KINGS_SEAL)
        val combo = Match3Logic.resolveSpecialSwap(grid, GridCoord(2, 2), GridCoord(2, 3))
        assertNotNull(combo)
        assertEquals(64, combo!!.clearedCells.size)
    }
}
