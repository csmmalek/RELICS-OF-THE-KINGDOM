package com.example.relics

import com.example.relics.model.BoardShapeKind
import com.example.relics.model.EditableLevelSpec
import com.example.relics.model.GridCoord
import com.example.relics.model.LevelGoal
import com.example.relics.model.ObstacleGoalKind
import com.example.relics.model.ObstacleType
import com.example.relics.model.PieceType
import com.example.relics.model.coordKey
import com.example.relics.storage.LevelValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelEditorValidationTest {

    private fun validRectSpec(): EditableLevelSpec = EditableLevelSpec(
        number = 205,
        chapter = 10,
        nameAr = "قلعة الاختبار",
        nameEn = "Test Citadel",
        rows = 7,
        cols = 7,
        shapeKind = BoardShapeKind.RECTANGLE,
        moves = 20,
        starThresholds = listOf(1200, 2400, 3600),
        goals = listOf(LevelGoal(pieceType = PieceType.GOLDEN_CROWN, targetCount = 12))
    )

    @Test
    fun validRectangularSpecPassesValidationAndConvertsToLevelDefinition() {
        val spec = validRectSpec()
        val result = LevelValidator.validate(spec)
        assertTrue("Expected valid spec, got ${result.errorsEn}", result.isValid)

        val def = LevelValidator.toLevelDefinition(spec)
        assertEquals(205, def.number)
        assertEquals(7, def.rows)
        assertEquals(7, def.cols)
    }

    @Test
    fun obstacleGoalGreaterThanPlacedObstaclesFailsValidation() {
        val spec = validRectSpec().copy(
            initialObstacles = mapOf(coordKey(0, 0) to ObstacleType.ICE),
            goals = listOf(LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 4))
        )
        val result = LevelValidator.validate(spec)
        assertFalse(result.isValid)
        assertTrue(result.errorsEn.any { it.contains("ICE") })
    }

    @Test
    fun obstacleOnHoleCellOrPortalSelfLoopFailsValidation() {
        val mask = MutableList(7) { MutableList(7) { true } }
        mask[2][2] = false
        val spec = validRectSpec().copy(
            cellMask = mask,
            initialObstacles = mapOf(coordKey(2, 2) to ObstacleType.CRATE_1),
            portals = mapOf(coordKey(1, 1) to GridCoord(1, 1))
        )
        val result = LevelValidator.validate(spec)
        assertFalse(result.isValid)
        assertTrue(result.errorsEn.any { it.contains("outside active board mask") })
        assertTrue(result.errorsEn.any { it.contains("Portal entry and exit cannot be identical") })
    }

    @Test
    fun chestGoalRequiresInitialChestAndDropCoords() {
        val missingDrops = validRectSpec().copy(
            goals = listOf(LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = 1))
        )
        assertFalse(LevelValidator.validate(missingDrops).isValid)

        val validChests = validRectSpec().copy(
            initialChestCoords = listOf(coordKey(0, 3)),
            chestDropCoords = listOf(coordKey(6, 3)),
            goals = listOf(LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = 1))
        )
        assertTrue(LevelValidator.validate(validChests).isValid)
    }

    @Test
    fun nonIncreasingStarThresholdsOrTooFewCellsFailValidation() {
        val badStars = validRectSpec().copy(starThresholds = listOf(2000, 1500, 3000))
        assertFalse(LevelValidator.validate(badStars).isValid)

        val tinyMask = List(6) { r -> List(6) { c -> r == 0 && c < 4 } }
        val tinyBoard = validRectSpec().copy(rows = 6, cols = 6, cellMask = tinyMask)
        assertFalse(LevelValidator.validate(tinyBoard).isValid)
    }
}
