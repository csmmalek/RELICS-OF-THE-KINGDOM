package com.example.relics

import com.example.relics.engine.Match3Engine
import com.example.relics.firebase.AuthHelper
import com.example.relics.model.GiftCodeSpec
import com.example.relics.model.GridCoord
import com.example.relics.model.PieceType
import com.example.relics.model.PublicMailItem
import com.example.relics.model.SpecialType
import com.example.relics.model.TimedBanPreset
import com.example.relics.model.coordKey
import com.example.relics.model.generateDeterministicPlayerCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModerationAndSpecialMechanicsTest {

    private fun buildMask(rows: Int = 5, cols: Int = 5): List<List<Boolean>> =
        List(rows) { List(cols) { true } }

    @Test
    fun singleBombOrRocketSwapDetonatesImmediately() {
        val mask = buildMask(5, 5)
        val board = MutableList(5) { r ->
            MutableList(5) { c ->
                Match3Engine.newPiece(PieceType.ALL[(r + c) % PieceType.ALL.size])
            }
        }
        board[2][2] = Match3Engine.newPiece(PieceType.GOLDEN_CROWN, SpecialType.SIEGE_BOMB)
        val swappedBomb = Match3Engine.swapPieces(board, GridCoord(2, 2), GridCoord(2, 3))
        val bombRes = Match3Engine.resolveSpecialSwap(swappedBomb, mask, GridCoord(2, 2), GridCoord(2, 3))
        assertNotNull(bombRes)
        assertTrue(bombRes!!.clearedKeys.contains(coordKey(1, 2)))
        assertTrue(bombRes.clearedKeys.contains(coordKey(3, 4)))
        // TNT كما في Royal Match: نصف قطر 2 (5×5) — مركز (2,3) على لوحة 5×5 يقص عمود 0 فيبقى 5×4.
        assertTrue(bombRes.clearedKeys.contains(coordKey(0, 1)))
        assertTrue(bombRes.clearedKeys.contains(coordKey(4, 4)))
        assertEquals(20, bombRes.clearedKeys.size)

        board[1][1] = Match3Engine.newPiece(PieceType.ROYAL_SHIELD, SpecialType.LIGHTNING_H)
        val swappedRocket = Match3Engine.swapPieces(board, GridCoord(1, 1), GridCoord(1, 2))
        val rocketRes = Match3Engine.resolveSpecialSwap(swappedRocket, mask, GridCoord(1, 1), GridCoord(1, 2))
        assertNotNull(rocketRes)
        assertTrue((0 until 5).all { col -> rocketRes!!.clearedKeys.contains(coordKey(1, col)) })
    }

    @Test
    fun directTapExpansionClearsBombAndRockets() {
        val mask = buildMask(5, 5)
        val board = List(5) { r ->
            List(5) { c ->
                when {
                    r == 2 && c == 2 -> Match3Engine.newPiece(PieceType.ENERGY_FLAME, SpecialType.SIEGE_BOMB)
                    r == 0 && c == 4 -> Match3Engine.newPiece(PieceType.MAGIC_POTION, SpecialType.LIGHTNING_V)
                    else -> Match3Engine.newPiece(PieceType.BATTLE_AXE)
                }
            }
        }
        val bombExpanded = Match3Engine.expandSpecialChains(setOf(coordKey(2, 2)), board, mask)
        assertEquals(25, bombExpanded.allClearedKeys.size)
        assertTrue(bombExpanded.bombCenters.contains(GridCoord(2, 2)))

        val rocketExpanded = Match3Engine.expandSpecialChains(setOf(coordKey(0, 4)), board, mask)
        assertEquals(5, rocketExpanded.allClearedKeys.size)
        assertTrue(rocketExpanded.lightningCols.contains(4))
    }

    @Test
    fun playerCodeDeterministicAndFormatted() {
        val codeA1 = generateDeterministicPlayerCode("uid_test_123")
        val codeA2 = generateDeterministicPlayerCode("uid_test_123")
        val codeB = generateDeterministicPlayerCode("uid_other_999")

        assertEquals(codeA1, codeA2)
        assertTrue(codeA1.matches(Regex("^[1-9][0-9]{6}$")))
        assertEquals(7, codeA1.length)
        assertFalse(codeA1 == codeB)
    }

    @Test
    fun timedBanPresetsMatchRequestedDurations() {
        assertEquals(10L * 60L * 1000L, TimedBanPreset.TEN_MINUTES.durationMs)
        assertEquals(24L * 60L * 60L * 1000L, TimedBanPreset.ONE_DAY.durationMs)
        assertEquals(30L * 24L * 60L * 60L * 1000L, TimedBanPreset.ONE_MONTH.durationMs)
        assertEquals(365L * 24L * 60L * 60L * 1000L, TimedBanPreset.ONE_YEAR.durationMs)
        assertEquals(3650L * 24L * 60L * 60L * 1000L, TimedBanPreset.TEN_YEARS.durationMs)
    }

    @Test
    fun developerAllowlistIsStrictAndMailGiftFlagWorks() {
        assertTrue(AuthHelper.DEVELOPER_ADMIN_EMAILS.contains("zmalqpgg7777@gmail.com"))
        assertTrue(AuthHelper.DEVELOPER_ADMIN_EMAILS.contains("zmalqpgg77@gmail.com"))
        assertFalse(AuthHelper.DEVELOPER_ADMIN_EMAILS.contains("player@example.com"))

        val noticeOnly = PublicMailItem(id = "m1", titleEn = "Hi", bodyEn = "Body")
        val giftMail = PublicMailItem(id = "m2", titleEn = "Gift", bodyEn = "Body", rewardCoins = 200)
        val giftCode = GiftCodeSpec(id = "KING2026", code = "KING2026", rewardCoins = 500, active = true)
        assertFalse(noticeOnly.hasAttachableGift)
        assertTrue(giftMail.hasAttachableGift)
        assertTrue(giftCode.active && giftCode.rewardCoins == 500)
    }
}
