package com.example.relics.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
@Immutable
data class EditableLevelSpec(
    val number: Int,
    val chapter: Int = 1,
    val nameAr: String = "",
    val nameEn: String = "",
    val rows: Int = 7,
    val cols: Int = 7,
    val shapeKind: BoardShapeKind = BoardShapeKind.RECTANGLE,
    val cellMask: List<List<Boolean>>? = null,
    val gravityDirection: GravityDirection = GravityDirection.DOWN,
    val portals: Map<String, GridCoord> = emptyMap(),
    val chestDropCoords: List<String> = emptyList(),
    val initialChestCoords: List<String> = emptyList(),
    val initialObstacles: Map<String, ObstacleType> = emptyMap(),
    val moves: Int = 22,
    val timeLimitSeconds: Int? = null,
    val nightmareScenario: NightmareScenario? = null,
    val starThresholds: List<Int> = listOf(1500, 2600, 4000),
    val goals: List<LevelGoal> = listOf(LevelGoal(pieceType = PieceType.ROYAL_SHIELD, targetCount = 15)),
    val coinReward: Int = 120,
    val startingSpecials: Int = 0,
    val isTreasureRush: Boolean = false,
    val isBossStage: Boolean = false,
    val version: Int = 1,
    val updatedAtMs: Long = 0L,
    val sourcePackId: String? = null
)

@Immutable
data class LevelValidationResult(
    val isValid: Boolean,
    val errorsAr: List<String> = emptyList(),
    val errorsEn: List<String> = emptyList(),
    val warningsAr: List<String> = emptyList(),
    val warningsEn: List<String> = emptyList()
)

@Serializable
@Immutable
data class LevelPackEntryMeta(
    val file: String,
    val levelNumber: Int,
    val sha256: String? = null
)

@Serializable
@Immutable
data class LevelPackManifest(
    val packId: String,
    val name: String,
    val nameAr: String = "",
    val version: String = "1.0.0",
    val minGameVersion: String = "1.0.0",
    val levelCount: Int = 0,
    val levels: List<LevelPackEntryMeta> = emptyList(),
    val assets: List<String> = emptyList(),
    val previews: List<String> = emptyList(),
    val checksums: Map<String, String> = emptyMap(),
    val author: String = "AI Generator"
)

@Serializable
@Immutable
data class StagedLevelPack(
    val manifest: LevelPackManifest,
    val compiledLevels: List<EditableLevelSpec>,
    val conflictingLevelNumbers: List<Int>,
    val verifiedAssets: List<String>,
    val verifiedPreviews: List<String>,
    val zipSizeBytes: Long,
    val stagedAtMs: Long
)

@Serializable
@Immutable
data class PublishedLevelPackRecord(
    val packId: String,
    val name: String,
    val nameAr: String,
    val version: String,
    val publishedAtMs: Long,
    val levelNumbers: List<Int>
)

@Serializable
@Immutable
data class LocalLevelOverlaySnapshot(
    val customLevels: List<EditableLevelSpec> = emptyList(),
    val packHistory: List<PublishedLevelPackRecord> = emptyList(),
    val previousCustomLevels: List<EditableLevelSpec>? = null,
    val previousPackHistory: List<PublishedLevelPackRecord>? = null
)
