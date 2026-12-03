package com.example.model

import com.example.i18n.GameLanguage

enum class PieceType {
    ROYAL_SHIELD,
    GOLDEN_CROWN,
    BATTLE_AXE,
    MAGIC_POTION,
    ROYAL_BANNER,
    ENERGY_FLAME
}

enum class SpecialType {
    NONE,
    LIGHTNING_H,
    LIGHTNING_V,
    SIEGE_BOMB,
    KINGS_SEAL
}

enum class GravityDirection {
    DOWN,
    UP,
    LEFT,
    RIGHT
}

enum class BoardShapeKind {
    RECTANGLE,
    VERTICAL,
    HORIZONTAL,
    DIAMOND,
    OCTAGON,
    L_SHAPE,
    T_SHAPE,
    PORTAL_ISLANDS,
    CITADEL_HOLED,
    IRREGULAR
}

enum class ObstacleType {
    NONE,
    ICE,
    CRATE_1,
    CRATE_2,
    ROYAL_LOCK,
    STONE_BARRIER,
    MAGICAL_SEAL,
    FIRE_CELL,
    WATER_CELL,
    MONSTER_BLOCKER,
    MOVING_HAZARD
}

enum class ObstacleGoalKind {
    ICE,
    CRATE,
    LOCK,
    STONE,
    SEAL,
    MONSTER,
    FIRE,
    WATER,
    CHEST,
    SCORE
}

enum class NightmareScenario(val number: Int) {
    BURNING_CASTLE(1),
    DRAGON_ATTACK(2),
    RISING_WATER(3),
    COLLAPSING_TOWER(4),
    POISONOUS_TRAP(5),
    LAVA_ESCAPE(6),
    FROZEN_PRISON(7),
    FALLING_STONES(8)
}

enum class PowerUpType {
    ROYAL_HAMMER,
    SIEGE_BOMB,
    LIGHTNING_SWORD,
    KINGS_SEAL
}

enum class GraphicsQuality {
    LOW,
    MEDIUM,
    HIGH
}

data class GridCoord(val row: Int, val col: Int)

data class HintPair(val a: GridCoord, val b: GridCoord)

data class BoardPiece(
    val id: Long,
    val type: PieceType,
    val special: SpecialType = SpecialType.NONE,
    val isChest: Boolean = false
)

data class LevelGoal(
    val pieceType: PieceType? = null,
    val obstacleKind: ObstacleGoalKind? = null,
    val targetCount: Int
)

data class LevelDefinition(
    val number: Int,
    val chapter: Int,
    val rows: Int,
    val cols: Int,
    val shapeKind: BoardShapeKind,
    val cellMask: List<List<Boolean>>,
    val gravityDirection: GravityDirection = GravityDirection.DOWN,
    val portals: Map<GridCoord, GridCoord> = emptyMap(),
    val chestDropCoords: Set<GridCoord> = emptySet(),
    val initialChestCoords: Set<GridCoord> = emptySet(),
    val initialObstacles: Map<GridCoord, ObstacleType> = emptyMap(),
    val moves: Int,
    val timeLimitSeconds: Int? = null,
    val nightmareScenario: NightmareScenario? = null,
    val starThresholds: Triple<Int, Int, Int>,
    val goals: List<LevelGoal>,
    val coinReward: Int
) {
    val isNightmare: Boolean
        get() = nightmareScenario != null
}

enum class RelicBuffType {
    EXTRA_MOVES,
    SCORE_BOOST_PERCENT,
    COIN_BOOST_PERCENT,
    STARTING_SPECIAL
}

data class KingdomRelicDefinition(
    val id: String,
    val iconPiece: PieceType,
    val unlockAtLevel: Int,
    val buffType: RelicBuffType,
    val baseValue: Int,
    val restoreCostBase: Int
) {
    fun valueAtLevel(level: Int): Int {
        val safe = level.coerceIn(1, 3)
        return when (buffType) {
            RelicBuffType.EXTRA_MOVES -> baseValue + (safe - 1)
            RelicBuffType.SCORE_BOOST_PERCENT -> baseValue + (safe - 1) * 10
            RelicBuffType.COIN_BOOST_PERCENT -> baseValue + (safe - 1) * 15
            RelicBuffType.STARTING_SPECIAL -> safe
        }
    }

    fun upgradeCost(currentLevel: Int): Int = restoreCostBase * currentLevel
}

enum class QuestKind {
    MATCH_PIECES,
    FORGE_SPECIALS,
    BREAK_OBSTACLES,
    WIN_LEVELS
}

data class QuestDefinition(
    val id: String,
    val kind: QuestKind,
    val target: Int,
    val coinReward: Int,
    val powerUpReward: PowerUpType? = null
)

enum class AchievementKind {
    TOTAL_STARS,
    HIGHEST_LEVEL,
    RELICS_OWNED,
    NIGHTMARES_CLEARED
}

data class AchievementDefinition(
    val id: String,
    val kind: AchievementKind,
    val target: Int,
    val coinReward: Int
)

data class DailyRewardTier(
    val day: Int,
    val coins: Int,
    val powerUp: PowerUpType? = null
)

data class ShopOffer(
    val id: String,
    val powerUp: PowerUpType?,
    val isBundle: Boolean,
    val quantity: Int,
    val coinCost: Int
)

enum class VfxKind {
    SHATTER,
    BOMB_BLAST,
    LIGHTNING_ROW,
    LIGHTNING_COL,
    SEAL_SURGE,
    COMBO_STARS,
    ICE_SHATTER,
    CRATE_BREAK,
    PORTAL_WARP,
    FIRE_EXTINGUISH
}

data class VfxEvent(
    val id: Long,
    val kind: VfxKind,
    val row: Int,
    val col: Int,
    val pieceType: PieceType = PieceType.GOLDEN_CROWN,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class GameSettings(
    val masterVolume: Float = 0.85f,
    val musicVolume: Float = 0.65f,
    val sfxVolume: Float = 0.90f,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val language: GameLanguage = GameLanguage.ARABIC,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH
)

data class PlayerProfile(
    val highestUnlockedLevel: Int = 1,
    val levelStars: Map<Int, Int> = emptyMap(),
    val levelBestScores: Map<Int, Int> = emptyMap(),
    val skippedLevels: Set<Int> = emptySet(),
    val clearedNightmares: Set<NightmareScenario> = emptySet(),
    val coins: Int = 220,
    val powerUps: Map<PowerUpType, Int> = mapOf(
        PowerUpType.ROYAL_HAMMER to 3,
        PowerUpType.SIEGE_BOMB to 3,
        PowerUpType.LIGHTNING_SWORD to 3,
        PowerUpType.KINGS_SEAL to 2
    ),
    val dailyStreakDay: Int = 1,
    val lastDailyClaimEpochDay: Long = -1L,
    val totalPiecesMatched: Int = 0,
    val totalSpecialsForged: Int = 0,
    val totalObstaclesBroken: Int = 0,
    val totalLevelsWon: Int = 0,
    val claimedQuestIds: Set<String> = emptySet(),
    val claimedAchievementIds: Set<String> = emptySet(),
    val relicLevels: Map<String, Int> = mapOf("relic_crown_regent" to 1),
    val equippedRelicIds: List<String> = listOf("relic_crown_regent"),
    val displayName: String = "",
    val equippedAvatarId: String = "avatar_prince",
    val unlockedAvatars: Set<String> = setOf("avatar_prince"),
    val claimedEventIds: Set<String> = emptySet()
) {
    val totalStars: Int
        get() = levelStars.values.sum()

    val bestTotalScore: Int
        get() = levelBestScores.values.sum()
}

enum class ScreenRoute {
    MAIN_MENU,
    LEVEL_MAP,
    NIGHTMARE_HUB,
    GAMEPLAY,
    ONLINE_HUB
}

enum class BoardPhase {
    IDLE,
    RESOLVING,
    VICTORY,
    DEFEAT
}

data class ActiveLevelState(
    val level: LevelDefinition,
    val board: List<List<BoardPiece?>>,
    val obstacles: List<List<ObstacleType>>,
    val movesLeft: Int,
    val timeLeftSeconds: Int? = null,
    val dangerMeter: Float = 0f,
    val score: Int = 0,
    val collectedPieceGoals: Map<PieceType, Int> = emptyMap(),
    val collectedObstacleGoals: Map<ObstacleGoalKind, Int> = emptyMap(),
    val selectedCell: GridCoord? = null,
    val activePowerUp: PowerUpType? = null,
    val hintPair: HintPair? = null,
    val phase: BoardPhase = BoardPhase.IDLE,
    val comboCount: Int = 0,
    val comboFever: Float = 0f,
    val feverActive: Boolean = false,
    val bannerCallout: String? = null,
    val failureReason: String? = null,
    val earnedStars: Int = 0,
    val coinsEarned: Int = 0,
    val bonusPowerUpEarned: PowerUpType? = null,
    val vfxEvents: List<VfxEvent> = emptyList(),
    val scoreMultiplierPercent: Int = 0,
    val coinBonusPercent: Int = 0
)
