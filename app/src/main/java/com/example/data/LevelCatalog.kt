package com.example.data

import com.example.model.BoardShapeKind
import com.example.model.GravityDirection
import com.example.model.GridCoord
import com.example.model.LevelDefinition
import com.example.model.LevelGoal
import com.example.model.NightmareScenario
import com.example.model.ObstacleGoalKind
import com.example.model.ObstacleType
import com.example.model.PieceType

object LevelCatalog {

    val levels: List<LevelDefinition> = listOf(
        // 1: Compact 6x6 Rectangle
        LevelDefinition(
            number = 1, chapter = 1, rows = 6, cols = 6,
            shapeKind = BoardShapeKind.RECTANGLE,
            cellMask = BoardMasks.fullRect(6, 6),
            moves = 18,
            starThresholds = Triple(800, 1400, 2100),
            goals = listOf(
                LevelGoal(pieceType = PieceType.ROYAL_SHIELD, targetCount = 12),
                LevelGoal(pieceType = PieceType.GOLDEN_CROWN, targetCount = 12)
            ),
            coinReward = 65
        ),
        // 2: 7x7 Diamond
        LevelDefinition(
            number = 2, chapter = 1, rows = 7, cols = 7,
            shapeKind = BoardShapeKind.DIAMOND,
            cellMask = BoardMasks.diamond(7),
            moves = 20,
            starThresholds = Triple(1100, 1900, 2800),
            goals = listOf(
                LevelGoal(pieceType = PieceType.MAGIC_POTION, targetCount = 14),
                LevelGoal(pieceType = PieceType.ROYAL_BANNER, targetCount = 14)
            ),
            coinReward = 75
        ),
        // 3: 8x6 Tall Vertical with Treasure Chest Drop
        LevelDefinition(
            number = 3, chapter = 1, rows = 8, cols = 6,
            shapeKind = BoardShapeKind.VERTICAL,
            cellMask = BoardMasks.fullRect(8, 6),
            chestDropCoords = setOf(GridCoord(7, 1), GridCoord(7, 4)),
            initialChestCoords = setOf(GridCoord(1, 1), GridCoord(1, 4)),
            moves = 22,
            starThresholds = Triple(1400, 2300, 3400),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = 2),
                LevelGoal(pieceType = PieceType.BATTLE_AXE, targetCount = 15)
            ),
            coinReward = 90
        ),
        // 4: KING'S NIGHTMARE #1 (Burning Castle) — 7x7 Cross
        LevelDefinition(
            number = 4, chapter = 1, rows = 7, cols = 7,
            shapeKind = BoardShapeKind.CROSS,
            cellMask = BoardMasks.cross(7, armThickness = 3),
            initialObstacles = mapOf(
                GridCoord(2, 3) to ObstacleType.FIRE_CELL,
                GridCoord(3, 2) to ObstacleType.FIRE_CELL,
                GridCoord(3, 4) to ObstacleType.FIRE_CELL,
                GridCoord(4, 3) to ObstacleType.FIRE_CELL,
                GridCoord(1, 3) to ObstacleType.CRATE_1,
                GridCoord(5, 3) to ObstacleType.CRATE_1
            ),
            moves = 18,
            timeLimitSeconds = 95,
            nightmareScenario = NightmareScenario.BURNING_CASTLE,
            starThresholds = Triple(1600, 2700, 3900),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.FIRE, targetCount = 4),
                LevelGoal(pieceType = PieceType.ENERGY_FLAME, targetCount = 14)
            ),
            coinReward = 140
        ),
        // 5: 6x8 Horizontal with RIGHT Gravity & Ice Blocks
        LevelDefinition(
            number = 5, chapter = 1, rows = 6, cols = 8,
            shapeKind = BoardShapeKind.HORIZONTAL,
            cellMask = BoardMasks.fullRect(6, 8),
            gravityDirection = GravityDirection.RIGHT,
            initialObstacles = mapOf(
                GridCoord(1, 5) to ObstacleType.ICE, GridCoord(2, 5) to ObstacleType.ICE,
                GridCoord(3, 5) to ObstacleType.ICE, GridCoord(4, 5) to ObstacleType.ICE,
                GridCoord(2, 6) to ObstacleType.ICE, GridCoord(3, 6) to ObstacleType.ICE
            ),
            moves = 22,
            starThresholds = Triple(1800, 3000, 4300),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 6),
                LevelGoal(pieceType = PieceType.ROYAL_SHIELD, targetCount = 16)
            ),
            coinReward = 110
        ),
        // 6: 7x7 L-Shape Bastion with Wooden Crates
        LevelDefinition(
            number = 6, chapter = 1, rows = 7, cols = 7,
            shapeKind = BoardShapeKind.L_SHAPE,
            cellMask = BoardMasks.lShape(7, 7, cutRows = 3, cutCols = 3),
            initialObstacles = mapOf(
                GridCoord(3, 2) to ObstacleType.CRATE_1, GridCoord(3, 3) to ObstacleType.CRATE_1,
                GridCoord(4, 2) to ObstacleType.CRATE_2, GridCoord(4, 4) to ObstacleType.CRATE_1,
                GridCoord(5, 3) to ObstacleType.CRATE_1, GridCoord(5, 4) to ObstacleType.CRATE_2
            ),
            moves = 23,
            starThresholds = Triple(2100, 3400, 4800),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 6),
                LevelGoal(pieceType = PieceType.GOLDEN_CROWN, targetCount = 18)
            ),
            coinReward = 120
        ),
        // 7: 8x7 Portal Islands (Disconnected regions linked by Portals!)
        LevelDefinition(
            number = 7, chapter = 1, rows = 8, cols = 7,
            shapeKind = BoardShapeKind.PORTAL_ISLANDS,
            cellMask = BoardMasks.portalIslands(8, 7),
            portals = mapOf(
                GridCoord(7, 1) to GridCoord(0, 5),
                GridCoord(7, 2) to GridCoord(0, 4)
            ),
            chestDropCoords = setOf(GridCoord(7, 5)),
            initialChestCoords = setOf(GridCoord(1, 1)),
            initialObstacles = mapOf(
                GridCoord(3, 4) to ObstacleType.MAGICAL_SEAL,
                GridCoord(3, 5) to ObstacleType.MAGICAL_SEAL,
                GridCoord(4, 4) to ObstacleType.MAGICAL_SEAL,
                GridCoord(4, 5) to ObstacleType.MAGICAL_SEAL
            ),
            moves = 24,
            starThresholds = Triple(2400, 3900, 5400),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = 1),
                LevelGoal(obstacleKind = ObstacleGoalKind.SEAL, targetCount = 4),
                LevelGoal(pieceType = PieceType.MAGIC_POTION, targetCount = 16)
            ),
            coinReward = 135
        ),
        // 8: 7x7 T-Shape with UPWARD Gravity & Royal Locks
        LevelDefinition(
            number = 8, chapter = 1, rows = 7, cols = 7,
            shapeKind = BoardShapeKind.T_SHAPE,
            cellMask = BoardMasks.tShape(7, 7, topBarRows = 3, stemWidth = 3),
            gravityDirection = GravityDirection.UP,
            initialObstacles = mapOf(
                GridCoord(1, 1) to ObstacleType.ROYAL_LOCK, GridCoord(1, 5) to ObstacleType.ROYAL_LOCK,
                GridCoord(1, 3) to ObstacleType.ROYAL_LOCK, GridCoord(2, 3) to ObstacleType.ROYAL_LOCK,
                GridCoord(4, 3) to ObstacleType.ICE, GridCoord(5, 3) to ObstacleType.ICE
            ),
            moves = 24,
            starThresholds = Triple(2600, 4200, 5900),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.LOCK, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.SCORE, targetCount = 2600)
            ),
            coinReward = 145
        ),
        // 9: KING'S NIGHTMARE #2 (Rising Water) — 8x7 Irregular Hourglass
        LevelDefinition(
            number = 9, chapter = 1, rows = 8, cols = 7,
            shapeKind = BoardShapeKind.IRREGULAR,
            cellMask = BoardMasks.hourglass(8, 7),
            initialObstacles = mapOf(
                GridCoord(5, 2) to ObstacleType.WATER_CELL, GridCoord(5, 3) to ObstacleType.WATER_CELL,
                GridCoord(5, 4) to ObstacleType.WATER_CELL, GridCoord(6, 2) to ObstacleType.WATER_CELL,
                GridCoord(6, 4) to ObstacleType.WATER_CELL, GridCoord(3, 2) to ObstacleType.CRATE_1,
                GridCoord(3, 4) to ObstacleType.CRATE_1, GridCoord(4, 3) to ObstacleType.MAGICAL_SEAL
            ),
            moves = 20,
            timeLimitSeconds = 100,
            nightmareScenario = NightmareScenario.RISING_WATER,
            starThresholds = Triple(2800, 4500, 6200),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.WATER, targetCount = 5),
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 2)
            ),
            coinReward = 175
        ),
        // 10: 8x8 Citadel with Center Void Holes + Monster Blockers + Stone Barriers
        LevelDefinition(
            number = 10, chapter = 1, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.CITADEL_HOLED,
            cellMask = BoardMasks.holedCitadel(
                8, 8,
                setOf(GridCoord(3, 3), GridCoord(3, 4), GridCoord(4, 3), GridCoord(4, 4))
            ),
            initialObstacles = mapOf(
                GridCoord(2, 3) to ObstacleType.MONSTER_BLOCKER, GridCoord(2, 4) to ObstacleType.MONSTER_BLOCKER,
                GridCoord(5, 3) to ObstacleType.MONSTER_BLOCKER, GridCoord(5, 4) to ObstacleType.MONSTER_BLOCKER,
                GridCoord(3, 2) to ObstacleType.STONE_BARRIER, GridCoord(4, 5) to ObstacleType.STONE_BARRIER
            ),
            moves = 25,
            starThresholds = Triple(3200, 5100, 7200),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.MONSTER, targetCount = 4),
                LevelGoal(pieceType = PieceType.GOLDEN_CROWN, targetCount = 22)
            ),
            coinReward = 190
        ),

        // CHAPTER 2: Arcane Spires (11 - 20) — Distinct shape on every consecutive stage
        LevelDefinition(
            number = 11, chapter = 2, rows = 8, cols = 6,
            shapeKind = BoardShapeKind.VERTICAL,
            cellMask = BoardMasks.fullRect(8, 6),
            gravityDirection = GravityDirection.LEFT,
            initialObstacles = mapOf(
                GridCoord(2, 1) to ObstacleType.ICE, GridCoord(3, 1) to ObstacleType.ICE,
                GridCoord(4, 1) to ObstacleType.ICE, GridCoord(5, 1) to ObstacleType.ICE,
                GridCoord(3, 2) to ObstacleType.MAGICAL_SEAL, GridCoord(4, 2) to ObstacleType.MAGICAL_SEAL
            ),
            moves = 23,
            starThresholds = Triple(3300, 5300, 7400),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.SEAL, targetCount = 2),
                LevelGoal(pieceType = PieceType.MAGIC_POTION, targetCount = 20)
            ),
            coinReward = 185
        ),
        LevelDefinition(
            number = 12, chapter = 2, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.DIAMOND,
            cellMask = BoardMasks.diamond(8),
            initialObstacles = mapOf(
                GridCoord(2, 3) to ObstacleType.ROYAL_LOCK, GridCoord(2, 4) to ObstacleType.ROYAL_LOCK,
                GridCoord(5, 3) to ObstacleType.ROYAL_LOCK, GridCoord(5, 4) to ObstacleType.ROYAL_LOCK,
                GridCoord(3, 2) to ObstacleType.CRATE_2, GridCoord(4, 5) to ObstacleType.CRATE_2
            ),
            moves = 24,
            starThresholds = Triple(3500, 5600, 7800),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.LOCK, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 2),
                LevelGoal(pieceType = PieceType.ROYAL_BANNER, targetCount = 22)
            ),
            coinReward = 190
        ),
        LevelDefinition(
            number = 13, chapter = 2, rows = 7, cols = 8,
            shapeKind = BoardShapeKind.PORTAL_ISLANDS,
            cellMask = BoardMasks.portalIslands(7, 8),
            portals = mapOf(GridCoord(6, 1) to GridCoord(0, 6), GridCoord(6, 2) to GridCoord(0, 5)),
            chestDropCoords = setOf(GridCoord(6, 5), GridCoord(6, 6)),
            initialChestCoords = setOf(GridCoord(1, 1), GridCoord(1, 2)),
            initialObstacles = mapOf(
                GridCoord(3, 5) to ObstacleType.CRATE_1, GridCoord(3, 6) to ObstacleType.CRATE_1
            ),
            moves = 25,
            starThresholds = Triple(3700, 5900, 8200),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = 2),
                LevelGoal(pieceType = PieceType.ROYAL_SHIELD, targetCount = 22)
            ),
            coinReward = 200
        ),
        // 14: KING'S NIGHTMARE #3 (Dragon Attack) — 8x8 Cross
        LevelDefinition(
            number = 14, chapter = 2, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.CROSS,
            cellMask = BoardMasks.cross(8, armThickness = 4),
            initialObstacles = mapOf(
                GridCoord(2, 3) to ObstacleType.MONSTER_BLOCKER, GridCoord(2, 4) to ObstacleType.MONSTER_BLOCKER,
                GridCoord(5, 3) to ObstacleType.MONSTER_BLOCKER, GridCoord(5, 4) to ObstacleType.MONSTER_BLOCKER,
                GridCoord(3, 3) to ObstacleType.FIRE_CELL, GridCoord(4, 4) to ObstacleType.FIRE_CELL
            ),
            moves = 22,
            timeLimitSeconds = 105,
            nightmareScenario = NightmareScenario.DRAGON_ATTACK,
            starThresholds = Triple(4000, 6300, 8700),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.MONSTER, targetCount = 4),
                LevelGoal(pieceType = PieceType.ROYAL_SHIELD, targetCount = 18)
            ),
            coinReward = 240
        ),
        LevelDefinition(
            number = 15, chapter = 2, rows = 7, cols = 9,
            shapeKind = BoardShapeKind.HORIZONTAL,
            cellMask = BoardMasks.fullRect(7, 9),
            gravityDirection = GravityDirection.RIGHT,
            initialObstacles = mapOf(
                GridCoord(1, 6) to ObstacleType.ICE, GridCoord(2, 6) to ObstacleType.ICE,
                GridCoord(3, 6) to ObstacleType.ICE, GridCoord(4, 6) to ObstacleType.ICE,
                GridCoord(5, 6) to ObstacleType.ICE, GridCoord(3, 7) to ObstacleType.CRATE_2
            ),
            moves = 25,
            starThresholds = Triple(4200, 6600, 9100),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 5),
                LevelGoal(pieceType = PieceType.BATTLE_AXE, targetCount = 24)
            ),
            coinReward = 210
        ),
        LevelDefinition(
            number = 16, chapter = 2, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.L_SHAPE,
            cellMask = BoardMasks.lShape(8, 8, cutRows = 3, cutCols = 3),
            initialObstacles = mapOf(
                GridCoord(3, 2) to ObstacleType.MAGICAL_SEAL, GridCoord(3, 3) to ObstacleType.MAGICAL_SEAL,
                GridCoord(4, 3) to ObstacleType.MAGICAL_SEAL, GridCoord(5, 4) to ObstacleType.MAGICAL_SEAL,
                GridCoord(6, 4) to ObstacleType.CRATE_2, GridCoord(6, 5) to ObstacleType.CRATE_2
            ),
            moves = 25,
            starThresholds = Triple(4400, 6900, 9500),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.SEAL, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 2),
                LevelGoal(pieceType = PieceType.ENERGY_FLAME, targetCount = 22)
            ),
            coinReward = 220
        ),
        LevelDefinition(
            number = 17, chapter = 2, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.T_SHAPE,
            cellMask = BoardMasks.tShape(8, 8, topBarRows = 3, stemWidth = 4),
            gravityDirection = GravityDirection.UP,
            initialObstacles = mapOf(
                GridCoord(1, 2) to ObstacleType.ROYAL_LOCK, GridCoord(1, 5) to ObstacleType.ROYAL_LOCK,
                GridCoord(2, 3) to ObstacleType.ROYAL_LOCK, GridCoord(2, 4) to ObstacleType.ROYAL_LOCK,
                GridCoord(5, 3) to ObstacleType.ICE, GridCoord(5, 4) to ObstacleType.ICE
            ),
            moves = 25,
            starThresholds = Triple(4600, 7200, 9900),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.LOCK, targetCount = 4),
                LevelGoal(pieceType = PieceType.ROYAL_BANNER, targetCount = 26)
            ),
            coinReward = 225
        ),
        // 18: KING'S NIGHTMARE #4 (Collapsing Tower) — 8x7 Irregular Hourglass
        LevelDefinition(
            number = 18, chapter = 2, rows = 8, cols = 7,
            shapeKind = BoardShapeKind.IRREGULAR,
            cellMask = BoardMasks.hourglass(8, 7),
            initialObstacles = mapOf(
                GridCoord(2, 2) to ObstacleType.STONE_BARRIER, GridCoord(2, 4) to ObstacleType.STONE_BARRIER,
                GridCoord(5, 2) to ObstacleType.STONE_BARRIER, GridCoord(5, 4) to ObstacleType.STONE_BARRIER,
                GridCoord(3, 3) to ObstacleType.ROYAL_LOCK, GridCoord(4, 3) to ObstacleType.ROYAL_LOCK
            ),
            moves = 22,
            timeLimitSeconds = 110,
            nightmareScenario = NightmareScenario.COLLAPSING_TOWER,
            starThresholds = Triple(4800, 7500, 10200),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.STONE, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.LOCK, targetCount = 2)
            ),
            coinReward = 260
        ),
        LevelDefinition(
            number = 19, chapter = 2, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.CITADEL_HOLED,
            cellMask = BoardMasks.holedCitadel(8, 8, setOf(GridCoord(2, 2), GridCoord(2, 5), GridCoord(5, 2), GridCoord(5, 5))),
            initialObstacles = mapOf(
                GridCoord(3, 3) to ObstacleType.CRATE_2, GridCoord(3, 4) to ObstacleType.CRATE_2,
                GridCoord(4, 3) to ObstacleType.CRATE_2, GridCoord(4, 4) to ObstacleType.CRATE_2,
                GridCoord(1, 3) to ObstacleType.ICE, GridCoord(1, 4) to ObstacleType.ICE,
                GridCoord(6, 3) to ObstacleType.ICE, GridCoord(6, 4) to ObstacleType.ICE
            ),
            moves = 26,
            starThresholds = Triple(5100, 7900, 10700),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 4),
                LevelGoal(pieceType = PieceType.GOLDEN_CROWN, targetCount = 26)
            ),
            coinReward = 235
        ),
        LevelDefinition(
            number = 20, chapter = 2, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.RECTANGLE,
            cellMask = BoardMasks.fullRect(8, 8),
            chestDropCoords = setOf(GridCoord(7, 2), GridCoord(7, 5)),
            initialChestCoords = setOf(GridCoord(0, 2), GridCoord(0, 5)),
            initialObstacles = mapOf(
                GridCoord(3, 2) to ObstacleType.MONSTER_BLOCKER, GridCoord(3, 5) to ObstacleType.MONSTER_BLOCKER,
                GridCoord(4, 2) to ObstacleType.CRATE_2, GridCoord(4, 5) to ObstacleType.CRATE_2,
                GridCoord(5, 3) to ObstacleType.ROYAL_LOCK, GridCoord(5, 4) to ObstacleType.ROYAL_LOCK
            ),
            moves = 27,
            starThresholds = Triple(5400, 8400, 11400),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = 2),
                LevelGoal(obstacleKind = ObstacleGoalKind.MONSTER, targetCount = 2),
                LevelGoal(pieceType = PieceType.MAGIC_POTION, targetCount = 24)
            ),
            coinReward = 265
        ),

        // CHAPTER 3: Sunspire Throne (21 - 30)
        LevelDefinition(
            number = 21, chapter = 3, rows = 9, cols = 7,
            shapeKind = BoardShapeKind.VERTICAL,
            cellMask = BoardMasks.fullRect(9, 7),
            initialObstacles = mapOf(
                GridCoord(2, 2) to ObstacleType.ICE, GridCoord(2, 4) to ObstacleType.ICE,
                GridCoord(4, 1) to ObstacleType.ICE, GridCoord(4, 5) to ObstacleType.ICE,
                GridCoord(6, 2) to ObstacleType.ICE, GridCoord(6, 4) to ObstacleType.ICE,
                GridCoord(4, 3) to ObstacleType.MAGICAL_SEAL
            ),
            moves = 26,
            starThresholds = Triple(5600, 8700, 11800),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 6),
                LevelGoal(pieceType = PieceType.ENERGY_FLAME, targetCount = 28)
            ),
            coinReward = 265
        ),
        // 22: KING'S NIGHTMARE #5 (Poisonous Trap) — 8x8 Diamond
        LevelDefinition(
            number = 22, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.DIAMOND,
            cellMask = BoardMasks.diamond(8),
            initialObstacles = mapOf(
                GridCoord(3, 3) to ObstacleType.MOVING_HAZARD, GridCoord(4, 4) to ObstacleType.MOVING_HAZARD,
                GridCoord(2, 3) to ObstacleType.MOVING_HAZARD, GridCoord(5, 4) to ObstacleType.MOVING_HAZARD,
                GridCoord(3, 4) to ObstacleType.CRATE_1, GridCoord(4, 3) to ObstacleType.CRATE_1
            ),
            moves = 22,
            timeLimitSeconds = 100,
            nightmareScenario = NightmareScenario.POISONOUS_TRAP,
            starThresholds = Triple(5800, 9000, 12200),
            goals = listOf(
                LevelGoal(pieceType = PieceType.MAGIC_POTION, targetCount = 22),
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 2)
            ),
            coinReward = 290
        ),
        LevelDefinition(
            number = 23, chapter = 3, rows = 7, cols = 9,
            shapeKind = BoardShapeKind.HORIZONTAL,
            cellMask = BoardMasks.fullRect(7, 9),
            gravityDirection = GravityDirection.LEFT,
            initialObstacles = mapOf(
                GridCoord(2, 1) to ObstacleType.ICE, GridCoord(3, 1) to ObstacleType.ICE,
                GridCoord(4, 1) to ObstacleType.ICE, GridCoord(2, 2) to ObstacleType.CRATE_2,
                GridCoord(3, 2) to ObstacleType.CRATE_2, GridCoord(4, 2) to ObstacleType.CRATE_2
            ),
            moves = 26,
            starThresholds = Triple(6100, 9400, 12800),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 3),
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 3),
                LevelGoal(pieceType = PieceType.ROYAL_SHIELD, targetCount = 28)
            ),
            coinReward = 280
        ),
        LevelDefinition(
            number = 24, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.T_SHAPE,
            cellMask = BoardMasks.tShape(8, 8, topBarRows = 3, stemWidth = 4),
            initialObstacles = mapOf(
                GridCoord(1, 1) to ObstacleType.ROYAL_LOCK, GridCoord(1, 6) to ObstacleType.ROYAL_LOCK,
                GridCoord(2, 2) to ObstacleType.ROYAL_LOCK, GridCoord(2, 5) to ObstacleType.ROYAL_LOCK,
                GridCoord(4, 3) to ObstacleType.MAGICAL_SEAL, GridCoord(4, 4) to ObstacleType.MAGICAL_SEAL
            ),
            moves = 27,
            starThresholds = Triple(6300, 9700, 13200),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.LOCK, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.SEAL, targetCount = 2),
                LevelGoal(pieceType = PieceType.GOLDEN_CROWN, targetCount = 30)
            ),
            coinReward = 290
        ),
        // 25: KING'S NIGHTMARE #6 (Lava Escape) — 8x8 Portal Islands with Chest Drop
        LevelDefinition(
            number = 25, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.PORTAL_ISLANDS,
            cellMask = BoardMasks.portalIslands(8, 8),
            portals = mapOf(GridCoord(7, 1) to GridCoord(0, 6), GridCoord(7, 2) to GridCoord(0, 5)),
            chestDropCoords = setOf(GridCoord(7, 5), GridCoord(7, 6)),
            initialChestCoords = setOf(GridCoord(1, 1), GridCoord(1, 2)),
            initialObstacles = mapOf(
                GridCoord(5, 1) to ObstacleType.FIRE_CELL, GridCoord(5, 2) to ObstacleType.FIRE_CELL,
                GridCoord(4, 5) to ObstacleType.CRATE_1, GridCoord(4, 6) to ObstacleType.CRATE_1
            ),
            moves = 24,
            timeLimitSeconds = 115,
            nightmareScenario = NightmareScenario.LAVA_ESCAPE,
            starThresholds = Triple(6600, 10200, 13800),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CHEST, targetCount = 2),
                LevelGoal(obstacleKind = ObstacleGoalKind.FIRE, targetCount = 2)
            ),
            coinReward = 320
        ),
        LevelDefinition(
            number = 26, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.L_SHAPE,
            cellMask = BoardMasks.lShape(8, 8, cutRows = 3, cutCols = 3),
            initialObstacles = mapOf(
                GridCoord(4, 2) to ObstacleType.CRATE_2, GridCoord(4, 3) to ObstacleType.CRATE_2,
                GridCoord(5, 2) to ObstacleType.CRATE_2, GridCoord(5, 3) to ObstacleType.CRATE_2,
                GridCoord(6, 4) to ObstacleType.MONSTER_BLOCKER, GridCoord(6, 5) to ObstacleType.MONSTER_BLOCKER
            ),
            moves = 27,
            starThresholds = Triple(6900, 10600, 14400),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.MONSTER, targetCount = 2),
                LevelGoal(pieceType = PieceType.BATTLE_AXE, targetCount = 30)
            ),
            coinReward = 305
        ),
        LevelDefinition(
            number = 27, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.CITADEL_HOLED,
            cellMask = BoardMasks.holedCitadel(8, 8, setOf(GridCoord(3, 3), GridCoord(3, 4), GridCoord(4, 3), GridCoord(4, 4))),
            gravityDirection = GravityDirection.RIGHT,
            initialObstacles = mapOf(
                GridCoord(2, 5) to ObstacleType.MAGICAL_SEAL, GridCoord(5, 5) to ObstacleType.MAGICAL_SEAL,
                GridCoord(3, 6) to ObstacleType.ICE, GridCoord(4, 6) to ObstacleType.ICE,
                GridCoord(1, 5) to ObstacleType.ROYAL_LOCK, GridCoord(6, 5) to ObstacleType.ROYAL_LOCK
            ),
            moves = 28,
            starThresholds = Triple(7200, 11000, 14900),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.SEAL, targetCount = 2),
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 2),
                LevelGoal(pieceType = PieceType.ROYAL_BANNER, targetCount = 32)
            ),
            coinReward = 320
        ),
        // 28: KING'S NIGHTMARE #7 (Frozen Prison) — 8x8 Cross
        LevelDefinition(
            number = 28, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.CROSS,
            cellMask = BoardMasks.cross(8, armThickness = 4),
            initialObstacles = mapOf(
                GridCoord(2, 3) to ObstacleType.ICE, GridCoord(2, 4) to ObstacleType.ICE,
                GridCoord(3, 2) to ObstacleType.ICE, GridCoord(4, 2) to ObstacleType.ICE,
                GridCoord(3, 5) to ObstacleType.ICE, GridCoord(4, 5) to ObstacleType.ICE,
                GridCoord(5, 3) to ObstacleType.ICE, GridCoord(5, 4) to ObstacleType.ICE,
                GridCoord(3, 3) to ObstacleType.ROYAL_LOCK, GridCoord(4, 4) to ObstacleType.ROYAL_LOCK
            ),
            moves = 24,
            timeLimitSeconds = 115,
            nightmareScenario = NightmareScenario.FROZEN_PRISON,
            starThresholds = Triple(7500, 11500, 15500),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.ICE, targetCount = 8),
                LevelGoal(obstacleKind = ObstacleGoalKind.LOCK, targetCount = 2)
            ),
            coinReward = 360
        ),
        LevelDefinition(
            number = 29, chapter = 3, rows = 8, cols = 7,
            shapeKind = BoardShapeKind.IRREGULAR,
            cellMask = BoardMasks.hourglass(8, 7),
            initialObstacles = mapOf(
                GridCoord(2, 2) to ObstacleType.CRATE_2, GridCoord(2, 4) to ObstacleType.CRATE_2,
                GridCoord(5, 2) to ObstacleType.CRATE_2, GridCoord(5, 4) to ObstacleType.CRATE_2,
                GridCoord(3, 3) to ObstacleType.MONSTER_BLOCKER, GridCoord(4, 3) to ObstacleType.MONSTER_BLOCKER
            ),
            moves = 28,
            starThresholds = Triple(7900, 12100, 16300),
            goals = listOf(
                LevelGoal(obstacleKind = ObstacleGoalKind.CRATE, targetCount = 4),
                LevelGoal(obstacleKind = ObstacleGoalKind.MONSTER, targetCount = 2),
                LevelGoal(pieceType = PieceType.GOLDEN_CROWN, targetCount = 34)
            ),
            coinReward = 360
        ),
        // 30: KING'S NIGHTMARE #8 (Falling Stones — Grand Finale!) — 8x8 Citadel
        LevelDefinition(
            number = 30, chapter = 3, rows = 8, cols = 8,
            shapeKind = BoardShapeKind.RECTANGLE,
            cellMask = BoardMasks.fullRect(8, 8),
            initialObstacles = mapOf(
                GridCoord(2, 2) to ObstacleType.STONE_BARRIER, GridCoord(2, 5) to ObstacleType.STONE_BARRIER,
                GridCoord(5, 2) to ObstacleType.STONE_BARRIER, GridCoord(5, 5) to ObstacleType.STONE_BARRIER,
                GridCoord(3, 3) to ObstacleType.CRATE_2, GridCoord(3, 4) to ObstacleType.CRATE_2,
                GridCoord(4, 3) to ObstacleType.MONSTER_BLOCKER, GridCoord(4, 4) to ObstacleType.MONSTER_BLOCKER
            ),
            moves = 28,
            timeLimitSeconds = 125,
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

    fun levelByNumber(number: Int): LevelDefinition =
        levels.find { it.number == number } ?: levels.first()

    val nightmareLevels: List<LevelDefinition>
        get() = levels.filter { it.isNightmare }
}
