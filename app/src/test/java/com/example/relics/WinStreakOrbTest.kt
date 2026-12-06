package com.example.relics

import com.example.relics.engine.Match3Engine
import com.example.relics.model.PieceType
import com.example.relics.model.SpecialType
import com.example.relics.model.coordKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WinStreakOrbTest {
    private val mask = List(4) { List(4) { true } }

    // 8 درع، 5 تاج، 2 فأس، + الكرة الملونة نفسها (من نوع راية) = 16 خانة
    private fun board() = List(4) { r ->
        List(4) { c ->
            val i = r * 4 + c
            when {
                i == 0 -> Match3Engine.newPiece(PieceType.ROYAL_BANNER, SpecialType.KINGS_SEAL)
                i < 9 -> Match3Engine.newPiece(PieceType.ROYAL_SHIELD)
                i < 14 -> Match3Engine.newPiece(PieceType.GOLDEN_CROWN)
                else -> Match3Engine.newPiece(PieceType.BATTLE_AXE)
            }
        }
    }

    @Test
    fun singleChargeClearsOnlyMostCommonType() {
        val exp = Match3Engine.expandSpecialChains(setOf(coordKey(0, 0)), board(), mask, null, 1)
        assertEquals(1 + 8, exp.allClearedKeys.size)
    }

    @Test
    fun doubleChargeClearsTwoMostCommonTypes() {
        val exp = Match3Engine.expandSpecialChains(setOf(coordKey(0, 0)), board(), mask, null, 2)
        assertEquals(1 + 8 + 5, exp.allClearedKeys.size)
        assertTrue(exp.allClearedKeys.contains(coordKey(3, 1))) // تاج
    }
}
