package com.example.relics

import com.example.relics.engine.Match3Engine
import com.example.relics.model.GridCoord
import com.example.relics.model.coordKey
import com.example.relics.model.PieceType
import com.example.relics.model.SpecialType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoyalMatchBoosterRulesTest {

    private fun buildMask(rows: Int, cols: Int): List<List<Boolean>> =
        List(rows) { List(cols) { true } }

    private fun filled(size: Int, type: PieceType = PieceType.BATTLE_AXE) =
        MutableList(size) { MutableList(size) { Match3Engine.newPiece(type) } }

    @Test
    fun tntBlastIsFiveByFive() {
        val mask = buildMask(9, 9)
        val board = filled(9)
        board[4][4] = Match3Engine.newPiece(PieceType.ENERGY_FLAME, SpecialType.SIEGE_BOMB)
        val res = Match3Engine.expandSpecialChains(setOf(coordKey(4, 4)), board, mask)
        assertEquals(25, res.allClearedKeys.size)
        assertTrue(res.allClearedKeys.contains(coordKey(2, 2)))
        assertTrue(res.allClearedKeys.contains(coordKey(6, 6)))
        assertFalse(res.allClearedKeys.contains(coordKey(1, 4)))
    }

    @Test
    fun tntPlusTntClearsRadiusFour() {
        val mask = buildMask(9, 9)
        val board = filled(9)
        board[4][4] = Match3Engine.newPiece(PieceType.ENERGY_FLAME, SpecialType.SIEGE_BOMB)
        board[4][5] = Match3Engine.newPiece(PieceType.MAGIC_POTION, SpecialType.SIEGE_BOMB)
        val res = Match3Engine.resolveSpecialSwap(board, mask, GridCoord(4, 4), GridCoord(4, 5))
        assertNotNull(res)
        // نصف القطر 4 حول (4,5) على لوحة 9×9: أعمدة 1..8 وكل الصفوف = 72 خانة.
        assertEquals(72, res!!.clearedKeys.size)
        assertTrue(res.clearedKeys.contains(coordKey(0, 1)))
        assertTrue(res.clearedKeys.contains(coordKey(8, 8)))
    }

    @Test
    fun lightBallWithRocketUsesMostCommonColor() {
        val mask = buildMask(5, 5)
        val board = filled(5, PieceType.BATTLE_AXE)
        // لون الصاروخ نفسه نادر (قطعة واحدة)، واللون الأكثر انتشاراً هو BATTLE_AXE.
        board[2][2] = Match3Engine.newPiece(PieceType.GOLDEN_CROWN, SpecialType.KINGS_SEAL)
        board[2][3] = Match3Engine.newPiece(PieceType.MAGIC_POTION, SpecialType.LIGHTNING_H)
        val res = Match3Engine.resolveSpecialSwap(board, mask, GridCoord(2, 2), GridCoord(2, 3))
        assertNotNull(res)
        // كل قطع BATTLE_AXE تتحول لصواريخ أفقية وتمسح كل الصفوف.
        assertEquals(25, res!!.clearedKeys.size)
        assertEquals(5, res.triggeredRows.toSet().size)
    }

    @Test
    fun lightBallWithTntConvertsMostCommonColorToBombs() {
        val mask = buildMask(9, 9)
        val board = filled(9, PieceType.BATTLE_AXE)
        board[0][0] = Match3Engine.newPiece(PieceType.GOLDEN_CROWN, SpecialType.KINGS_SEAL)
        board[0][1] = Match3Engine.newPiece(PieceType.MAGIC_POTION, SpecialType.SIEGE_BOMB)
        val res = Match3Engine.resolveSpecialSwap(board, mask, GridCoord(0, 0), GridCoord(0, 1))
        assertNotNull(res)
        assertTrue(res!!.triggeredBombs.size > 10)
        assertEquals(81, res.clearedKeys.size)
    }

    @Test
    fun lightBallWithPropellerLaunchesPropellers() {
        val mask = buildMask(5, 5)
        val board = filled(5, PieceType.BATTLE_AXE)
        board[0][0] = Match3Engine.newPiece(PieceType.GOLDEN_CROWN, SpecialType.KINGS_SEAL)
        board[0][1] = Match3Engine.newPiece(PieceType.MAGIC_POTION, SpecialType.PROPELLER)
        // قطعة مميزة لتكون هدفاً للمراوح.
        board[4][4] = Match3Engine.newPiece(PieceType.ROYAL_SHIELD)
        val res = Match3Engine.resolveSpecialSwap(board, mask, GridCoord(0, 0), GridCoord(0, 1))
        assertNotNull(res)
        assertTrue(res!!.propellerFlights.isNotEmpty())
        assertTrue(res.clearedKeys.contains(coordKey(4, 4)))
    }

    @Test
    fun lightBallWithNormalPieceStillClearsThatColorOnly() {
        val mask = buildMask(5, 5)
        val board = filled(5, PieceType.BATTLE_AXE)
        board[2][2] = Match3Engine.newPiece(PieceType.GOLDEN_CROWN, SpecialType.KINGS_SEAL)
        board[2][3] = Match3Engine.newPiece(PieceType.ROYAL_SHIELD)
        board[0][0] = Match3Engine.newPiece(PieceType.ROYAL_SHIELD)
        val res = Match3Engine.resolveSpecialSwap(board, mask, GridCoord(2, 2), GridCoord(2, 3))
        assertNotNull(res)
        assertEquals(3, res!!.clearedKeys.size)
        assertTrue(res.clearedKeys.contains(coordKey(0, 0)))
    }
}
