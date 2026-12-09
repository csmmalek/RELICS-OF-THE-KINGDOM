package com.example.relics.data

import com.example.relics.model.BoardShapeKind
import com.example.relics.model.EditableLevelSpec
import com.example.relics.model.GameLanguage
import com.example.relics.model.GravityDirection
import com.example.relics.model.GridCoord
import com.example.relics.model.LevelDefinition
import com.example.relics.model.LevelGoal
import com.example.relics.model.NightmareScenario
import com.example.relics.model.ObstacleGoalKind
import com.example.relics.model.ObstacleType
import com.example.relics.model.PieceType
import com.example.relics.model.RemoteChapterMeta
import com.example.relics.model.RemoteLevelSpec
import com.example.relics.model.RemoteObstaclePreset
import com.example.relics.model.coordKey
import com.example.relics.storage.LevelValidator
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object LevelCatalog {
    const val TOTAL_CAMPAIGN_LEVELS = 200
    const val TOTAL_CHAPTERS = 10

    private val NIGHTMARE_SCHEDULE: Map<Int, NightmareScenario> = mapOf(
        38 to NightmareScenario.BURNING_CASTLE,
        46 to NightmareScenario.RISING_WATER,
        56 to NightmareScenario.DRAGON_ATTACK,
        66 to NightmareScenario.COLLAPSING_TOWER,
        76 to NightmareScenario.POISONOUS_TRAP,
        86 to NightmareScenario.LAVA_ESCAPE,
        96 to NightmareScenario.FROZEN_PRISON,
        108 to NightmareScenario.FALLING_STONES,
        118 to NightmareScenario.BURNING_CASTLE,
        128 to NightmareScenario.DRAGON_ATTACK,
        140 to NightmareScenario.RISING_WATER,
        152 to NightmareScenario.COLLAPSING_TOWER,
        164 to NightmareScenario.POISONOUS_TRAP,
        176 to NightmareScenario.LAVA_ESCAPE,
        188 to NightmareScenario.FROZEN_PRISON,
        198 to NightmareScenario.FALLING_STONES
    )

    private val BOSS_LEVELS = setOf(50, 75, 100, 125, 150, 175, 200)

    private val BASE_LEVELS_1_TO_30: List<LevelDefinition> = listOf(
        // 1
        LevelDefinition(
            number = 1, chapter = 1, rows = 6, cols = 6,
            shapeKind = BoardShapeKind.RECTANGLE,
            cellMask = BoardMasks.fullRect(6, 6),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = emptyMap(), moves = 18, timeLimitSeconds = null,
            nightmareScenario = null, starThresholds = Triple(800, 1400, 2100),
            goals = listOf(
                LevelGoal(pieceType = PieceType.ROYAL_SHIELD, targetCount = 12),
                LevelGoal(pieceType = PieceType.GOLDEN_CROWN, targetCount = 12)
            ),
            coinReward = 65
        ),
        // 2
        LevelDefinition(
            number = 2, chapter = 1, rows = 7, cols = 7,
            shapeKind = BoardShapeKind.DIAMOND,
            cellMask = BoardMasks.diamond(7),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = emptyMap(), moves = 20, timeLimitSeconds = null,
            nightmareScenario = null, starThresholds = Triple(1100, 1900, 2800),
            goals = listOf(
                LevelGoal(pieceType = PieceType.ENERGY_FLAME, targetCount = 14),
                LevelGoal(pieceType = PieceType.ROYAL_BANNER, targetCount = 14)
            ),
            coinReward = 75
        ),
        // 3
        LevelDefinition(
            number = 3, chapter = 1, rows = 8, cols = 6,
            shapeKind = BoardShapeKind.VERTICAL,
            cellMask = BoardMasks.fullRect(8, 6),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(),
            chestDropCoords = listOf(coordKey(7, 1), coordKey(7, 4)),
            initialChestCoords = listOf(coordKey(1, 1), coordKey(1, 4)),
            initialObstacles = emptyMap(), moves = 22, timeLimitSeconds = null,
            nightmareScenario = null, starThresholds = Triple(1400, 2300, 3400),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = 2),
                LevelGoal(pieceType = PieceType.ROYAL_BANNER, targetCount = 15)
            ),
            coinReward = 90
        ),
        // 4: Nightmare 1
        LevelDefinition(
            number = 4, chapter = 1, rows = 7, cols = 7,
            shapeKind = BoardShapeKind.CROSS,
            cellMask = BoardMasks.cross(7, 3),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(2, 3) to ObstacleType.FIRE_CELL,
                coordKey(3, 2) to ObstacleType.FIRE_CELL,
                coordKey(3, 4) to ObstacleType.FIRE_CELL,
                coordKey(4, 3) to ObstacleType.FIRE_CELL,
                coordKey(1, 3) to ObstacleType.CRATE_1,
                coordKey(5, 3) to ObstacleType.CRATE_1
            ),
            moves = 18, timeLimitSeconds = 95,
            nightmareScenario = NightmareScenario.BURNING_CASTLE,
            starThresholds = Triple(1600, 2700, 3900),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.FIRE, targetCount = 4),
                LevelGoal(pieceType = PieceType.ENERGY_FLAME, targetCount = 14)
            ),
            coinReward = 140
        ),
        // 5
        LevelDefinition(
            number = 5, chapter = 1, rows = 6, cols = 8,
            shapeKind = BoardShapeKind.HORIZONTAL,
            cellMask = BoardMasks.fullRect(6, 8),
            gravityDirection = GravityDirection.RIGHT,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(1, 5) to ObstacleType.ICE,
                coordKey(2, 5) to ObstacleType.ICE,
                coordKey(3, 5) to ObstacleType.ICE,
                coordKey(4, 5) to ObstacleType.ICE,
                coordKey(2, 6) to ObstacleType.ICE,
                coordKey(3, 6) to ObstacleType.ICE
            ),
            moves = 22, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(1800, 3000, 4300),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 6),
                LevelGoal(pieceType = PieceType.ROYAL_SHIELD, targetCount = 16)
            ),
            coinReward = 110
        ),
        // 6
        LevelDefinition(
            number = 6, chapter = 1, rows = 7, cols = 7,
            shapeKind = BoardShapeKind.L_SHAPE,
            cellMask = BoardMasks.lShape(7, 7, 3, 3),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(3, 2) to ObstacleType.CRATE_1,
                coordKey(3, 3) to ObstacleType.CRATE_1,
                coordKey(4, 2) to ObstacleType.CRATE_2,
                coordKey(4, 4) to ObstacleType.CRATE_1,
                coordKey(5, 3) to ObstacleType.CRATE_1,
                coordKey(5, 4) to ObstacleType.CRATE_2
            ),
            moves = 23, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(2100, 3400, 4800),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 6),
                LevelGoal(pieceType = PieceType.GOLDEN_CROWN, targetCount = 18)
            ),
            coinReward = 120
        ),
        // 7
        LevelDefinition(
            number = 7, chapter = 1, rows = 8, cols = 7,
            shapeKind = BoardShapeKind.PORTAL_ISLANDS,
            cellMask = BoardMasks.portalIslands(8, 7),
            gravityDirection = GravityDirection.DOWN,
            portals = mapOf(
                coordKey(7, 1) to GridCoord(0, 5),
                coordKey(7, 2) to GridCoord(0, 4)
            ),
            chestDropCoords = listOf(coordKey(7, 5)),
            initialChestCoords = listOf(coordKey(1, 1)),
            initialObstacles = mapOf(
                coordKey(3, 4) to ObstacleType.MAGICAL_SEAL,
                coordKey(3, 5) to ObstacleType.MAGICAL_SEAL,
                coordKey(4, 4) to ObstacleType.MAGICAL_SEAL,
                coordKey(4, 5) to ObstacleType.MAGICAL_SEAL
            ),
            moves = 24, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(2400, 3900, 5400),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = 1),
                LevelGoal(obstacleKind = ObstacleGoalKind.SEAL, targetCount = 4),
                LevelGoal(pieceType = PieceType.ENERGY_FLAME, targetCount = 16)
            ),
            coinReward = 135
        ),
        // 8
        LevelDefinition(
            number = 8, chapter = 1, rows = 7, cols = 7,
            shapeKind = BoardShapeKind.T_SHAPE,
            cellMask = BoardMasks.tShape(7, 7, 3, 3),
            gravityDirection = GravityDirection.UP,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(1, 1) to ObstacleType.ROYAL_LOCK,
                coordKey(1, 5) to ObstacleType.ROYAL_LOCK,
                coordKey(1, 3) to ObstacleType.ROYAL_LOCK,
                coordKey(2, 3) to ObstacleType.ROYAL_LOCK,
                coordKey(4, 3) to ObstacleType.ICE,
                coordKey(5, 3) to ObstacleType.ICE
            ),
            moves = 24, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(2600, 4200, 5900),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.LOCK, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.SCORE, targetCount = 2600)
            ),
            coinReward = 145
        ),
        // 9: Nightmare 2
        LevelDefinition(
            number = 9, chapter = 1, rows = 8, cols = 7,
            shapeKind = BoardShapeKind.IRREGULAR,
            cellMask = BoardMasks.hourglass(8, 7),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(5, 2) to ObstacleType.WATER_CELL,
                coordKey(5, 3) to ObstacleType.WATER_CELL,
                coordKey(5, 4) to ObstacleType.WATER_CELL,
                coordKey(6, 2) to ObstacleType.WATER_CELL,
                coordKey(6, 4) to ObstacleType.WATER_CELL,
                coordKey(3, 2) to ObstacleType.CRATE_1,
                coordKey(3, 4) to ObstacleType.CRATE_1,
                coordKey(4, 3) to ObstacleType.MAGICAL_SEAL
            ),
            moves = 20, timeLimitSeconds = 100,
            nightmareScenario = NightmareScenario.RISING_WATER,
            starThresholds = Triple(2800, 4500, 6200),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.WATER, targetCount = 5),
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 2)
            ),
            coinReward = 175
        ),
        // 10
        LevelDefinition(
            number = 10, chapter = 1, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.CITADEL_HOLED,
            cellMask = BoardMasks.holedCitadel(8, 8, listOf(GridCoord(3, 3), GridCoord(3, 4), GridCoord(4, 3), GridCoord(4, 4))),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(2, 3) to ObstacleType.MONSTER_BLOCKER,
                coordKey(2, 4) to ObstacleType.MONSTER_BLOCKER,
                coordKey(5, 3) to ObstacleType.MONSTER_BLOCKER,
                coordKey(5, 4) to ObstacleType.MONSTER_BLOCKER,
                coordKey(3, 2) to ObstacleType.STONE_BARRIER,
                coordKey(4, 5) to ObstacleType.STONE_BARRIER
            ),
            moves = 25, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(3200, 5100, 7200),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.MONSTER, targetCount = 4),
                LevelGoal(pieceType = PieceType.GOLDEN_CROWN, targetCount = 22)
            ),
            coinReward = 190
        ),
        // 11
        LevelDefinition(
            number = 11, chapter = 2, rows = 8, cols = 6,
            shapeKind = BoardShapeKind.VERTICAL,
            cellMask = BoardMasks.fullRect(8, 6),
            gravityDirection = GravityDirection.LEFT,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(2, 1) to ObstacleType.ICE,
                coordKey(3, 1) to ObstacleType.ICE,
                coordKey(4, 1) to ObstacleType.ICE,
                coordKey(5, 1) to ObstacleType.ICE,
                coordKey(3, 2) to ObstacleType.MAGICAL_SEAL,
                coordKey(4, 2) to ObstacleType.MAGICAL_SEAL
            ),
            moves = 23, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(3300, 5300, 7400),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.SEAL, targetCount = 2),
                LevelGoal(pieceType = PieceType.ENERGY_FLAME, targetCount = 20)
            ),
            coinReward = 185
        ),
        // 12
        LevelDefinition(
            number = 12, chapter = 2, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.DIAMOND,
            cellMask = BoardMasks.diamond(8),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(2, 3) to ObstacleType.ROYAL_LOCK,
                coordKey(2, 4) to ObstacleType.ROYAL_LOCK,
                coordKey(5, 3) to ObstacleType.ROYAL_LOCK,
                coordKey(5, 4) to ObstacleType.ROYAL_LOCK,
                coordKey(3, 2) to ObstacleType.CRATE_2,
                coordKey(4, 5) to ObstacleType.CRATE_2
            ),
            moves = 24, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(3500, 5600, 7800),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.LOCK, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 2),
                LevelGoal(pieceType = PieceType.ROYAL_BANNER, targetCount = 22)
            ),
            coinReward = 190
        ),
        // 13
        LevelDefinition(
            number = 13, chapter = 2, rows = 7, cols = 8,
            shapeKind = BoardShapeKind.PORTAL_ISLANDS,
            cellMask = BoardMasks.portalIslands(7, 8),
            gravityDirection = GravityDirection.DOWN,
            portals = mapOf(
                coordKey(6, 1) to GridCoord(0, 6),
                coordKey(6, 2) to GridCoord(0, 5)
            ),
            chestDropCoords = listOf(coordKey(6, 5), coordKey(6, 6)),
            initialChestCoords = listOf(coordKey(1, 1), coordKey(1, 2)),
            initialObstacles = mapOf(
                coordKey(3, 5) to ObstacleType.CRATE_1,
                coordKey(3, 6) to ObstacleType.CRATE_1
            ),
            moves = 25, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(3700, 5900, 8200),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = 2),
                LevelGoal(pieceType = PieceType.ROYAL_SHIELD, targetCount = 22)
            ),
            coinReward = 200
        ),
        // 14: Nightmare 3
        LevelDefinition(
            number = 14, chapter = 2, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.CROSS,
            cellMask = BoardMasks.cross(8, 4),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(2, 3) to ObstacleType.MONSTER_BLOCKER,
                coordKey(2, 4) to ObstacleType.MONSTER_BLOCKER,
                coordKey(5, 3) to ObstacleType.MONSTER_BLOCKER,
                coordKey(5, 4) to ObstacleType.MONSTER_BLOCKER,
                coordKey(3, 3) to ObstacleType.FIRE_CELL,
                coordKey(4, 4) to ObstacleType.FIRE_CELL
            ),
            moves = 22, timeLimitSeconds = 105,
            nightmareScenario = NightmareScenario.DRAGON_ATTACK,
            starThresholds = Triple(4000, 6300, 8700),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.MONSTER, targetCount = 4),
                LevelGoal(pieceType = PieceType.ROYAL_SHIELD, targetCount = 18)
            ),
            coinReward = 240
        ),
        // 15
        LevelDefinition(
            number = 15, chapter = 2, rows = 7, cols = 9,
            shapeKind = BoardShapeKind.HORIZONTAL,
            cellMask = BoardMasks.fullRect(7, 9),
            gravityDirection = GravityDirection.RIGHT,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(1, 6) to ObstacleType.ICE,
                coordKey(2, 6) to ObstacleType.ICE,
                coordKey(3, 6) to ObstacleType.ICE,
                coordKey(4, 6) to ObstacleType.ICE,
                coordKey(5, 6) to ObstacleType.ICE,
                coordKey(3, 7) to ObstacleType.CRATE_2
            ),
            moves = 25, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(4200, 6600, 9100),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 5),
                LevelGoal(pieceType = PieceType.ROYAL_BANNER, targetCount = 24)
            ),
            coinReward = 210
        ),
        // 16
        LevelDefinition(
            number = 16, chapter = 2, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.L_SHAPE,
            cellMask = BoardMasks.lShape(8, 8, 3, 3),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(3, 2) to ObstacleType.MAGICAL_SEAL,
                coordKey(3, 3) to ObstacleType.MAGICAL_SEAL,
                coordKey(4, 3) to ObstacleType.MAGICAL_SEAL,
                coordKey(5, 4) to ObstacleType.MAGICAL_SEAL,
                coordKey(6, 4) to ObstacleType.CRATE_2,
                coordKey(6, 5) to ObstacleType.CRATE_2
            ),
            moves = 25, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(4400, 6900, 9500),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.SEAL, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 2),
                LevelGoal(pieceType = PieceType.ENERGY_FLAME, targetCount = 22)
            ),
            coinReward = 220
        ),
        // 17
        LevelDefinition(
            number = 17, chapter = 2, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.T_SHAPE,
            cellMask = BoardMasks.tShape(8, 8, 3, 4),
            gravityDirection = GravityDirection.UP,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(1, 2) to ObstacleType.ROYAL_LOCK,
                coordKey(1, 5) to ObstacleType.ROYAL_LOCK,
                coordKey(2, 3) to ObstacleType.ROYAL_LOCK,
                coordKey(2, 4) to ObstacleType.ROYAL_LOCK,
                coordKey(5, 3) to ObstacleType.ICE,
                coordKey(5, 4) to ObstacleType.ICE
            ),
            moves = 25, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(4600, 7200, 9900),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.LOCK, targetCount = 4),
                LevelGoal(pieceType = PieceType.ROYAL_BANNER, targetCount = 26)
            ),
            coinReward = 225
        ),
        // 18: Nightmare 4
        LevelDefinition(
            number = 18, chapter = 2, rows = 8, cols = 7,
            shapeKind = BoardShapeKind.IRREGULAR,
            cellMask = BoardMasks.hourglass(8, 7),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(2, 2) to ObstacleType.STONE_BARRIER,
                coordKey(2, 4) to ObstacleType.STONE_BARRIER,
                coordKey(5, 2) to ObstacleType.STONE_BARRIER,
                coordKey(5, 4) to ObstacleType.STONE_BARRIER,
                coordKey(3, 3) to ObstacleType.ROYAL_LOCK,
                coordKey(4, 3) to ObstacleType.ROYAL_LOCK
            ),
            moves = 22, timeLimitSeconds = 110,
            nightmareScenario = NightmareScenario.COLLAPSING_TOWER,
            starThresholds = Triple(4800, 7500, 10200),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.STONE, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.LOCK, targetCount = 2)
            ),
            coinReward = 260
        ),
        // 19
        LevelDefinition(
            number = 19, chapter = 2, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.CITADEL_HOLED,
            cellMask = BoardMasks.holedCitadel(8, 8, listOf(GridCoord(2, 2), GridCoord(2, 5), GridCoord(5, 2), GridCoord(5, 5))),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(3, 3) to ObstacleType.CRATE_2,
                coordKey(3, 4) to ObstacleType.CRATE_2,
                coordKey(4, 3) to ObstacleType.CRATE_2,
                coordKey(4, 4) to ObstacleType.CRATE_2,
                coordKey(1, 3) to ObstacleType.ICE,
                coordKey(1, 4) to ObstacleType.ICE,
                coordKey(6, 3) to ObstacleType.ICE,
                coordKey(6, 4) to ObstacleType.ICE
            ),
            moves = 26, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(5100, 7900, 10700),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 4),
                LevelGoal(pieceType = PieceType.GOLDEN_CROWN, targetCount = 26)
            ),
            coinReward = 235
        ),
        // 20
        LevelDefinition(
            number = 20, chapter = 2, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.RECTANGLE,
            cellMask = BoardMasks.fullRect(8, 8),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(),
            chestDropCoords = listOf(coordKey(7, 2), coordKey(7, 5)),
            initialChestCoords = listOf(coordKey(0, 2), coordKey(0, 5)),
            initialObstacles = mapOf(
                coordKey(3, 2) to ObstacleType.MONSTER_BLOCKER,
                coordKey(3, 5) to ObstacleType.MONSTER_BLOCKER,
                coordKey(4, 2) to ObstacleType.CRATE_2,
                coordKey(4, 5) to ObstacleType.CRATE_2,
                coordKey(5, 3) to ObstacleType.ROYAL_LOCK,
                coordKey(5, 4) to ObstacleType.ROYAL_LOCK
            ),
            moves = 27, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(5400, 8400, 11400),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = 2),
                LevelGoal(obstacleKind = ObstacleGoalKind.MONSTER, targetCount = 2),
                LevelGoal(pieceType = PieceType.ENERGY_FLAME, targetCount = 24)
            ),
            coinReward = 265
        ),
        // 21
        LevelDefinition(
            number = 21, chapter = 3, rows = 9, cols = 7,
            shapeKind = BoardShapeKind.VERTICAL,
            cellMask = BoardMasks.fullRect(9, 7),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(2, 2) to ObstacleType.ICE,
                coordKey(2, 4) to ObstacleType.ICE,
                coordKey(4, 1) to ObstacleType.ICE,
                coordKey(4, 5) to ObstacleType.ICE,
                coordKey(6, 2) to ObstacleType.ICE,
                coordKey(6, 4) to ObstacleType.ICE,
                coordKey(4, 3) to ObstacleType.MAGICAL_SEAL
            ),
            moves = 26, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(5600, 8700, 11800),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 6),
                LevelGoal(pieceType = PieceType.ENERGY_FLAME, targetCount = 28)
            ),
            coinReward = 265
        ),
        // 22: Nightmare 5
        LevelDefinition(
            number = 22, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.DIAMOND,
            cellMask = BoardMasks.diamond(8),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(3, 3) to ObstacleType.MOVING_HAZARD,
                coordKey(4, 4) to ObstacleType.MOVING_HAZARD,
                coordKey(2, 3) to ObstacleType.MOVING_HAZARD,
                coordKey(5, 4) to ObstacleType.MOVING_HAZARD,
                coordKey(3, 4) to ObstacleType.CRATE_1,
                coordKey(4, 3) to ObstacleType.CRATE_1
            ),
            moves = 22, timeLimitSeconds = 100,
            nightmareScenario = NightmareScenario.POISONOUS_TRAP,
            starThresholds = Triple(5800, 9000, 12200),
            goals = listOf(
                LevelGoal(pieceType = PieceType.ENERGY_FLAME, targetCount = 22),
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 2)
            ),
            coinReward = 290
        ),
        // 23
        LevelDefinition(
            number = 23, chapter = 3, rows = 7, cols = 9,
            shapeKind = BoardShapeKind.HORIZONTAL,
            cellMask = BoardMasks.fullRect(7, 9),
            gravityDirection = GravityDirection.LEFT,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(2, 1) to ObstacleType.ICE,
                coordKey(3, 1) to ObstacleType.ICE,
                coordKey(4, 1) to ObstacleType.ICE,
                coordKey(2, 2) to ObstacleType.CRATE_2,
                coordKey(3, 2) to ObstacleType.CRATE_2,
                coordKey(4, 2) to ObstacleType.CRATE_2
            ),
            moves = 26, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(6100, 9400, 12800),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 3),
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 3),
                LevelGoal(pieceType = PieceType.ROYAL_SHIELD, targetCount = 28)
            ),
            coinReward = 280
        ),
        // 24
        LevelDefinition(
            number = 24, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.T_SHAPE,
            cellMask = BoardMasks.tShape(8, 8, 3, 4),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(1, 1) to ObstacleType.ROYAL_LOCK,
                coordKey(1, 6) to ObstacleType.ROYAL_LOCK,
                coordKey(2, 2) to ObstacleType.ROYAL_LOCK,
                coordKey(2, 5) to ObstacleType.ROYAL_LOCK,
                coordKey(4, 3) to ObstacleType.MAGICAL_SEAL,
                coordKey(4, 4) to ObstacleType.MAGICAL_SEAL
            ),
            moves = 27, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(6300, 9700, 13200),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.LOCK, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.SEAL, targetCount = 2),
                LevelGoal(pieceType = PieceType.GOLDEN_CROWN, targetCount = 30)
            ),
            coinReward = 290
        ),
        // 25: Nightmare 6
        LevelDefinition(
            number = 25, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.PORTAL_ISLANDS,
            cellMask = BoardMasks.portalIslands(8, 8),
            gravityDirection = GravityDirection.DOWN,
            portals = mapOf(
                coordKey(7, 1) to GridCoord(0, 6),
                coordKey(7, 2) to GridCoord(0, 5)
            ),
            chestDropCoords = listOf(coordKey(7, 5), coordKey(7, 6)),
            initialChestCoords = listOf(coordKey(1, 1), coordKey(1, 2)),
            initialObstacles = mapOf(
                coordKey(5, 1) to ObstacleType.FIRE_CELL,
                coordKey(5, 2) to ObstacleType.FIRE_CELL,
                coordKey(4, 5) to ObstacleType.CRATE_1,
                coordKey(4, 6) to ObstacleType.CRATE_1
            ),
            moves = 24, timeLimitSeconds = 115,
            nightmareScenario = NightmareScenario.LAVA_ESCAPE,
            starThresholds = Triple(6600, 10200, 13800),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = 2),
                LevelGoal(obstacleKind = ObstacleGoalKind.FIRE, targetCount = 2)
            ),
            coinReward = 320
        ),
        // 26
        LevelDefinition(
            number = 26, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.L_SHAPE,
            cellMask = BoardMasks.lShape(8, 8, 3, 3),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(4, 2) to ObstacleType.CRATE_2,
                coordKey(4, 3) to ObstacleType.CRATE_2,
                coordKey(5, 2) to ObstacleType.CRATE_2,
                coordKey(5, 3) to ObstacleType.CRATE_2,
                coordKey(6, 4) to ObstacleType.MONSTER_BLOCKER,
                coordKey(6, 5) to ObstacleType.MONSTER_BLOCKER
            ),
            moves = 27, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(6900, 10600, 14400),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.MONSTER, targetCount = 2),
                LevelGoal(pieceType = PieceType.ROYAL_BANNER, targetCount = 30)
            ),
            coinReward = 305
        ),
        // 27
        LevelDefinition(
            number = 27, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.CITADEL_HOLED,
            cellMask = BoardMasks.holedCitadel(8, 8, listOf(GridCoord(3, 3), GridCoord(3, 4), GridCoord(4, 3), GridCoord(4, 4))),
            gravityDirection = GravityDirection.RIGHT,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(2, 5) to ObstacleType.MAGICAL_SEAL,
                coordKey(5, 5) to ObstacleType.MAGICAL_SEAL,
                coordKey(3, 6) to ObstacleType.ICE,
                coordKey(4, 6) to ObstacleType.ICE,
                coordKey(1, 5) to ObstacleType.ROYAL_LOCK,
                coordKey(6, 5) to ObstacleType.ROYAL_LOCK
            ),
            moves = 28, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(7200, 11000, 14900),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.SEAL, targetCount = 2),
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 2),
                LevelGoal(pieceType = PieceType.ROYAL_BANNER, targetCount = 32)
            ),
            coinReward = 320
        ),
        // 28: Nightmare 7
        LevelDefinition(
            number = 28, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.CROSS,
            cellMask = BoardMasks.cross(8, 4),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(2, 3) to ObstacleType.ICE,
                coordKey(2, 4) to ObstacleType.ICE,
                coordKey(3, 2) to ObstacleType.ICE,
                coordKey(4, 2) to ObstacleType.ICE,
                coordKey(3, 5) to ObstacleType.ICE,
                coordKey(4, 5) to ObstacleType.ICE,
                coordKey(5, 3) to ObstacleType.ICE,
                coordKey(5, 4) to ObstacleType.ICE,
                coordKey(3, 3) to ObstacleType.ROYAL_LOCK,
                coordKey(4, 4) to ObstacleType.ROYAL_LOCK
            ),
            moves = 24, timeLimitSeconds = 115,
            nightmareScenario = NightmareScenario.FROZEN_PRISON,
            starThresholds = Triple(7500, 11500, 15500),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 8),
                LevelGoal(obstacleKind = ObstacleGoalKind.LOCK, targetCount = 2)
            ),
            coinReward = 360
        ),
        // 29
        LevelDefinition(
            number = 29, chapter = 3, rows = 8, cols = 7,
            shapeKind = BoardShapeKind.IRREGULAR,
            cellMask = BoardMasks.hourglass(8, 7),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(2, 2) to ObstacleType.CRATE_2,
                coordKey(2, 4) to ObstacleType.CRATE_2,
                coordKey(5, 2) to ObstacleType.CRATE_2,
                coordKey(5, 4) to ObstacleType.CRATE_2,
                coordKey(3, 3) to ObstacleType.MONSTER_BLOCKER,
                coordKey(4, 3) to ObstacleType.MONSTER_BLOCKER
            ),
            moves = 28, timeLimitSeconds = null, nightmareScenario = null,
            starThresholds = Triple(7900, 12100, 16300),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.MONSTER, targetCount = 2),
                LevelGoal(pieceType = PieceType.GOLDEN_CROWN, targetCount = 34)
            ),
            coinReward = 360
        ),
        // 30: Nightmare 8
        LevelDefinition(
            number = 30, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.RECTANGLE,
            cellMask = BoardMasks.fullRect(8, 8),
            gravityDirection = GravityDirection.DOWN,
            portals = emptyMap(), chestDropCoords = emptyList(), initialChestCoords = emptyList(),
            initialObstacles = mapOf(
                coordKey(2, 2) to ObstacleType.STONE_BARRIER,
                coordKey(2, 5) to ObstacleType.STONE_BARRIER,
                coordKey(5, 2) to ObstacleType.STONE_BARRIER,
                coordKey(5, 5) to ObstacleType.STONE_BARRIER,
                coordKey(3, 3) to ObstacleType.CRATE_2,
                coordKey(3, 4) to ObstacleType.CRATE_2,
                coordKey(4, 3) to ObstacleType.MONSTER_BLOCKER,
                coordKey(4, 4) to ObstacleType.MONSTER_BLOCKER
            ),
            moves = 28, timeLimitSeconds = 125,
            nightmareScenario = NightmareScenario.FALLING_STONES,
            starThresholds = Triple(8600, 13000, 17500),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.STONE, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 2),
                LevelGoal(obstacleKind = ObstacleGoalKind.MONSTER, targetCount = 2)
            ),
            coinReward = 550
        )
    )

    fun chapterForLevel(levelNumber: Int): Int = when {
        levelNumber <= 10 -> 1
        levelNumber <= 20 -> 2
        levelNumber <= 30 -> 3
        levelNumber <= 50 -> 4
        levelNumber <= 75 -> 5
        levelNumber <= 100 -> 6
        levelNumber <= 125 -> 7
        levelNumber <= 150 -> 8
        levelNumber <= 175 -> 9
        else -> 10
    }

    private data class ShapeSpec(
        val shapeKind: BoardShapeKind,
        val rows: Int,
        val cols: Int,
        val cellMask: List<List<Boolean>>,
        val portals: Map<String, GridCoord>
    )

    private fun buildShapeSpec(n: Int): ShapeSpec {
        val highTier = n >= 100
        val shapes = listOf(
            BoardShapeKind.TWIN_CHAMBERS,
            BoardShapeKind.ROYAL_CROWN,
            BoardShapeKind.OCTAGON_BASTION,
            BoardShapeKind.DIAMOND,
            BoardShapeKind.PORTAL_ISLANDS,
            BoardShapeKind.CITADEL_HOLED,
            BoardShapeKind.CROSS,
            BoardShapeKind.T_SHAPE,
            BoardShapeKind.L_SHAPE,
            BoardShapeKind.IRREGULAR,
            BoardShapeKind.RECTANGLE
        )
        val shapeKind = if (n in BOSS_LEVELS) {
            if (n == 200) BoardShapeKind.ROYAL_CROWN else BoardShapeKind.OCTAGON_BASTION
        } else {
            shapes[(n * 3 + n / 7) % shapes.size]
        }

        return when (shapeKind) {
            BoardShapeKind.TWIN_CHAMBERS -> ShapeSpec(shapeKind, 8, 7, BoardMasks.twinChambers(8, 7), emptyMap())
            BoardShapeKind.ROYAL_CROWN -> {
                val r = if (highTier) 9 else 8
                val c = if (highTier) 9 else 7
                ShapeSpec(shapeKind, r, c, BoardMasks.royalCrown(r, c), emptyMap())
            }
            BoardShapeKind.OCTAGON_BASTION -> {
                val r = if (highTier) 9 else 8
                ShapeSpec(shapeKind, r, r, BoardMasks.octagonBastion(r, r), emptyMap())
            }
            BoardShapeKind.DIAMOND -> {
                val s = if (highTier) 9 else 8
                ShapeSpec(shapeKind, s, s, BoardMasks.diamond(s), emptyMap())
            }
            BoardShapeKind.PORTAL_ISLANDS -> ShapeSpec(
                shapeKind, 8, 8, BoardMasks.portalIslands(8, 8),
                mapOf(coordKey(7, 1) to GridCoord(0, 6), coordKey(7, 2) to GridCoord(0, 5))
            )
            BoardShapeKind.CITADEL_HOLED -> {
                val s = if (highTier) 9 else 8
                val rm = s / 2
                val cm = s / 2
                ShapeSpec(
                    shapeKind, s, s,
                    BoardMasks.holedCitadel(s, s, listOf(GridCoord(rm - 1, cm - 1), GridCoord(rm - 1, cm), GridCoord(rm, cm - 1), GridCoord(rm, cm))),
                    emptyMap()
                )
            }
            BoardShapeKind.CROSS -> {
                val s = if (highTier) 9 else 8
                ShapeSpec(shapeKind, s, s, BoardMasks.cross(s, 4), emptyMap())
            }
            BoardShapeKind.T_SHAPE -> ShapeSpec(shapeKind, 8, 8, BoardMasks.tShape(8, 8, 3, 4), emptyMap())
            BoardShapeKind.L_SHAPE -> ShapeSpec(shapeKind, 8, 8, BoardMasks.lShape(8, 8, 3, 3), emptyMap())
            BoardShapeKind.IRREGULAR -> ShapeSpec(shapeKind, 8, 7, BoardMasks.hourglass(8, 7), emptyMap())
            else -> {
                val r = if (highTier) 9 else 8
                ShapeSpec(BoardShapeKind.RECTANGLE, r, 8, BoardMasks.fullRect(r, 8), emptyMap())
            }
        }
    }

    private fun obstacleToGoalKind(obs: ObstacleType): ObstacleGoalKind? = when (obs) {
        ObstacleType.ICE -> ObstacleGoalKind.ICE
        ObstacleType.CRATE_1, ObstacleType.CRATE_2 -> ObstacleGoalKind.CRATE
        ObstacleType.ROYAL_LOCK -> ObstacleGoalKind.LOCK
        ObstacleType.STONE_BARRIER -> ObstacleGoalKind.STONE
        ObstacleType.MAGICAL_SEAL -> ObstacleGoalKind.SEAL
        ObstacleType.MONSTER_BLOCKER -> ObstacleGoalKind.MONSTER
        ObstacleType.FIRE_CELL -> ObstacleGoalKind.FIRE
        ObstacleType.WATER_CELL -> ObstacleGoalKind.WATER
        else -> null
    }

    private fun buildExpandedLevel(n: Int): LevelDefinition {
        val chapter = chapterForLevel(n)
        val nightmareScenario = NIGHTMARE_SCHEDULE[n]
        val isBossStage = n in BOSS_LEVELS
        val isTreasureRush = nightmareScenario == null && !isBossStage && n % 10 == 0
        val hasPortalsForced = n % 10 == 0 || n % 13 == 0
        // نمط المرحلة: يغيّر نوع المهمة والعوائق كي لا تتشابه المراحل (-1 = مراحل خاصة: كوابيس/زعماء/كنوز)
        val archetype = if (nightmareScenario == null && !isBossStage && !isTreasureRush) (n * 5 + chapter * 2) % 6 else -1

        var spec = buildShapeSpec(n)
        if (isTreasureRush && spec.portals.isEmpty()) {
            val r = if (n >= 100) 9 else 8
            val sk = if (n % 20 == 0) BoardShapeKind.OCTAGON_BASTION else BoardShapeKind.RECTANGLE
            val mask = if (n % 20 == 0) BoardMasks.octagonBastion(r, 8) else BoardMasks.fullRect(r, 8)
            spec = ShapeSpec(sk, r, 8, mask, emptyMap())
        } else if (hasPortalsForced && !isTreasureRush && nightmareScenario == null && spec.shapeKind != BoardShapeKind.PORTAL_ISLANDS) {
            spec = ShapeSpec(
                BoardShapeKind.PORTAL_ISLANDS, 8, 8, BoardMasks.portalIslands(8, 8),
                mapOf(coordKey(7, 1) to GridCoord(0, 6), coordKey(7, 2) to GridCoord(0, 5))
            )
        }

        val (shapeKind, rows, cols, cellMask, portals) = spec
        val hasPortals = portals.isNotEmpty()
        val gravPool = listOf(GravityDirection.DOWN, GravityDirection.LEFT, GravityDirection.RIGHT, GravityDirection.UP)
        val gravityDirection = when {
            isTreasureRush || hasPortals || nightmareScenario != null || isBossStage -> GravityDirection.DOWN
            n % 4 == 2 -> gravPool[(n + chapter) % gravPool.size]
            else -> GravityDirection.DOWN
        }

        val chestDropCoords = mutableListOf<String>()
        val initialChestCoords = mutableListOf<String>()
        val chestColumns = mutableSetOf<Int>()
        if (isTreasureRush || nightmareScenario == NightmareScenario.LAVA_ESCAPE) {
            val desiredChests = if (n >= 120) 3 else 2
            for (c in 1 until cols - 1) {
                if (initialChestCoords.size >= desiredChests) break
                if ((0 until rows).all { r -> cellMask[r][c] }) {
                    initialChestCoords.add(coordKey(0, c))
                    chestDropCoords.add(coordKey(rows - 1, c))
                    chestColumns.add(c)
                }
            }
        }

        val validCells = mutableListOf<GridCoord>()
        for (r in 1 until rows - 1) {
            for (c in 1 until cols - 1) {
                if (!cellMask[r][c] || c in chestColumns) continue
                if (portals.containsKey(coordKey(r, c))) continue
                validCells.add(GridCoord(r, c))
            }
        }
        val pickOrder = validCells.sortedBy { (it.row * 31 + it.col * 17 + n * 13) % 97 }

        val initialObstacles = linkedMapOf<String, ObstacleType>()
        val placedCounts = mutableMapOf<ObstacleGoalKind, Int>()
        fun placeObs(obs: ObstacleType, targetCount: Int) {
            var placed = 0
            for (pt in pickOrder) {
                if (placed >= targetCount) break
                val k = coordKey(pt.row, pt.col)
                if (initialObstacles.containsKey(k)) continue
                initialObstacles[k] = obs
                placed++
                obstacleToGoalKind(obs)?.let { gKind ->
                    placedCounts[gKind] = (placedCounts[gKind] ?: 0) + 1
                }
            }
        }

        when {
            nightmareScenario == NightmareScenario.BURNING_CASTLE -> {
                placeObs(ObstacleType.FIRE_CELL, min(8, 4 + chapter / 3))
                placeObs(ObstacleType.CRATE_1, 4)
            }
            nightmareScenario == NightmareScenario.DRAGON_ATTACK -> {
                placeObs(ObstacleType.MONSTER_BLOCKER, min(7, 4 + chapter / 3))
                placeObs(ObstacleType.FIRE_CELL, 3)
            }
            nightmareScenario == NightmareScenario.RISING_WATER -> {
                placeObs(ObstacleType.WATER_CELL, min(8, 5 + chapter / 3))
                placeObs(ObstacleType.MAGICAL_SEAL, 3)
            }
            nightmareScenario == NightmareScenario.COLLAPSING_TOWER -> {
                placeObs(ObstacleType.STONE_BARRIER, 4)
                placeObs(ObstacleType.ROYAL_LOCK, 4)
            }
            nightmareScenario == NightmareScenario.POISONOUS_TRAP -> {
                placeObs(ObstacleType.MOVING_HAZARD, min(6, 3 + chapter / 3))
                placeObs(ObstacleType.CRATE_2, 4)
            }
            nightmareScenario == NightmareScenario.FROZEN_PRISON -> {
                placeObs(ObstacleType.ICE, 8)
                placeObs(ObstacleType.ROYAL_LOCK, 4)
            }
            nightmareScenario == NightmareScenario.FALLING_STONES -> {
                placeObs(ObstacleType.STONE_BARRIER, 4)
                placeObs(ObstacleType.MONSTER_BLOCKER, 4)
            }
            isBossStage -> {
                placeObs(ObstacleType.MONSTER_BLOCKER, 4)
                placeObs(ObstacleType.CRATE_2, 4)
                placeObs(ObstacleType.ICE, 6)
                placeObs(ObstacleType.STONE_BARRIER, 2)
            }
            isTreasureRush -> {
                placeObs(ObstacleType.ICE, 4)
                placeObs(ObstacleType.CRATE_1, 4)
            }
            archetype == 0 -> Unit // مرحلة جمع قطع فقط: لوحة مفتوحة بلا عوائق
            else -> {
                val theme = n % 7
                val primaryQty = min(10, 4 + n / 35)
                val secondaryQty = min(6, 2 + n / 50)
                fun themePlace(t: Int, primary: Int, secondary: Int) {
                    when (t) {
                        0 -> { placeObs(ObstacleType.ICE, primary); placeObs(ObstacleType.MAGICAL_SEAL, secondary) }
                        1 -> { placeObs(ObstacleType.CRATE_2, primary); placeObs(ObstacleType.ROYAL_LOCK, secondary) }
                        2 -> { placeObs(ObstacleType.MONSTER_BLOCKER, min(6, primary)); placeObs(ObstacleType.ICE, secondary) }
                        3 -> { placeObs(ObstacleType.ROYAL_LOCK, primary); placeObs(ObstacleType.CRATE_1, secondary) }
                        4 -> { placeObs(ObstacleType.MAGICAL_SEAL, min(6, primary)); placeObs(ObstacleType.MOVING_HAZARD, 2) }
                        5 -> { placeObs(ObstacleType.STONE_BARRIER, min(4, secondary)); placeObs(ObstacleType.ICE, primary) }
                        else -> { placeObs(ObstacleType.WATER_CELL, min(6, primary)); placeObs(ObstacleType.CRATE_2, secondary) }
                    }
                }
                when (archetype) {
                    1 -> themePlace(theme, primaryQty + 2, 0)                       // عوائق كثيفة من نوع واحد
                    3 -> themePlace(theme, max(3, primaryQty - 2), 0)               // عائق خفيف + جمع قطع
                    4 -> { themePlace(theme, max(3, primaryQty - 1), max(2, secondaryQty)); themePlace((theme + 3) % 7, 2, 0) } // ثلاثة أنواع
                    else -> themePlace(theme, primaryQty, secondaryQty)
                }
            }
        }

        val goals = mutableListOf<LevelGoal>()
        if (initialChestCoords.isNotEmpty()) {
            goals.add(LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = initialChestCoords.size))
        }
        val orderedKinds = listOf(
            ObstacleGoalKind.MONSTER, ObstacleGoalKind.FIRE, ObstacleGoalKind.WATER, ObstacleGoalKind.STONE,
            ObstacleGoalKind.SEAL, ObstacleGoalKind.LOCK, ObstacleGoalKind.CRATE, ObstacleGoalKind.ICE
        )
        val obstacleGoalCap = when (archetype) { 4 -> 3; 0 -> 0; else -> 2 }
        for (kind in orderedKinds) {
            val count = placedCounts[kind] ?: 0
            if (count > 0 && goals.size < obstacleGoalCap) {
                goals.add(LevelGoal(obstacleKind = kind, targetCount = count))
            }
        }

        val pieceGoalTarget = min(55, 24 + n / 6 + if (isBossStage) 10 else 0)
        val p1 = PieceType.ALL[(n + chapter) % PieceType.ALL.size]
        val p2 = PieceType.ALL[(n + chapter + 1) % PieceType.ALL.size]
        when (archetype) {
            0 -> {
                goals.add(LevelGoal(pieceType = p1, targetCount = pieceGoalTarget))
                goals.add(LevelGoal(pieceType = p2, targetCount = max(18, pieceGoalTarget - 6)))
            }
            1, 4 -> Unit // الهدف عوائق فقط
            else -> {
                goals.add(LevelGoal(pieceType = p1, targetCount = pieceGoalTarget))
                if (goals.size < 2) {
                    goals.add(LevelGoal(pieceType = p2, targetCount = max(18, pieceGoalTarget - 6)))
                }
            }
        }
        if (goals.isEmpty()) goals.add(LevelGoal(pieceType = p1, targetCount = pieceGoalTarget))

        val hasStones = (placedCounts[ObstacleGoalKind.STONE] ?: 0) > 0
        val startingSpecials = when {
            isBossStage -> 3
            n % 5 == 0 -> 2
            hasStones -> 2
            else -> 0
        }
        val baseMoves = when {
            nightmareScenario != null -> 24 + n / 55
            isBossStage -> 30 + n / 60
            else -> 25 + n / 45 + if (hasStones) 2 else 0
        }
        val star1 = 5500 + n * 240
        val star2 = (star1 * 1.48).roundToInt()
        val star3 = (star1 * 1.96).roundToInt()
        val coinReward = when {
            isBossStage -> 600 + n * 7
            isTreasureRush -> 420 + n * 4
            nightmareScenario != null -> 360 + n * 3
            else -> 220 + n * 2
        }

        return LevelDefinition(
            number = n, chapter = chapter, rows = rows, cols = cols,
            shapeKind = shapeKind, cellMask = cellMask, gravityDirection = gravityDirection,
            portals = portals, chestDropCoords = chestDropCoords,
            initialChestCoords = initialChestCoords, initialObstacles = initialObstacles,
            moves = min(36, baseMoves),
            timeLimitSeconds = nightmareScenario?.let { min(150, 110 + (n / 10) * 2) },
            nightmareScenario = nightmareScenario,
            starThresholds = Triple(star1, star2, star3),
            goals = goals, coinReward = coinReward,
            startingSpecials = startingSpecials,
            isTreasureRush = isTreasureRush,
            isBossStage = isBossStage
        )
    }

    private val BASE_CAMPAIGN_LEVELS_1_TO_200: List<LevelDefinition> =
        BASE_LEVELS_1_TO_30 + (31..TOTAL_CAMPAIGN_LEVELS).map(::buildExpandedLevel)

    @Volatile
    var levelCatalog: List<LevelDefinition> = BASE_CAMPAIGN_LEVELS_1_TO_200
        private set

    @Volatile
    var nightmareLevels: List<LevelDefinition> = BASE_CAMPAIGN_LEVELS_1_TO_200.filter(::isNightmareLevel)
        private set

    private val remoteLevelNamesAr = mutableMapOf<Int, String>()
    private val remoteLevelNamesEn = mutableMapOf<Int, String>()
    private val remoteChapterMeta = mutableMapOf<Int, RemoteChapterMeta>()
    private val localCustomSpecs = linkedMapOf<Int, EditableLevelSpec>()
    private val lastOtaSpecs = mutableListOf<RemoteLevelSpec>()
    private val lastOtaEditableSpecs = mutableListOf<EditableLevelSpec>()

    @Volatile
    var customLevelNumbers: Set<Int> = emptySet()
        private set

    fun maskForShape(shape: BoardShapeKind, rows: Int, cols: Int): List<List<Boolean>> =
        when (shape) {
            BoardShapeKind.DIAMOND -> BoardMasks.diamond(min(rows, cols))
            BoardShapeKind.CROSS -> BoardMasks.cross(min(rows, cols), 3)
            BoardShapeKind.L_SHAPE -> BoardMasks.lShape(rows, cols, 2, 2)
            BoardShapeKind.T_SHAPE -> BoardMasks.tShape(rows, cols, 3, max(3, cols / 2))
            BoardShapeKind.PORTAL_ISLANDS -> BoardMasks.portalIslands(rows, cols)
            BoardShapeKind.CITADEL_HOLED -> BoardMasks.holedCitadel(
                rows, cols, listOf(GridCoord(rows / 2, cols / 2), GridCoord(rows / 2 - 1, cols / 2 - 1))
            )
            BoardShapeKind.TWIN_CHAMBERS -> BoardMasks.twinChambers(rows, cols)
            BoardShapeKind.ROYAL_CROWN -> BoardMasks.royalCrown(rows, cols)
            BoardShapeKind.OCTAGON_BASTION -> BoardMasks.octagonBastion(rows, cols)
            else -> BoardMasks.fullRect(rows, cols)
        }

    fun compileRemoteLevel(spec: RemoteLevelSpec): LevelDefinition {
        val n = max(1, spec.number)
        val rows = (spec.rows ?: 9).coerceIn(6, 9)
        val cols = (spec.cols ?: 9).coerceIn(6, 9)
        val shapeKind = spec.shapeKind ?: BoardShapeKind.RECTANGLE
        val cellMask = maskForShape(shapeKind, rows, cols)
        val actualRows = cellMask.size
        val actualCols = cellMask.firstOrNull()?.size ?: cols
        val gravityDirection = spec.gravityDirection ?: GravityDirection.DOWN
        val nightmareScenario = spec.nightmareScenario
        val isTreasureRush = spec.isTreasureRush == true
        val isBossStage = spec.isBossStage == true

        val portals = linkedMapOf<String, GridCoord>()
        if (shapeKind == BoardShapeKind.PORTAL_ISLANDS) {
            portals[coordKey(actualRows - 1, 1)] = GridCoord(0, max(1, actualCols - 2))
            portals[coordKey(actualRows - 1, 2)] = GridCoord(0, max(1, actualCols - 3))
        } else if (shapeKind == BoardShapeKind.TWIN_CHAMBERS) {
            portals[coordKey(actualRows - 1, 1)] = GridCoord(0, actualCols - 2)
        }

        val chestDropCoords = mutableListOf<String>()
        val initialChestCoords = mutableListOf<String>()
        val chestColumns = mutableSetOf<Int>()
        val wantsChests = isTreasureRush ||
            nightmareScenario == NightmareScenario.LAVA_ESCAPE ||
            spec.obstaclePreset == RemoteObstaclePreset.WATER_AND_CHESTS ||
            spec.goals?.any { it.obstacleKind == ObstacleGoalKind.CHEST } == true

        if (wantsChests) {
            for (c in 1 until actualCols - 1) {
                if (initialChestCoords.size >= 2) break
                if ((0 until actualRows).all { r -> cellMask[r][c] }) {
                    initialChestCoords.add(coordKey(0, c))
                    chestDropCoords.add(coordKey(actualRows - 1, c))
                    chestColumns.add(c)
                }
            }
        }

        val validCells = mutableListOf<GridCoord>()
        for (r in 1 until actualRows - 1) {
            for (c in 1 until actualCols - 1) {
                if (!cellMask[r][c] || c in chestColumns) continue
                if (portals.containsKey(coordKey(r, c))) continue
                validCells.add(GridCoord(r, c))
            }
        }
        val sortedCells = validCells.sortedBy { (it.row * 29 + it.col * 19 + n * 11) % 89 }

        val initialObstacles = linkedMapOf<String, ObstacleType>()
        val placedCounts = mutableMapOf<ObstacleGoalKind, Int>()
        val obsQuota = (spec.obstacleCount ?: 10).coerceIn(0, 20)
        fun place(obs: ObstacleType, count: Int) {
            var added = 0
            for (pt in sortedCells) {
                if (added >= count) break
                val k = coordKey(pt.row, pt.col)
                if (initialObstacles.containsKey(k)) continue
                initialObstacles[k] = obs
                added++
                obstacleToGoalKind(obs)?.let { gk ->
                    placedCounts[gk] = (placedCounts[gk] ?: 0) + 1
                }
            }
        }

        val preset = spec.obstaclePreset ?: RemoteObstaclePreset.ICE_AND_LOCKS
        val half = max(2, ceil(obsQuota / 2.0).toInt())
        val other = max(2, obsQuota - half)
        when (preset) {
            RemoteObstaclePreset.ICE -> place(ObstacleType.ICE, obsQuota)
            RemoteObstaclePreset.CRATES -> place(ObstacleType.CRATE_2, obsQuota)
            RemoteObstaclePreset.LOCKS -> place(ObstacleType.ROYAL_LOCK, obsQuota)
            RemoteObstaclePreset.ICE_AND_LOCKS -> {
                place(ObstacleType.ICE, half); place(ObstacleType.ROYAL_LOCK, other)
            }
            RemoteObstaclePreset.STONES_AND_SEALS -> {
                place(ObstacleType.STONE_BARRIER, min(6, half)); place(ObstacleType.MAGICAL_SEAL, other)
            }
            RemoteObstaclePreset.MONSTERS_AND_FIRE -> {
                place(ObstacleType.MONSTER_BLOCKER, min(5, half)); place(ObstacleType.FIRE_CELL, min(6, other))
            }
            RemoteObstaclePreset.WATER_AND_CHESTS -> {
                place(ObstacleType.WATER_CELL, min(8, half)); place(ObstacleType.CRATE_1, other)
            }
            RemoteObstaclePreset.HAZARD_GAUNTLET -> {
                place(ObstacleType.MOVING_HAZARD, min(5, half)); place(ObstacleType.CRATE_2, other)
            }
            RemoteObstaclePreset.NONE -> Unit
        }

        val goals: List<LevelGoal> = if (spec.goals.isNullOrEmpty()) {
            buildList {
                if (initialChestCoords.isNotEmpty()) {
                    add(LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = initialChestCoords.size))
                }
                val firstObs = placedCounts.keys.firstOrNull()
                if (firstObs != null && (placedCounts[firstObs] ?: 0) > 0) {
                    add(LevelGoal(obstacleKind = firstObs, targetCount = placedCounts[firstObs] ?: 4))
                }
                add(LevelGoal(pieceType = PieceType.ALL[n % PieceType.ALL.size], targetCount = 36))
            }
        } else {
            val usedPieceTypes = spec.goals.mapNotNull { it.pieceType }.filter { it in PieceType.ALL }.toMutableSet()
            val fixed = spec.goals.mapNotNull { g ->
                when {
                    // هدف نوع قطعة غير فعّال في اللعب (مثل MAGIC_POTION) مستحيل: نحوّله لنوع فعّال غير مكرر.
                    g.pieceType != null && g.pieceType !in PieceType.ALL -> {
                        val replacement = PieceType.ALL.firstOrNull { it !in usedPieceTypes }
                            ?: PieceType.ALL[n % PieceType.ALL.size]
                        usedPieceTypes.add(replacement)
                        g.copy(pieceType = replacement)
                    }
                    g.obstacleKind != null && g.obstacleKind != ObstacleGoalKind.SCORE && g.obstacleKind != ObstacleGoalKind.CHEST -> {
                        val available = placedCounts[g.obstacleKind] ?: 0
                        // عائق غير موجود على اللوحة => الهدف مستحيل فيُحذف.
                        if (available <= 0) null
                        else if (g.targetCount > available) g.copy(targetCount = available) else g
                    }
                    g.obstacleKind == ObstacleGoalKind.CHEST -> {
                        if (initialChestCoords.isEmpty()) null
                        else g.copy(targetCount = min(g.targetCount, initialChestCoords.size))
                    }
                    else -> g
                }
            }
            fixed.ifEmpty {
                listOf(LevelGoal(pieceType = PieceType.ALL[n % PieceType.ALL.size], targetCount = 36))
            }
        }

        val s1 = spec.starThresholds?.getOrNull(0) ?: (6500 + n * 220)
        val s2 = spec.starThresholds?.getOrNull(1) ?: (s1 * 1.48).roundToInt()
        val s3 = spec.starThresholds?.getOrNull(2) ?: (s1 * 1.95).roundToInt()

        return LevelDefinition(
            number = n,
            chapter = max(1, spec.chapter),
            rows = actualRows, cols = actualCols,
            shapeKind = shapeKind, cellMask = cellMask, gravityDirection = gravityDirection,
            portals = portals, chestDropCoords = chestDropCoords,
            initialChestCoords = initialChestCoords, initialObstacles = initialObstacles,
            moves = (spec.moves ?: 28).coerceIn(12, 50),
            timeLimitSeconds = spec.timeLimitSeconds ?: if (nightmareScenario != null) 125 else null,
            nightmareScenario = nightmareScenario,
            starThresholds = Triple(s1, s2, s3),
            goals = goals,
            coinReward = spec.coinReward ?: 500,
            startingSpecials = spec.startingSpecials ?: 0,
            isTreasureRush = isTreasureRush,
            isBossStage = isBossStage
        )
    }

    @Synchronized
    fun setDynamicOtaOverlay(
        remoteSpecs: List<RemoteLevelSpec>,
        remoteChapters: List<RemoteChapterMeta>,
        remoteEditableSpecs: List<EditableLevelSpec> = emptyList()
    ) {
        lastOtaSpecs.clear()
        lastOtaSpecs.addAll(remoteSpecs)
        lastOtaEditableSpecs.clear()
        lastOtaEditableSpecs.addAll(remoteEditableSpecs)
        remoteChapterMeta.clear()
        remoteChapters.forEach { remoteChapterMeta[it.chapter] = it }
        rebuildCatalogLocked()
    }

    @Synchronized
    fun setLocalCustomLevelsOverlay(customSpecs: List<EditableLevelSpec>) {
        localCustomSpecs.clear()
        customSpecs.forEach { localCustomSpecs[it.number] = it }
        customLevelNumbers = localCustomSpecs.keys.toSet()
        rebuildCatalogLocked()
    }

    private fun rebuildCatalogLocked() {
        remoteLevelNamesAr.clear()
        remoteLevelNamesEn.clear()

        val merged = linkedMapOf<Int, LevelDefinition>()
        BASE_CAMPAIGN_LEVELS_1_TO_200.forEach { merged[it.number] = it }

        lastOtaSpecs.forEach { spec ->
            val compiled = compileRemoteLevel(spec)
            merged[compiled.number] = compiled
            spec.nameAr?.takeIf { it.isNotBlank() }?.let { remoteLevelNamesAr[compiled.number] = it }
            spec.nameEn?.takeIf { it.isNotBlank() }?.let { remoteLevelNamesEn[compiled.number] = it }
        }

        lastOtaEditableSpecs.forEach { spec ->
            val compiled = LevelValidator.toLevelDefinition(spec)
            merged[compiled.number] = compiled
            spec.nameAr.takeIf { it.isNotBlank() }?.let { remoteLevelNamesAr[compiled.number] = it }
            spec.nameEn.takeIf { it.isNotBlank() }?.let { remoteLevelNamesEn[compiled.number] = it }
        }

        localCustomSpecs.values.forEach { spec ->
            val compiled = LevelValidator.toLevelDefinition(spec)
            merged[compiled.number] = compiled
            spec.nameAr.takeIf { it.isNotBlank() }?.let { remoteLevelNamesAr[compiled.number] = it }
            spec.nameEn.takeIf { it.isNotBlank() }?.let { remoteLevelNamesEn[compiled.number] = it }
        }

        val sorted = merged.values.sortedBy { it.number }
        levelCatalog = sorted
        nightmareLevels = sorted.filter(::isNightmareLevel)
    }

    fun getTotalChaptersCount(): Int {
        val maxInLevels = levelCatalog.maxOfOrNull { it.chapter } ?: TOTAL_CHAPTERS
        val maxRemote = remoteChapterMeta.keys.maxOrNull() ?: TOTAL_CHAPTERS
        return maxOf(TOTAL_CHAPTERS, maxInLevels, maxRemote)
    }

    fun getRemoteLevelCustomName(levelNumber: Int, lang: GameLanguage): String? =
        if (lang == GameLanguage.AR) remoteLevelNamesAr[levelNumber] else remoteLevelNamesEn[levelNumber]

    fun getRemoteChapterCustomName(chapterNumber: Int, lang: GameLanguage): String? =
        remoteChapterMeta[chapterNumber]?.let { if (lang == GameLanguage.AR) it.nameAr else it.nameEn }

    fun dynamicChapterForLevel(levelNumber: Int): Int =
        levelCatalog.firstOrNull { it.number == levelNumber }?.chapter ?: chapterForLevel(levelNumber)

    fun levelByNumber(number: Int): LevelDefinition =
        levelCatalog.firstOrNull { it.number == number } ?: levelCatalog.first()

    fun isNightmareLevel(level: LevelDefinition): Boolean = level.nightmareScenario != null
}
