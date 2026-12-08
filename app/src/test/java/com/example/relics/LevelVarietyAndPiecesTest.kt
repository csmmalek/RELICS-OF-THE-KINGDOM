package com.example.relics

import com.example.relics.data.LevelCatalog
import com.example.relics.model.PieceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelVarietyAndPiecesTest {
    @Test
    fun onlyFourPlayablePieceTypes() {
        assertEquals(4, PieceType.ALL.size)
        assertTrue(PieceType.BATTLE_AXE !in PieceType.ALL)
        assertTrue(PieceType.MAGIC_POTION !in PieceType.ALL)
    }

    @Test
    fun noLevelGoalUsesRetiredPieces() {
        LevelCatalog.levelCatalog.forEach { lv ->
            lv.goals.forEach { g ->
                g.pieceType?.let { assertTrue("level ${lv.number} uses retired piece $it", it in PieceType.ALL) }
            }
        }
    }

    @Test
    fun campaignLevelsHaveVariedMissionsAndObstacles() {
        val levels = LevelCatalog.levelCatalog.filter { it.number in 31..200 && it.nightmareScenario == null && !it.isBossStage && !it.isTreasureRush }
        val signatures = levels.map { lv ->
            lv.goals.map { (it.obstacleKind?.name ?: it.pieceType?.let { "PIECE" }) }.sortedBy { it.toString() }.joinToString("|")
        }.toSet()
        assertTrue("goal signatures too uniform: ${signatures.size}", signatures.size >= 8)
        assertTrue("expected levels without obstacles", levels.any { it.initialObstacles.isEmpty() })
        assertTrue("expected obstacle-only levels", levels.any { lv -> lv.goals.all { it.pieceType == null } })
        assertTrue("expected piece-collection-only levels", levels.any { lv -> lv.goals.all { it.obstacleKind == null } })
        assertTrue("every level has at least one goal", levels.all { it.goals.isNotEmpty() })
    }
}
