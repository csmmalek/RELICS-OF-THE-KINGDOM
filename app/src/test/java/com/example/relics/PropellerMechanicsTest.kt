package com.example.relics

import com.example.relics.engine.Match3Engine
import com.example.relics.model.BoardPiece
import com.example.relics.model.GridCoord
import com.example.relics.model.ObstacleType
import com.example.relics.model.PieceType
import com.example.relics.model.SpecialType
import com.example.relics.model.coordKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PropellerMechanicsTest {
    private val mask = List(6) { List(6) { true } }

    /** لوحة بلا أي تطابق: أنواع تتبدّل بنمط يمنع ثلاثيات ومربعات 2×2. */
    private fun calmBoard(): MutableList<MutableList<BoardPiece?>> =
        MutableList(6) { r ->
            MutableList<BoardPiece?>(6) { c ->
                Match3Engine.newPiece(PieceType.values()[(r * 2 + c) % PieceType.values().size])
            }
        }

    @Test
    fun calmBoardHasNoMatches() {
        assertTrue(Match3Engine.analyzeMatches(calmBoard(), mask).clusters.isEmpty())
    }

    @Test
    fun twoByTwoSquareSpawnsPropeller() {
        val b = calmBoard()
        for (r in 2..3) for (c in 2..3) b[r][c] = Match3Engine.newPiece(PieceType.ROYAL_SHIELD)
        val res = Match3Engine.analyzeMatches(b, mask)
        assertEquals(1, res.clusters.size)
        assertEquals(SpecialType.PROPELLER, res.clusters[0].spawnedSpecial)
        assertEquals(4, res.clusters[0].cells.size)
        assertTrue(res.allMatchedKeys.contains(coordKey(2, 2)))
        assertTrue(res.allMatchedKeys.contains(coordKey(3, 3)))
    }

    @Test
    fun squareInsideFourRunKeepsRocket() {
        val b = calmBoard()
        // صف من 4 + قطعتان تحتهما: الصاروخ أقوى فيبقى، وتُضمّ قطعتا المربع للمسح.
        for (c in 1..4) b[2][c] = Match3Engine.newPiece(PieceType.BATTLE_AXE)
        for (c in 1..2) b[3][c] = Match3Engine.newPiece(PieceType.BATTLE_AXE)
        val res = Match3Engine.analyzeMatches(b, mask)
        assertTrue(res.clusters.none { it.spawnedSpecial == SpecialType.PROPELLER })
        assertEquals(SpecialType.LIGHTNING_V, res.clusters.single().spawnedSpecial)
        assertEquals(6, res.allMatchedKeys.size)
    }

    @Test
    fun fivePieceSquarePlusOneSpawnsPropeller() {
        val b = calmBoard()
        // رقعة شطرنج حول الشكل كي لا تتشكل مطابقات إضافية.
        for (r in 0 until 6) for (c in 0 until 6) {
            b[r][c] = Match3Engine.newPiece(if ((r + c) % 2 == 0) PieceType.GOLDEN_CROWN else PieceType.BATTLE_AXE)
        }
        // مربع 2×2 + قطعة خامسة تكمّل صفاً من 3 (شكل P): ٥ قطع تنتج مروحة وتُمسح كلها.
        for (r in 2..3) for (c in 1..2) b[r][c] = Match3Engine.newPiece(PieceType.ROYAL_SHIELD)
        b[2][3] = Match3Engine.newPiece(PieceType.ROYAL_SHIELD)
        val res = Match3Engine.analyzeMatches(b, mask)
        assertEquals(1, res.clusters.size)
        assertEquals(SpecialType.PROPELLER, res.clusters[0].spawnedSpecial)
        assertEquals(5, res.allMatchedKeys.size)
    }

    @Test
    fun differentTypesDoNotFormSquare() {
        val b = calmBoard()
        b[2][2] = Match3Engine.newPiece(PieceType.ROYAL_SHIELD)
        b[2][3] = Match3Engine.newPiece(PieceType.ROYAL_SHIELD)
        b[3][2] = Match3Engine.newPiece(PieceType.ROYAL_SHIELD)
        b[3][3] = Match3Engine.newPiece(PieceType.BATTLE_AXE)
        assertTrue(Match3Engine.analyzeMatches(b, mask).clusters.isEmpty())
    }

    @Test
    fun propellerTargetsNearestObstacleDeterministically() {
        val b = calmBoard()
        b[2][2] = Match3Engine.newPiece(PieceType.GOLDEN_CROWN, SpecialType.PROPELLER)
        val obstacles = List(6) { r -> List(6) { c -> if (r == 5 && c == 5) ObstacleType.ICE else ObstacleType.NONE } }
        val exp1 = Match3Engine.expandSpecialChains(setOf(coordKey(2, 2)), b, mask, obstacles)
        val exp2 = Match3Engine.expandSpecialChains(setOf(coordKey(2, 2)), b, mask, obstacles)
        assertEquals(exp1.propellerFlights, exp2.propellerFlights)
        assertEquals(1, exp1.propellerFlights.size)
        assertEquals(GridCoord(5, 5), exp1.propellerFlights[0].second)
        // نفسها + 4 جيران + الهدف
        assertEquals(6, exp1.allClearedKeys.size)
        assertTrue(exp1.allClearedKeys.contains(coordKey(5, 5)))
    }

    @Test
    fun propellerSwapDetonatesImmediately() {
        val b = calmBoard()
        b[2][2] = Match3Engine.newPiece(PieceType.GOLDEN_CROWN, SpecialType.PROPELLER)
        val res = Match3Engine.resolveSpecialSwap(b, mask, GridCoord(2, 2), GridCoord(2, 3))
        assertNotNull(res)
        assertEquals(1, res!!.propellerFlights.size)
        assertTrue(res.clearedKeys.size >= 6)
    }

    @Test
    fun twoPropellersFireThreeFlights() {
        val b = calmBoard()
        b[2][2] = Match3Engine.newPiece(PieceType.GOLDEN_CROWN, SpecialType.PROPELLER)
        b[2][3] = Match3Engine.newPiece(PieceType.ROYAL_SHIELD, SpecialType.PROPELLER)
        val res = Match3Engine.resolveSpecialSwap(b, mask, GridCoord(2, 2), GridCoord(2, 3))!!
        assertEquals(3, res.propellerFlights.size)
        assertEquals(3, res.propellerFlights.map { it.second }.toSet().size)
    }

    @Test
    fun propellerPlusBombBlastsAtTarget() {
        val b = calmBoard()
        b[2][2] = Match3Engine.newPiece(PieceType.GOLDEN_CROWN, SpecialType.PROPELLER)
        b[2][3] = Match3Engine.newPiece(PieceType.ROYAL_SHIELD, SpecialType.SIEGE_BOMB)
        val res = Match3Engine.resolveSpecialSwap(b, mask, GridCoord(2, 2), GridCoord(2, 3))!!
        val target = res.propellerFlights.single().second
        assertTrue(res.triggeredBombs.contains(target))
        // كل خلية داخل اللوحة ضمن نصف قطر 1 حول الهدف (قد يكون على الحافة) يجب أن تُمسح.
        for (dr in -1..1) for (dc in -1..1) {
            val r = target.row + dr
            val c = target.col + dc
            if (r in 0..5 && c in 0..5) assertTrue(res.clearedKeys.contains(coordKey(r, c)))
        }
    }

    @Test
    fun propellerWithLightningClearsTargetRow() {
        val b = calmBoard()
        b[2][2] = Match3Engine.newPiece(PieceType.GOLDEN_CROWN, SpecialType.PROPELLER)
        b[2][3] = Match3Engine.newPiece(PieceType.ROYAL_SHIELD, SpecialType.LIGHTNING_H)
        val res = Match3Engine.resolveSpecialSwap(b, mask, GridCoord(2, 2), GridCoord(2, 3))!!
        val t = res.propellerFlights.single().second
        assertTrue((0 until 6).all { res.clearedKeys.contains(coordKey(t.row, it)) })
    }
}
