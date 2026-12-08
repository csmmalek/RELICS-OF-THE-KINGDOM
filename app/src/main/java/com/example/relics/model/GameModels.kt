package com.example.relics.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
enum class GameLanguage(val code: String) {
    AR("ar"),
    EN("en");

    companion object {
        fun fromCode(raw: String?): GameLanguage =
            if (raw.equals("en", ignoreCase = true)) EN else AR
    }
}

@Serializable
enum class PieceType {
    ROYAL_SHIELD,
    GOLDEN_CROWN,
    BATTLE_AXE,
    MAGIC_POTION,
    ROYAL_BANNER,
    ENERGY_FLAME;

    companion object {
        /** القطع الفعالة في اللعب: 4 ألوان فقط. البقية تبقى في التعداد لتوافق الحفظ القديم. */
        val ALL: List<PieceType> = listOf(ROYAL_SHIELD, GOLDEN_CROWN, ROYAL_BANNER, ENERGY_FLAME)
        fun safeParse(raw: String?): PieceType? = entries.firstOrNull { it.name == raw }
    }
}

@Serializable
enum class SpecialType {
    NONE,
    LIGHTNING_H,
    LIGHTNING_V,
    SIEGE_BOMB,
    KINGS_SEAL,
    PROPELLER
}

@Serializable
enum class GravityDirection {
    DOWN,
    UP,
    LEFT,
    RIGHT;

    companion object {
        fun safeParse(raw: String?): GravityDirection =
            entries.firstOrNull { it.name == raw } ?: DOWN
    }
}

@Serializable
enum class BoardShapeKind {
    RECTANGLE,
    VERTICAL,
    HORIZONTAL,
    DIAMOND,
    CROSS,
    L_SHAPE,
    T_SHAPE,
    PORTAL_ISLANDS,
    CITADEL_HOLED,
    IRREGULAR,
    TWIN_CHAMBERS,
    ROYAL_CROWN,
    OCTAGON_BASTION;

    companion object {
        fun safeParse(raw: String?): BoardShapeKind =
            entries.firstOrNull { it.name == raw } ?: RECTANGLE
    }
}

@Serializable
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

@Serializable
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
    SCORE;

    companion object {
        fun safeParse(raw: String?): ObstacleGoalKind? = entries.firstOrNull { it.name == raw }
    }
}

@Serializable
enum class NightmareScenario(val scenarioNumber: Int) {
    BURNING_CASTLE(1),
    DRAGON_ATTACK(2),
    RISING_WATER(3),
    COLLAPSING_TOWER(4),
    POISONOUS_TRAP(5),
    LAVA_ESCAPE(6),
    FROZEN_PRISON(7),
    FALLING_STONES(8);

    companion object {
        fun safeParse(raw: String?): NightmareScenario? = entries.firstOrNull { it.name == raw }
    }
}

@Serializable
enum class PowerUpType {
    ROYAL_HAMMER,
    SIEGE_BOMB,
    LIGHTNING_SWORD,
    KINGS_SEAL;

    companion object {
        val ALL: List<PowerUpType> = entries.toList()
        fun safeParse(raw: String?): PowerUpType? = entries.firstOrNull { it.name == raw }
    }
}

@Serializable
enum class GraphicsQuality {
    LOW,
    MEDIUM,
    HIGH
}

@Serializable
@Immutable
data class GridCoord(
    val row: Int,
    val col: Int
)

@Immutable
data class HintPair(
    val a: GridCoord,
    val b: GridCoord
)

@Immutable
data class BoardPiece(
    val id: Long,
    val type: PieceType,
    val special: SpecialType = SpecialType.NONE,
    val isChest: Boolean = false
)

@Serializable
@Immutable
data class LevelGoal(
    val pieceType: PieceType? = null,
    val obstacleKind: ObstacleGoalKind? = null,
    val targetCount: Int
)

@Immutable
data class LevelDefinition(
    val number: Int,
    val chapter: Int,
    val rows: Int,
    val cols: Int,
    val shapeKind: BoardShapeKind,
    val cellMask: List<List<Boolean>>,
    val gravityDirection: GravityDirection,
    val portals: Map<String, GridCoord>,
    val chestDropCoords: List<String>,
    val initialChestCoords: List<String>,
    val initialObstacles: Map<String, ObstacleType>,
    val moves: Int,
    val timeLimitSeconds: Int?,
    val nightmareScenario: NightmareScenario?,
    val starThresholds: Triple<Int, Int, Int>,
    val goals: List<LevelGoal>,
    val coinReward: Int,
    val startingSpecials: Int = 0,
    val isTreasureRush: Boolean = false,
    val isBossStage: Boolean = false
)

@Serializable
@Immutable
data class MilestoneReward(
    val level: Int,
    val coins: Int,
    val powerUps: Map<PowerUpType, Int> = emptyMap(),
    val titleAr: String,
    val titleEn: String
)

@Serializable
enum class RelicBuffType {
    EXTRA_MOVES,
    SCORE_BOOST_PERCENT,
    COIN_BOOST_PERCENT,
    STARTING_SPECIAL
}

@Immutable
data class KingdomRelicDefinition(
    val id: String,
    val iconPiece: PieceType,
    val unlockAtLevel: Int,
    val buffType: RelicBuffType,
    val baseValue: Int,
    val restoreCostBase: Int
)

@Serializable
enum class QuestKind {
    MATCH_PIECES,
    FORGE_SPECIALS,
    BREAK_OBSTACLES,
    WIN_LEVELS
}

@Immutable
data class QuestDefinition(
    val id: String,
    val kind: QuestKind,
    val target: Int,
    val coinReward: Int,
    val powerUpReward: PowerUpType? = null
)

@Serializable
enum class AchievementKind {
    TOTAL_STARS,
    HIGHEST_LEVEL,
    RELICS_OWNED,
    NIGHTMARES_CLEARED
}

@Immutable
data class AchievementDefinition(
    val id: String,
    val kind: AchievementKind,
    val target: Int,
    val coinReward: Int
)

@Immutable
data class DailyRewardTier(
    val day: Int,
    val coins: Int,
    val powerUp: PowerUpType? = null
)

@Serializable
enum class CurrencyType {
    RA,
    RS,
    SHARDS,
    ITEM
}

@Serializable
enum class CardRarity {
    COMMON,
    RARE,
    EPIC,
    LEGENDARY,
    ROYAL;

    companion object {
        fun safeParse(raw: String?): CardRarity =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: COMMON
    }
}

@Serializable
enum class PackType {
    BRONZE,
    SILVER,
    ROYAL,
    LEGENDS;

    companion object {
        fun safeParse(raw: String?): PackType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BRONZE
    }
}

@Immutable
data class ShopOffer(
    val id: String,
    val powerUp: PowerUpType? = null,
    val isBundle: Boolean = false,
    val quantity: Int = 1,
    val coinCost: Int,
    val currency: CurrencyType = CurrencyType.RA,
    val packType: PackType? = null,
    val grantsPassPremium: Boolean = false,
    val grantsRa: Int = 0
)

enum class VfxKind {
    SHATTER,
    BOMB_BLAST,
    LIGHTNING_ROW,
    LIGHTNING_COL,
    ARCANE_CROSS,
    PROPELLER_FLIGHT,
    SEAL_SURGE,
    COMBO_STARS,
    ICE_SHATTER,
    CRATE_BREAK,
    PORTAL_WARP,
    FIRE_EXTINGUISH
}

@Immutable
data class VfxEvent(
    val id: Long,
    val kind: VfxKind,
    val row: Int,
    val col: Int,
    val pieceType: PieceType,
    val createdAtMs: Long,
    val pointsText: String? = null,
    val targetRow: Int? = null,
    val targetCol: Int? = null
)

@Serializable
@Immutable
data class GameSettings(
    val masterVolume: Float = 0.85f,
    val musicVolume: Float = 0.70f,
    val sfxVolume: Float = 0.90f,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val language: GameLanguage = GameLanguage.AR,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val reduceMotion: Boolean = false
)

@Serializable
@Immutable
data class PlayerProfile(
    val highestUnlockedLevel: Int = 1,
    val levelStars: Map<Int, Int> = emptyMap(),
    val levelBestScores: Map<Int, Int> = emptyMap(),
    val skippedLevels: List<Int> = emptyList(),
    val clearedNightmares: List<NightmareScenario> = emptyList(),
    val coins: Int = 250,
    val powerUps: Map<PowerUpType, Int> = mapOf(
        PowerUpType.ROYAL_HAMMER to 2,
        PowerUpType.SIEGE_BOMB to 1,
        PowerUpType.LIGHTNING_SWORD to 1,
        PowerUpType.KINGS_SEAL to 1
    ),
    val dailyStreakDay: Int = 1,
    val lastDailyClaimEpochDay: Long = 0L,
    val totalPiecesMatched: Int = 0,
    val totalSpecialsForged: Int = 0,
    val totalObstaclesBroken: Int = 0,
    val totalLevelsWon: Int = 0,
    val claimedQuestIds: List<String> = emptyList(),
    val claimedAchievementIds: List<String> = emptyList(),
    val relicLevels: Map<String, Int> = emptyMap(),
    val equippedRelicIds: List<String> = emptyList(),
    val displayName: String = "الأمير الملكي",
    val equippedAvatarId: String = "avatar_prince",
    val unlockedAvatars: List<String> = listOf("avatar_prince"),
    val claimedEventIds: List<String> = emptyList(),
    val claimedMilestoneLevels: List<Int> = emptyList(),
    val xp: Int = 0,
    val equippedFrameId: String? = null,
    val unlockedFrames: List<String> = emptyList(),
    val frameShards: Map<String, Int> = emptyMap(),
    val claimedFrameRewardIds: List<String> = emptyList(),
    val earnedCoins: Int = 250,
    val purchasedCoins: Int = 0,
    val profilePublicVisible: Boolean = true,
    val blockedUids: List<String> = emptyList(),
    val sessionsPlayed: Int = 0,
    val levelAttempts: Int = 0,
    val levelWins: Int = 0,
    val levelFails: Int = 0,
    /** انتصارات متتالية (تُصفَّر عند الخسارة). عند ٥ فأكثر تعمل الكرة الملونة مرتين. */
    val winStreak: Int = 0,
    val playerCode: String = "",
    val nameLocked: Boolean = false,
    val nameChangeCards: Int = 0,
    val readPublicMailIds: List<String> = emptyList(),
    val claimedPublicMailIds: List<String> = emptyList(),
    val redeemedGiftCodes: List<String> = emptyList(),
    val bannedUntilEpochMs: Long = 0L,
    val banReason: String = "",
    val raBalance: Int = coins,
    val rsBalance: Int = 0,
    val economySchemaVersion: Int = 2,
    val legacyCoinsMigrated: Int = 0,
    val legacyPlayerCode: String = "",
    val relicShards: Int = 0,
    val passSeasonId: String = "season_01_save_the_king",
    val passXp: Int = 0,
    val passPremiumOwned: Boolean = false,
    val passClaimedFreeTiers: List<Int> = emptyList(),
    val passClaimedPremiumTiers: List<Int> = emptyList(),
    val albumSeasonId: String = "season_01_save_the_king",
    val albumCardCounts: Map<String, Int> = emptyMap(),
    val albumClaimedSetIds: List<String> = emptyList(),
    val albumGrandRewardClaimed: Boolean = false,
    val dailyTradesCount: Int = 0,
    val dailyTradesEpochDay: Long = 0L
) {
    val totalStars: Int
        get() = levelStars.values.sum()

    val bestTotalScore: Int
        get() = levelBestScores.values.sum()

    val effectiveRa: Int
        get() = if (economySchemaVersion >= 2) raBalance else maxOf(raBalance, coins)
}

enum class ScreenRoute {
    MAIN_MENU,
    LEVEL_MAP,
    NIGHTMARE_HUB,
    FEATURED_EVENT,
    GAMEPLAY,
    ONLINE_HUB,
    PLAYER_PROFILE,
    DEV_CONSOLE,
    RELICS_PASS,
    RELICS_ALBUM,
    SECURITY_SELF_TEST
}

enum class BoardPhase {
    IDLE,
    SWAPPING,
    CHECKING_MATCHES,
    EXPLODING,
    FALLING,
    CASCADING,
    SETTLED,
    VICTORY,
    DEFEAT
}

@Immutable
data class ActiveLevelState(
    val level: LevelDefinition,
    val board: List<List<BoardPiece?>>,
    val obstacles: List<List<ObstacleType>>,
    val movesLeft: Int,
    val timeLeftSeconds: Int?,
    val dangerMeter: Float,
    val score: Int,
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
    val coinBonusPercent: Int = 0,
    val swappingCells: Pair<GridCoord, GridCoord>? = null,
    val explodingCells: Set<String> = emptySet(),
    val newPieceIds: Set<Long> = emptySet(),
    val trauma: Float = 0f
) {
    val rescueProgressFraction: Float
        get() {
            if (level.goals.isEmpty()) return 0f
            val sum = level.goals.sumOf { g ->
                val cur = when {
                    g.pieceType != null -> collectedPieceGoals[g.pieceType] ?: 0
                    g.obstacleKind == ObstacleGoalKind.SCORE -> score
                    g.obstacleKind != null -> collectedObstacleGoals[g.obstacleKind] ?: 0
                    else -> 0
                }
                (cur.toFloat() / g.targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f).toDouble()
            }
            return (sum / level.goals.size).toFloat().coerceIn(0f, 1f)
        }
}

fun coordKey(row: Int, col: Int): String = "$row,$col"

fun parseCoordKey(key: String): GridCoord {
    val parts = key.split(',')
    val r = parts.getOrNull(0)?.toIntOrNull() ?: 0
    val c = parts.getOrNull(1)?.toIntOrNull() ?: 0
    return GridCoord(r, c)
}
