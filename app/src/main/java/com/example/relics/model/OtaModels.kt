package com.example.relics.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

object OtaConstants {
    const val DEFAULT_GITHUB_OWNER = "csmmalek"
    const val DEFAULT_GITHUB_REPO = "RELICS-OF-THE-KINGDOM"
    const val DEFAULT_GITHUB_BRANCH = "main"
    const val DEFAULT_GITHUB_PATH = "public/live-content.json"
    const val DEFAULT_GITHUB_OTA_URL =
        "https://raw.githubusercontent.com/$DEFAULT_GITHUB_OWNER/$DEFAULT_GITHUB_REPO/$DEFAULT_GITHUB_BRANCH/$DEFAULT_GITHUB_PATH"
}

@Serializable
@Immutable
data class RemoteChapterMeta(
    val chapter: Int,
    val nameAr: String,
    val nameEn: String
)

@Serializable
enum class RemoteObstaclePreset {
    NONE,
    ICE,
    CRATES,
    LOCKS,
    ICE_AND_LOCKS,
    STONES_AND_SEALS,
    MONSTERS_AND_FIRE,
    WATER_AND_CHESTS,
    HAZARD_GAUNTLET;

    companion object {
        fun safeParse(raw: String?): RemoteObstaclePreset =
            entries.firstOrNull { it.name == raw } ?: ICE_AND_LOCKS
    }
}

@Serializable
@Immutable
data class RemoteLevelSpec(
    val number: Int,
    val chapter: Int,
    val nameAr: String? = null,
    val nameEn: String? = null,
    val rows: Int? = null,
    val cols: Int? = null,
    val shapeKind: BoardShapeKind? = null,
    val gravityDirection: GravityDirection? = null,
    val moves: Int? = null,
    val timeLimitSeconds: Int? = null,
    val nightmareScenario: NightmareScenario? = null,
    val coinReward: Int? = null,
    val startingSpecials: Int? = null,
    val isTreasureRush: Boolean? = null,
    val isBossStage: Boolean? = null,
    val obstaclePreset: RemoteObstaclePreset? = null,
    val obstacleCount: Int? = null,
    val goals: List<LevelGoal>? = null,
    val starThresholds: List<Int>? = null
)

@Serializable
@Immutable
data class RemoteAppUpdate(
    val latestVersion: String,
    val minRequiredVersion: String? = null,
    val forceUpdate: Boolean? = null,
    val titleAr: String? = null,
    val titleEn: String? = null,
    val notesAr: String? = null,
    val notesEn: String? = null,
    val downloadUrl: String? = null
)

@Serializable
@Immutable
data class RemoteConfigOverride(
    val guestMaxLevel: Int? = null,
    val globalCoinMultiplier: Int? = null,
    val announcementAr: String? = null,
    val announcementEn: String? = null,
    val seasonTitleAr: String? = null,
    val seasonTitleEn: String? = null,
    val maintenanceMode: Boolean? = null
)

@Serializable
@Immutable
data class RemoteLiveContentPayload(
    val schemaVersion: Int = 1,
    val contentRevision: Int = 1,
    val updatedAtIso: String? = null,
    val appUpdate: RemoteAppUpdate? = null,
    val liveConfigOverride: RemoteConfigOverride? = null,
    val chapters: List<RemoteChapterMeta> = emptyList(),
    val levels: List<RemoteLevelSpec> = emptyList(),
    val events: List<LiveEvent> = emptyList(),
    val milestoneRewards: List<MilestoneReward> = emptyList()
)

enum class OtaSyncPhase {
    IDLE,
    SYNCING,
    SYNCED,
    OFFLINE,
    ERROR
}

enum class OtaSourceLabel {
    GITHUB,
    BUNDLED,
    CACHE,
    NONE
}

@Immutable
data class OtaClientState(
    val phase: OtaSyncPhase = OtaSyncPhase.IDLE,
    val feedUrl: String = OtaConstants.DEFAULT_GITHUB_OTA_URL,
    val revision: Int = 0,
    val lastSyncedAtMs: Long? = null,
    val sourceLabel: OtaSourceLabel = OtaSourceLabel.NONE,
    val errorMessage: String? = null,
    val appUpdate: RemoteAppUpdate? = null,
    val hasNewerAppVersion: Boolean = false,
    val remoteLevelsCount: Int = 0,
    val remoteEventsCount: Int = 0
)

fun compareSemver(a: String, b: String): Int {
    val pa = a.removePrefix("v").removePrefix("V").split('.').map { it.toIntOrNull() ?: 0 }
    val pb = b.removePrefix("v").removePrefix("V").split('.').map { it.toIntOrNull() ?: 0 }
    val len = maxOf(pa.size, pb.size, 3)
    for (i in 0 until len) {
        val da = pa.getOrElse(i) { 0 }
        val db = pb.getOrElse(i) { 0 }
        if (da > db) return 1
        if (da < db) return -1
    }
    return 0
}
