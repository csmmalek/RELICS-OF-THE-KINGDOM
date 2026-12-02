package com.example.data

import com.example.model.LevelDefinition
import com.example.model.LevelGoal
import com.example.model.PieceType

object LevelCatalog {

    val levels: List<LevelDefinition> = listOf(
        LevelDefinition(
            number = 1,
            moves = 20,
            starThresholds = Triple(900, 1600, 2400),
            goals = listOf(
                LevelGoal(PieceType.ROYAL_SHIELD, 12),
                LevelGoal(PieceType.GOLDEN_CROWN, 12)
            ),
            coinReward = 60
        ),
        LevelDefinition(
            number = 2,
            moves = 22,
            starThresholds = Triple(1200, 2100, 3100),
            goals = listOf(
                LevelGoal(PieceType.MAGIC_POTION, 14),
                LevelGoal(PieceType.ROYAL_BANNER, 14)
            ),
            coinReward = 75
        ),
        LevelDefinition(
            number = 3,
            moves = 22,
            starThresholds = Triple(1500, 2600, 3800),
            goals = listOf(
                LevelGoal(PieceType.GOLDEN_CROWN, 15),
                LevelGoal(PieceType.BATTLE_AXE, 15),
                LevelGoal(PieceType.ENERGY_FLAME, 12)
            ),
            coinReward = 90
        ),
        LevelDefinition(
            number = 4,
            moves = 24,
            starThresholds = Triple(1800, 3100, 4400),
            goals = listOf(
                LevelGoal(PieceType.ROYAL_SHIELD, 18),
                LevelGoal(PieceType.ROYAL_BANNER, 18),
                LevelGoal(PieceType.MAGIC_POTION, 15)
            ),
            coinReward = 105
        ),
        LevelDefinition(
            number = 5,
            moves = 24,
            starThresholds = Triple(2200, 3600, 5100),
            goals = listOf(
                LevelGoal(PieceType.BATTLE_AXE, 22),
                LevelGoal(PieceType.ENERGY_FLAME, 20),
                LevelGoal(PieceType.GOLDEN_CROWN, 18)
            ),
            coinReward = 120
        ),
        LevelDefinition(
            number = 6,
            moves = 25,
            starThresholds = Triple(2500, 4100, 5800),
            goals = listOf(
                LevelGoal(PieceType.MAGIC_POTION, 24),
                LevelGoal(PieceType.ROYAL_SHIELD, 22),
                LevelGoal(PieceType.ENERGY_FLAME, 20)
            ),
            coinReward = 135
        ),
        LevelDefinition(
            number = 7,
            moves = 25,
            starThresholds = Triple(2800, 4600, 6500),
            goals = listOf(
                LevelGoal(PieceType.GOLDEN_CROWN, 25),
                LevelGoal(PieceType.ROYAL_BANNER, 25),
                LevelGoal(PieceType.BATTLE_AXE, 22)
            ),
            coinReward = 150
        ),
        LevelDefinition(
            number = 8,
            moves = 26,
            starThresholds = Triple(3200, 5200, 7200),
            goals = listOf(
                LevelGoal(PieceType.ROYAL_SHIELD, 28),
                LevelGoal(PieceType.BATTLE_AXE, 26),
                LevelGoal(PieceType.MAGIC_POTION, 26)
            ),
            coinReward = 175
        ),
        LevelDefinition(
            number = 9,
            moves = 26,
            starThresholds = Triple(3600, 5800, 8000),
            goals = listOf(
                LevelGoal(PieceType.ENERGY_FLAME, 30),
                LevelGoal(PieceType.ROYAL_BANNER, 28),
                LevelGoal(PieceType.GOLDEN_CROWN, 28)
            ),
            coinReward = 200
        ),
        LevelDefinition(
            number = 10,
            moves = 28,
            starThresholds = Triple(4200, 6600, 9200),
            goals = listOf(
                LevelGoal(PieceType.GOLDEN_CROWN, 34),
                LevelGoal(PieceType.ROYAL_SHIELD, 32),
                LevelGoal(PieceType.MAGIC_POTION, 32)
            ),
            coinReward = 260
        )
    )

    fun levelByNumber(number: Int): LevelDefinition =
        levels.find { it.number == number } ?: levels.first()
}
