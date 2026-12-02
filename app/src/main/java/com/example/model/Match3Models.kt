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

data class BoardPiece(
    val id: Long,
    val type: PieceType,
    val special: SpecialType = SpecialType.NONE
)

data class LevelGoal(
    val pieceType: PieceType,
    val targetCount: Int
)

data class LevelDefinition(
    val number: Int,
    val moves: Int,
    val starThresholds: Triple<Int, Int, Int>,
    val goals: List<LevelGoal>,
    val coinReward: Int
)

enum class VfxKind {
    SHATTER,
    BOMB_BLAST,
    LIGHTNING_ROW,
    LIGHTNING_COL,
    SEAL_SURGE,
    COMBO_STARS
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
    val coins: Int = 150,
    val powerUps: Map<PowerUpType, Int> = mapOf(
        PowerUpType.ROYAL_HAMMER to 3,
        PowerUpType.SIEGE_BOMB to 3,
        PowerUpType.LIGHTNING_SWORD to 3,
        PowerUpType.KINGS_SEAL to 2
    )
) {
    val totalStars: Int
        get() = levelStars.values.sum()
}

enum class ScreenRoute {
    MAIN_MENU,
    LEVEL_MAP,
    GAMEPLAY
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
    val movesLeft: Int,
    val score: Int,
    val collectedGoals: Map<PieceType, Int>,
    val selectedCell: GridCoord? = null,
    val activePowerUp: PowerUpType? = null,
    val phase: BoardPhase = BoardPhase.IDLE,
    val comboCount: Int = 0,
    val bannerCallout: String? = null,
    val earnedStars: Int = 0,
    val coinsEarned: Int = 0,
    val bonusPowerUpEarned: PowerUpType? = null,
    val vfxEvents: List<VfxEvent> = emptyList()
)
