package com.example.relics

import com.example.relics.data.LevelCatalog
import com.example.relics.model.LevelGoal
import com.example.relics.model.ObstacleGoalKind
import com.example.relics.model.PieceType
import com.example.relics.model.RemoteLevelSpec
import com.example.relics.model.RemoteObstaclePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteLevelGoalSanityTest {

    @Test
    fun inactivePieceTypeGoalIsRemappedToAnActiveType() {
        val level = LevelCatalog.compileRemoteLevel(
            RemoteLevelSpec(
                number = 203, chapter = 11,
                obstaclePreset = RemoteObstaclePreset.MONSTERS_AND_FIRE, obstacleCount = 14,
                goals = listOf(
                    LevelGoal(obstacleKind = ObstacleGoalKind.MONSTER, targetCount = 4),
                    LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 8),
                    LevelGoal(pieceType = PieceType.MAGIC_POTION, targetCount = 44)
                )
            )
        )
        assertTrue(level.goals.all { it.pieceType == null || it.pieceType in PieceType.ALL })
        // لا صناديق في هذا الـ preset فيُحذف هدف CRATE المستحيل.
        assertTrue(level.goals.none { it.obstacleKind == ObstacleGoalKind.CRATE })
        assertEquals(2, level.goals.size)
    }
}
